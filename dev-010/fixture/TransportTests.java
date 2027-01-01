package art.tiary.mfqm.content;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.*;
import net.minecraftforge.gametest.*;
import art.tiary.mfqm.registry.ModBlocks;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public class TransportTests {
    @GameTest(template="pool_test",batch="dev010flow",timeoutTicks=125)
    public static void placed(GameTestHelper h) {
        var l=h.getLevel();
        var a=h.absolutePos(new BlockPos(3,4,2));
        for(int k=0;k<8;k++){
            var p=a.offset(k%2*6,0,k/2*4);
            for(int x=-1;x<=3;x++)for(int y=-1;y<=0;y++)for(int z=-1;z<=1;z++)
                l.setBlock(p.offset(x,y,z), (x<0||x>2||y<0||z!=0?Blocks.STONE:Blocks.AIR).defaultBlockState(),18);
            if(k==5){
                l.setBlockAndUpdate(p,ModBlocks.QUICKSAND.get().defaultBlockState());
                l.setBlockAndUpdate(p.east(),Blocks.LAVA.defaultBlockState());
                LoosePlacement.SAND.update(l.getBlockState(p),l,p,l.random);
                h.assertTrue(l.getBlockState(p).is(ModBlocks.LEGACY.get("dry_quicksand").get()),"reverse lava");
                continue;
            }
            var start=k>5?p.east(2):p;
            var f=LegacyFluids.ALL.get(FluidTests.ids[k>5?k-3:k]);
            var b=(MaterialBucket)f.bucket().get();
            h.assertTrue(b.emptyContents(null,l,start,null,b.getDefaultInstance()),"put");
            h.assertTrue(!b.emptyContents(null,l,start,null,b.getDefaultInstance()),"no double put");
            var s=l.getBlockState(start);
            h.assertTrue(((LiquidBlock)s.getBlock()).pickupBlock(l,start,s).is(b)&&l.isEmptyBlock(start),"pickup");
            h.assertTrue(b.emptyContents(null,l,start,null,b.getDefaultInstance()),"refill");
            var reagent=k==0?Blocks.WATER:Blocks.LAVA;
            var contact=k>5?p:p.east(2);
            h.runAfterDelay(50,()->{
                h.assertTrue(l.getBlockState(p.east()).is(ModBlocks.LEGACY.get(f.spec().id()).get()),"flow missing");
                l.setBlockAndUpdate(contact,reagent.defaultBlockState());
            });
        }
        h.runAfterDelay(100,()->{
            for(int k=0;k<8;k++) {
                var p=a.offset(k%2*6,0,k/2*4);
                if(k==5) continue;
                System.out.println("REAL10 "+k+" "+l.getBlockState(p)+" "+l.getBlockState(p.east()));
                h.assertTrue(k==0||k==3||k==4?
                    l.getBlockState(p.east()).is(ModBlocks.LEGACY.get(FluidTests.ids[k]).get()):
                    l.getBlockState(p.east()).is(Blocks.DIRT),"inflow "+k);
            }
            h.succeed();
        });
    }
}
