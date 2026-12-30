package art.tiary.mfqm.content;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.gametest.*;
import art.tiary.mfqm.registry.ModBlocks;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public class SecondTests {
    static final String[] ids={"honey","liquid_chocolate","slurry","tar","mucus","sinking_slime","acid","sinky_liquid"};
    static Block block(String id) { return ModBlocks.LEGACY.get(id).get(); }
    static BlockState fluid(int i,int m){
        var f=LegacyFluids.ALL.get(ids[i]);
        return (m==0?f.source().get().getSource(false):f.flowing().get().getFlowing(i<6?4:6,false)).createLegacyBlock();
    }

    @GameTest(template="pool_test",batch="fusion")
    public static void reactions(GameTestHelper h) {
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,5,5));
        var dirs=FluidTests.dirs;
        for(int i=0;i<8;i++)for(int m=0;m<2;m++)for(int q=0;q<17;q++){
            for(var pos:BlockPos.betweenClosed(p.offset(-2,-3,-2),p.offset(2,1,2)))
                l.setBlock(pos,Blocks.STONE.defaultBlockState(),18);
            var at=p.relative(dirs[q<6?q:0]);
            var reagent=i==0?Blocks.WATER:Blocks.LAVA;
            if(q<6) l.setBlock(at,reagent.defaultBlockState(),18);
            if(q==6) l.setBlock(p.east().south(),reagent.defaultBlockState(),18);
            if(q==7||q==8){
                l.setBlock(p.west(),(q==7?Blocks.WATER:Blocks.LAVA).defaultBlockState(),18);
                l.setBlock(p.east(),(q==7?Blocks.LAVA:Blocks.WATER).defaultBlockState(),18);
            }
            if(q==9) l.setBlock(at,Blocks.LAVA.defaultBlockState().setValue(LiquidBlock.LEVEL,3),18);
            if(q==10) for(var d:dirs) l.setBlock(p.relative(d),Blocks.ICE.defaultBlockState(),18);
            if(q==11) l.setBlock(at,Blocks.WATER.defaultBlockState(),18);
            if(q==12||q==13) l.setBlock(p.below(),Blocks.DIRT.defaultBlockState(),18);
            if(q==13) l.setBlock(p.below().west(),Blocks.AIR.defaultBlockState(),18);
            if(q==14) l.setBlock(p.below(),Blocks.SAND.defaultBlockState(),18);
            if(q==15) l.setBlock(p.below(),fluid(i,1),18);
            if(q==16){
                l.setBlock(at,Blocks.LAVA.defaultBlockState(),18);
                l.setBlock(p.above(),Blocks.AIR.defaultBlockState(),18);
            }
            var src=fluid(i,m);
            l.setBlock(p,src,18);
            String key=i+" "+m+" "+q;
            var before=l.getBlockState(at);
            l.getFluidState(p).tick(l,p);
            var a=l.getBlockState(p);
            var b=l.getBlockState(at);
            var down=l.getBlockState(p.below());
            System.out.println("CASE101 "+key+" "+src+" "+before+" -> "+a+" "+b+" "+down+" "+l.getBlockState(p.above()));
            boolean lava=q<6||q==8||q==9||q==16;
            if(i==0) h.assertTrue(a.is(block("solid_honey"))==(q<6||q==7||q==11),key);
            if(i==1) {
                h.assertTrue(a.is(Blocks.DIRT)==(lava||q==7),key);
                if(q==10) h.assertTrue(a.is(block("chocolate"))==(m==0),key);
            }
            if(i==2) {
                h.assertTrue(a.is(block("mud"))==lava,key);
                if(q==16)h.assertTrue(l.getBlockState(p.above()).getValue(LegacyBlocks.Gas.STRENGTH)==15,key);
            }
            if(i>=3&&i<=5 && lava) h.assertTrue(a==src&&b.is(q==9?Blocks.STONE:Blocks.OBSIDIAN),key);
            if(i>=3&&i<=5 && q==7)h.assertTrue(l.getBlockState(p.east()).is(Blocks.LAVA),key);
            if(i==6&&m==0&&q<6) h.assertTrue(a==src&&b==before,key);
            if(q==15&&m==0)h.assertTrue(a.isAir()&&down==src,"transfer "+key);
            if(i==7&&q>=12&&q<=14) {
                h.assertTrue(a.isAir()&&down.is(q==13?Blocks.DIRT:block(q==12?"mire":"quicksand")),key);
                h.assertTrue(q==13?l.getBlockState(p.below(2)).is(Blocks.STONE):l.getBlockState(p.below(2)).is(down.getBlock()),key);
            }
        }
        h.assertTrue(SafeMaterialFluid.freezeBound(1)==14 && SafeMaterialFluid.freezeBound(2)==13
                && SafeMaterialFluid.freezeBound(10)==5 && SafeMaterialFluid.freezeBound(15)==1,"freeze");
        h.succeed();
    }
    @GameTest(template="pool_test",batch="flow101",timeoutTicks=245)
    public static void inflow(GameTestHelper h){
        var l=h.getLevel();
        var a=h.absolutePos(new BlockPos(3,5,2));
        for(int i=0;i<6;i++){
            var p=a.offset(i%2*6,0,i/2*4);
            int index=i;
            for(var q:BlockPos.betweenClosed(p.offset(-1,-1,-1),p.offset(3,1,1)))
                l.setBlock(q,Blocks.STONE.defaultBlockState(),18);
            var b=(MaterialBucket)LegacyFluids.ALL.get(ids[i]).bucket().get();
            l.setBlock(p,Blocks.AIR.defaultBlockState(),18);
            l.setBlock(p.east(),Blocks.AIR.defaultBlockState(),18);
            h.assertTrue(b.emptyContents(null,l,p,null,b.getDefaultInstance()),"pour "+i);
            h.runAfterDelay(82,()->{
                var flow=l.getBlockState(p.east());
                h.assertTrue(flow.is(block(ids[index]))&&!flow.getFluidState().isSource(),"inflow "+index);
                l.setBlockAndUpdate(p.east(2),(index==0?Blocks.WATER:Blocks.LAVA).defaultBlockState());
                System.out.println("IN101 "+index+" 82 "+flow+" "+l.getBlockState(p.east(2)));
            });
            h.runAfterDelay(169,()->{
                var middle=l.getBlockState(p.east());
                var end=l.getBlockState(p.east(2));
                System.out.println("IN101 "+index+" 169 "+middle+" "+end);
                h.assertTrue(index==1?middle.is(Blocks.DIRT):index<3?middle.is(block(index==0?"solid_honey":"mud")):end.is(Blocks.OBSIDIAN),"scheduled "+index);
            });
        }
        h.runAfterDelay(170,h::succeed);
    }

    @GameTest(template="pool_test",batch="veto101")
    public static void guards(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,5,5));
        for(var q:BlockPos.betweenClosed(p.offset(-2,-3,-2),p.offset(2,1,2)))
            l.setBlock(q,Blocks.STONE.defaultBlockState(),18);
        l.setBlock(p.below(),Blocks.DIRT.defaultBlockState(),18);
        l.setBlock(p,fluid(7,0),18);
        java.util.function.Consumer<net.minecraftforge.event.level.BlockEvent.FluidPlaceBlockEvent> veto=
                e->{if(e.getPos().equals(p.below(2)))e.setCanceled(true);};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(veto);
        try { l.getFluidState(p).tick(l,p); }
        finally { net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(veto); }
        h.assertTrue(l.getBlockState(p.below()).is(Blocks.DIRT)&&l.getBlockState(p.below(2)).is(Blocks.STONE),"partial column");
        var gas=block("gas").defaultBlockState();
        l.setBlock(p,gas,18);
        gas.tick(l,p,new MireTests.Hits());
        h.assertTrue(l.isEmptyBlock(p),"spent gas");
        l.setBlock(p,fluid(7,0),18);
        l.setBlock(p.below(),Blocks.CHEST.defaultBlockState(),18);
        var chest=l.getBlockEntity(p.below());
        l.getFluidState(p).tick(l,p);
        h.assertTrue(chest!=null&&l.getBlockEntity(p.below())==chest,"container");
        h.succeed();
    }
}
