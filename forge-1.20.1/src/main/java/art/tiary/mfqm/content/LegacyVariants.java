package art.tiary.mfqm.content;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;

/** Metadata belonging to one registered world block. Old modern IDs remain separate inventory stacks. */
public final class LegacyVariants {
    static final IntegerProperty CLAY = property(1);
    private static final Map<String, IntegerProperty> PROPERTIES = Map.of(
        "brown_clay", CLAY, "soft_snow", property(1), "soft_gravel", property(1),
        "honeycomb", property(2), "blossom", property(11), "blossom_slab", property(5),
        "meat_wall", property(10), "wax_wood", property(7), "sinking_rug", property(15), "morass", MoorBlocks.GRASS);

    private static IntegerProperty property(int maximum) { return IntegerProperty.create("variant",0,maximum); }

    public static Block create(LegacyCatalog.Spec spec, BlockBehaviour.Properties properties) {
        switch (spec.id()) {
            case "morass": return new MoorBlocks.Morass(spec, properties);
            case "mire": return new MoorBlocks.Mire(spec, properties);
            case "wet_peat": return new MoorBlocks.WetPeat(spec, properties);
            case "moor": return new MoorBlocks.Moor(spec, properties);
        }
        var variant = PROPERTIES.get(spec.id());
        if (variant == null) return null;
        if (spec.id().equals("soft_snow")) return new SoftSnowBlock(spec, properties, variant);
        if (spec.id().equals("soft_gravel") || spec.id().equals("sinking_rug")) {
            var rule = spec.id().equals("soft_gravel") ? LoosePlacement.GRAVEL : LoosePlacement.RUG;
            return new LegacyBlocks.MaterialBlock(spec, properties.randomTicks()) {
                @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
                    super.createBlockStateDefinition(b);
                    b.add(variant);
                }
                @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
                    if (!old.is(this)) LoosePlacement.schedule(level,pos,this);
                }
                @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
                    LoosePlacement.schedule(level,pos,this);
                }
                @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
                    randomTick(state,level,pos,random);
                }
                @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
                    rule.update(state,level,pos,random);
                }
            };
        }
        if (spec.kind() == LegacyCatalog.Kind.SINKING) return new LegacyBlocks.MaterialBlock(spec, properties) {
            @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
                super.createBlockStateDefinition(b);
                b.add(variant);
            }
        };
        if (spec.kind() == LegacyCatalog.Kind.SLAB) return new SlabBlock(properties.noOcclusion()) {
            @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
                super.createBlockStateDefinition(b);
                b.add(variant);
            }
            @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
                var state = super.getStateForPlacement(context);
                return state == null || state.getValue(TYPE) == SlabType.DOUBLE ? state : state.setValue(TYPE, SlabType.TOP);
            }
            @Override public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
                return false; // BlockBlossomSlab was a Block. Keep old DOUBLE saves readable.
            }
        };
        return new LegacyBlocks.Solid(spec, properties) {
            @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
                super.createBlockStateDefinition(b);
                b.add(variant);
            }
            @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
                var state = super.getStateForPlacement(context);
                return spec.id().equals("wax_wood") ? state.setValue(variant,orientation(context)) : state;
            }
        };
    }

    private static final class SoftSnowBlock extends LegacyBlocks.MaterialBlock {
        private final art.tiary.mfqm.physics.MaterialDefinition snow;
        private final art.tiary.mfqm.physics.MaterialDefinition ash;

        SoftSnowBlock(LegacyCatalog.Spec spec, BlockBehaviour.Properties properties, IntegerProperty variant) {
            super(spec, properties);
            var base = super.definition(defaultBlockState());
            snow = base.withSurfaceResponse("soft_snow", 0, false, 0);
            ash = base.withSurfaceResponse("soft_ash", 0, false, 0);
            registerDefaultState(defaultBlockState().setValue(variant, 0));
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(PROPERTIES.get("soft_snow"));
        }

        @Override public art.tiary.mfqm.physics.MaterialDefinition definition(BlockState state) {
            return state.getValue(PROPERTIES.get("soft_snow")) == 0 ? snow : ash;
        }
    }

    private static int orientation(BlockPlaceContext context) {
        return Mth.floor(context.getRotation()*4/360 + 2.5) & 3;
    }

    public static final class Sample extends BlockItem {
        private final String family;
        private final int damage;

        public Sample(String family, int damage, Block block, Properties properties) {
            super(block,properties);
            this.family = family;
            this.damage = damage;
        }
        @Override public void registerBlocks(Map<Block,Item> map, Item item) { }
        @Override public void removeFromBlockToItemMap(Map<Block,Item> map, Item item) { }
        @Override public String getDescriptionId() { return getOrCreateDescriptionId(); }
        @Override protected BlockState getPlacementState(BlockPlaceContext context) {
            var state = getBlock().getStateForPlacement(context);
            if (state == null) return null;
            int value = family.equals("brown_clay") ? 1 : damage;
            if (family.equals("wax_wood")) value += orientation(context);
            state = state.setValue(PROPERTIES.get(family),value);
            if (family.equals("blossom_slab")) state = state.setValue(SlabBlock.TYPE,SlabType.BOTTOM);
            return canPlace(context,state) ? state : null;
        }
    }
}
