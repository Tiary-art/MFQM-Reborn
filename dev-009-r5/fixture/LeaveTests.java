package art.tiary.mfqm.content;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public final class LeaveTests {
    @GameTest(template="pool_test",batch="r95",timeoutTicks=90)
    public static void leaveMire(GameTestHelper h) {
        var l=h.getLevel();
        var jobs=MoorRuptures.get(l);
        var a=h.absolutePos(new BlockPos(5,4,5));
        var b=a.east(5);
        var first=EntityType.PIG.create(l);
        var second=EntityType.PIG.create(l);
        for(var pig:java.util.List.of(first,second)){
            var p=pig==first?a:b;
            l.setBlock(p,MireTests.mire(10),18);
            l.setBlock(p.east(),MireTests.grass(0),18);
            l.setBlock(p.east().above(),Blocks.STONE.defaultBlockState(),18);
            l.setBlock(p.east().below(),Blocks.STONE.defaultBlockState(),18);
            pig.setNoAi(true);
            pig.setNoGravity(true);
            pig.setPos(p.getX()+.5,p.getY()+.3,p.getZ()+.5);
            l.addFreshEntity(pig);
            MoorSurface.mireContact(l,p,MireTests.mire(10),pig,128,new MireTests.Hits());
            h.assertTrue(jobs.at(p.east()).step()==MoorRuptures.Step.BREAK,"Mire arms bank");
        }
        l.setBlock(a.east(2),MireTests.grass(0),18);
        jobs.schedule(l,a.east(2),0,MoorRuptures.Step.FINISH,40,a,first.getUUID());
        first.discard();
        h.runAfterDelay(23,()->{
            h.assertTrue(jobs.at(a.east())==null && l.getBlockState(a.east())==MireTests.grass(0),"early departure");
            h.assertTrue(jobs.at(a.east(2))==null,"direct finish canceled");
            h.assertTrue(l.getBlockState(b.east())==MireTests.grass(9),"visible crack");
            second.setPos(b.getX()+.5,b.getY()+4,b.getZ()+.5);
        });
        h.runAfterDelay(45,()->{
            h.assertTrue(jobs.at(b.east())==null && l.getBlockState(b.east())==MireTests.grass(9),"late departure");
            second.setPos(b.getX()+.5,b.getY()+.3,b.getZ()+.5);
            MoorSurface.mireContact(l,b,l.getBlockState(b),second,128,new MireTests.Hits());
            h.assertTrue(jobs.at(b.east()).due()==l.getGameTime()+20,"fresh pressure after return");
        });
        h.runAfterDelay(69,()->{
            h.assertTrue(l.getBlockState(b.east()).getBlock() instanceof MoorBlocks.Mire,"renewed contact");
            h.succeed();
        });
    }
}
