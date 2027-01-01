package art.tiary.mfqm.content;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.gametest.*;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public final class BeeTests {
    @GameTest(template="pool_test",batch="dev13")
    public static void beeRolls(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,5,5));
        var s=SecondTests.block("honeycomb").defaultBlockState();
        var hit=new MireTests.Hits();
        for(int i=1;i<=3;i++)
            h.assertTrue(!LegacyVariants.releaseBee(l,p,s.setValue(LegacyVariants.COMB,i),hit),"not ordinary");
        h.assertTrue(!LegacyVariants.releaseBee(l,p,s,net.minecraft.util.RandomSource.create(1)),"seeded miss");
        h.assertTrue(LegacyVariants.releaseBee(l,p,s,hit)&&hit.bounds.equals("2"),"one draw");
        var bees=l.getEntitiesOfClass(Bee.class,new AABB(p));
        h.assertTrue(bees.size()==1 && !bees.get(0).isAngry() && bees.get(0).position().equals(p.getCenter()),"vanilla bee");
        h.succeed();
    }
}
