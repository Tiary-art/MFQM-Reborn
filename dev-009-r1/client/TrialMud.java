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
    static BlockPos origin;
    @SubscribeEvent public static void server(TickEvent.PlayerTickEvent e) {
        if (!Boolean.getBoolean("trial91") || e.phase!=TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)
            || !p.server.isSingleplayer() || !p.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
               .normalize().endsWith("TrialFour") || p.tickCount<45) return;
        int t=++time;
        if (t==1 || t==80 || t==345) {
            var l=p.serverLevel();
            if(t==1) {
                origin=p.blockPosition().atY(220);
                p.setGameMode(GameType.SURVIVAL);
            }
            var center=origin.east(t==1?0:t==80?6:12);
            for(var q:BlockPos.betweenClosed(center.offset(-2,-1,-2),center.offset(2,2,2))) {
                int y=q.getY()-center.getY();
                var state=y<0 ? Blocks.STONE.defaultBlockState() : y>0 ? Blocks.AIR.defaultBlockState()
                    : t==345 ? Blocks.WATER.defaultBlockState()
                    : ModBlocks.MUD.get().defaultBlockState().setValue(MudBlock.DEPTH,t==80 && q.equals(center)?2:0);
                l.setBlock(q,state,18);
            }
            p.connection.teleport(center.getX()+.5,220+(t==80?.25:.7),center.getZ()+.5,0,0);
        }
        if(t%10==0) System.out.println("SERVER91|"+t+"|"+p.getY()+"|"+(p.getZ()-origin.getZ()));
    }
}
