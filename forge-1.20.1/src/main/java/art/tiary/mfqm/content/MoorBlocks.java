package art.tiary.mfqm.content;

import art.tiary.mfqm.physics.MaterialCameraShape;
import art.tiary.mfqm.physics.MaterialDefinition;
import net.minecraft.core.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.*;

final class MoorBlocks {
    static final IntegerProperty GRASS = IntegerProperty.create("variant", 0, 9);
    static final BooleanProperty RUPTURED = BooleanProperty.create("ruptured");

    static final class Moor extends LegacyBlocks.Solid implements LiquidBlockContainer {
        Moor(LegacyCatalog.Spec spec, BlockBehaviour.Properties p) { super(spec, p.dynamicShape().randomTicks()); }
        @Override public void onPlace(BlockState s, Level l, BlockPos p, BlockState previous, boolean moved) {
            if (!l.isClientSide && !previous.is(this)) l.scheduleTick(p, this, 10);
        }
        @Override public void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource random) {
            MoorSurface.mature(l, p, s, random);
        }
        @Override public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
            return Shapes.empty();
        }
        @Override public int getLightBlock(BlockState s, BlockGetter l, BlockPos p) { return 15; }
        @Override public boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return false; }
        @Override public VoxelShape getVisualShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
            return MaterialCameraShape.faces(Shapes.block());
        }
        @Override public void entityInside(BlockState s, Level l, BlockPos p, Entity e) {
            e.makeStuckInBlock(s, new Vec3(.25, .05, .25));
        }
        @Override public boolean canPlaceLiquid(BlockGetter l, BlockPos p, BlockState s, Fluid f) { return false; }
        @Override public boolean placeLiquid(LevelAccessor l, BlockPos p, BlockState s, FluidState f) { return false; }
        @Override public boolean canBeReplaced(BlockState s, Fluid f) { return false; }
    }

    // Existing loot tables choose the item. Only the successful player harvest leaves liquid.
    abstract static class Harvestable extends LegacyBlocks.MaterialBlock {
        Harvestable(LegacyCatalog.Spec spec, BlockBehaviour.Properties p) { super(spec,p); }
        @Override public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                                            BlockEntity tile, ItemStack tool) {
            super.playerDestroy(level,player,pos,state,tile,tool);
            if (level instanceof ServerLevel server && !player.isCreative()
                    && tool.getEnchantmentLevel(Enchantments.SILK_TOUCH)==0)
                MoorSurface.fill(server,pos,"liquid_mire",4);
        }
    }

    static final class Morass extends Harvestable {
        @Override public boolean canSustainPlant(BlockState state, BlockGetter level, BlockPos pos,
                Direction face, net.minecraftforge.common.IPlantable plant) {
            if (face == Direction.UP && (plant instanceof FlowerBlock || plant instanceof TallFlowerBlock
                    || plant == Blocks.GRASS || plant == Blocks.FERN || plant == Blocks.TALL_GRASS
                    || plant == Blocks.LARGE_FERN)) return true;
            return super.canSustainPlant(state, level, pos, face, plant);
        }
        // Only the R4 test distribution carries this marker. A local single-player comparison
        // can restore the original closed-ring behavior without changing block state or saves.
        static final boolean GRADED_FLOOR = Morass.class.getResource("/mfqm-morass-floor-r4.txt") != null
                && !"false".equalsIgnoreCase(System.getProperty("dev009.morassFloor"));
        private static final VoxelShape[] INTERIOR = {
            Block.box(0,0,0,16,11.2,16), Block.box(0,0,0,16,8,16), Block.box(0,0,0,16,4,16)
        };
        private final MaterialDefinition[] stages = new MaterialDefinition[10];
        Morass(LegacyCatalog.Spec spec, BlockBehaviour.Properties p) {
            super(spec, p.randomTicks().dynamicShape());
            registerDefaultState(defaultBlockState().setValue(GRASS, 0));
            var base = super.definition(defaultBlockState());
            for (int i = 0; i < stages.length; i++)
                stages[i] = base.withSurfaceResponse(spec.id(), .5 / (1 + i / 3), false,
                        i == 0 ? 0 : i <= 3 ? .05 : i <= 6 ? .10 : .15);
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(GRASS); }
        @Override public MaterialDefinition definition(BlockState state) { return stages[state.getValue(GRASS)]; }
        @Override public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
            int variant=s.getValue(GRASS);
            if (variant>=9) return Shapes.empty();
            boolean complete=true;
            for (var d:Direction.Plane.HORIZONTAL) {
                var q=p.relative(d);
                if (l instanceof LevelReader reader && !reader.hasChunkAt(q)) {
                    complete=false;
                    continue;
                }
                var other=l.getBlockState(q);
                if (!other.isSolid() && !(other.getBlock() instanceof art.tiary.mfqm.physics.SinkingBlock))
                    return Block.box(0,0,0,16,.51*16,16);
            }
            // P6 interior support only. The original exposed-edge box takes precedence.
            return complete && GRADED_FLOOR && variant<INTERIOR.length ? INTERIOR[variant] : Shapes.empty();
        }
        @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            MoorSurface.tick(level, pos, state);
        }
        @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            MoorSurface.environment(level,pos,state,random);
        }
        @Override public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
            if (level instanceof ServerLevel server && (!next.is(this) || !state.getValue(GRASS).equals(next.getValue(GRASS))))
                MoorRuptures.get(server).remove(pos);
            super.onRemove(state, level, pos, next, moved);
        }
        @Override public void entityInside(BlockState s, Level l, BlockPos p, Entity e) {
            super.entityInside(s, l, p, e);
            if (l instanceof ServerLevel server && e instanceof LivingEntity living) MoorSurface.contact(server, p, s, living, server.random);
        }
    }

    static final IntegerProperty MOISTURE = IntegerProperty.create("moisture",0,15);
    static final IntegerProperty PEAT = IntegerProperty.create("stage",0,4);

    static final class Mire extends Harvestable {
        Mire(LegacyCatalog.Spec spec, BlockBehaviour.Properties p) {
            super(spec, p.randomTicks());
            registerDefaultState(defaultBlockState().setValue(RUPTURED,false).setValue(MOISTURE,0));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(RUPTURED,MOISTURE);
        }
        @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            MoorSurface.tick(level,pos,state);
        }
        @Override public void onRemove(BlockState state, Level l, BlockPos p, BlockState next, boolean moved) {
            if (l instanceof ServerLevel server && (!next.is(this) || next.getValue(RUPTURED)))
                MoorRuptures.get(server).remove(p);
            super.onRemove(state,l,p,next,moved);
        }
        @Override public void entityInside(BlockState s, Level l, BlockPos p, Entity e) {
            if (l instanceof ServerLevel server && e instanceof LivingEntity living)
                MoorSurface.mireContact(server,p,s,living,server.getGameTime(),server.random);
            super.entityInside(s,l,p,e);
        }
        @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            MoorSurface.weather(level,pos,state,random);
        }
    }

    static final class WetPeat extends LegacyBlocks.MaterialBlock {
        WetPeat(LegacyCatalog.Spec spec, BlockBehaviour.Properties p) {
            super(spec,p);
            registerDefaultState(defaultBlockState().setValue(PEAT,0));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
            b.add(PEAT);
        }
        @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
            if (old.is(this) || !(level instanceof ServerLevel server)) return;
            if (state.getValue(PEAT)==0) {
                server.setBlockAndUpdate(pos,state.setValue(PEAT,1+server.random.nextInt(4)));
                server.playSound(null,pos,net.minecraft.sounds.SoundEvents.SLIME_ATTACK,net.minecraft.sounds.SoundSource.BLOCKS,.25f,.5f+server.random.nextFloat()*.5f);
                server.playSound(null,pos,net.minecraft.sounds.SoundEvents.PLAYER_SWIM,net.minecraft.sounds.SoundSource.BLOCKS,.15f,.6f+server.random.nextFloat()*.2f);
            }
            server.scheduleTick(pos,this,10);
        }
        @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
            if (!level.isClientSide) level.scheduleTick(pos,this,10);
        }
        @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            MoorSurface.peat(level,pos,state,random);
        }
        @Override public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state,
                                            BlockEntity tile, ItemStack tool) {
            super.playerDestroy(level,player,pos,state,tile,tool);
            if (level instanceof ServerLevel server && !player.isCreative())
                MoorSurface.fill(server,pos,"stable_liquid_mire",0);
        }
    }
    private MoorBlocks() {}
}
