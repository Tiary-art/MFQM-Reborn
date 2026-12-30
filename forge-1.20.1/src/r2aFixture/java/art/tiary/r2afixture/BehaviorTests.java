package art.tiary.r2afixture;

import art.tiary.mfqm.content.*;
import art.tiary.mfqm.registry.*;
import com.google.gson.JsonParser;
import java.io.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public final class BehaviorTests {
    static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

    @GameTest(template="pool_test")
    public static void placeAndHarvest(GameTestHelper h) throws Exception {
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(4,4,4));
        var player=FakePlayerFactory.getMinecraft(level);
        player.moveTo(pos.getX()+3,pos.getY()+1,pos.getZ()+3,0,0);
        var pick=new ItemStack(Items.DIAMOND_PICKAXE);
        pick.enchant(Enchantments.SILK_TOUCH,1);
        int count=0;
        try(var in=new InputStreamReader(LegacyCatalog.class.getResourceAsStream("/data/mfqm/r1_content.json"),java.nio.charset.StandardCharsets.UTF_8)) {
            for (var elem:JsonParser.parseReader(in).getAsJsonArray()) {
                var row=elem.getAsJsonObject();
                if (!row.get("mode").getAsString().equals("sample") || !row.get("owner").getAsString().startsWith("Block")) continue;
                String id=row.get("id").getAsString();
                var spec=LegacyCatalog.ALL.stream().filter(s->s.legacyId().equals(row.get("legacy").getAsString())).findFirst().orElseThrow();
                var block=ModBlocks.LEGACY.get(spec.id()).get();
                var item=ForgeRegistries.ITEMS.getValue(new ResourceLocation("mfqm",id));
                int damage=row.get("damage").getAsInt();
                for (int facing=0; facing<(spec.id().equals("wax_wood")?4:1);facing++) {
                    level.setBlock(pos,Blocks.AIR.defaultBlockState(),2);
                    level.setBlock(pos.below(),Blocks.STONE.defaultBlockState(),2);
                    player.setYRot(facing*90);
                    var stack=new ItemStack(item,2);
                    player.setItemInHand(InteractionHand.MAIN_HAND,stack);
                    var hit=new BlockHitResult(Vec3.atBottomCenterOf(pos),Direction.UP,pos.below(),false);
                    var result=stack.useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hit));
                    var state=level.getBlockState(pos);
                    int value=spec.id().equals("brown_clay")?1:damage;
                    if(spec.id().equals("wax_wood")) value+=(facing+2)%4;
                    h.assertTrue(result.consumesAction() && state.is(block) && stack.getCount()==1,"real placement "+id+" "+result+" "+state);
                    var tag=NbtUtils.writeBlockState(state);
                    h.assertTrue(tag.getCompound("Properties").getString("variant").equals(Integer.toString(value)),id+" "+tag);
                    if(spec.id().equals("blossom_slab")) h.assertTrue(state.getValue(SlabBlock.TYPE)==SlabType.BOTTOM,"slab "+id);
                    h.assertTrue(NbtUtils.readBlockState(level.holderLookup(Registries.BLOCK),tag)==state,"decode "+id);
                    var silk=Block.getDrops(state,level,pos,null,player,pick);
                    var normal=Block.getDrops(state,level,pos,null,player,ItemStack.EMPTY);
                    Item expected=item;
                    if (spec.id().equals("honeycomb") || id.equals("meat_wall_10")) expected=block.asItem();
                    if (id.equals("blossom_11")) h.assertTrue(silk.isEmpty(),"silk exception "+id);
                    else h.assertTrue(silk.size()==1 && silk.get(0).is(expected) && silk.get(0).getCount()==1,"silk "+id+" "+silk);
                    h.assertTrue(level.destroyBlock(pos,false),"break "+id);
                    LOG.info("R2A_PLACE {} state={} normal={} silk={}",id,tag,normal,silk);
                }
                count++;
            }
        }
        h.assertTrue(count==55,"sample denominator "+count);
        h.succeed();
    }

    static InteractionResultHolder<ItemStack> pour(ServerLevel level, BlockPos target, ItemStack stack, boolean creative) {
        var player=FakePlayerFactory.getMinecraft(level);
        player.moveTo(target.getX()+0.5,target.getY()+1.05,target.getZ()+0.5,0,90);
        player.setXRot(90);
        player.setYRot(0);
        player.getAbilities().instabuild=creative;
        player.setItemInHand(InteractionHand.MAIN_HAND,stack);
        try { return stack.use(level,player,InteractionHand.MAIN_HAND); }
        finally { player.getAbilities().instabuild=false; }
    }

    @GameTest(template="pool_test")
    public static void solidBuckets(GameTestHelper h) {
        var level=h.getLevel();
        var target=h.absolutePos(new BlockPos(6,5,6));
        level.setBlock(target.below(),Blocks.STONE.defaultBlockState(),2);
        for (String id:java.util.List.of("bucket_of_sand","mineral_clay_bucket","brown_clay_bucket")) {
            level.setBlock(target,Blocks.AIR.defaultBlockState(),2);
            var stack=ReleaseScenario.item(id);
            var result=pour(level,target,stack,false);
            var state=level.getBlockState(target);
            var expected=id.equals("bucket_of_sand")?Blocks.SAND:ModBlocks.LEGACY.get("brown_clay").get();
            h.assertTrue(result.getObject().is(Items.BUCKET) && state.is(expected),"solid bucket "+id+" "+state);
            if(expected!=Blocks.SAND) h.assertTrue(NbtUtils.writeBlockState(state).getCompound("Properties")
                    .getString("variant").equals(id.equals("mineral_clay_bucket")?"1":"0"),"clay identity "+id);
            LOG.info("R2A_SOLID_BUCKET {} placed={} survivalReturned=empty_bucket",id,state);
        }
        h.succeed();
    }

    @GameTest(template="pool_test")
    public static void protectAndRefill(GameTestHelper h) {
        var level=h.getLevel();
        var src=h.absolutePos(new BlockPos(6,4,6));
        var dst=src.east();
        for (var p:BlockPos.betweenClosed(src.offset(-2,-1,-2),src.offset(3,2,2)))
            level.setBlock(p,Blocks.STONE.defaultBlockState(),2);
        for (var p:BlockPos.betweenClosed(dst.above(),dst.above(4))) level.setBlock(p,Blocks.AIR.defaultBlockState(),2);
        BlockState[] protectedStates={
            Blocks.WATER.defaultBlockState(),Blocks.LAVA.defaultBlockState(),
            Blocks.OAK_SLAB.defaultBlockState().setValue(SlabBlock.WATERLOGGED,true),Blocks.STONE.defaultBlockState(),
            Fixture.PART.get().defaultBlockState(),Fixture.MACHINE.get().defaultBlockState(),
            Blocks.DIRT_PATH.defaultBlockState()};
        int families=0;
        for(var family:LegacyFluids.ALL.values()) {
            var source=family.source().get().getSource(false);
            var bucket=family.bucket().get();
            for (int y:new int[]{level.getMinBuildHeight()-1,level.getMaxBuildHeight()}) {
                h.assertTrue(!SafeMaterialFluid.available(level,new BlockPos(dst.getX(),y,dst.getZ()),source.getType()),"height");
            }
            var unloaded=dst.offset(160000,0,0);
            h.assertTrue(!level.hasChunkAt(unloaded) && !SafeMaterialFluid.available(level,unloaded,source.getType())
                    && !level.hasChunkAt(unloaded),"unloaded chunk");
            String id=family.spec().id();
            // Use an inert bed for transport so Sinky cannot consume its test source.
            level.setBlock(src.below(),(id.equals("sinky_liquid")?Blocks.GLASS:Blocks.STONE).defaultBlockState(),18);
            var foreign=LegacyFluids.ALL.get(id.equals("bog")?"tar":"bog").source().get().defaultFluidState().createLegacyBlock();
            for(var target:java.util.stream.Stream.concat(java.util.Arrays.stream(protectedStates),java.util.stream.Stream.of(foreign)).toList()) {
                level.setBlock(dst,target,2);
                // Each target gets a fresh source. Water, lava or enclosure may transform the previous one.
                level.setBlock(src,source.createLegacyBlock(),2);
                var be=level.getBlockEntity(dst);
                if (be instanceof Fixture.Memory memory) memory.marker=0xabcdef;
                var tag=be==null?null:be.saveWithFullMetadata();
                for(int i=0;i<100;i++) source.tick(level,src);
                boolean rock=target.is(Blocks.LAVA) && java.util.Set.of("sinking_slime","tar","mucus").contains(id);
                h.assertTrue(rock?level.getBlockState(dst).is(Blocks.OBSIDIAN):level.getBlockState(dst)==target,"changed "+id+" "+target);
                h.assertTrue(tag==null || tag.equals(level.getBlockEntity(dst).saveWithFullMetadata()),"lost NBT "+id);
                h.assertTrue(!((MaterialBucket)bucket).emptyContents(null,level,dst,null,new ItemStack(bucket)),"bucket displaced "+target);
                h.assertTrue(level.getEntitiesOfClass(ItemEntity.class,new AABB(dst).inflate(.49)).isEmpty(),"drop "+id);
            }
            level.setBlock(dst,Blocks.AIR.defaultBlockState(),2);
            level.setBlock(src,source.createLegacyBlock(),2);
            Fixture.denied=dst;
            try {
                int before=Fixture.denials;
                h.assertTrue(level.getFluidState(src)==source,"live source state "+level.getFluidState(src)+" expected "+source);
                source.tick(level,src);
                h.assertTrue(level.isEmptyBlock(dst) && Fixture.denials>before,"denied natural "+id);
                h.assertTrue(!pour(level,dst,new ItemStack(bucket),false).getResult().consumesAction() && level.isEmptyBlock(dst),"denied bucket "+id);
            } finally { Fixture.denied=null; }
            source.tick(level,src);
            h.assertTrue(source.getType().isSame(level.getFluidState(dst).getType()) && !level.getFluidState(dst).isSource(),"real horizontal spread "+id);
            var fill=pour(level,dst,new ItemStack(bucket),false);
            h.assertTrue(fill.getResult().consumesAction() && fill.getObject().is(Items.BUCKET) && level.getFluidState(dst).isSource(),"upgrade "+id+" "+fill.getResult());
            var repeat=pour(level,dst,new ItemStack(bucket),false);
            h.assertTrue(!repeat.getResult().consumesAction() && repeat.getObject().is(bucket) && level.getFluidState(dst).isSource(),"duplicate "+id);
            var collected=pour(level,dst,new ItemStack(Items.BUCKET),false);
            h.assertTrue(collected.getObject().is(bucket) && level.isEmptyBlock(dst),"collect "+id);
            var creative=pour(level,dst,new ItemStack(bucket),true);
            h.assertTrue(creative.getResult().consumesAction() && creative.getObject().is(bucket) && level.getFluidState(dst).isSource(),"creative refill "+id);
            LOG.info("R2A_FLUID {} targets={} ticksPerTarget=100 stateNBT=unchanged drops=0 veto=pass naturalSpread=pass upgrade=pass sourceRepeat=pass pickup=pass creative=pass",id,protectedStates.length+1);
            families++;
        }
        h.assertTrue(families==13,"fluid denominator");
        h.succeed();
    }
}
