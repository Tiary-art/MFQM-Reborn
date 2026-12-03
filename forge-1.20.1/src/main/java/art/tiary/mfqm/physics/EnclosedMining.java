package art.tiary.mfqm.physics;

import art.tiary.mfqm.MfqmReborn;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Check stale destroy targets only when the server player's current outline ray starts inside MFQM. */
@Mod.EventBusSubscriber(modid = MfqmReborn.MOD_ID)
public final class EnclosedMining {
    private static boolean occluded(ServerPlayer player, BlockPos target) {
        var eye = BlockPos.containing(player.getEyePosition());
        if (eye.equals(target) || !(player.level().getBlockState(eye).getBlock() instanceof SinkingMedium)) return false;
        var pick = player.pick(player.getBlockReach(), 1, false);
        return pick instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK
                && hit.getBlockPos().equals(eye) && hit.isInside();
    }

    @SubscribeEvent public static void click(LeftClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getAction() != LeftClickBlock.Action.ABORT
                && occluded(player, event.getPos())) event.setCanceled(true);
    }

    @SubscribeEvent public static void beforeBreak(BlockEvent.BreakEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player && occluded(player, event.getPos())) event.setCanceled(true);
    }
}
