package art.tiary.mfqm.content;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;
import art.tiary.mfqm.registry.ModBlocks;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public class FluidTests {
    static final Direction[] dirs={Direction.WEST,Direction.EAST,Direction.NORTH,Direction.SOUTH,Direction.DOWN,Direction.UP};
    static final String[] ids={"dry_quicksand","jungle_quicksand","bog","liquid_mire","stable_liquid_mire"};
    @GameTest(template="pool_test",batch="dev010odds")
    public static void odds(GameTestHelper h) {
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(4,4,4));
        var src=LegacyFluids.ALL.get("liquid_mire").source().get().getSource(false).createLegacyBlock();
        for(int n=0;n<=4;n++) {
            for(int d=0;d<4;d++) l.setBlock(p.relative(dirs[d]),d<n?MoorSurface.mire():Blocks.STONE.defaultBlockState(),18);
            l.setBlock(p.below(),Blocks.STONE.defaultBlockState(),18);
            int hits=0;
            for(int trial=0;trial<100;trial++){
                l.setBlock(p,src,18);
                l.getFluidState(p).tick(l,p);
                if(l.getBlockState(p)==MoorSurface.mire()) hits++;
            }
            System.out.println("ODDS10 "+n+" "+hits+"/100");
            h.assertTrue(n==4?hits==100:hits>0 && hits<100,"enclosure count "+n);
        }
        l.setBlock(p,src,18);
        l.setBlock(p.below(),Blocks.DIRT.defaultBlockState(),18);
        java.util.function.Consumer<net.minecraftforge.event.level.BlockEvent.FluidPlaceBlockEvent> veto=
            e->{if(e.getPos().equals(p)) e.setCanceled(true);};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(veto);
        try {
            l.getFluidState(p).tick(l,p);
            h.assertTrue(l.getBlockState(p)==src&&l.getBlockState(p.below()).is(Blocks.DIRT),"partial write");
        } finally { net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(veto); }
        h.succeed();
    }

    @GameTest(template="pool_test",batch="dev010")
    public static void matrix(GameTestHelper h) {
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(4,4,4));
        for(int i=0;i<5;i++) {
            var f=LegacyFluids.ALL.get(ids[i]);
            for(int repeat=0;repeat<3;repeat++)for(int m=0;m<2;m++)for(int q=0;q<12;q++) {
                l.setBlock(p,Blocks.STONE.defaultBlockState(),18);
                for(var d:dirs) l.setBlock(p.relative(d),Blocks.STONE.defaultBlockState(),18);
                var reagent=i==0?Blocks.WATER:Blocks.LAVA;
                l.setBlock(p.east().south(),(q==6?reagent:Blocks.STONE).defaultBlockState(),18);
                if(q<6) l.setBlock(p.relative(dirs[q]),reagent.defaultBlockState(),18);
                if(q==7||q==8) {
                    l.setBlock(p.west(),(q==7?Blocks.WATER:Blocks.LAVA).defaultBlockState(),18);
                    l.setBlock(p.east(),(q==8?Blocks.WATER:Blocks.LAVA).defaultBlockState(),18);
                }
                if(q>=9){
                    for(int j=0;j<4;j++) l.setBlock(p.relative(dirs[j]),MoorSurface.mire(),18);
                    if(q!=9) l.setBlock(p.below(),(q==10?Blocks.DIRT:Blocks.AIR).defaultBlockState(),18);
                }
                var fluid=m==0?f.source().get().getSource(false):f.flowing().get().getFlowing(i<3?4:5,false);
                l.setBlock(p,fluid.createLegacyBlock(),18);
                l.getFluidState(p).tick(l,p);
                var after=l.getBlockState(p);
                var down=l.getBlockState(p.below());
                String key=i+" "+m+" "+q;
                System.out.println("CASE10 "+key+" "+after+" "+down);
                h.assertTrue(after.is(i==0?ModBlocks.QUICKSAND.get():Blocks.DIRT)==
                    ((q<6||q==(i==0?7:8))&&(i!=0||m==0)),key+" reaction");
                if(q>=9 && m==0) {
                    h.assertTrue((after==MoorSurface.mire())==(i==3&&q==9),key+" center");
                    h.assertTrue((down==MoorSurface.mire())==(i==3&&q==10),key+" down");
                    if(i==3&&q==10) h.assertTrue(after.isAir(),"source not consumed");
                }
            }
        }
        h.succeed();
    }
}
