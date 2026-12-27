package art.tiary.mfqm.content;

import art.tiary.mfqm.physics.MaterialCameraShape;
import art.tiary.mfqm.physics.MaterialDefinition;
import net.minecraft.core.*;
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

    static final class Morass extends LegacyBlocks.MaterialBlock {
        private final MaterialDefinition[] stages = new MaterialDefinition[10];
        Morass(LegacyCatalog.Spec spec, BlockBehaviour.Properties p) {
            super(spec, MoorSurface.ORIGINAL ? p.randomTicks() : p);
            registerDefaultState(defaultBlockState().setValue(GRASS, 0));
            var base = super.definition(defaultBlockState());
            for (int i = 0; i < stages.length; i++)
                stages[i] = base.withSurfaceResponse(spec.id(), .5 / (1 + i / 3), false,
                        i == 0 ? 0 : i <= 3 ? .05 : i <= 6 ? .10 : .15);
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(GRASS); }
        @Override public MaterialDefinition definition(BlockState state) { return stages[state.getValue(GRASS)]; }
        @Override public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
            if (MoorSurface.ORIGINAL) {
                if (s.getValue(GRASS)<9) for (var d:Direction.Plane.HORIZONTAL) {
                    var q=p.relative(d);
                    if (l instanceof LevelReader reader && !reader.hasChunkAt(q)) continue;
                    var other=l.getBlockState(q);
                    if (!other.isSolid() && !(other.getBlock() instanceof art.tiary.mfqm.physics.SinkingBlock))
                        return Block.box(0,0,0,16,.51*16,16);
                }
                return Shapes.empty();
            }
            return switch (s.getValue(GRASS)) {
                case 0 -> Block.box(0, 0, 0, 16, 11.2, 16);
                case 1 -> Block.box(0, 0, 0, 16, 8, 16);
                case 2 -> Block.box(0, 0, 0, 16, 4, 16);
                default -> Shapes.empty();
            };
        }
        @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            MoorSurface.tick(level, pos, state);
        }
        @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
            if (MoorSurface.ORIGINAL) MoorSurface.environment(level,pos,state,random);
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

    static final class Mire extends LegacyBlocks.MaterialBlock {
        Mire(LegacyCatalog.Spec spec, BlockBehaviour.Properties p) {
            super(spec, p);
            registerDefaultState(defaultBlockState().setValue(RUPTURED, false));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(RUPTURED); }
    }
    private MoorBlocks() {}
}
