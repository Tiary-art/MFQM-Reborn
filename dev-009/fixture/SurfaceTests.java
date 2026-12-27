package art.tiary.mfqm.content;

import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.level.GameType;
import net.minecraft.util.RandomSource;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public final class SurfaceTests {
    @GameTest(template="pool_test")
    public static void pads(GameTestHelper h) {
        var level=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,4,5));
        var player=FakePlayerFactory.getMinecraft(level);
        var hand=InteractionHand.MAIN_HAND;
        player.moveTo(p.getX()+.5,p.getY()+1,p.getZ()+.5,0,90);
        var sources=new java.util.ArrayList<Block>();
        for(var block:ForgeRegistries.BLOCKS) if(block instanceof LegacyFluids.MaterialLiquid) sources.add(block);
        h.assertTrue(sources.size()==13,"family count");
        sources.addAll(java.util.List.of(Blocks.WATER,Blocks.ICE,Blocks.LAVA,art.tiary.mfqm.registry.ModBlocks.QUICKSAND.get()));
        for(var b:sources) for(boolean creative:new boolean[]{false,true}) {
            boolean family=b instanceof LegacyFluids.MaterialLiquid;
            new ServerPlayerGameMode(player) {{
                setGameModeForPlayer(creative?GameType.CREATIVE:GameType.SURVIVAL,null);
            }};
            for(int test=0;test<(family?3:1);test++){
                var state=b.defaultBlockState();
                if(test==1)state=state.setValue(LiquidBlock.LEVEL,3);
                level.setBlock(p.below(),state,18);
                level.setBlock(p,(test==2?Blocks.CHEST:Blocks.AIR).defaultBlockState(),18);
                var stack=new ItemStack(Items.LILY_PAD,2);
                player.setItemInHand(hand,stack);
                var result=stack.use(level,player,hand);
                var after=level.getBlockState(p);
                boolean ok=test==0&&(family||b==Blocks.WATER||b==Blocks.ICE);
                System.out.println("PAD009|"+b+"|"+test+"|"+creative+"|"+result.getResult()+"|"+after+"|"+stack.getCount());
                h.assertTrue(ok==after.is(Blocks.LILY_PAD)&&stack.getCount()==(ok&&!creative?1:2),"place "+b+" "+test);
                if(test==2) h.assertTrue(after.is(Blocks.CHEST),"protected");
                if(ok){
                    h.assertTrue(after.canSurvive(level,p)&&!after.getCollisionShape(level,p).isEmpty(),"stand");
                    var box=new AABB(p).inflate(1);
                    var type=net.minecraft.world.entity.item.ItemEntity.class;
                    level.getEntitiesOfClass(type,box).forEach(e->e.discard());
                    level.setBlockAndUpdate(p.below(),Blocks.AIR.defaultBlockState());
                    var drops=level.getEntitiesOfClass(type,box);
                    h.assertTrue(level.isEmptyBlock(p)&&drops.size()==1&&drops.get(0).getItem().is(Items.LILY_PAD)
                            && drops.get(0).getItem().getCount()==1,"one drop "+b);
                }
                level.setBlock(p,Blocks.AIR.defaultBlockState(),18);
            }
        }
        player.getAbilities().instabuild=false;
        h.succeed();
    }
}
