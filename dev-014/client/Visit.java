package trial;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="r2afixture")
public class Visit {
    static volatile int stage;
    static int t;
    @SubscribeEvent public static void tick(TickEvent.PlayerTickEvent e) {
        if(e.phase!=TickEvent.Phase.END||!(e.player instanceof ServerPlayer p)||!p.server.isSingleplayer()
                ||System.getProperty("shot14")==null||!p.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).normalize().endsWith("TrialFour")||p.tickCount<45)return;
        var v=System.getProperty("shot14").split(",");
        int x=Integer.parseInt(v[0]),y=Integer.parseInt(v[1]),z=Integer.parseInt(v[2]);
        if(++t==1){
            p.setGameMode(GameType.SPECTATOR);
            p.serverLevel().setDayTime(6000);
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,10000,0,false,false));
            p.connection.teleport(x+.5,y+26,z-10.,0,70);
        }
        if(t>=220 && stage==0)stage=1;
        if(t>=250 && stage==2){
            var l=p.serverLevel();
            for(var q:BlockPos.betweenClosed(x-24,y-40,z-30,x+24,y+18,z-1))
                if(!l.isEmptyBlock(q))l.setBlock(q,Blocks.AIR.defaultBlockState(),18);
            p.connection.teleport(x+.5,y-9,z-26.,0,6);
            stage=3;t=1;
        }
        if(stage==3 && t>=150)stage=4;
    }
}
