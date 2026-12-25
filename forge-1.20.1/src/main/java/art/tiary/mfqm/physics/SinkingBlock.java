package art.tiary.mfqm.physics;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Shapes plus a default-off evidence-gated Contact callback; motion/physiology remain centrally settled. */
public class SinkingBlock extends Block implements SinkingMedium, LiquidBlockContainer {
    private final MaterialProfile profile;

    private final MaterialDefinition definition;
    private final int lightBlock;

    public SinkingBlock(MaterialProfile profile, BlockBehaviour.Properties properties) {
        this(profile, properties, profile == MaterialProfile.SOFT_QUICKSAND ? 3 : 15);
    }

    protected SinkingBlock(MaterialProfile profile, BlockBehaviour.Properties properties, int lightBlock) {
        this(MaterialDefinition.inherited(profile.id, profile), properties, lightBlock);
    }

    protected SinkingBlock(MaterialDefinition definition, BlockBehaviour.Properties properties, int lightBlock) {
        super(properties.noOcclusion().dynamicShape().isSuffocating((s, l, p) -> false)
                .isViewBlocking((s, l, p) -> false));
        this.definition = definition;
        this.profile = definition.legacy();
        this.lightBlock = lightBlock;
    }

    // FlowingFluid checks the container contract before its collision-derived blocksMotion fallback.
    @Override public boolean canPlaceLiquid(BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        return false;
    }

    @Override public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) {
        return false;
    }

    // BucketItem also consults this independent replacement contract.
    @Override public boolean canBeReplaced(BlockState state, Fluid fluid) {
        return false;
    }

    @Override public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return lightBlock;
    }

    @Override public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return lightBlock == 0;
    }

    @Override
    public void entityInside(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, net.minecraft.world.entity.Entity entity) {
        art.tiary.mfqm.integration.OriginalContactBridge.inside(state, level, pos, entity);
    }

    public double motionScale() { return 1; }

    public MaterialDefinition definition(BlockState state) { return definition; }

    public MaterialProfile profile() { return profile; }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    public double surfaceHeight(BlockState state, BlockGetter level, BlockPos pos) { return profile.surfaceHeight; }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Block.box(0, 0, 0, 16, surfaceHeight(state, level, pos) * 16, 16);
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return art.tiary.mfqm.physics.MaterialCameraShape.faces(getShape(state, level, pos, context));
    }

    @Override
    public float getDestroyProgress(BlockState state, net.minecraft.world.entity.player.Player player, BlockGetter level, BlockPos pos) {
        if (player.onGround()) return super.getDestroyProgress(state, player, level, pos);
        return airborneDestroyProgress();
    }

    protected float airborneDestroyProgress() {
        return switch (profile) {
            case MUD -> 0;
            case QUICKSAND -> 0.00004f;
            case SOFT_QUICKSAND -> 0.000045f;
        };
    }
}
