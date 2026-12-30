package art.tiary.mfqm.content;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public class PaleTests {
    @GameTest(template="pool_test",batch="pale")
    public static void paleMire(GameTestHelper h) {
        var l=h.getLevel();
        var a=h.absolutePos(new BlockPos(4,4,4));
        for(int i=0;i<2;i++){
            var p=a.east(i*5);
            for(var q:new BlockPos[]{p,p.east()}) {
                l.setBlock(q.below(),Blocks.STONE.defaultBlockState(),18);
                l.setBlock(q,MireTests.mire(0),18);
            }
            var pig=EntityType.PIG.create(l);
            pig.setNoAi(true); pig.setNoGravity(true);
            pig.setPos(p.getX()+.5,p.getY()+.2,p.getZ()+.5);
            l.addFreshEntity(pig);
            MoorSurface.mireContact(l,p,l.getBlockState(p),pig,128,new MireTests.Hits());
            h.assertTrue(MoorRuptures.get(l).at(p.east()).due()==l.getGameTime()+20,"single phase");
            if(i==1) pig.discard();
        }
        h.runAfterDelay(23,()->{
            for(int x:new int[]{0,1,5,6}){
                var s=l.getBlockState(a.east(x));
                System.out.println("PALE010 "+x+" "+s);
                h.assertTrue(s.getValue(MoorBlocks.RUPTURED)==(x<2),"pressure "+x);
            }
            h.succeed();
        });
    }
}
