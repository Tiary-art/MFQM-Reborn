package art.tiary.mfqm.content;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public final class PlantTests {
    @GameTest(template="pool_test",batch="dev12plants",timeoutTicks=90)
    public static void flowerBank(GameTestHelper h) {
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
            l.setBlock(p.east().above(),Blocks.DANDELION.defaultBlockState(),18);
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
            h.assertTrue(l.getBlockState(b.east().above()).is(Blocks.DANDELION),"flower survives crack");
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
            h.assertTrue(l.getBlockState(b.east().above()).isAir(),"flower drops");
            h.succeed();
        });
    }
    @GameTest(template="pool_test",batch="dev12plants")
    public static void flowerSupport(GameTestHelper h) {
        var l=h.getLevel();
        var q=h.absolutePos(new BlockPos(4,4,5));
        var p=q.above();
        for(int i=0;i<=9;i++){
            l.setBlockAndUpdate(q,MireTests.grass(i));
            for(var plant:java.util.List.of(Blocks.GRASS,Blocks.FERN,Blocks.POPPY,Blocks.DANDELION,Blocks.SUNFLOWER,Blocks.TALL_GRASS))
                h.assertTrue(plant.defaultBlockState().canSurvive(l,p),"stage "+i+" "+plant);
            for(var plant:java.util.List.of(Blocks.OAK_SAPLING,Blocks.WHEAT))
                h.assertTrue(!plant.defaultBlockState().canSurvive(l,p),"unrelated plant "+plant);
        }
        net.minecraft.world.level.block.DoublePlantBlock.placeAt(l,Blocks.SUNFLOWER.defaultBlockState(),p,3);
        for(int i:new int[]{0,9,0,9}){
            l.setBlockAndUpdate(q,MireTests.grass(i));
            h.assertTrue(l.getBlockState(p).is(Blocks.SUNFLOWER)&&l.getBlockState(p.above()).is(Blocks.SUNFLOWER),"two halves");
        }
        l.setBlockAndUpdate(q,MireTests.mire(10));
        h.assertTrue(l.isEmptyBlock(p)&&l.isEmptyBlock(p.above()),"no floating halves");
        h.assertTrue(l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
            new net.minecraft.world.phys.AABB(p).inflate(2)).stream().mapToInt(e->e.getItem().getCount()).sum()==1,"single drop");
        h.succeed();
    }
    @GameTest(template="pool_test",batch="dev12placement")
    public static void blockedPlant(GameTestHelper h) {
        var l=h.getLevel();
        var q=h.absolutePos(new BlockPos(5,4,5));
        var player=net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(l);
        var hand=net.minecraft.world.InteractionHand.MAIN_HAND;
        var saved=player.getMainHandItem();
        try {
            for(var soil:java.util.List.of(Blocks.DIRT.defaultBlockState(),MireTests.grass(9),
                    MireTests.mire(10),Blocks.WATER.defaultBlockState(),
                    art.tiary.mfqm.registry.ModBlocks.LEGACY.get("quicksand").get().defaultBlockState())){
                l.setBlock(q,soil,18);
                l.setBlock(q.above(),Blocks.AIR.defaultBlockState(),18);
                l.setBlock(q.above(2),Blocks.STONE.defaultBlockState(),18);
                for(var plant:java.util.List.of(Blocks.SUNFLOWER,Blocks.POPPY)){
                    var stack=new net.minecraft.world.item.ItemStack(plant,3);
                    player.setItemInHand(hand,stack);
                    stack.useOn(new net.minecraft.world.item.context.UseOnContext(player,hand,
                        new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atBottomCenterOf(q.above()),
                            net.minecraft.core.Direction.UP,q,false)));
                    boolean ok=plant==Blocks.POPPY && (soil.is(Blocks.DIRT)||soil==MireTests.grass(9));
                    h.assertTrue(l.getBlockState(q)==soil && stack.getCount()==(ok?2:3)
                        && l.getBlockState(q.above()).is(ok?plant:Blocks.AIR),"placement "+soil+" "+plant);
                }
            }
        } finally { player.setItemInHand(hand,saved); }
        h.succeed();
    }
}
