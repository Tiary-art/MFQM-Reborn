package art.tiary.mfqm.content;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.stats.Stats;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.ForgeEventFactory;

public final class MaterialBucket extends BucketItem {
    MaterialBucket(Supplier<? extends Fluid> source, Properties properties) { super(source,properties); }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var stack = player.getItemInHand(hand);
        var hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        var hook = ForgeEventFactory.onBucketUse(player, level, stack, hit);
        if (hook != null) return hook;
        if (hit.getType()!=HitResult.Type.BLOCK) return InteractionResultHolder.pass(stack);
        var clicked = hit.getBlockPos();
        var pos = level.getFluidState(clicked).isEmpty() ? clicked.relative(hit.getDirection()) : clicked;
        if (!level.mayInteract(player,clicked) || !level.mayInteract(player,pos)
                || !player.mayUseItemAt(pos,hit.getDirection(),stack) || !SafeMaterialFluid.available(level,pos,getFluid()))
            return InteractionResultHolder.fail(stack);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        if (!emptyContents(player,level,pos,hit,stack)) return InteractionResultHolder.fail(stack);
        if (player instanceof ServerPlayer serverPlayer) CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer,pos,stack);
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.consume(getEmptySuccessItem(stack,player));
    }

    @Override public boolean emptyContents(Player player, Level level, BlockPos pos, BlockHitResult hit, ItemStack stack) {
        if (!SafeMaterialFluid.write(level,hit==null?pos:hit.getBlockPos(),pos,getFluid().defaultFluidState())) return false;
        playEmptySound(player,level,pos);
        level.gameEvent(player,GameEvent.FLUID_PLACE,pos);
        return true;
    }
}
