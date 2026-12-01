package art.tiary.mfqm.content;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** The creative block form shares the bucket and natural spread replacement policy. */
public final class MaterialFluidItem extends BlockItem {
    public MaterialFluidItem(Block block, Properties properties) { super(block,properties); }
    @Override protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
        var level = context.getLevel();
        var pos = context.getClickedPos();
        if (!SafeMaterialFluid.available(level,pos,state.getFluidState().getType())) return false;
        return SafeMaterialFluid.write(level,pos,pos,state.getFluidState());
    }
}
