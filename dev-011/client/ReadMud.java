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
        if(t>=1206) m.stop();
    }
}
