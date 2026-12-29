package trial;
import net.minecraft.client.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="r2afixture",value=Dist.CLIENT)
public final class ReadMud {
    @SubscribeEvent public static void client(TickEvent.ClientTickEvent e) {
        var m=Minecraft.getInstance();
        int t=TrialMud.time;
        if(t<=0 || e.phase!=TickEvent.Phase.END || m.player==null) return;
        m.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        int phase=(t-1)/106;
        m.options.keyUp.setDown(phase==1 || phase==4);
        m.options.keyJump.setDown(phase==2);
        System.out.println("CLIENT93|"+t+"|"+m.player.getY()+"|"+m.player.getZ()+"|"+m.player.getDeltaMovement().y);
        if(t>=637) m.stop();
    }
}
