package art.tiary.r2afixture;

import art.tiary.mfqm.content.LegacyFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.gametest.*;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public final class FlowStress {
    @GameTest(template="pool_test")
    public static void twoSourcesAndStep(GameTestHelper helper) {
        var level=helper.getLevel();
        var mid=helper.absolutePos(new BlockPos(7,5,7));
        for(var p:BlockPos.betweenClosed(mid.offset(-2,-2,-1),mid.offset(2,1,1)))
            level.setBlock(p,Blocks.GLASS.defaultBlockState(),2);
        for(var f:LegacyFluids.ALL.values()) {
            var source=f.source().get().getSource(false);
            var below=mid.below();
            level.setBlock(mid,Blocks.AIR.defaultBlockState(),2);
            level.setBlock(below,Blocks.AIR.defaultBlockState(),2);
            level.setBlock(mid.west(),source.createLegacyBlock(),2);
            level.setBlock(mid.east(),source.createLegacyBlock(),2);
            int start=level.getFluidTicks().count();
            for(int i=0;i<100;i++) {
                for(var p:java.util.List.of(mid.east(),mid.west(),mid,below)) {
                    var state=level.getFluidState(p);
                    if(!state.isEmpty()) state.tick(level,p);
                }
                helper.assertTrue(level.getFluidState(mid.west()).isSource() && level.getFluidState(mid.east()).isSource(),"lost original sources");
                helper.assertTrue(!level.getFluidState(mid).isSource() && !level.getFluidState(below).isSource(),"duplicate source");
                if(i==9 || i==99) {
                    var spill=level.getFluidState(below);
                    helper.assertTrue(source.getType().isSame(spill.getType()),"no flow down step "+f.spec().id());
                    int delta=level.getFluidTicks().count()-start;
                    helper.assertTrue(delta<=8,"unbounded pending ticks within isolated synchronous exercise "+delta);
                    com.mojang.logging.LogUtils.getLogger().info("R2A_STEP {} cycles={} sources=2 lower={} queue_delta={}",f.spec().id(),i+1,spill,delta);
                }
            }
        }
        helper.succeed();
    }
}
