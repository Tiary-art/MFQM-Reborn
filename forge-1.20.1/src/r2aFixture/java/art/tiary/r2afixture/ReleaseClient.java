package art.tiary.r2afixture;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid="r2afixture",value=Dist.CLIENT)
public final class ReleaseClient {
    private static boolean ready,placed,poured;
    private static int held,after;
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END || !Boolean.getBoolean("r2afixture.releaseScenario")) return;
        var mc=Minecraft.getInstance();
        if(mc.player==null || mc.gameMode==null || mc.level==null || !mc.player.getGameProfile().getName().equals("R2Audit")) return;
        if(!ready) { mc.player.connection.sendCommand("r2a_fixture ready"); ready=true; }
        var id=ForgeRegistries.ITEMS.getKey(mc.player.getMainHandItem().getItem()).toString();
        if(!placed && id.equals("mfqm:blossom_7") && mc.player.getMainHandItem().hasTag() && mc.player.getMainHandItem().getTag().getBoolean("r2aProbe")) {
            var pos=ReleaseScenario.SAMPLE;
            var hit=new BlockHitResult(Vec3.atBottomCenterOf(pos),Direction.UP,pos.below(),false);
            var result=mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,hit);
            com.mojang.logging.LogUtils.getLogger().info("R2A_CLIENT PLACE result={}",result);
            mc.player.connection.sendCommand("r2a_fixture placed");
            placed=true;
        }
        if(placed && !poured && id.equals("mfqm:bog_bucket") && ++held>=8) {
            mc.player.setXRot(0); mc.player.setYRot(180);
            mc.player.connection.send(new ServerboundMovePlayerPacket.Rot(180,0,false));
            var result=mc.gameMode.useItem(mc.player,InteractionHand.MAIN_HAND);
            com.mojang.logging.LogUtils.getLogger().info("R2A_CLIENT POUR result={} eye={} fluid={}",result,mc.player.getEyePosition(),mc.level.getFluidState(ReleaseScenario.FLOW));
            mc.player.connection.sendCommand("r2a_fixture poured");
            poured=true;
        }
        if(poured && ++after==135) {
            com.mojang.logging.LogUtils.getLogger().info("R2A_CLIENT FINAL source={} sample={} held={}",mc.level.getFluidState(ReleaseScenario.FLOW).isSource(),mc.level.getBlockState(ReleaseScenario.SAMPLE),mc.player.getMainHandItem());
            mc.stop();
        }
    }
}
