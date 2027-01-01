package art.tiary.mfqm.content;

import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.*;
import net.minecraftforge.gametest.*;
import static art.tiary.mfqm.content.SecondTests.block;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public class HarvestTests {
    @GameTest(template="pool_test",batch="dev12heat")
    public static void heat(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,4,5));
        for(var q:BlockPos.betweenClosed(p.offset(-1,-1,-1),p.offset(1,1,1)))l.setBlock(q,Blocks.STONE.defaultBlockState(),18);
        l.setBlock(p.above(),Blocks.FIRE.defaultBlockState(),18);
        h.assertTrue(LegacyVariants.heat(l,p)==2,"UP scanned twice");
        var random=new MireTests.Hits();
        for(int i=1;i<=7;i++){
            random.bounds="";
            h.assertTrue(LegacyVariants.melts(i,0,random)&&random.bounds.equals(""+(15-i)),"hot "+i);
            h.assertTrue(!LegacyVariants.melts(i,1,random),"meta");
        }
        l.setBlock(p.east(),Blocks.LAVA.defaultBlockState(),18);
        for(String name:new String[]{"chocolate","solid_honey"}){
            var s=block(name).defaultBlockState();
            l.setBlock(p,s,18);
            s.tick(l,p,l.random);
            h.assertTrue(l.getBlockState(p).is(block(name.equals("chocolate")?"liquid_chocolate":"honey")),"lava "+name);
        }
        h.succeed();
    }

    @GameTest(template="pool_test",batch="dev12heat")
    public static void honey(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,4,5));
        var honey=block("solid_honey").defaultBlockState();
        var marker=block("honeycomb").defaultBlockState().setValue(LegacyVariants.COMB,3);
        for(var q:java.util.List.of(p.east(3),p.below(2),p.above(),p.north().west())) l.setBlock(q,marker,18);
        l.setBlock(p,honey,18);
        h.assertTrue(l.getBlockState(p.east(3))==marker,"ordinary honey");
        var pig=net.minecraft.world.entity.EntityType.PIG.create(l);
        pig.setPos(p.getX()+.5,p.getY()+.9,p.getZ()+.5);
        pig.setDeltaMovement(1,-1,1);
        honey.entityInside(l,p,pig);
        h.assertTrue(pig.getDeltaMovement().horizontalDistance()==0&&pig.getDeltaMovement().y>0&&pig.onGround(),"sticky");
        l.setBlock(p,Blocks.AIR.defaultBlockState(),18);
        l.setBlock(p,honey.setValue(LegacyVariants.POWER,2),18);
        h.assertTrue(l.getBlockState(p.east(3)).is(block("honey"))&&l.getBlockState(p.below(2)).is(block("honey"))
                && l.getBlockState(p.above())==marker && l.getBlockState(p.north().west())==marker,"spread");
        h.succeed();
    }

    @GameTest(template="pool_test",batch="dev12heat")
    public static void wax(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,4,5));
        var wax=block("wax").defaultBlockState();
        var prop=LegacyBlocks.Wax.SOFT;
        for(int m=0;m<=15;m++){
            var s=wax.setValue(prop,m);
            var shape=s.getCollisionShape(l,p);
            h.assertTrue(m>2?shape.isEmpty():Math.abs(shape.max(Direction.Axis.Y)-new double[]{.99,.9,.75}[m])<.000001,"floor "+m);
            h.assertTrue(s.isFaceSturdy(l,p,Direction.UP)==(m==0),"support "+m);
        }
        l.setBlock(p,wax,18);
        l.setBlock(p.below(),Blocks.STONE.defaultBlockState(),18);
        l.setBlock(p.east(),Blocks.LAVA.defaultBlockState(),18);
        wax.tick(l,p,new MireTests.Hits());
        h.assertTrue(l.getBlockState(p)==wax.setValue(prop,2),"lava +2");
        l.setBlock(p.below(),Blocks.AIR.defaultBlockState(),18);
        l.getBlockState(p).tick(l,p,new MireTests.Hits());
        h.assertTrue(l.isEmptyBlock(p)&&l.getBlockState(p.below())==wax.setValue(prop,2),"drop one cell");
        h.succeed();
    }
    @GameTest(template="pool_test",batch="dev12guard")
    public static void hiveOutlet(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,4,5));
        for(var q:BlockPos.betweenClosed(p.offset(-1,-1,-1),p.offset(2,1,1))) l.setBlock(q,Blocks.STONE.defaultBlockState(),18);
        var player=net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(l);
        l.setBlock(p.east(),Blocks.AIR.defaultBlockState(),18);
        l.setBlock(p,block("honeycomb").defaultBlockState().setValue(LegacyVariants.COMB,2),18);
        h.assertTrue(player.gameMode.destroyBlock(p)&&l.getBlockState(p).is(block("honey")),"harvest");
        h.runAfterDelay(82,()->{
            h.assertTrue(l.getBlockState(p.east()).is(block("honey"))&&!l.getFluidState(p.east()).isSource(),"flow");
            h.succeed();
        });
    }

    @GameTest(template="pool_test",batch="dev12guard")
    public static void placementVeto(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,4,5));
        var player=net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(l);
        var hand=net.minecraft.world.InteractionHand.MAIN_HAND;
        var saved=player.getMainHandItem();
        var flowers=new net.minecraft.world.item.ItemStack(Blocks.DANDELION,3);
        l.setBlock(p,MireTests.grass(0),18);
        l.setBlock(p.above(),Blocks.AIR.defaultBlockState(),18);
        boolean[] seen={false};
        java.util.function.Consumer<net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent> veto=e->{
            if(e.getPos().equals(p.above())) { seen[0]=true; e.setCanceled(true); }
        };
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(veto);
        try{
            player.setItemInHand(hand,flowers);
            flowers.useOn(new net.minecraft.world.item.context.UseOnContext(player,hand,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atBottomCenterOf(p.above()),
                Direction.UP,p,false)));
            h.assertTrue(seen[0]&&flowers.getCount()==3&&l.isEmptyBlock(p.above()),"protection rollback");
        } finally {
            player.setItemInHand(hand,saved);
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(veto);
        }
        h.succeed();
    }
}
