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

    @GameTest(template="pool_test")
    public static void mudContact(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,4,5));
        var pig=net.minecraft.world.entity.EntityType.PIG.create(l);
        var mud=art.tiary.mfqm.registry.ModBlocks.MUD.get().defaultBlockState();
        var depth=art.tiary.mfqm.physics.MudBlock.DEPTH;
        for(int d=0;d<4;d++)for(int k=0;k<9;k++){
            var s=mud.setValue(depth,d);
            l.setBlock(p,s,18);
            for(Direction dir:Direction.values())l.setBlock(p.relative(dir),Blocks.STONE.defaultBlockState(),18);
            l.setBlock(p.above(2),Blocks.AIR.defaultBlockState(),18);
            double expected=new double[]{.7,.5,.25,0}[d];
            if(k==0)l.setBlock(p.above(),Blocks.AIR.defaultBlockState(),18);
            if(k==1||k==2){
                l.setBlock(p.east(),(k==1?Blocks.AIR:Blocks.WATER).defaultBlockState(),18);
                expected=.7;
            }
            if(k>=3&&k<=6){
                l.setBlock(p.above(),mud.setValue(depth,k-3),18);
                if(k<6)expected=.7;
            }
            if(k==7){l.setBlock(p.above(),Blocks.WATER.defaultBlockState(),18);expected=0;}
            if(k==8)l.setBlock(p.above(),Blocks.OAK_SLAB.defaultBlockState().setValue(SlabBlock.WATERLOGGED,true),18);
            for(int phase=0;phase<3;phase++){
                pig.setPos(p.getX()+.5,p.getY()+(phase==1?.8:3),p.getZ()+.5);
                if(phase==1)s.entityInside(l,p,pig);
                var box=s.getCollisionShape(l,p);
                var top=box.isEmpty()?0:box.max(Direction.Axis.Y);
                var outline=s.getShape(l,p).max(Direction.Axis.Y);
                System.out.println("MUD009|"+d+"|"+k+"|"+phase+"|"+l.getBlockState(p)+"|"+top+"|"+outline);
                h.assertTrue(l.getBlockState(p)==s && Math.abs(top-expected)<1e-6 && outline==1,"mud "+d+"/"+k);
            }
        }
        h.succeed();
    }

    static final class Draw extends net.minecraft.world.level.levelgen.LegacyRandomSource {
        final boolean hit;
        Draw(boolean hit){super(5);this.hit=hit;}
        @Override public int nextInt(int bound){return hit?0:bound-1;}
    }

    @GameTest(template="pool_test")
    public static void grassContact(GameTestHelper h){
        var l=h.getLevel();
        var b=art.tiary.mfqm.registry.ModBlocks.LEGACY.get("morass").get();
        var pig=net.minecraft.world.entity.EntityType.PIG.create(l);
        for(int d=0;d<=8;d++){
            var p=h.absolutePos(new BlockPos(2+d,4,4));
            var s=b.defaultBlockState().setValue(MoorBlocks.GRASS,d);
            l.setBlock(p,s,18);
            pig.setPos(p.getX()+.5,p.getY()+.2,p.getZ()+.5);
            pig.setDeltaMovement(0,-.5,0);
            boolean hit=MoorSurface.trigger(128,d,.8,0,0,0,0,false,new Draw(true));
            boolean miss=MoorSurface.trigger(128,d,.8,0,0,0,0,false,new Draw(false));
            h.assertTrue(hit==(d>=5)&&miss==(d>=7),"conditional roll "+d);
            h.assertTrue(!MoorSurface.trigger(1,d,.2,0,0,0,0,false,new Draw(true)),"time gate");
            MoorSurface.contact(l,p,s,pig,new Draw(false));
            var first=l.getBlockState(p);
            h.assertTrue(first==s && (d==0 ? MoorRuptures.get(l).at(p)==null : MoorRuptures.get(l).at(p).step()==MoorRuptures.Step.FINISH),"break "+d);
            MoorSurface.contact(l,p,first,pig,new Draw(true));
            h.assertTrue(l.getBlockState(p)==first,"same tick");
            System.out.println("GRASS009|"+d+"|"+hit+"|"+miss+"|"+l.getGameTime()+"|"+first);
        }
        var c=h.absolutePos(new BlockPos(6,4,10));
        var grass=b.defaultBlockState().setValue(MoorBlocks.GRASS,7);
        for(var q:BlockPos.betweenClosed(c.offset(-2,0,-2),c.offset(2,0,2)))l.setBlock(q,grass,18);
        pig.setPos(c.getX()+.5,c.getY()+.1,c.getZ()+.5);
        MoorSurface.contact(l,c,grass,pig,new net.minecraft.world.level.levelgen.LegacyRandomSource(93){
            public int nextInt(int n){return n==100?40:0;}
        });
        h.assertTrue(l.getBlockState(c)==grass && MoorRuptures.get(l).at(c).due()==l.getGameTime()+20,"single delayed center");
        for(var q:BlockPos.betweenClosed(c.offset(-2,0,-2),c.offset(2,0,2)))if(!q.equals(c))
            h.assertTrue((MoorRuptures.get(l).at(q)!=null)==q.closerThan(c,1.5),"range "+q);
        h.succeed();
    }
}
