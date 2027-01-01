package art.tiary.mfqm.content;

import art.tiary.mfqm.registry.ModBlocks;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/** BlockQuicksand, BlockSoftQuicksand, BlockSoftGravel and BlockSinkingWool.updateTick. */
public enum LoosePlacement {
    SAND(5,100), SOFT(2,100), GRAVEL(2,50), RUG(5,100);

    private static final Direction[] ORDER = {Direction.WEST,Direction.EAST,Direction.NORTH,
            Direction.SOUTH,Direction.DOWN,Direction.UP};
    private final int denominator;
    private final int retry;

    LoosePlacement(int denominator, int retry) {
        this.denominator = denominator;
        this.retry = retry;
    }

    public static void schedule(Level level, BlockPos pos, Block block) {
        if (!level.isClientSide) level.scheduleTick(pos,block,10);
    }

    public void update(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getBlockState(pos) != state) return;
        if (this != RUG) for (Direction direction : ORDER) {
            var neighbor = pos.relative(direction);
            if (!level.hasChunkAt(neighbor)) return;
            var fluid = level.getFluidState(neighbor);
            if (fluid.is(FluidTags.WATER)) break;
            if (fluid.is(FluidTags.LAVA)) {
                var target = switch (this) {
                    case SAND -> ModBlocks.LEGACY.get("dry_quicksand").get();
                    case SOFT -> Blocks.SAND;
                    case GRAVEL -> Blocks.GRAVEL;
                    default -> throw new IllegalStateException();
                };
                if (SafeMaterialFluid.authorized(level,neighbor,pos,target.defaultBlockState())
                        && level.getBlockState(pos) == state) level.setBlockAndUpdate(pos,target.defaultBlockState());
                return;
            }
        }
        if (random.nextInt(denominator) != 0) {
            level.scheduleTick(pos,state.getBlock(),retry);
            return;
        }
        var below = pos.below();
        // Restrict the old replaceability check to vacant cells. Never overwrite blocks or data.
        if (!SafeMaterialFluid.vacant(level,below)) return;
        var moved = this == SAND || this == SOFT ? state.getBlock().defaultBlockState() : state;
        if (SafeMaterialFluid.authorized(level,pos,below,moved) && SafeMaterialFluid.vacant(level,below)
                && level.getBlockState(pos) == state && level.setBlock(below,moved,3)
                && level.getBlockState(pos) == state) level.removeBlock(pos,false);
    }
}
