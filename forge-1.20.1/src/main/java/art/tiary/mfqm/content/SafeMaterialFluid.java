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
