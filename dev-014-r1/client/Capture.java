package trial;
import net.minecraft.client.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="r2afixture",value=Dist.CLIENT)
public class Capture {
    private static int frames;
    @SubscribeEvent public static void frame(TickEvent.RenderTickEvent e){
        if ((Visit.stage==1 || Visit.stage==3) && e.phase==TickEvent.Phase.END) frames++;
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
        var m=Minecraft.getInstance();
        int s=Visit.stage;
        if(s==4){m.stop();return;}
        if((s==1||s==3)&&m.screen==null && e.phase==TickEvent.Phase.END){
            if(m.player==null||m.level==null||!m.level.hasChunkAt(m.player.blockPosition())||frames<40 || !java.nio.file.Files.exists(java.nio.file.Path.of("/tmp/mfqm141-ready-"+s)))return;
            frames=0;
            try(var image=Screenshot.takeScreenshot(m.getMainRenderTarget())){
                image.writeToFile(new java.io.File("/tmp/pit141-"+s+".png"));
                Visit.stage=s+1;
            }catch(Exception failure){throw new RuntimeException(failure);}
        }
    }
}
