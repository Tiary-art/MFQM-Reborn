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
public final class PlacementTests {
    private static final String KEYS = """
tendrils
leaves_pile
custom_lily_pad
moor_grass
mud
mud:1
mud:2
mud:3
soft_snow
soft_ash
morass
brown_clay
mineral_clay
honeycomb
honeycomb_empty
honeycomb_filled
blossom
blossom_1
blossom_2
blossom_3
blossom_4
blossom_5
blossom_6
blossom_7
blossom_8
blossom_9
blossom_10
blossom_11
blossom_slab
blossom_slab_1
blossom_slab_2
blossom_slab_3
blossom_slab_4
blossom_slab_5
meat_wall
meat_wall_1
meat_wall_2
meat_wall_3
meat_wall_4
meat_wall_5
meat_wall_6
meat_wall_7
meat_wall_8
meat_wall_9
meat_wall_10
wax_wood
wax_wood_4
morass_1
morass_2
morass_3
morass_4
morass_5
morass_6
morass_7
morass_8
larvae
lure_block
wet_peat
h_peat
wax
mire
moor
hardened_clay
sinking_clay
tangle_root_moss
dense_webbing
corrupted_sand
swallowing_flesh
gas
solid_honey
chocolate
soft_quicksand
quicksand
soft_gravel
soft_gravel_1
sinking_rug
sinking_rug_orange
sinking_rug_magenta
sinking_rug_light_blue
sinking_rug_yellow
sinking_rug_lime
sinking_rug_pink
sinking_rug_gray
sinking_rug_light_gray
sinking_rug_cyan
sinking_rug_purple
sinking_rug_blue
sinking_rug_brown
sinking_rug_green
sinking_rug_red
sinking_rug_black
white_sinking_concrete
orange_sinking_concrete
magenta_sinking_concrete
light_blue_sinking_concrete
yellow_sinking_concrete
lime_sinking_concrete
pink_sinking_concrete
gray_sinking_concrete
light_gray_sinking_concrete
cyan_sinking_concrete
purple_sinking_concrete
blue_sinking_concrete
brown_sinking_concrete
green_sinking_concrete
red_sinking_concrete
black_sinking_concrete
bog_bucket
brown_clay_bucket
mineral_clay_bucket
jungle_quicksand_bucket
bucket_of_sand
stable_liquid_mire_bucket
sinking_slime_bucket
mucus_bucket
tar_bucket
acid_bucket
liquid_chocolate_bucket
honey_bucket
slurry_bucket
dry_quicksand_bucket
liquid_mire_bucket
sinky_liquid_bucket
bucket_of_chocolate_powder
bog
dry_quicksand
jungle_quicksand
stable_liquid_mire
sinking_slime
mucus
tar
acid
slurry
honey
liquid_mire
sinky_liquid
liquid_chocolate
""";
    private static BlockState base(String id) {
        return ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id)).defaultBlockState();
    }

    @GameTest(template="pool_test", batch="placement008")
    public static void inventory(GameTestHelper h) {
        for (String key : KEYS.lines().toList()) {
            var support = switch(key) {
                case "custom_lily_pad" -> Blocks.WATER.defaultBlockState();
                case "tendrils" -> base("mfqm:meat_wall");
                default -> Blocks.STONE.defaultBlockState();
            };
            run(h,key,support,false,false,0);
            run(h,key,support,true,false,0);
            run(h,key,support,false,true,0);
            if (key.startsWith("wax_wood"))
                for (int yaw=90;yaw<360;yaw+=90) run(h,key,support,false,false,yaw);
        }
        for (String id : new String[]{"minecraft:water","mfqm:bog","mfqm:stable_liquid_mire","mfqm:liquid_mire"}) {
            run(h,"custom_lily_pad",base(id),false,false,0);
            run(h,"custom_lily_pad",base(id).setValue(LiquidBlock.LEVEL,3),false,false,0);
        }
        run(h,"custom_lily_pad",Blocks.ICE.defaultBlockState(),false,false,0);
        for(String key:new String[]{"leaves_pile","tendrils","moor_grass"})
            for(String id:new String[]{"minecraft:dirt","minecraft:grass_block","minecraft:water","minecraft:air","mfqm:quicksand","mfqm:wet_peat","mfqm:mire","mfqm:morass","mfqm:swallowing_flesh"})
                run(h,key,base(id),false,false,0);
        h.succeed();
    }

    private static void run(GameTestHelper h,String key,BlockState support,boolean creative,boolean blocked,int yaw) {
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(5,3,5));
        var player=FakePlayerFactory.getMinecraft(level);
        player.moveTo(pos.getX()+(blocked?.02:.5),pos.getY()+1,pos.getZ()+.5,yaw,90);
        var chest=Blocks.CHEST.defaultBlockState();
        level.setBlock(pos,Blocks.AIR.defaultBlockState(),2);
        level.setBlock(pos.below(),support,2);
        if(blocked) level.setBlock(pos,chest,2);
        var entity=level.getBlockEntity(pos);
        var parts=key.split(":");
        var item=ForgeRegistries.ITEMS.getValue(new ResourceLocation("mfqm",parts[0]));
        var stack=new ItemStack(item);
        if(parts.length>1) stack.getOrCreateTagElement("BlockStateTag").putString("depth",parts[1]);
        var hand=InteractionHand.MAIN_HAND;
        player.setItemInHand(hand,stack);
        var mode=new ServerPlayerGameMode(player) {{
            setGameModeForPlayer(creative ? GameType.CREATIVE : GameType.SURVIVAL,null);
        }};
        var hit=new BlockHitResult(Vec3.atBottomCenterOf(pos),Direction.UP,pos.below(),false);
        if(key.contains("bucket") || key.equals("custom_lily_pad")) {
            var result=stack.use(level,player,hand);
            player.setItemInHand(hand,result.getObject());
        } else mode.useItemOn(player,level,stack,hand,hit);
        var state=level.getBlockState(pos);
        var after=player.getItemInHand(hand);
        var read=NbtUtils.readBlockState(level.holderLookup(Registries.BLOCK),NbtUtils.writeBlockState(state));
        var drops=Block.getDrops(state,level,pos,level.getBlockEntity(pos),player,ItemStack.EMPTY);
        var cut=Block.getDrops(state,level,pos,level.getBlockEntity(pos),player,new ItemStack(Items.SHEARS));
        h.assertTrue(read==state,"codec "+key);
        if(blocked) h.assertTrue(state==chest && entity==level.getBlockEntity(pos) && after.is(item),"chest "+key);
        if (creative) h.assertTrue(after.is(item),"creative "+key);
        if (!blocked && !creative && state.getBlock() instanceof SlabBlock) {
            boolean top=key.equals("blossom_slab");
            var shape=state.getCollisionShape(level,pos);
            h.assertTrue(shape.min(Direction.Axis.Y)==(top?.5:0) && shape.max(Direction.Axis.Y)==(top?1:.5),"slab "+key);
            player.setItemInHand(hand,new ItemStack(item));
            mode.useItemOn(player,level,player.getItemInHand(hand),hand,
                    new BlockHitResult(Vec3.atCenterOf(pos),top?Direction.DOWN:Direction.UP,pos,false));
            h.assertTrue(level.getBlockState(pos)==state,"merged "+key);
            level.setBlock(pos.above(),Blocks.AIR.defaultBlockState(),2);
        }
        level.setBlock(pos.below(),Blocks.AIR.defaultBlockState(),3);
        System.out.println("DEV008|"+key+"|"+support+"|"+creative+"|"+blocked+"|"+yaw+"|"+state+"|"+after+"|"+drops+"|"+cut+"|"+level.getBlockState(pos));
        player.getAbilities().instabuild=false;
        level.setBlock(pos,Blocks.AIR.defaultBlockState(),2);
    }

    @GameTest(template="pool_test", batch="placement008")
    public static void loose(GameTestHelper h) {
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(4,4,4));
        var player=FakePlayerFactory.getMinecraft(l);
        player.moveTo(p.getX()+.5,p.getY()+1,p.getZ()+.5,0,90);
        var hand=InteractionHand.MAIN_HAND;
        for (String key : KEYS.lines().filter(k->k.startsWith("sinking_rug") || k.startsWith("soft_gravel")
                || k.endsWith("sinking_concrete") || k.equals("quicksand") || k.equals("soft_quicksand")).toList()) {
            for (String scene : new String[]{"side","removed","stack","water","lava","waterFirst","lavaFirst"}) {
                for(boolean scheduled:new boolean[]{true,false}) {
                    l.setBlock(p,Blocks.AIR.defaultBlockState(),2);
                    l.setBlock(p.below(),scene.equals("side")?Blocks.AIR.defaultBlockState():Blocks.STONE.defaultBlockState(),2);
                    l.setBlock(p.west(),Blocks.STONE.defaultBlockState(),2);
                    l.setBlock(p.east(),Blocks.AIR.defaultBlockState(),2);
                    var item=ForgeRegistries.ITEMS.getValue(new ResourceLocation("mfqm",key));
                    player.setItemInHand(hand,new ItemStack(item));
                    var hit=new BlockHitResult(Vec3.atCenterOf(p).add(-.5,0,0),Direction.EAST,p.west(),false);
                    player.gameMode.useItemOn(player,l,player.getItemInHand(hand),hand,hit);
                    var placed=l.getBlockState(p);
                    h.assertTrue(!placed.isAir(),"side "+key);
                    if(scene.equals("stack")) l.setBlock(p.below(),placed,3);
                    else l.setBlock(p.below(),Blocks.AIR.defaultBlockState(),3);
                    boolean water=scene.startsWith("water");
                    if(water || scene.startsWith("lava")) l.setBlock(p.west(),(water?Blocks.WATER:Blocks.LAVA).defaultBlockState(),2);
                    if(scene.endsWith("First")) l.setBlock(p.east(),(water?Blocks.LAVA:Blocks.WATER).defaultBlockState(),2);
                    var rng=RandomSource.create(8);
                    for(int i=0;i<64 && l.getBlockState(p)==placed;i++) {
                        if(scheduled) placed.tick(l,p,rng); else placed.randomTick(l,p,rng);
                    }
                    var end=l.getBlockState(p);
                    var down=l.getBlockState(p.below());
                    System.out.println("ENV008|"+key+"|"+scene+"|"+scheduled+"|"+placed+"|"+end+"|"+down);
                    if(key.endsWith("concrete") || scene.equals("stack")) h.assertTrue(end==placed,"stable "+key);
                    else if(scene.startsWith("lava") && !key.startsWith("sinking_rug"))
                        h.assertTrue(end.is(key.equals("quicksand") ? base("mfqm:dry_quicksand").getBlock()
                                : key.equals("soft_quicksand") ? Blocks.SAND : Blocks.GRAVEL),"lava "+key);
                    else h.assertTrue(end.isAir() && down==placed,"shift "+key+" "+scene);
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="pool_test", batch="placement008")
    public static void attached(GameTestHelper h) {
        var l=h.getLevel();
        var pos=h.absolutePos(new BlockPos(5,3,5));
        var player=FakePlayerFactory.getMinecraft(l);
        player.moveTo(pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,0,90);
        var hand=InteractionHand.MAIN_HAND;
        for(String id:new String[]{"tendrils","leaves_pile","moor_grass","custom_lily_pad"}) {
            for(String support:new String[]{"minecraft:water","mfqm:bog","mfqm:liquid_mire","mfqm:stable_liquid_mire",
                    "mfqm:temp_vore","mfqm:temp_meat","mfqm:mire","mfqm:wet_peat","mfqm:meat_wall",
                    "mfqm:swallowing_flesh","mfqm:quicksand","minecraft:stone","minecraft:air","minecraft:dirt","minecraft:grass_block"}) {
                l.setBlock(pos,Blocks.AIR.defaultBlockState(),2);
                l.setBlock(pos.west(),Blocks.STONE.defaultBlockState(),2);
                l.setBlock(pos.below(),base(support),2);
                boolean legal=switch(id) {
                    case "tendrils" -> support.equals("mfqm:meat_wall") || support.equals("mfqm:swallowing_flesh");
                    case "custom_lily_pad" -> support.equals("minecraft:water") || support.equals("mfqm:bog")
                            || support.equals("mfqm:stable_liquid_mire");
                    default -> !support.startsWith("mfqm:temp_") && !support.equals("minecraft:air")
                            && !(id.equals("moor_grass") && (support.equals("mfqm:wet_peat") || support.equals("mfqm:mire")));
                };
                var target=base("mfqm:"+id);
                h.assertTrue(target.canSurvive(l,pos)==legal,"support "+id+" "+support);
                if(id.equals("custom_lily_pad")) continue;
                var stack=new ItemStack(target.getBlock());
                player.setItemInHand(hand,stack);
                var hit=new BlockHitResult(Vec3.atCenterOf(pos).add(-.5,0,0),Direction.EAST,pos.west(),false);
                player.gameMode.useItemOn(player,l,stack,hand,hit);
                h.assertTrue(l.getBlockState(pos).is(target.getBlock())==legal && stack.isEmpty()==legal,"side "+id+" "+support);
                l.setBlockAndUpdate(pos.below(),Blocks.AIR.defaultBlockState());
                h.assertTrue(l.getBlockState(pos).isAir(),"detach "+id+" "+support);
                System.out.println("SUPPORT008|"+id+"|"+support+"|"+legal);
            }
        }
        for(int n=0;n<=5;n++) {
            l.setBlock(pos.below(),base("mfqm:morass"),2);
            var stack=new ItemStack(base("mfqm:moor_grass").getBlock());
            stack.getOrCreateTagElement("BlockStateTag").putString("stage",String.valueOf(n));
            player.setItemInHand(hand,stack);
            player.gameMode.useItemOn(player,l,stack,hand,new BlockHitResult(Vec3.atBottomCenterOf(pos),Direction.UP,pos.below(),false));
            var state=l.getBlockState(pos);
            double y=state.getShape(l,pos).max(Direction.Axis.Y);
            h.assertTrue(Math.abs(y-(n<3?.8:.25))<1e-6,"grass outline");
            var drops=Block.getDrops(state,l,pos,null,player,new ItemStack(Items.SHEARS));
            h.assertTrue(drops.size()==1,"shears");
            if(n==4) {
                var rng=RandomSource.create(8);
                for(int i=0;i<100 && l.getBlockState(pos)==state;i++) state.randomTick(l,pos,rng);
                h.assertTrue(l.getBlockState(pos).getValue(LegacySupport.Grass.STAGE)==5,"ripening");
            }
            System.out.println("GRASS008|"+n+"|"+y+"|"+drops.get(0).getTag()+"|"+l.getBlockState(pos));
            l.setBlock(pos,Blocks.AIR.defaultBlockState(),2);
        }
        h.succeed();
    }
}
