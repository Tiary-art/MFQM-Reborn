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
        if (!Boolean.getBoolean("trial93") || e.phase!=TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)
            || !p.server.isSingleplayer() || !p.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
               .normalize().endsWith("TrialFour") || p.tickCount<45) return;
        int t=++time;
        int phase=(t-1)/106, a=(t-1)%106;
        if(phase>=6) return;
        var l=p.serverLevel();
        if(t==1) {
            origin=p.blockPosition().atY(220);
            p.setGameMode(GameType.SURVIVAL);
            l.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_RANDOMTICKING).set(0,p.server);
        }
        if(a==0) {
            start=System.nanoTime();
            probe=origin.east(phase*6-15);
            for(var q:BlockPos.betweenClosed(probe.offset(-2,-1,-2),probe.offset(2,1,4))) {
                int y=q.getY()-220;
                var state=y<0 || q.getZ()<probe.getZ() && y==0 && phase==1 ? Blocks.STONE.defaultBlockState()
                    : y>0 ? Blocks.AIR.defaultBlockState() : ModBlocks.LEGACY.get("morass").get().defaultBlockState();
                for(var k:state.getProperties()) if(k.getName().equals("variant"))
                    state=state.setValue((net.minecraft.world.level.block.state.properties.IntegerProperty)k,phase==5?9:7);
                l.setBlock(q,state,18);
            }
            if(phase==4) {
                var s=ModBlocks.LEGACY.get("mire").get().defaultBlockState();
                for(var k:s.getProperties()) if(k.getName().equals("moisture"))
                    s=s.setValue((net.minecraft.world.level.block.state.properties.IntegerProperty)k,10);
                l.setBlock(probe,s,18);
            }
            p.connection.teleport(probe.getX()+.5,phase==3?224:221,probe.getZ()+(phase==1?-.5:.5),0,0);
        }
        var row=new StringBuilder();
        for(var q:BlockPos.betweenClosed(probe.offset(-1,0,-1),probe.offset(1,0,1))){
            var state=l.getBlockState(q);
            row.append(state.is(ModBlocks.LEGACY.get("mire").get())?"M":state.is(Blocks.STONE)?"S":state.toString().contains("variant=9")?"9":"G");
        }
        System.out.println("SERVER93|"+phase+"|"+a+"|"+l.getGameTime()+"|"+(System.nanoTime()-start)+"|"+p.getY()+"|"+(p.getZ()-probe.getZ())+"|"+p.getDeltaMovement().y+"|"+row);
    }
}
