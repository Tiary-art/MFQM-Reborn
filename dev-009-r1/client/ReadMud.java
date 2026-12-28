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
        m.options.keyUp.setDown(t>=256 && t<405 && m.player.getZ()<TrialMud.origin.getZ()+2.12);
        var mask=art.tiary.mfqm.client.coating.PixelSkin.mask(m.player);
        long mud0=java.util.Arrays.stream(mask).filter(v->v>0 && (v>>>11)==0).count();
        long dirty=java.util.Arrays.stream(mask).filter(v->v>0).count();
        System.out.println("CLIENT91|"+t+"|"+m.player.getY()+"|"+m.player.getZ()+"|"+mud0+"|"+dirty);
        if(t>=560) m.stop();
    }
}
