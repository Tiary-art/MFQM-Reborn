package art.tiary.mfqm.content;

import art.tiary.mfqm.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public final class EcologyTests {
    static BlockState state(String id) { return ModBlocks.LEGACY.get(id).get().defaultBlockState(); }

    @GameTest(template="pool_test",batch="r91")
    public static void ecology(GameTestHelper h) {
        var l=h.getLevel();
        var root=h.absolutePos(new BlockPos(3,5,3));
        for(int i : new int[]{2,6}) {
            var top=root.offset(4*(i%3),1,4*(i/3));
            l.setBlockAndUpdate(top,Blocks.AIR.defaultBlockState());
            l.setBlockAndUpdate(top.above(),Blocks.GLOWSTONE.defaultBlockState());
        }
        h.runAfterDelay(12,()->check(h,root));
    }

    private static void check(GameTestHelper h, BlockPos root) {
        var l=h.getLevel();
        var r=new SurfaceTests.Draw(true);
        var grass=state("morass");
        var mire=state("mire");
        var m=MoorBlocks.MOISTURE;
        var g=MoorBlocks.GRASS;
        for(int i=0;i<=10;i++) {
            var p=root.offset(4*(i%3),0,4*(i/3));
            var s=switch(i) {
                case 0 -> mire.setValue(MoorBlocks.RUPTURED,true);
                case 1,2,3 -> mire;
                case 4,5,6 -> grass.setValue(g,9);
                case 7 -> state("wet_peat");
                case 8 -> state("moor");
                case 9 -> state("moor_grass").setValue(LegacySupport.Grass.STAGE,4);
                default -> grass.setValue(g,7);
            };
            l.setBlock(p.below(),i==9?grass:Blocks.STONE.defaultBlockState(),18);
            l.setBlock(p,s,18);
            if (i==2 || i==6)
                h.assertTrue(l.getMaxLocalRawBrightness(p.above())>=4,"fixture requires light "+i);
            switch(i) {
                case 1 -> l.setBlock(p.above(),Blocks.WATER.defaultBlockState(),18);
                case 2 -> l.setBlock(p.west(),grass,18);
                case 3,4 -> l.setBlock(p.west(),Blocks.LAVA.defaultBlockState(),18);
                case 5 -> l.setBlock(p.above(),Blocks.STONE.defaultBlockState(),18);
                case 7 -> l.setBlock(p.below(),Blocks.AIR.defaultBlockState(),18);
                case 8 -> {
                    l.setBlock(p.below(),Blocks.DIRT.defaultBlockState(),18);
                    l.setBlock(p.below(2),Blocks.AIR.defaultBlockState(),18);
                }
            }
            s=l.getBlockState(p);
            if (i==7 || i==8) s.getBlock().tick(s,l,p,r);
            else if(i==10) {
                var pig=net.minecraft.world.entity.EntityType.PIG.create(l);
                pig.setPos(p.getX()+.5,p.getY()+.6,p.getZ()+.5);
                pig.setDeltaMovement(0,-.6,0);
                MoorSurface.contact(l,p,s,pig,RandomSource.create(1701));
            } else s.getBlock().randomTick(s,l,p,new net.minecraft.world.level.levelgen.LegacyRandomSource(91){
                public int nextInt(int bound){return bound==5?1:0;}
            });
            var after=l.getBlockState(p);
            System.out.println("ECO91|"+i+"|"+s+"|"+after+"|"+l.getBlockState(p.below()));
            h.assertTrue(switch(i){
                case 0 -> after.getValue(m)==8;
                case 1 -> after.getValue(m)==2;
                case 2 -> after.is(grass.getBlock()) && after.getValue(g)==9;
                case 3,4 -> after.is(Blocks.DIRT);
                case 5 -> after.getValue(g)==9;
                case 6 -> after.getValue(g)==0;
                case 7 -> s.getValue(MoorBlocks.PEAT)>0 && after.isAir() && l.getBlockState(p.below())==s;
                case 8 -> after.getValue(g)==7 && l.getBlockState(p.below()).getValue(m)==10 && l.getBlockState(p.below(2)).is(Blocks.DIRT);
                case 9 -> after.getValue(LegacySupport.Grass.STAGE)==5;
                default -> after!=s && MoorRuptures.get(l).at(p)==null;
            },"ecology "+i);
        }
        h.succeed();
    }

    @GameTest(template="pool_test",batch="r91")
    public static void harvest(GameTestHelper h) {
        var l=h.getLevel();
        var player=FakePlayerFactory.getMinecraft(l);
        player.getAbilities().instabuild=false;
        for(int i=0;i<10;i++) for(int silk=0;silk<2;silk++) {
            var p=h.absolutePos(new BlockPos(2+i,4,3+silk*4));
            var s=state("morass").setValue(MoorBlocks.GRASS,i);
            var tool=new ItemStack(Items.DIAMOND_SHOVEL);
            if(silk==1) tool.enchant(Enchantments.SILK_TOUCH,1);
            l.setBlock(p.below(),Blocks.STONE.defaultBlockState(),18);
            l.setBlock(p,s,18);
            var drops=Block.getDrops(s,l,p,null,player,tool);
            String expected=silk==0?"peat_item":"morass_"+Math.max(1,Math.min(8,i));
            h.assertTrue(drops.size()==1 && ForgeRegistries.ITEMS.getKey(drops.get(0).getItem()).getPath().equals(expected),"loot "+expected);
            l.removeBlock(p,false);
            s.getBlock().playerDestroy(l,player,p,s,null,tool);
            var left=l.getBlockState(p);
            h.assertTrue(silk==1?left.isAir():left.is(state("liquid_mire").getBlock())&&left.getValue(LiquidBlock.LEVEL)==4,"residue "+i);
            System.out.println("HARVEST91|"+i+"|"+silk+"|"+drops+"|"+left);
        }
        h.succeed();
    }
}
