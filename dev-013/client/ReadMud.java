package trial;
import net.minecraft.client.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="r2afixture",value=Dist.CLIENT)
public final class ReadMud {
    static int last=-1;
    @SubscribeEvent public static void client(TickEvent.ClientTickEvent e) {
        var m=Minecraft.getInstance();
        int t=TrialMud.time;
        if(t<=0 || e.phase!=TickEvent.Phase.END || m.player==null) return;
        int i=t/32;
        if(!Boolean.getBoolean("read12") && i<6 && t%32>=15 && t%32<=24 && last!=i &&
            m.player.pick(4,1,false) instanceof net.minecraft.world.phys.BlockHitResult hit &&
            hit.getBlockPos().equals(new net.minecraft.core.BlockPos(14+i,219,32))){
            last=i;
            System.out.println("DEV13 click "+i+" "+hit.getDirection()+" "+m.player.getMainHandItem()+" "+
                m.gameMode.useItemOn(m.player,net.minecraft.world.InteractionHand.MAIN_HAND,hit));
            TrialMud.clicked=i;
        }
        if(t==302 || t==303)try(var image=Screenshot.takeScreenshot(m.getMainRenderTarget())){
            image.writeToFile(new java.io.File(System.getenv("MUD_LOG")+".png"));
        }catch(Exception ex){throw new RuntimeException(ex);}
        if(t>=325)m.stop();
    }
}
