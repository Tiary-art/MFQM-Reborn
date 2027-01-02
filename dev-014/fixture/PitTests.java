package art.tiary.mfqm.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public final class PitTests {
    @GameTest(template="pool_test",batch="dev14")
    public static void guards(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,5,5));
        var owner=new ChunkPos(-1,-1);
        h.assertTrue(GravelPit.inside(owner,new BlockPos(-32,0,15))
            && !GravelPit.inside(owner,new BlockPos(-33,0,0))
            && !GravelPit.inside(owner,new BlockPos(-1,0,16)),"negative floor division");
        var plan=new GravelPit.Plan(l,new ChunkPos(p));
        for(int y:new int[]{l.getMinBuildHeight()-1,l.getMaxBuildHeight()}) {
            try{plan.get(p.atY(y));h.fail("height");}catch(GravelPit.Rejected ok){}
        }
        for(var b:new net.minecraft.world.level.block.Block[]{Blocks.CHEST,Blocks.WATER,Blocks.BEDROCK,Blocks.LAVA})
            h.assertTrue(!GravelPit.terrain(b.defaultBlockState()),"reject "+b);
        h.assertTrue(GravelPit.terrain(plan.stone)&&GravelPit.terrain(plan.gravel),"terrain");
        try{plan.put(p,plan.soft);h.fail("live chunk");}catch(GravelPit.Rejected ok){}
        h.assertTrue(plan.changes.isEmpty(),"atomic rejection");
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)l.setBlock(p.offset(x,-1,z),plan.stone,2);
        h.assertTrue(GravelPit.supported(l,p,1),"8 supports");
        l.setBlock(p.offset(-1,-1,1),plan.air,2);
        h.assertTrue(!GravelPit.supported(l,p,1),"missing corner");
        h.succeed();
    }
    @GameTest(template="pool_test",batch="dev14")
    public static void variants(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(4,4,4));
        var plan=new GravelPit.Plan(l,new ChunkPos(p));
        h.assertTrue(Math.abs(plan.soft.getCollisionShape(l,p).bounds().maxY-.8)<1e-6
            &&plan.silt.getCollisionShape(l,p).isEmpty(),"0 support and 1 deep");
        var a=GravelPit.stream(42,-87,5);
        var b=GravelPit.stream(42,-87,5);
        for(int i=0;i<500;i++)h.assertTrue(a.nextInt()==b.nextInt(),"repeatability");
        h.succeed();
    }
}
