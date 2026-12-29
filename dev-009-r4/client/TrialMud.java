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

// Only in the throwaway fixture jar. One teleport to each starting cell, no motion writes.
@Mod.EventBusSubscriber(modid="r2afixture")
public final class TrialMud {
    static volatile int time;
    static BlockPos origin, probe; static long start;
    @SubscribeEvent public static void server(TickEvent.PlayerTickEvent e) {
        if (!Boolean.getBoolean("trial94") || e.phase!=TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)
            || !p.server.isSingleplayer() || !p.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
               .normalize().endsWith("TrialFour") || p.tickCount<45) return;
        int t=++time;
        int phase=(t-1)/80, a=(t-1)%80;
        if(phase>=7) return;
        var l=p.serverLevel();
        if(t==1) {
            origin=p.blockPosition().atY(220);
            p.setGameMode(GameType.SURVIVAL);
            l.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_RANDOMTICKING).set(0,p.server);
        }
        if(a==0) {
            start=System.nanoTime();
            probe=origin.east(phase*6-15);
            for(var q:BlockPos.betweenClosed(probe.offset(-2,-1,-2),probe.offset(2,2,2))) {
                var block=q.getY()<220?Blocks.STONE:q.getY()==220?Blocks.GRASS_BLOCK:Blocks.AIR;
                l.setBlock(q,block.defaultBlockState(),18);
            }
            var state=ModBlocks.LEGACY.get(phase==5?"mire":"morass").get().defaultBlockState();
            for(var k:state.getProperties()) if(k.getName().equals("variant"))
                state=state.setValue((net.minecraft.world.level.block.state.properties.IntegerProperty)k,phase==4?9:phase==6?0:phase);
            l.setBlock(probe,state,18);
            if(phase==6) l.setBlock(probe.east(),Blocks.AIR.defaultBlockState(),18);
            double y=new double[]{.7,.5,.25,0,0,0,.51}[phase];
            p.connection.teleport(probe.getX()+.5,220+y+.03,probe.getZ()+.5,0,0);
        }
        System.out.println("SERVER94|"+phase+"|"+a+"|"+p.getY()+"|"+l.getBlockState(probe));
    }
}
