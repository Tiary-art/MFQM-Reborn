package art.tiary.mfqm.physics;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import art.tiary.mfqm.content.LoosePlacement;
import art.tiary.mfqm.registry.ModBlocks;

/** Evidence: BlockQuicksand 350ff / BlockSoftQuicksand updateTick; no FallingBlock entities. */
public final class CoreSinkingBlock extends SinkingBlock {
    public static final BooleanProperty FILLED = BooleanProperty.create("filled");
    public CoreSinkingBlock(MaterialProfile profile, BlockBehaviour.Properties properties) {
        super(profile, properties.randomTicks());
        registerDefaultState(stateDefinition.any().setValue(FILLED, false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(FILLED); }
    private BlockState filled(BlockState s, BlockGetter l, BlockPos p) { return s.setValue(FILLED, l.getBlockState(p.above()).is(this)); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return filled(defaultBlockState(),c.getLevel(),c.getClickedPos()); }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
        return d == Direction.UP ? s.setValue(FILLED, n.is(this)) : s;
    }
    @Override public double surfaceHeight(BlockState s, BlockGetter l, BlockPos p) {
        return profile() == MaterialProfile.SOFT_QUICKSAND && s.getValue(FILLED) ? 1 : profile().surfaceHeight;
    }
    // DEV-006 concrete shares this class but must never turn into dry quicksand.
    private boolean loose() { return this == ModBlocks.QUICKSAND.get() || this == ModBlocks.SOFT_QUICKSAND.get(); }
    @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (loose() && !old.is(this)) LoosePlacement.schedule(level,pos,this);
    }
    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
        if (loose()) LoosePlacement.schedule(level,pos,this);
    }
    @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        randomTick(state,level,pos,random);
    }
    @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!loose()) return;
        var rule = profile() == MaterialProfile.SOFT_QUICKSAND ? LoosePlacement.SOFT : LoosePlacement.SAND;
        rule.update(state,level,pos,random);
    }
}
