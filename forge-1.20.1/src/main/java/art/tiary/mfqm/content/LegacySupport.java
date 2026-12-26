package art.tiary.mfqm.content;

import art.tiary.mfqm.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.*;
import net.minecraftforge.common.Tags;

/** Normal player placement. Old LiqFixer only suppressed updates during generation. */
final class LegacySupport {
    private static boolean is(BlockState state, String id) {
        return state.is(ModBlocks.LEGACY.get(id).get());
    }

    private static boolean substrate(BlockState state) {
        // 1.20 removed Material. A liquid cell is not the same as a waterlogged plant.
        // Both temporary hole blocks use field_151567_E (non-solid, non-liquid).
        if (is(state,"temp_vore") || is(state,"temp_meat")) return false;
        return state.isSolid() || state.getBlock() instanceof LiquidBlock
                || state.getBlock() instanceof art.tiary.mfqm.physics.SinkingBlock;
    }

    static final class Lily extends WaterlilyBlock {
        Lily(Properties p) { super(p.noLootTable()); }

        // Forge also asks the substrate whether it can sustain ordinary plants.
        // Do not let that fallback bypass these legacy host restrictions.
        @Override public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            return !level.isOutsideBuildHeight(pos) && mayPlaceOn(level.getBlockState(pos.below()),level,pos.below());
        }

        @Override protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
            return (state.is(Blocks.WATER) || is(state,"bog") || is(state,"stable_liquid_mire"))
                    && state.getFluidState().isSource() && state.getValue(LiquidBlock.LEVEL) == 0
                    && level.getFluidState(pos.above()).isEmpty();
        }
    }

    static final class Attached extends BushBlock {
        private final boolean leaves;
        private final VoxelShape outline;
        Attached(Properties p, boolean leaves, double height) {
            super(p);
            this.leaves = leaves;
            outline = leaves ? Block.box(0,0,0,16,height*16,16) : Block.box(1.6,0,1.6,14.4,12.8,14.4);
        }

        // Forge also asks the substrate whether it can sustain ordinary plants.
        // Do not let that fallback bypass these legacy host restrictions.
        @Override public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            return !level.isOutsideBuildHeight(pos) && mayPlaceOn(level.getBlockState(pos.below()),level,pos.below());
        }

        @Override protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
            // Both original hosts use Material.field_151583_m. FleshBlock is a BoP lookup.
            return leaves ? substrate(state) : is(state,"meat_wall") || is(state,"swallowing_flesh");
        }

        @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext c) {
            return outline;
        }

        @Override public List<ItemStack> getDrops(BlockState state, LootParams.Builder loot) {
            return java.util.Objects.requireNonNullElse(loot.getOptionalParameter(LootContextParams.TOOL),ItemStack.EMPTY).is(Tags.Items.SHEARS)
                    ? List.of(new ItemStack(this)) : List.of();
        }
    }

    static final class Grass extends BushBlock {
        static final IntegerProperty STAGE = IntegerProperty.create("stage",0,5);
        Grass(Properties p) { super(p.randomTicks()); }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
            builder.add(STAGE);
        }

        // Forge also asks the substrate whether it can sustain ordinary plants.
        // Do not let that fallback bypass these legacy host restrictions.
        @Override public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
            return !level.isOutsideBuildHeight(pos) && mayPlaceOn(level.getBlockState(pos.below()),level,pos.below());
        }

        @Override protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
            return !is(state,"wet_peat") && !is(state,"mire") && substrate(state);
        }

        @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext c) {
            return Block.box(1.6,0,1.6,14.4,state.getValue(STAGE) < 3 ? 12.8 : 4,14.4);
        }

        @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (state.getValue(STAGE) == 4 && random.nextInt(10) == 0) {
                var below = level.getBlockState(pos.below());
                if (is(below,"morass") || is(below,"bog")) level.setBlockAndUpdate(pos,state.setValue(STAGE,5));
            }
        }

        @Override public List<ItemStack> getDrops(BlockState state, LootParams.Builder loot) {
            var tool = java.util.Objects.requireNonNullElse(loot.getOptionalParameter(LootContextParams.TOOL),ItemStack.EMPTY);
            int stage = state.getValue(STAGE);
            if (tool.is(Tags.Items.SHEARS)) {
                var stack = new ItemStack(this);
                if (stage != 0) stack.getOrCreateTagElement("BlockStateTag").putString("stage",String.valueOf(Math.min(stage,4)));
                return List.of(stack);
            }
            var random = loot.getLevel().random;
            if (stage == 5) return List.of(new ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS
                    .getValue(new net.minecraft.resources.ResourceLocation("mfqm","cranberry")),2 + random.nextInt(4)));
            int fortune = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE,tool);
            int rolls = 1 + random.nextInt(2*fortune+1);
            int seeds = 0;
            if (stage < 3) for (int i=0;i<rolls;i++) if (random.nextInt(8)==0) seeds++;
            return seeds == 0 ? List.of() : List.of(new ItemStack(Items.WHEAT_SEEDS,seeds));
        }
    }
}
