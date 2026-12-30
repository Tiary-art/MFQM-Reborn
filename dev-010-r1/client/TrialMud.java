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
    static volatile int time;
    static BlockPos origin, probe; static long start;
    @SubscribeEvent public static void server(TickEvent.PlayerTickEvent e) {
        if (!Boolean.getBoolean("trial10") || e.phase!=TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)
            || !p.server.isSingleplayer() || !p.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
               .normalize().endsWith("TrialFour") || p.tickCount<45) return;
        int t=time++;
        var l=p.serverLevel();
        if(t==0) origin=p.blockPosition().atY(220).north(24);
        var saved=origin.south(12);
        if(Boolean.getBoolean("reload10")) {
            if(t==0) System.out.println("DEV10 RELOAD "+l.getBlockState(saved)+" "+l.getBlockState(saved.east()));
            time=881;
            return;
        }
        String[] ids={"honey","liquid_chocolate","slurry","tar","mucus","sinking_slime","acid","sinky_liquid"};
        if(t<=880) for(int n=0;n<16;n++) {
            var q=origin.west(8).south(3*n);
            if(t==0) {
                for(int x=-1;x<=1;x++)for(int y=-3;y<=1;y++)for(int z=-1;z<=1;z++)
                    l.setBlock(q.offset(x,y,z),(y>0||x==0&&y==0&&z==0?Blocks.AIR:Blocks.STONE).defaultBlockState(),18);
                if(n<12) l.setBlock(q.west(),Blocks.WATER.defaultBlockState(),18);
                if(n>=12)l.setBlock(q.below(),(n<14?Blocks.DIRT:n==14?Blocks.SAND:Blocks.BEDROCK).defaultBlockState(),18);
                if(n==13)l.setBlock(q.below().west(),Blocks.AIR.defaultBlockState(),18);
                var b=(net.minecraft.world.item.BucketItem)art.tiary.mfqm.content.LegacyFluids.ALL.get(ids[n<12?1:7]).bucket().get();
                if(!b.emptyContents(p,l,q,null,b.getDefaultInstance())) throw new IllegalStateException("failed sample "+n);
            }
            System.out.println("DEV10 SAMPLE "+n+" "+t+" "+l.getBlockState(q)+" "+l.getBlockState(q.below())+" "+l.getBlockState(q.below(2)));
        }
        for(int k=0;k<16;k++){
            var pos=origin.south(k*3);
            var family=art.tiary.mfqm.content.LegacyFluids.ALL.get(ids[k%8]);
            if(t==0) for(int x=-1;x<=10;x++)for(int y=-2;y<=1;y++)for(int z=-1;z<=1;z++)
                l.setBlock(pos.offset(x,y,z),Blocks.AIR.defaultBlockState(),18);
            if(t==0){
                for(int a=-1;a<=10;a++)for(int b=-2;b<=0;b++)for(int c=-1;c<=1;c++)
                    if(a<0||a==10||c!=0||b<(k>=8 && a>=1?-1:0))
                        l.setBlock(pos.offset(a,b,c),Blocks.STONE.defaultBlockState(),2);
                var bucket=(net.minecraft.world.item.BucketItem)family.bucket().get();
                System.out.println("DEV10 PUT "+k+" "+bucket.emptyContents(p,l,pos,null,bucket.getDefaultInstance()));
            }
            if(t==400) l.setBlockAndUpdate(pos,Blocks.AIR.defaultBlockState());
            String line="";
            for(int a=0;a<=9;a++)for(int b=0;b>=(k>=8 && a>=1?-1:0);b--){
                var s=l.getBlockState(pos.offset(a,b,0));
                if(family.source().get().isSame(s.getFluidState().getType()))
                    line+=" "+a+","+b+":"+s.getValue(net.minecraft.world.level.block.LiquidBlock.LEVEL);
            }
            System.out.println("DEV10 LANE "+k+" "+t+line);
        }
        if(t==880) {
            l.setBlockAndUpdate(saved.east(),Blocks.STONE.defaultBlockState());
            var stable=art.tiary.mfqm.content.LegacyFluids.ALL.get(ids[6]).source().get();
            l.setBlockAndUpdate(saved,stable.getSource(false).createLegacyBlock());
            System.out.println("DEV10 SAVE "+l.getBlockState(saved)+" "+l.getBlockState(saved.east()));
        }
    }
}
