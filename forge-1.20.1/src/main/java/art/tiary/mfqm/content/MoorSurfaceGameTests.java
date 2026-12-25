package art.tiary.mfqm.content;

import art.tiary.mfqm.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public final class MoorSurfaceGameTests {
    @GameTest(template = "pool_test", timeoutTicks = 80)
    public static void moorScheduledMaturity(GameTestHelper h) {
        var pos = new BlockPos(5, 3, 5);
        h.setBlock(pos.below(), Blocks.BARREL);
        h.setBlock(pos, ModBlocks.LEGACY.get("moor").get());
        h.runAfterDelay(16, () -> {
            var after = h.getBlockState(pos);
            h.assertTrue(after.is(ModBlocks.LEGACY.get("morass").get()) && after.getValue(MoorBlocks.GRASS) < 9,
                    "uncovered Moor matures into a grass surface");
            h.assertBlockPresent(Blocks.BARREL, pos.below());
            h.succeed();
        });
    }

    @GameTest(template = "pool_test", timeoutTicks = 80)
    public static void timedRupture(GameTestHelper h) {
        var level=h.getLevel();
        var block=(MoorBlocks.Morass) ModBlocks.LEGACY.get("morass").get();
        var ref=h.absolutePos(new BlockPos(5,3,5));
        var data=MoorRuptures.get(level);
        var positions=new java.util.ArrayList<BlockPos>();
        int[] seeds=new int[3];
        for(int i=0;i<3;i++){
            while(MoorRuptures.outcome(RandomSource.create(seeds[i]).nextInt(100)).ordinal()!=i) seeds[i]++;
        }
        for(int stage=0;stage<=8;stage++) for(int outcome=0;outcome<3;outcome++){
            var pos=ref.offset(stage,0,outcome);
            var grass=block.defaultBlockState().setValue(MoorBlocks.GRASS,stage);
            level.setBlockAndUpdate(pos,grass);
            var shape=grass.getCollisionShape(level,pos);
            double height=shape.isEmpty()?0:shape.max(net.minecraft.core.Direction.Axis.Y);
            h.assertTrue(Math.abs(height-(stage==0?.7:stage==1?.5:stage==2?.25:0))<1e-6,"floor "+stage);
            // Use the same candidate entry point as horizontal propagation, including variant zero.
            MoorSurface.attempt(level,ref,pos,grass,RandomSource.create(seeds[outcome]));
            var job=data.at(pos);
            h.assertTrue(job!=null && job.step().ordinal()==outcome,"authoritative draw");
            MoorSurface.attempt(level,ref,pos,grass,RandomSource.create(seeds[(outcome+1)%3]));
            h.assertTrue(data.at(pos)==job,"duplicate contact cannot redraw");
            positions.add(pos);
        }
        var restored=MoorRuptures.load(data.save(new net.minecraft.nbt.CompoundTag()));
        for(var pos:positions) h.assertTrue(restored.at(pos).equals(data.at(pos)),"saved pending outcome");
        h.runAfterDelay(19,()->{
            for(int i=0;i<positions.size();i++) h.assertTrue(level.getBlockState(positions.get(i)).getValue(MoorBlocks.GRASS)==i/3,"visible intact phase");
        });
        h.runAfterDelay(24,()->{
            for(int i=0;i<positions.size();i++) h.assertTrue(level.getBlockState(positions.get(i)).getValue(MoorBlocks.GRASS)==(i%3==1?9:i/3),"intermediate/direct branch");
        });
        h.runAfterDelay(43,()->{
            for(int i=0;i<positions.size();i++){
                var pos=positions.get(i);var state=level.getBlockState(pos);
                h.assertTrue(i%3==0?state.is(block):state.is(ModBlocks.LEGACY.get("mire").get()) && state.getValue(MoorBlocks.RUPTURED),"40 tick resolution");
                h.assertTrue(data.at(pos)==null,"pending entry released");
            }
            h.succeed();
        });
    }

    @GameTest(template="pool_test", batch="p6_spread")
    public static void contactCrossesOnlyOneLoadedRing(GameTestHelper h) {
        var level=h.getLevel();
        var base=h.absolutePos(new BlockPos(8,4,8));
        var center=new BlockPos(base.getX() & ~15, base.getY(), base.getZ());
        var block=ModBlocks.LEGACY.get("morass").get();
        var grass=block.defaultBlockState().setValue(MoorBlocks.GRASS,7);
        for(var q:BlockPos.betweenClosed(center.offset(-2,0,-2),center.offset(2,0,2))) level.setBlock(q,Blocks.AIR.defaultBlockState(),18);
        level.setBlock(center,grass,18);
        level.setBlock(center.west(),block.defaultBlockState(),18);
        level.setBlock(center.west(2),grass,18);
        level.setBlock(center.south(),grass.setValue(MoorBlocks.GRASS,9),18);
        level.setBlock(center.east(),Blocks.BARREL.defaultBlockState(),18);
        var entity=EntityType.PIG.create(level);
        entity.setPos(center.getX()+.5,center.getY()+.1,center.getZ()+.5);
        int seed=0;
        while(true) {
            var r=RandomSource.create(seed);
            if(r.nextInt(100)>=30 && r.nextInt(4)==0)break;
            seed++;
        }
        MoorSurface.contact(level,center,grass,entity,RandomSource.create(seed));
        var data=MoorRuptures.get(level);
        h.assertTrue(data.at(center)!=null && data.at(center.west())!=null,"variant zero eligible across chunk edge");
        h.assertTrue(data.at(center.west(2))==null && data.at(center.south())==null && data.at(center.east())==null,"bounded spread");
        var far=new BlockPos(25000000,150,0);
        h.assertTrue(!level.hasChunkAt(far) && !MoorSurface.attempt(level,center,far,grass,level.random) && !level.hasChunkAt(far),"unloaded target");
        h.succeed();
    }

    @GameTest(template="pool_test", batch="p6_floors")
    public static void standingAndStackedFloors(GameTestHelper h) {
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(8,5,8));
        var block=ModBlocks.LEGACY.get("morass").get();
        var entity=EntityType.PIG.create(level);
        for(int stage=0;stage<9;stage++) for(int flags=0;flags<8;flags++){
            var state=block.defaultBlockState().setValue(MoorBlocks.GRASS,stage);
            boolean closed=(flags&1)!=0, bottom=(flags&2)!=0, stacked=(flags&4)!=0;
            for(var dir:net.minecraft.core.Direction.Plane.HORIZONTAL)
                level.setBlock(pos.relative(dir),(closed?Blocks.STONE:Blocks.AIR).defaultBlockState(),18);
            level.setBlock(pos.below(2),(bottom?Blocks.STONE:Blocks.AIR).defaultBlockState(),18);
            level.setBlock(pos.below(),stacked?state:(bottom?Blocks.STONE:Blocks.AIR).defaultBlockState(),18);
            level.setBlock(pos,state,18);
            entity.setPos(pos.getX()+.5,pos.getY()+1.01,pos.getZ()+.5);
            entity.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(0,-1.8,0));
            double feet=entity.getY()-pos.getY();
            double expected=stage==0?.7:stage==1?.5:stage==2?.25:bottom&&!stacked?0:-.79;
            h.assertTrue(Math.abs(feet-expected)<.0001,"actual feet stage="+stage+" flags="+flags+" feet="+feet);
            if(stage<3){
                entity.setDeltaMovement(0,.42,0);
                art.tiary.mfqm.physics.MotionRuntime.jump(new net.minecraftforge.event.entity.living.LivingEvent.LivingJumpEvent(entity));
                h.assertTrue(entity.getDeltaMovement().y<=0,"supported jump");
            }
            com.mojang.logging.LogUtils.getLogger().info("P6_FLOOR variant={} closed={} bottom={} stacked={} feet={}",stage,closed,bottom,stacked,feet);
        }
        h.succeed();
    }

    @GameTest(template="pool_test")
    public static void weightedDraws(GameTestHelper h) {
        int[] bins=new int[3];
        var rng=RandomSource.create(1701);
        for(int i=0;i<100000;i++) bins[MoorRuptures.outcome(rng.nextInt(100)).ordinal()]++;
        int[] expected={30000,50000,20000};
        for(int i=0;i<3;i++) h.assertTrue(Math.abs(bins[i]-expected[i])<800,"fixed seed distribution");
        com.mojang.logging.LogUtils.getLogger().info("P6_OUTCOMES seed=1701 draws=100000 fail={} intermediate={} direct={}",bins[0],bins[1],bins[2]);
        h.succeed();
    }
    private MoorSurfaceGameTests() {}
}
