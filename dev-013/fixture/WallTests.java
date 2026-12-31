package art.tiary.mfqm.content;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraftforge.gametest.*;
import static art.tiary.mfqm.content.SecondTests.block;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public final class WallTests {
    static BlockState state(String key,int n){
        var b=block(key);
        return b.defaultBlockState().setValue((IntegerProperty)b.getStateDefinition().getProperty("variant"),n);
    }
    @GameTest(template="pool_test",batch="dev13")
    public static void walls(GameTestHelper h){
        var l=h.getLevel();
        var q=h.absolutePos(new BlockPos(5,5,5));
        for(String key:new String[]{"blossom","meat_wall"}){
            boolean meat=key.equals("meat_wall");
            var hole=block(meat?"temp_meat":"temp_vore");
            var dirs=(meat?"NORTH SOUTH WEST EAST":"NORTH EAST SOUTH WEST").split(" ");
            for(int i=0;i<4;i++){
                var a=q.relative(Direction.valueOf(dirs[i]).getOpposite());
                l.setBlockAndUpdate(a,state(key,i+6));
                h.assertTrue(l.getBlockState(q).is(hole),"direction "+key+i);
                var pig=EntityType.PIG.create(l);
                pig.setPos(q.getX()+.2,q.getY(),q.getZ()+.5);
                l.getBlockState(q).entityInside(l,q,pig);
                h.assertTrue(pig.getDeltaMovement().x>0,"pull");
                l.removeBlock(a,false);
                h.assertTrue(l.getBlockState(q).isAir(),"remove");
            }
            l.setBlockAndUpdate(q.south(),state(key,6));
            l.setBlockAndUpdate(q.north(),state(key,meat?7:8));
            l.removeBlock(q.north(),false);
            h.assertTrue(l.getBlockState(q).is(hole),"shared");
            l.setBlockAndUpdate(q.south(),state(key,7));
            h.assertTrue(l.getBlockState(q).isAir(),"turned");
            l.removeBlock(q.south(),false);
            java.util.function.Consumer<net.minecraftforge.event.level.BlockEvent.FluidPlaceBlockEvent> veto=
                    event->{if(event.getPos().equals(q))event.setCanceled(true);};
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(veto);
            try {
                l.setBlockAndUpdate(q.south(),state(key,6));
                h.assertTrue(l.isEmptyBlock(q),"protected");
            } finally {net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(veto);}
            l.setBlockAndUpdate(q,Blocks.WATER.defaultBlockState());
            h.assertTrue(l.getBlockState(q).is(hole),"replace water");
            l.setBlockAndUpdate(q,Blocks.CHEST.defaultBlockState());
            l.removeBlock(q.south(),false);
            h.assertTrue(l.getBlockEntity(q)!=null,"chest");
            l.removeBlock(q,false);
        }
        l.setBlockAndUpdate(q,block("acid").defaultBlockState());
        l.setBlockAndUpdate(q.south(),state("meat_wall",6));
        h.assertTrue(l.getBlockState(q).is(block("acid")),"acid");
        l.removeBlock(q.south(),false);
        l.removeBlock(q,false);
        var s=state("meat_wall",10);
        l.setBlockAndUpdate(q,s);
        var hit=new MireTests.Hits();
        s.tick(l,q,hit);
        h.assertTrue(hit.bounds.equals("25") && l.getBlockState(q.below()).isAir(),"overworld");
        FleshWalls.secrete(l,q,hit);
        h.assertTrue(l.getBlockState(q.below()).is(block("slurry")),"controlled secretion");
        l.removeBlock(q.below(),false);
        var flesh=block("swallowing_flesh").defaultBlockState();
        l.setBlockAndUpdate(q,flesh);
        flesh.tick(l,q,hit);
        h.assertTrue(l.getBlockState(q.below())==flesh && l.getBlockState(q).isAir(),"down");
        FleshWalls.Flesh.grow(l,q.below(),hit);
        h.assertTrue(l.getBlockState(q)==state("tendrils",0),"tent");
        l.setBlockAndUpdate(q.east(2).below(),flesh);
        FleshWalls.Flesh.grow(l,q.east(2).below(),hit);
        h.assertTrue(l.getBlockState(q.east(2)).isAir(),"spacing");
        l.removeBlock(q.below(),false);
        h.assertTrue(l.getBlockState(q).isAir(),"lost host");
        h.succeed();
    }

    @GameTest(template="pool_test",batch="dev13gland",timeoutTicks=300)
    public static void netherGland(GameTestHelper h){
        // Dedicated disposable GameTest world only, above the Nether roof.
        var l=h.getLevel().getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        var p=new BlockPos(8,160,8);
        var wall=block("meat_wall").defaultBlockState();
        var gland=state("meat_wall",10);
        for(var q:BlockPos.betweenClosed(p.offset(-1,-1,-1),p.offset(1,5,1)))
            h.assertTrue(l.isEmptyBlock(q),"empty fixture required");
        var r=new MireTests.Hits();
        l.setBlockAndUpdate(p,gland);
        for(int i=1;i<=5;i++){
            l.setBlockAndUpdate(p.above(i),wall);
            if(i<5)for(var dir:Direction.Plane.HORIZONTAL)l.setBlockAndUpdate(p.above(i).relative(dir),wall);
        }
        l.removeBlock(p.above(4).east(),false);
        gland.tick(l,p,r);
        h.assertTrue(l.isEmptyBlock(p.below()),"missing arm");
        l.setBlockAndUpdate(p.above(4).east(),wall);
        gland.tick(l,p,r);
        h.assertTrue(l.getBlockState(p.below()).is(block("slurry")) && r.bounds.equals("2525103"),"nether and drop "+r.bounds);
        for(var q:BlockPos.betweenClosed(p.offset(-1,-1,-1),p.offset(1,5,1)))l.removeBlock(q,false);
        h.succeed();
    }
}
