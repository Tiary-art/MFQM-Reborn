package art.tiary.mfqm.content;

import art.tiary.mfqm.physics.SinkingBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.fluids.ForgeFlowingFluid;

/** MFQM natural spread uses the vanilla transport rules with additional world-data protections. */
public abstract class SafeMaterialFluid extends ForgeFlowingFluid {
    private static final TagKey<Block> RESISTS_SPREAD =
            TagKey.create(Registries.BLOCK, new ResourceLocation("mfqm", "resists_fluid_spread"));

    protected SafeMaterialFluid(Properties properties) { super(properties); }

    public static boolean emptyCell(BlockState state) {
        return state.is(Blocks.AIR) || state.is(Blocks.CAVE_AIR) || state.is(Blocks.VOID_AIR);
    }

    public static boolean vacant(LevelAccessor level, BlockPos pos) {
        return !level.isOutsideBuildHeight(pos) && level.hasChunkAt(pos) && level.getWorldBorder().isWithinBounds(pos)
                && emptyCell(level.getBlockState(pos)) && level.getBlockEntity(pos) == null;
    }

    public static boolean authorized(LevelAccessor level, BlockPos from, BlockPos pos, BlockState proposed) {
        var event = new BlockEvent.FluidPlaceBlockEvent(level, pos, from, proposed);
        return !MinecraftForge.EVENT_BUS.post(event) && event.getNewState() == proposed;
    }

