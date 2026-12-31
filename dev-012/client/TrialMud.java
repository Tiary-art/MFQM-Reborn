package trial;
import art.tiary.mfqm.registry.ModBlocks;
import art.tiary.mfqm.physics.MudBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="r2afixture")
public final class TrialMud {
    static volatile int time, clicked=-1; static int waited;
    static BlockPos origin, probe; static long start;
    @SubscribeEvent public static void server(TickEvent.PlayerTickEvent e) {
        if (!Boolean.getBoolean("trial12") || e.phase!=TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)
            || !p.server.isSingleplayer() || !p.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
               .normalize().endsWith("TrialFour") || p.tickCount<45) return;
        int t=time++;
        var l=p.serverLevel();
        var base=new BlockPos(14,219,32);
        if(Boolean.getBoolean("read12")){
            if(t==20) for(int i=0;i<6;i++) report(p,base.east(i),i,"reload");
            if(t==40)time=201;
            return;
        }
        if(t==0){
            p.setGameMode(GameType.SURVIVAL);
            for(var q:BlockPos.betweenClosed(base.offset(-2,-1,-4),base.offset(7,4,2)))
                l.setBlock(q,(q.getY()>219?Blocks.AIR:Blocks.STONE).defaultBlockState(),18);
            for(int i=0;i<6;i++)
                l.setBlockAndUpdate(base.east(i),ModBlocks.LEGACY.get("morass").get().defaultBlockState());
        }
        int i=t/32;
        if(t%32==23 && clicked!=i && waited++<100) { time=t; return; }
        if(t%32==0)waited=0;
        if(i>=6)return;
        var pos=base.east(i);
        if(t%32==0) {
            var plant=new net.minecraft.world.level.block.Block[]{Blocks.DANDELION,Blocks.POPPY,Blocks.GRASS,Blocks.FERN,Blocks.SUNFLOWER,Blocks.TALL_GRASS}[i];
            if(i==5)p.setGameMode(GameType.CREATIVE);
            p.getInventory().selected=0;
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(plant,3));
            p.inventoryMenu.broadcastFullState();
            p.connection.teleport(pos.getX()+.5,220,31.5,0,58);
        }
        if(t%32==30)report(p,pos,i,"after");
    }
    static void report(ServerPlayer p,BlockPos q,int i,String tag){
        var l=p.serverLevel();
        System.out.println("DEV12 "+tag+" "+i+" "+l.getBlockState(q)+" "+l.getBlockState(q.above())+" "+l.getBlockState(q.above(2))+" "+p.getMainHandItem());
    }
}
