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
    static BlockPos origin, probe;
    @SubscribeEvent public static void server(TickEvent.PlayerTickEvent e) {
        if (!Boolean.getBoolean("trial91") || e.phase!=TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)
            || !p.server.isSingleplayer() || !p.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
               .normalize().endsWith("TrialFour") || p.tickCount<45) return;
        int t=++time;
        if (t==1 || t==160 || t==425) {
            var l=p.serverLevel();
            if(t==1) {
                origin=p.blockPosition().atY(220);
                p.setGameMode(GameType.SURVIVAL);
            }
            var center=origin.east(t==1?0:t==160?6:12);
            for(var q:BlockPos.betweenClosed(center.offset(-2,-1,-2),center.offset(2,2,2))) {
                int y=q.getY()-center.getY();
                var state=y<0 ? Blocks.STONE.defaultBlockState() : y>0 ? Blocks.AIR.defaultBlockState()
                    : t==425 ? Blocks.WATER.defaultBlockState()
                    : ModBlocks.MUD.get().defaultBlockState().setValue(MudBlock.DEPTH,t==160 && q.equals(center)?2:0);
                if (t==1 && y==0 && !q.equals(center)) state=Blocks.STONE.defaultBlockState();
                l.setBlock(q,state,18);
            }
            for (var q:BlockPos.betweenClosed(center.offset(-3,-1,-3),center.offset(3,-1,3)))
                l.setBlock(q,Blocks.STONE.defaultBlockState(),18);
            for (var q:BlockPos.betweenClosed(center.offset(-3,0,3),center.offset(3,2,3)))
                l.setBlock(q,Blocks.STONE.defaultBlockState(),18);
            p.connection.teleport(center.getX()+.5,220+(t==160?.25:.7),center.getZ()+.5,0,0);
        }
        if (t==1 || t==300) {
            p.serverLevel().setWeatherParameters(t==1?0:1000,t==1?1000:0,t==1,false);
            p.serverLevel().setRainLevel(t==1?1:0);
        }
        if (t==20 || t==315) {
            var l=p.serverLevel();
            if(t==20) {
                probe=origin.north(4);
                search: for (int x=-32;x<=32;x+=4) for(int z=-32;z<=32;z+=4) {
                    var base=origin.offset(x,0,z);
                    if (!l.hasChunkAt(base)) continue;
                    var sky=l.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,base).above(5);
                    if (sky.getY()<200 && l.isRainingAt(sky.above()) && l.isEmptyBlock(sky) && l.isEmptyBlock(sky.below())) {
                        probe=sky;
                        break search;
                    }
                }
            }
            var q=probe;
            l.setBlockAndUpdate(q.below(),Blocks.STONE.defaultBlockState());
            var mire=ModBlocks.LEGACY.get("mire").get();
            if (t==20) l.setBlockAndUpdate(q,mire.defaultBlockState());
            var before=l.getBlockState(q);
            System.out.println("SKY91|"+t+"|"+q.getY()+"|"+l.isRaining()+"|"+l.canSeeSky(q.above())+"|"+l.getBiome(q).value().getPrecipitationAt(q.above()));
            if (before.is(mire)) mire.randomTick(before,l,q,l.random);
            System.out.println("WEATHER91|"+t+"|"+l.isRainingAt(q.above())+"|"+before+"|"+l.getBlockState(q));
        }
        if(t%10==0) System.out.println("SERVER91|"+t+"|"+p.getY()+"|"+(p.getZ()-origin.getZ()));
    }
}