    public static boolean available(LevelAccessor level, BlockPos pos, Fluid family) {
        if (level.isOutsideBuildHeight(pos) || !level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)) return false;
        var state = level.getBlockState(pos);
        if (state.hasBlockEntity() || level.getBlockEntity(pos) != null) return false;
        return emptyCell(state) || (state.is(family.defaultFluidState().createLegacyBlock().getBlock())
                && family.isSame(state.getFluidState().getType()) && !state.getFluidState().isSource());
    }

    public static boolean write(LevelAccessor level, BlockPos from, BlockPos pos, FluidState fluid) {
        if (level.isClientSide() || !available(level, pos, fluid.getType())) return false;
        var state = fluid.createLegacyBlock();
        if (!authorized(level,from,pos,state)) return false;
        return available(level, pos, fluid.getType()) && level.setBlock(pos, state, 3);
    }

    private boolean canEnter(LevelAccessor level, BlockPos pos, BlockState target) {
        if (level.isOutsideBuildHeight(pos) || !level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos))
            return false;
        if (target.is(RESISTS_SPREAD) || target.getBlock() instanceof SinkingBlock) return false;
        var existing = target.getFluidState();
        if (!existing.isEmpty() && (!isSame(existing.getType()) || existing.isSource())) return false;
        // An accepting container owns the write. Ordinary block entities must never reach dropResources.
        return target.getBlock() instanceof LiquidBlockContainer
                || (!target.hasBlockEntity() && level.getBlockEntity(pos) == null);
    }

    @Override protected boolean canSpreadTo(BlockGetter reader, BlockPos from, BlockState source, Direction side,
                                           BlockPos pos, BlockState target, FluidState existing, Fluid fluid) {
        return reader instanceof LevelAccessor level && canEnter(level, pos, target)
                && super.canSpreadTo(reader, from, source, side, pos, target, existing, fluid);
    }

    @Override protected void spreadTo(LevelAccessor level, BlockPos pos, BlockState old, Direction direction, FluidState fluid) {
        var from = pos.relative(direction.getOpposite());
        if (level.isClientSide() || !canEnter(level, pos, old) || level.getBlockState(pos) != old) return;
        if (!authorized(level, from, pos, fluid.createLegacyBlock())) return;
        // Event listeners may change either cell before vanilla performs a drop or a container callback.
        if (level.getBlockState(pos) != old || !isSame(level.getFluidState(from).getType())
                || !canSpreadTo(level, from, level.getBlockState(from), direction, pos, old, old.getFluidState(), fluid.getType())) return;
        super.spreadTo(level, pos, old, direction, fluid);
    }

    @Override protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState old) {
        if (!isSame(old.getFluidState().getType())) super.beforeDestroyingBlock(level, pos, old);
    }

    static boolean firstBatch(String id) {
        return switch(id) {
            case "dry_quicksand","jungle_quicksand","bog","liquid_mire","stable_liquid_mire" -> true;
            default -> false;
        };
    }

    private static final Direction[] SCAN = {Direction.WEST,Direction.EAST,Direction.NORTH,
            Direction.SOUTH,Direction.DOWN,Direction.UP};

    private static boolean writable(Level level,BlockPos p,BlockState before) {
        return !level.isOutsideBuildHeight(p) && level.getWorldBorder().isWithinBounds(p) && level.hasChunkAt(p)
                && level.getBlockState(p)==before && !before.hasBlockEntity() && level.getBlockEntity(p)==null;
    }

    private static void descend(Level l,BlockPos p,BlockState source,BlockState below,BlockState result) {
        var q=p.below();
        // Authorize both changes before the first write. Do not delete a replacement made by a listener.
        if (!writable(l,q,below) || !authorized(l,p,q,result) || !authorized(l,p,p,Blocks.AIR.defaultBlockState())
                || !writable(l,p,source) || !writable(l,q,below)) return;
        if (l.setBlock(q,result,2) && writable(l,p,source) && l.getBlockState(q)==result) {
            l.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());
            l.updateNeighborsAt(q,result.getBlock());
        }
    }

    private static boolean bed(BlockState s) {
        return s.is(Blocks.DIRT) || s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.COARSE_DIRT)
                || s.is(Blocks.PODZOL) || s.is(Blocks.MYCELIUM) || s.is(Blocks.SAND)
                || s.is(Blocks.RED_SAND) || s.is(Blocks.GRAVEL) || s.is(Blocks.CLAY) || s.is(Blocks.WATER);
    }

    // true consumes the update, including a veto. Never spread the old fluid after replacing it.
    private boolean react(net.minecraft.server.level.ServerLevel l,BlockPos p,BlockState s,FluidState fluid,String id) {
        boolean dry=id.equals("dry_quicksand");
        for(var dir:SCAN) {
            var q=p.relative(dir);
            var neighbor=l.getBlockState(q);
            boolean lava=neighbor.is(Blocks.LAVA);
            boolean water=neighbor.is(Blocks.WATER) || neighbor.getBlock() instanceof LegacyFluids.MaterialLiquid liquid
                    && (liquid.familyId().equals("liquid_mire") || liquid.familyId().equals("stable_liquid_mire"));
            if (!lava && !water) continue;
            if (dry ? water && fluid.isSource() : lava) {
                var result=(dry ? art.tiary.mfqm.registry.ModBlocks.QUICKSAND.get() : Blocks.DIRT).defaultBlockState();
                if (authorized(l,q,p,result) && writable(l,p,s) && l.getBlockState(q)==neighbor && l.setBlockAndUpdate(p,result)) {
                    var r=l.random;
                    l.playSound(null,p,dry ? net.minecraft.sounds.SoundEvents.SILVERFISH_STEP : net.minecraft.sounds.SoundEvents.LAVA_EXTINGUISH,
                            net.minecraft.sounds.SoundSource.BLOCKS,dry?.25f:.5f,dry?r.nextFloat()*.2f+.2f:2.6f+(r.nextFloat()-r.nextFloat())*.8f);
                    if (!dry) l.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,
                            p.getX()+.5,p.getY()+1.2,p.getZ()+.5,8,.25,0,.25,0);
                }
                return true;
            }
            break;
        }
        var below=l.getBlockState(p.below());
        if (fluid.isSource() && below.is(s.getBlock()) && !below.getFluidState().isSource()) {
            descend(l,p,s,below,s);
            return true;
        }
        if (!id.equals("liquid_mire")) return false;
        int count=0;
        boolean enclosed=true;
        for(var dir:SCAN) {
            if (dir==Direction.UP) continue;
            var q=p.relative(dir);
            var b=l.getBlockState(q);
            if (b.getBlock() instanceof MoorBlocks.Mire || b.getBlock() instanceof MoorBlocks.Morass) count++;
            // Leave a real outlet for washables and transport. A fence/path is not an outlet.
            if (dir!=Direction.DOWN && (b.isAir() || b.is(s.getBlock()) ||
                    canSpreadTo(l,p,s,dir,q,b,b.getFluidState(),getFlowing()))) enclosed=false;
        }
        int bound=5-Math.min(4,count);
        if (!fluid.isSource()) {
            // Preserve retained mire without recreating a removed source or duplicating buckets.
            if (count>2) { spread(l,p,fluid); return true; }
            return false;
        }
        if (l.random.nextInt(bound)!=0 || below.isAir()) return false;
        var result=MoorSurface.mire();
        if (bed(below) && !below.is(RESISTS_SPREAD)) {
            descend(l,p,s,below,result);
            return true;
        }
        if (!enclosed || canSpreadTo(l,p,s,Direction.DOWN,p.below(),below,below.getFluidState(),getFlowing())) return false;
        if (authorized(l,p,p,result) && writable(l,p,s)) l.setBlockAndUpdate(p,result);
        return true;
    }

    @Override public void tick(Level level, BlockPos pos, FluidState state) {
        var current = level.getBlockState(pos);
        if (!current.is(state.createLegacyBlock().getBlock()) || current.getFluidState() != state
                || current.hasBlockEntity() || level.getBlockEntity(pos) != null || !level.getWorldBorder().isWithinBounds(pos)) return;
        // The vanilla slope search reads neighbors recursively before calling spreadTo.
        int radius = getSlopeFindDistance(level) + 2;
        if (!level.hasChunksAt(pos.offset(-radius,0,-radius), pos.offset(radius,0,radius))) {
            level.scheduleTick(pos, this, 80);
            return;
        }
        if (level instanceof net.minecraft.server.level.ServerLevel server
                && current.getBlock() instanceof LegacyFluids.MaterialLiquid material && firstBatch(material.familyId())
                && react(server,pos,current,state,material.familyId())) return;
        if (!state.isSource()) {
            var next = getNewLiquid(level,pos,current);
            if (next != state) {
                var proposed = next.isEmpty() ? Blocks.AIR.defaultBlockState() : next.createLegacyBlock();
                if (!authorized(level,pos,pos,proposed) || level.getBlockState(pos) != current || level.getBlockEntity(pos) != null)
                    return;
                if (!level.setBlock(pos,proposed,next.isEmpty() ? 3 : 2) || next.isEmpty()) return;
                level.scheduleTick(pos,next.getType(),getSpreadDelay(level,pos,state,next));
                level.updateNeighborsAt(pos,proposed.getBlock());
                state = next;
            }
        }
        // BlockFluidClassic rejects lateral spread from a falling two-quanta column.
        if (!state.isSource() && state.getValue(FALLING) && getDropOff(level)==4
                && !level.getBlockState(pos.below()).isAir()) return;
        spread(level,pos,state);
    }

    public static final class Still extends SafeMaterialFluid {
        Still(Properties properties) { super(properties); }
        @Override public int getAmount(FluidState state) { return 8; }
        @Override public boolean isSource(FluidState state) { return true; }
    }
    public static final class Moving extends SafeMaterialFluid {
        Moving(Properties properties) {
            super(properties);
            registerDefaultState(defaultFluidState().setValue(LEVEL,7));
        }
        @Override protected void createFluidStateDefinition(StateDefinition.Builder<Fluid,FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(LEVEL);
        }
        @Override public int getAmount(FluidState state) { return state.getValue(LEVEL); }
        @Override public boolean isSource(FluidState state) { return false; }
    }
}
