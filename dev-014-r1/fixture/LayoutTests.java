package art.tiary.mfqm.worldgen;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.gametest.*;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public final class LayoutTests {
    @GameTest(template="pool_test",batch="dev141")
    public static void window(GameTestHelper h){
        var owner=new ChunkPos(-2,-2);
        var rng=new Random(14);
        var lobes=new ArrayList<GravelPit.Lobe>();
        for(int r:new int[]{10,17,24}){
            var b=GravelPit.Lobe.draw(new BlockPos(-35,78,-35),r,21,rng);
            lobes.add(b);
            h.assertTrue(b.draws().length>0 && Arrays.stream(b.draws()).allMatch(v->v>=0&&v<2),"jitter");
        }
        var shift=GravelPit.shifts(owner,lobes).get(0);
        h.assertTrue(shift.count()>=2 && shift.distance()>0,"retain medium");
        for(var b:lobes){
            var q=b.center().offset(shift.x(),0,shift.z());
            h.assertTrue(b.fits(owner,shift.x(),shift.z())==
                (GravelPit.inside(owner,q.offset(-b.rx(),0,-b.rz()))&&GravelPit.inside(owner,q.offset(b.rx(),0,b.rz()))),"bounds");
        }
        h.succeed();
    }

    @GameTest(template="pool_test",batch="dev141")
    public static void gravity(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(4,4,4));
        var plan=new GravelPit.Plan(l,new ChunkPos(p));
        plan.checked.add(new ChunkPos(p));
        plan.changes.put(p,plan.air);
        plan.changes.put(p.above(),plan.gravel);
        plan.changes.put(p.above(2),plan.soft);
        plan.stabilize();
        h.assertTrue(plan.get(p.above()).isAir()&&plan.get(p.above(2)).isAir(),"loose stack");
        plan.changes.put(p.above(2),plan.stone);
        try{plan.stabilize();h.fail("detached");}catch(GravelPit.Rejected expected){
            h.assertTrue(expected.getMessage().startsWith("detached"),"component");
        }
        h.succeed();
    }
}
