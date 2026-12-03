package art.tiary.r2afixture;

import art.tiary.mfqm.registry.ModBlocks;
import java.io.*;
import java.nio.charset.StandardCharsets;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.*;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public final class OriginalPickCases {
    @GameTest(template="pool_test")
    public static void originalTargetsAndMiningPermission(GameTestHelper h) throws IOException {
        var level=h.getLevel();
        var player=FakePlayerFactory.getMinecraft(level);
        var pos=h.absolutePos(new BlockPos(4,3,4));
        level.setBlock(pos.south(2),Blocks.GRASS_BLOCK.defaultBlockState(),2);
        try(var rows=new BufferedReader(new InputStreamReader(OriginalPickCases.class.getResourceAsStream("/r2b1-pick.tsv"),StandardCharsets.UTF_8))) {
            for(var line:rows.lines().toList()) {
                var v=line.split("\t");
                var block=ModBlocks.LEGACY.get(v[0]).get();
                var state=block.defaultBlockState();
                level.setBlock(pos,state,2);
                for(int i=0;i<3;i++){
                    var start=Vec3.atLowerCornerOf(pos).add(.5,i==2?.95:.5,i==0?-.5:.5);
                    var ray=level.clip(new ClipContext(start,Vec3.atLowerCornerOf(pos).add(.5,i==2?.95:.5,3.5),ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,player));
                    h.assertTrue(ray.getType()==HitResult.Type.BLOCK && ray.getBlockPos().equals(pos.south(Integer.parseInt(v[i+1]))),"legacy ray "+line+" sample "+i+" actual "+ray);
                }
                player.setOnGround(false);
                float air=state.getDestroyProgress(player,level,pos);
                player.setOnGround(true);
                float ground=state.getDestroyProgress(player,level,pos);
                if(!v[0].equals("acid")) {
                    double old=Double.parseDouble(v[4]);
                    h.assertTrue(old<=0 ? air<=0 : old>=1 ? air>=1 : Math.abs(old-air)<.000001,"air progress "+line+" actual "+air);
                    h.assertTrue((ground>0)==(Double.parseDouble(v[5])>0),"ground permission "+line);
                }
                if(block instanceof LiquidBlock){
                    level.setBlock(pos,state.setValue(LiquidBlock.LEVEL,1),2);
                    var start=Vec3.atCenterOf(pos);
                    var ray=level.clip(new ClipContext(start,start.add(0,0,3),ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,player));
                    h.assertTrue(ray.getBlockPos().equals(pos.south(Integer.parseInt(v[6]))),"legacy moving ray "+line);
                }
                com.mojang.logging.LogUtils.getLogger().info("P0_FAMILY id={} outside={} inside={} high={} airborne={} grounded={}",v[0],v[1],v[2],v[3],air,ground);
            }
        }
        h.succeed();
    }
}
