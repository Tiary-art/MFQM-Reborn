package art.tiary.mfqm.content;

import art.tiary.mfqm.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.stats.Stats;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.ForgeEventFactory;

/** The original clay and sand buckets place solids and return an empty bucket. */
public final class SolidMaterialBucket extends Item {
    private final String id;
    public SolidMaterialBucket(String id, Properties properties) { super(properties); this.id = id; }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        var hit = getPlayerPOVHitResult(level,player,ClipContext.Fluid.ANY);
        var hook = ForgeEventFactory.onBucketUse(player,level,stack,hit);
        if (hook != null) return hook;
        if (hit.getType() != HitResult.Type.BLOCK) return InteractionResultHolder.pass(stack);
        var from = hit.getBlockPos();
        Direction side = hit.getDirection();
        var pos = from.relative(side);
        if (!level.getFluidState(from).isEmpty() || !level.mayInteract(player,from) || !level.mayInteract(player,pos)
                || !player.mayUseItemAt(pos,side,stack) || !SafeMaterialFluid.vacant(level,pos))
            return InteractionResultHolder.fail(stack);
        var state = id.equals("bucket_of_sand") ? Blocks.SAND.defaultBlockState() : ModBlocks.LEGACY.get("brown_clay").get().defaultBlockState();
        if (id.equals("mineral_clay_bucket")) state = state.setValue(LegacyVariants.CLAY,1);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        if (!SafeMaterialFluid.authorized(level,from,pos,state) || !SafeMaterialFluid.vacant(level,pos) || !level.setBlock(pos,state,3))
            return InteractionResultHolder.fail(stack);
        level.gameEvent(player,GameEvent.BLOCK_PLACE,pos);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.consume(BucketItem.getEmptySuccessItem(stack,player));
    }
}
