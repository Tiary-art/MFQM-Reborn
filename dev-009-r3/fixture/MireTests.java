package art.tiary.mfqm.content;

import art.tiary.mfqm.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.*;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public final class MireTests {
    static BlockState mire(int m) {
        return ModBlocks.LEGACY.get("mire").get().defaultBlockState().setValue(MoorBlocks.MOISTURE,m);
    }
    static BlockState grass(int stage) {
        return ModBlocks.LEGACY.get("morass").get().defaultBlockState().setValue(MoorBlocks.GRASS,stage);
    }
    static final class Hits extends LegacyRandomSource {
        String bounds="";
        Hits() { super(1); }
        @Override public int nextInt(int n) { if(n==100) return 50; bounds+=n; return 0; }
    }

    @GameTest(template="pool_test",batch="r92")
    public static void mireMatrix(GameTestHelper h) {
        var l=h.getLevel();
        var pig=EntityType.PIG.create(l);
        String[] mode={"stillOff","still","walk","jump","fall"};
        long[] times={127,128,16,8,1};
        for(int i=0;i<5;i++) for(int gap=0;gap<=2;gap++) {
            var p=h.absolutePos(new BlockPos(2+gap*5,5,2+i*3));
            for(int x=0;x<=gap;x++) l.setBlockAndUpdate(p.east(x),mire(10));
            var target=p.east(gap+1);
            l.setBlockAndUpdate(target,grass(0));
            pig.setPos(p.getX()+.5,p.getY()+.2,p.getZ()+.5);
            pig.xo=pig.getX()-(i==2?.125:0);
            pig.yo=pig.getY()-(i==3?.25:0);
            pig.zo=pig.getZ();
            pig.setDeltaMovement(0,i==4?-.2:0,0);
            var rolls=new Hits();
            MoorSurface.mireContact(l,p,mire(10),pig,times[i],rolls);
            int stage=l.getBlockState(target).getValue(MoorBlocks.GRASS);
            System.out.println("MireMatrix "+mode[i]+" gap="+gap+" stage="+stage+" bounds="+rolls.bounds);
            h.assertTrue(stage==0 && (MoorRuptures.get(l).at(target)!=null)==(gap==0 && i!=0),"distance / gate");
            h.assertTrue(rolls.bounds.equals(i==0?"":"6424222424"),"draw order");
            h.assertTrue(l.getBlockState(p)==mire(i==0?10:11),"moisture");
        }
        h.succeed();
    }

    @GameTest(template="pool_test",batch="r92")
    public static void mireTargets(GameTestHelper h) {
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,5,5));
        l.setBlockAndUpdate(p,mire(15));
        l.setBlockAndUpdate(p.north(),grass(9));
        l.setBlockAndUpdate(p.east(),mire(0));
        l.setBlockAndUpdate(p.west(),mire(8));
        l.setBlockAndUpdate(p.south().west(),mire(0));
        var pig=EntityType.PIG.create(l);
        pig.setPos(p.getX()+.5,p.getY()+.2,p.getZ()+.5);
        var rolls=new Hits();
        MoorSurface.mireContact(l,p,mire(15),pig,128,rolls);
        h.assertTrue(rolls.bounds.equals("424222424") && l.getBlockState(p)==mire(13),"15 reset");
        h.assertTrue(l.getBlockState(p.north())==grass(9) && MoorRuptures.get(l).at(p.north()).step()==MoorRuptures.Step.FINISH,"9 to Mire");
        h.assertTrue(l.getBlockState(p.east())==mire(6) && l.getBlockState(p.west())==mire(8)
            && l.getBlockState(p.south().west())==mire(3),"incoming max");
        h.succeed();
    }

    @GameTest(template="pool_test",batch="r92")
    public static void mireCrossing(GameTestHelper h) {
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,5,5));
        l.setBlockAndUpdate(p,mire(10));
        l.setBlockAndUpdate(p.east(),mire(10));
        l.setBlockAndUpdate(p.east(2),grass(2));
        l.setBlockAndUpdate(p.east(3),grass(2));
        var pig=EntityType.PIG.create(l);
        for(int trial=0;trial<32;trial++) {
            pig=EntityType.PIG.create(l);
            pig.setPos(p.getX()+.5,p.getY()+.2,p.getZ()+.5);
            pig.xo=pig.getX(); pig.yo=pig.getY(); pig.zo=pig.getZ();
            pig.setDeltaMovement(.4,-.4,0);
            pig.move(MoverType.SELF,new Vec3(.4,0,0));
            h.assertTrue(l.getBlockState(p.east(3))==grass(2),"no propagation");
            if(MoorRuptures.get(l).at(p.east(2))!=null) {
                System.out.println("MireCrossing native move hit trial="+trial+" base="+p);
                h.succeed();
                return;
            }
        }
        h.fail("no east hit in 32 moves");
    }

    @GameTest(template="pool_test",batch="r92")
    public static void mirePlayer(GameTestHelper h) {
        var l=h.getLevel();
        var e=net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(l);
        var p=h.absolutePos(new BlockPos(4,5,4));
        l.setBlockAndUpdate(p,mire(10));
        l.setBlockAndUpdate(p.east(),grass(7));
        e.setPos(p.getX()+.5,p.getY()+.2,p.getZ()+.5);
        e.yo=e.getY(); e.zo=e.getZ(); e.xo=e.getX()-.03125;
        e.setDeltaMovement(0,0,0);
        var rolls=new Hits();
        // floor(32 / 1.3125) = 24. Positive horizontal motion, outside the moisture window.
        MoorSurface.mireContact(l,p,mire(10),e,23,rolls);
        h.assertTrue(rolls.bounds.isEmpty(),"early movement draw");
        MoorSurface.mireContact(l,p,mire(10),e,24,rolls);
        h.assertTrue(rolls.bounds.equals("424222424") && l.getBlockState(p)==mire(10)
            && l.getBlockState(p.east())==grass(7) && MoorRuptures.get(l).at(p.east())!=null,"player movement without wetting");
        e.xo=e.getX(); e.yRotO=e.getYRot()+30;
        var still=new Hits();
        MoorSurface.mireContact(l,p,mire(10),e,32,still);
        h.assertTrue(still.bounds.isEmpty(),"player server yaw");
        h.succeed();
    }
}
