package trial;
import art.tiary.mfqm.worldgen.GravelPit;
import art.tiary.mfqm.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="r2afixture")
public final class Scout {
    @SubscribeEvent public static void explore(ServerStartedEvent event){
        if(!Boolean.getBoolean("scout14")||!event.getServer().isDedicatedServer())return;
        var l=event.getServer().overworld();
        var source=l.getChunkSource();
        var gen=source.getGenerator();
        var noise=source.randomState();
        int loaded=0, found=0, tested=0;
        long start=System.nanoTime();
        String coords=System.getProperty("sample14","");
        if(!coords.isEmpty()){
            var v=coords.split(",");
            var p=new BlockPos(Integer.parseInt(v[0]),Integer.parseInt(v[1]),Integer.parseInt(v[2]));
            if(v.length>=5)l.getChunk(Integer.parseInt(v[3]),Integer.parseInt(v[4]));
            l.getChunkAt(p);
            System.out.println("SCAN14 sample "+p+" marker="+l.getBlockState(p.above(5)));
            for(int y=6;y>=-40;y--){
                var row=new StringBuilder();
                for(int x=-24;x<=24;x++){
                    var s=l.getBlockState(p.offset(x,y,0));
                    row.append(s.isAir()?' ':s.is(ModBlocks.LEGACY.get("soft_gravel").get())?
                            (s.toString().contains("variant=1")?'1':'0'):s.is(Blocks.GRAVEL)?'G':s.is(Blocks.STONE)?'#':'.');
                }
                System.out.println("SCAN14 section "+y+" |"+row+"|");
            }
            if(Boolean.getBoolean("mark14"))l.setBlockAndUpdate(p.above(5),Blocks.GOLD_BLOCK.defaultBlockState());
        } else {
            outer: for(int cx=-1800;cx<1800;cx++)for(int cz=-1800;cz<1800;cz++){
                tested++;
                var r=GravelPit.stream(l.getSeed(),cx,cz);
                int bx=cx*16+r.nextInt(16),bz=cz*16+r.nextInt(16);
                r.nextInt(50);r.nextInt(10);
                if(r.nextInt(52)!=0 || !gen.getBiomeSource().getNoiseBiome(bx>>2,20,bz>>2,noise.sampler()).is(GravelPit.HILLS))continue;
                int x=cx*16+r.nextInt(24)-12,z=cz*16+r.nextInt(24)-12,rad=10+r.nextInt(15);
                if(x-rad<cx*16-16||z-rad<cz*16-16||x+rad>cx*16+31||z+rad>cz*16+31)continue;
                int y=gen.getBaseHeight(x,z,Heightmap.Types.OCEAN_FLOOR_WG,l,noise)-1;
                if(y<69||y>100)continue;
                for(int dx=-1;dx<=1 && y>0;dx++)for(int dz=-1;dz<=1;dz++)
                    if(gen.getBaseHeight(x+dx*rad,z+dz*rad,Heightmap.Types.OCEAN_FLOOR_WG,l,noise)<y){y=-1;break;}
                if(y<0)continue;
                l.getChunk(cx,cz);
                loaded++;
                System.out.println("SCAN14 explore "+cx+" "+cz+" first="+x+","+y+","+z+" r="+rad);
                for(int h=100;h>=40;h--)if(l.getBlockState(new BlockPos(x,h,z)).is(ModBlocks.LEGACY.get("soft_gravel").get())){
                    System.out.println("SCAN14 confirmed "+x+","+h+","+z);
                    found++; break;
                }
                if(found>=1||loaded>=16)break outer;
            }
        }
        System.out.println("SCAN14 done seed="+l.getSeed()+" candidates="+tested+" requested="+loaded+" found="+found+" ms="+(System.nanoTime()-start)/1000000);
        event.getServer().halt(false);
    }
}
