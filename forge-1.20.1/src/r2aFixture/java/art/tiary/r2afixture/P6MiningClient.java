package art.tiary.r2afixture;

import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.phys.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="r2afixture",value=Dist.CLIENT)
public final class P6MiningClient {
    private static int trial,ticks,finish;
    private static boolean started;
    @SubscribeEvent public static void run(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END || !Boolean.getBoolean("mfqm.p6.mine"))return;
        var mc=Minecraft.getInstance();
        if(mc.player==null || mc.level==null || mc.gameMode==null || mc.screen!=null)return;
        if(trial==P6MiningStation.FAMILIES.length) {
            com.mojang.logging.LogUtils.getLogger().info("P6_MINING_CLIENT_COMPLETE");mc.stop();return;
        }
        var pos=P6MiningStation.TARGET;
        if(++ticks==1)mc.player.connection.sendCommand("p6mine setup "+trial);
        if(finish!=0){
            if(ticks==finish+7)mc.player.connection.sendCommand("p6mine check");
            if(ticks>=finish+17){trial++;ticks=0;started=false;finish=0;}
            return;
        }
        if(ticks<18)return;
        if(ticks>700)throw new IllegalStateException("Could not mine case "+trial+" ray="+mc.hitResult+" state="+mc.level.getBlockState(pos));
        var actual=mc.level.getBlockState(pos);
        if(started && actual.isAir()){
            finish=ticks;
            mc.options.keyAttack.setDown(false);
            com.mojang.logging.LogUtils.getLogger().info("P6_CLIENT_REMOVED case={} tick={}",trial,ticks);
            return;
        }
        if(!actual.is(art.tiary.mfqm.registry.ModBlocks.LEGACY.get(P6MiningStation.FAMILIES[trial]).get()))return;
        mc.player.lookAt(EntityAnchorArgument.Anchor.EYES,Vec3.atLowerCornerOf(pos).add(.5,.16,.5));
        mc.gameRenderer.pick(1);
        if(ticks%60==20)com.mojang.logging.LogUtils.getLogger().info("P6_AIM case={} eye={} hit={} state={} held={}",trial,mc.player.getEyePosition(),mc.hitResult instanceof BlockHitResult b?b.getBlockPos():mc.hitResult.getType(),actual,started);
        if(!(mc.hitResult instanceof BlockHitResult hit) || !hit.getBlockPos().equals(pos))return;
        if(!started){
            started=true;
            mc.options.keyAttack.setDown(true);
            mc.gameMode.startDestroyBlock(pos,hit.getDirection());
        }
    }
}
