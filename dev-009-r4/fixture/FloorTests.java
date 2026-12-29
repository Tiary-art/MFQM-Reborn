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
public final class FloorTests {
    @GameTest(template="pool_test",batch="floor94")
    public static void floor94(GameTestHelper h) {
        boolean enabled=!"false".equalsIgnoreCase(System.getProperty("dev009.morassFloor"));
        h.assertTrue(enabled==MoorBlocks.Morass.GRADED_FLOOR,"R4 marker");
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,3,5));
        l.setBlockAndUpdate(p.below(),Blocks.STONE.defaultBlockState());
        var grass=ModBlocks.LEGACY.get("morass").get().defaultBlockState();
        for(var d:net.minecraft.core.Direction.Plane.HORIZONTAL)
            l.setBlockAndUpdate(p.relative(d),Blocks.GRASS_BLOCK.defaultBlockState());
        for(int i=0;i<=9;i++){
            l.setBlockAndUpdate(p,grass.setValue(MoorBlocks.GRASS,i));
            for(var side:new net.minecraft.world.level.block.Block[]{Blocks.GRASS_BLOCK,Blocks.AIR,Blocks.WATER,Blocks.STONE}){
                l.setBlockAndUpdate(p.east(),side.defaultBlockState());
                var pig=EntityType.PIG.create(l);
                pig.setPos(p.getX()+.5,p.getY()+1.01,p.getZ()+.5);
                pig.move(net.minecraft.world.entity.MoverType.SELF,new net.minecraft.world.phys.Vec3(0,-1.8,0));
                double feet=pig.getY()-p.getY();
                double expected=i==9?0:side==Blocks.AIR||side==Blocks.WATER?.51:enabled&&i<3?new double[]{.7,.5,.25}[i]:0;
                String line="R94_FLOOR "+enabled+" "+i+" "+side+" "+feet;
                System.out.println(line);
                h.assertTrue(Math.abs(feet-expected)<.00001,line);
            }
        }
        h.succeed();
    }
}
