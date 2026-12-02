package art.tiary.mfqm.content;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.fluids.ForgeFlowingFluid;

/** Scope the replacement policy to MFQM fluids. No destruction, drop or liquid-container callback. */
public abstract class SafeMaterialFluid extends ForgeFlowingFluid {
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

    @Override protected void spreadTo(LevelAccessor level, BlockPos pos, BlockState old, Direction direction, FluidState fluid) {
        write(level, pos.relative(direction.getOpposite()), pos, fluid);
    }

    @Override protected boolean canSpreadTo(BlockGetter reader, BlockPos from, BlockState source, Direction side,
                                           BlockPos pos, BlockState target, FluidState existing, Fluid fluid) {
        return reader instanceof LevelAccessor level && available(level, pos, this)
                && super.canSpreadTo(reader, from, source, side, pos, target, existing, fluid);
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
