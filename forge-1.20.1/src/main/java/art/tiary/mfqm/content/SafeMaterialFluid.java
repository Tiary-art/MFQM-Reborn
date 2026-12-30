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

    static boolean hasLegacyUpdate(String id) {
        return switch(id) {
            case "dry_quicksand","jungle_quicksand","bog","liquid_mire","stable_liquid_mire",
                 "honey","liquid_chocolate","slurry","tar","mucus","sinking_slime","acid","sinky_liquid" -> true;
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

    private static BlockState material(String key) {
        return art.tiary.mfqm.registry.ModBlocks.LEGACY.get(key).get().defaultBlockState();
    }

    private static boolean waterMaterial(BlockState b) {
        return b.is(Blocks.WATER) || b.getBlock() instanceof LegacyFluids.MaterialLiquid liquid
                && switch(liquid.familyId()) {
                    case "liquid_mire","stable_liquid_mire","acid" -> true;
                    default -> false;
                };
    }

    static int freezeBound(int freeze) {
        return Math.max(15-freeze,1);
    }

    private static boolean change(Level l, BlockPos from, BlockPos to, BlockState old, BlockState next) {
        var origin=l.getBlockState(from);
        return old!=next && writable(l,to,old) && !old.is(RESISTS_SPREAD)
                && authorized(l,from,to,next) && l.getBlockState(from)==origin && writable(l,to,old)
                && l.setBlockAndUpdate(to,next);
    }

    private static void gas(Level l,BlockPos p) {
        var upper=p.above();
        var s=l.getBlockState(upper);
        if (emptyCell(s) || s.getBlock() instanceof LegacyBlocks.Gas)
            change(l,p,upper,s,material("gas").setValue(LegacyBlocks.Gas.STRENGTH,15));
    }

    private boolean secondBatch(net.minecraft.server.level.ServerLevel l,BlockPos p,BlockState s,FluidState fluid,String id) {
        boolean chocolate=id.equals("liquid_chocolate");
        boolean sinky=id.equals("sinky_liquid");
        int freeze=0;
        // Legacy loop case 6 keeps the coordinates from case 5. Only chocolate counts both.
        for(int i=0;!id.equals("acid") && i<(chocolate?7:6);i++) {
            var q=p.relative(SCAN[Math.min(i,5)]);
            var b=l.getBlockState(q);
            if (chocolate && (b.is(Blocks.ICE) || b.is(Blocks.SNOW))) freeze+=5;
            if (waterMaterial(b)) {
                if (chocolate) { freeze++; continue; }
                if (!id.equals("honey")) break;
                if(change(l,q,p,s,material("solid_honey")))
                    l.playSound(null,p,net.minecraft.sounds.SoundEvents.SILVERFISH_STEP,
                            net.minecraft.sounds.SoundSource.BLOCKS,.25f,.1f+l.random.nextFloat()*.15f);
                return true;
            }
            if(!b.is(Blocks.LAVA)) continue;
            if(id.equals("honey")) break;
            boolean neighbor=!chocolate && !id.equals("slurry") && !sinky;
            var at=neighbor?q:p;
            var next=neighbor?(b.getFluidState().isSource()?Blocks.OBSIDIAN:Blocks.STONE).defaultBlockState()
                    : chocolate?Blocks.DIRT.defaultBlockState():sinky?Blocks.AIR.defaultBlockState():material("mud");
            if(change(l,neighbor?p:q,at,neighbor?b:s,next)) {
                l.playSound(null,at,net.minecraft.sounds.SoundEvents.LAVA_EXTINGUISH,
                        net.minecraft.sounds.SoundSource.BLOCKS,.5f,2.6f+(l.random.nextFloat()-l.random.nextFloat())*.8f);
                l.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,
                        at.getX()+.5,at.getY()+1.2,at.getZ()+.5,8,.25,0,.25,0);
                if(id.equals("slurry") && l.getBlockState(p)==next) gas(l,p);
            }
            return true;
        }
        if(freeze>0 && fluid.isSource() && l.random.nextInt(freezeBound(freeze))==0) {
            change(l,p,p,s,material("chocolate"));
            return true;
        }
        var below=l.getBlockState(p.below());
        if(below.is(s.getBlock()) && (fluid.isSource() || sinky)
                // A falling column uses level 8 even at full volume. Only transfer weaker flows.
                && (fluid.isSource() || below.getFluidState().getAmount()<fluid.getAmount())
                && below.getValue(net.minecraft.world.level.block.LiquidBlock.LEVEL)>s.getValue(net.minecraft.world.level.block.LiquidBlock.LEVEL)) {
            descend(l,p,s,below,s);
            return true;
        }
        if(id.equals("slurry") && fluid.isSource() && l.random.nextInt(75)==0) gas(l,p);
        if(l.getBlockState(p)!=s) return true;
        return sinky && sinkyUpdate(l,p,s);
    }

    // Pure, deliberately finite subset of Fusion(check=true, disolve=false).
    // Never infer eligibility from a modded block's hardness or a broad replaceable tag.
    static BlockState product(BlockState b) {
        if(b.is(Blocks.DIRT)) return material("mire");
        if(b.is(Blocks.COARSE_DIRT)) return material("soft_quicksand");
        if(b.is(Blocks.GRASS_BLOCK)) return material("moor");
        if(b.is(Blocks.SAND) || b.is(Blocks.RED_SAND)) return material("quicksand");
        if(b.is(Blocks.SANDSTONE)) return material("dry_quicksand");
        if(b.is(Blocks.SOUL_SAND)) return material("corrupted_sand");
        if(b.is(Blocks.STONE) || b.is(Blocks.COBBLESTONE) || b.is(Blocks.OBSIDIAN)) return material("tar");
        if(b.is(Blocks.SNOW_BLOCK)) return material("soft_snow");
        if(b.is(Blocks.TERRACOTTA)) return material("brown_clay");
        if(b.is(material("solid_honey").getBlock())) return material("honey");
        if(b.is(material("chocolate").getBlock())) return material("liquid_chocolate");
        if(b.is(material("mud").getBlock())) return deepMud();
        return null;
    }

    private static BlockState deepMud() {
        return material("mud").setValue(art.tiary.mfqm.physics.MudBlock.DEPTH,3);
    }

    private static boolean enclosed(Level l,BlockPos p) {
        for(Direction d:Direction.Plane.HORIZONTAL) {
            var q=p.relative(d);
            var b=l.getBlockState(q);
            if(b.getFluidState().isEmpty() && !(b.getBlock() instanceof SinkingBlock)
                    && !b.isCollisionShapeFullBlock(l,q)) return false;
        }
        return true;
    }

    private static boolean eligible(Level l,BlockPos p,BlockState b) {
        return writable(l,p,b) && !b.is(RESISTS_SPREAD) && product(b)!=null;
    }

    private static boolean fuseBed(Level l,BlockPos from,BlockPos pos,BlockState source) {
        var top=l.getBlockState(pos);
        var result=product(top);
        if(result==null || !eligible(l,pos,top) || !enclosed(l,pos)) return false;
        // Never remove support from wiring, plants or structures on a lateral column.
        if(!pos.above().equals(from) && !l.isEmptyBlock(pos.above())) return false;
        var bottom=pos.below();
        var base=l.getBlockState(bottom);
        boolean cavity=emptyCell(l.getBlockState(bottom.below()));
        var lower=cavity?deepMud():result;
        boolean writeLower=base!=lower && (eligible(l,bottom,base) || cavity && vacant(l,bottom));
        if(top!=result && !authorized(l,from,pos,result)) return false;
        if(writeLower && !authorized(l,from,bottom,lower)) return false;
        if(!writable(l,from,source) || !writable(l,pos,top) || !writable(l,bottom,base)) return false;
        if(writeLower && !l.setBlock(bottom,lower,2)) return false;
        boolean changed=top!=result && writable(l,pos,top) && l.setBlockAndUpdate(pos,result);
        if(writeLower) l.updateNeighborsAt(bottom,lower.getBlock());
        return changed || writeLower;
    }

    private boolean sinkyUpdate(Level l,BlockPos p,BlockState s) {
        // Keep Forge transport for unrecognised beds and washables. No speculative dissolution.
        if(!eligible(l,p.below(),l.getBlockState(p.below()))) return false;
        if(!authorized(l,p,p,Blocks.AIR.defaultBlockState()) || !writable(l,p,s)) return true;
        for(Direction d:new Direction[]{Direction.DOWN,Direction.WEST,Direction.EAST,Direction.NORTH,Direction.SOUTH}) {
            var q=d==Direction.DOWN?p.below():p.below().relative(d);
            if(fuseBed(l,p,q,s))
                l.playSound(null,p,net.minecraft.sounds.SoundEvents.SLIME_ATTACK,
                        net.minecraft.sounds.SoundSource.BLOCKS,d==Direction.DOWN?.5f:.25f,.5f+l.random.nextFloat()*.5f);
        }
        if(writable(l,p,s)) l.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());
        return true;
    }

    // true consumes the update, including a veto. Never spread the old fluid after replacing it.
    private boolean react(net.minecraft.server.level.ServerLevel l,BlockPos p,BlockState s,FluidState fluid,String id) {
        switch(id) {
            case "dry_quicksand","jungle_quicksand","bog","liquid_mire","stable_liquid_mire" -> { }
            default -> { return secondBatch(l,p,s,fluid,id); }
        }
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
                && current.getBlock() instanceof LegacyFluids.MaterialLiquid material && hasLegacyUpdate(material.familyId())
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
