package art.tiary.r2afixture;

import art.tiary.mfqm.physics.SinkingBlock;
import art.tiary.mfqm.registry.ModBlocks;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.gametest.*;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public class MaterialBoundaryTests {
    private static List<BlockState> solidMaterials() {
        var states = new ArrayList<BlockState>();
        for (var ref : ModBlocks.LEGACY.values())
            if (ref.get() instanceof SinkingBlock)
                states.addAll(ref.get().getStateDefinition().getPossibleStates());
        return states;
    }

    @GameTest(template="pool_test")
    public static void waterAndBucketOnEveryMaterialState(GameTestHelper h) {
        var l = h.getLevel();
        var pos = h.absolutePos(new BlockPos(4, 5, 4));
        var bad = new ArrayList<String>();
        for (var state : solidMaterials()) {
            for (var attack : List.of("side_source","side_flow","falling","bucket_twice")) {
                var src = attack.equals("falling") ? pos.above() : pos.west();
                for (var p : BlockPos.betweenClosed(pos.offset(-2,-1,-1),pos.offset(1,2,1)))
                    l.setBlock(p, Blocks.STONE.defaultBlockState(), 18);
                l.setBlock(pos, state, 18);
                // Placement rolls wet peat 0 -> 1..4 before water is applied.
                var placed = l.getBlockState(pos);
                if (state.is(art.tiary.mfqm.registry.ModBlocks.LEGACY.get("wet_peat").get())
                        && state.getValue((net.minecraft.world.level.block.state.properties.IntegerProperty)
                                state.getBlock().getStateDefinition().getProperty("stage"))==0)
                    h.assertTrue(placed.is(state.getBlock()) && placed!=state,"wet peat initialized");
                else h.assertTrue(placed==state,"unexpected placement change "+state);
                var box = new AABB(pos).inflate(.1);
                l.getEntitiesOfClass(ItemEntity.class,box).forEach(ItemEntity::discard);
                if (attack.equals("bucket_twice")) {
                    var bucket = (BucketItem)Items.WATER_BUCKET;
                    for (int i=0;i<2;i++) bucket.emptyContents(null, l, pos, null);
                } else {
                    var fluid = attack.equals("side_flow") ? Fluids.FLOWING_WATER.getFlowing(7,false) : Fluids.WATER.getSource(false);
                    if (attack.equals("side_flow"))
                        l.setBlock(src.west(), Blocks.WATER.defaultBlockState(),18);
                    l.setBlock(src, fluid.createLegacyBlock(),18);
                    l.getFluidState(src).tick(l,src);
                }
                var after = l.getBlockState(pos);
                int drops=l.getEntitiesOfClass(ItemEntity.class,box).stream().mapToInt(e->e.getItem().getCount()).sum();
                LogUtils.getLogger().info("P11_WATER mode={} before={} after={} drops={} pos={}",attack,placed,after,drops,pos);
                if (after!=placed || drops!=0) bad.add(attack+" "+state);
            }
        }
        h.assertTrue(bad.isEmpty(),"water replaced "+bad.size()+" states/attacks "+bad.stream().limit(3).toList());
        h.succeed();
    }

    @GameTest(template="pool_test")
    public static void adjacentReactionsAndChunkEdge(GameTestHelper h) {
        var l=h.getLevel();
        var origin=h.absolutePos(new BlockPos(4,5,4));
        var dst=new BlockPos((origin.getX()+15)&~15, origin.getY(),origin.getZ());
        var src=dst.west();
        for(var p:BlockPos.betweenClosed(dst.offset(-2,-1,-1),dst.offset(1,2,1)))
            l.setBlock(p,Blocks.STONE.defaultBlockState(),18);
        var mud=ModBlocks.MUD.get().defaultBlockState().setValue(art.tiary.mfqm.physics.MudBlock.DEPTH,3);
        l.setBlock(dst,mud,18);
        l.setBlock(src,Blocks.AIR.defaultBlockState(),18);
        var hit=new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(dst),
                Direction.WEST,dst,false);
        var bucket=(BucketItem) Items.WATER_BUCKET;
        for(int n=0;n<2;n++) {
            h.assertTrue(bucket.emptyContents(null,l,dst,hit),"bucket should place water against west face");
            l.getFluidState(src).tick(l,src);
            h.assertTrue(l.getBlockState(dst)==mud && l.getFluidState(src).isSource(),"edge bucket changed mud");
        }
        l.setBlock(dst,Blocks.BARREL.defaultBlockState(),18);
        var barrel=(net.minecraft.world.level.block.entity.BarrelBlockEntity)l.getBlockEntity(dst);
        barrel.setItem(0,new net.minecraft.world.item.ItemStack(Items.DIAMOND,7));
        var saved=barrel.saveWithFullMetadata();
        l.getFluidState(src).tick(l,src);
        h.assertTrue(l.getBlockEntity(dst)==barrel && saved.equals(barrel.saveWithFullMetadata()),"barrel NBT changed");
        for(var block:List.of(ModBlocks.QUICKSAND.get(),ModBlocks.SOFT_QUICKSAND.get())) {
            for(var neighbor:List.of(Blocks.WATER,Blocks.LAVA,ModBlocks.LEGACY.get("bog").get())) {
                l.setBlock(src,neighbor.defaultBlockState(),18);
                var state=block.defaultBlockState();
                l.setBlock(dst,state,18);
                state.randomTick(l,dst,net.minecraft.util.RandomSource.create(17));
                var wanted=neighbor==Blocks.LAVA?(block==ModBlocks.QUICKSAND.get()
                        ?ModBlocks.LEGACY.get("dry_quicksand").get():Blocks.SAND):block;
                LogUtils.getLogger().info("P11_REACTION material={} neighbor={} after={}",state,neighbor,l.getBlockState(dst));
                h.assertTrue(l.getBlockState(dst).is(wanted),"adjacent reaction "+state+" "+neighbor);
            }
        }
        h.succeed();
    }

    private record Room(BlockPos sample, BlockState state, int layers) {}
    private static void buildRoom(ServerLevel level, Room room) {
        var c=room.sample;
        // Glass in the measurement cell supports sand. It transmits both light channels.
        for (var p : BlockPos.betweenClosed(c.offset(-1,-1,-1),c.offset(room.layers+1,room.layers,1)))
            level.setBlock(p,Blocks.STONE.defaultBlockState(),18);
        level.setBlock(c,Blocks.GLASS.defaultBlockState(),18);
        for(int n=1;n<=room.layers;n++) {
            level.setBlock(c.above(n),room.state,18);
            level.setBlock(c.east(n),room.state,18);
            // A temporary hole needs its host. Keep the original sky and lamp paths open.
            boolean plant=room.state.is(ModBlocks.LEGACY.get("temp_vore").get());
            if(plant || room.state.is(ModBlocks.LEGACY.get("temp_meat").get())) {
                var wall=ModBlocks.LEGACY.get(plant?"blossom":"meat_wall").get();
                var variant=(net.minecraft.world.level.block.state.properties.IntegerProperty)wall.getStateDefinition().getProperty("variant");
                var host=wall.defaultBlockState().setValue(variant,6);
                level.setBlock(c.above(n).south(),host,18);
                level.setBlock(c.east(n).south(),host,18);
            }
        }
        level.setBlock(c.east(room.layers+1),Blocks.SEA_LANTERN.defaultBlockState(),18);
    }

    @GameTest(template="pool_test",timeoutTicks=260)
    public static void sealedRoofAndWall(GameTestHelper h) {
        var l=h.getLevel();
        var anchor=h.absolutePos(new BlockPos(2,2,2)).atY(240);
        var rooms=new ArrayList<Room>();
        var states=solidMaterials();
        states.addAll(List.of(Blocks.AIR.defaultBlockState(),Blocks.STONE.defaultBlockState(),Blocks.SAND.defaultBlockState()));
        for (var state:states) for(int layers=1;layers<=2;layers++) {
            int n=rooms.size();
            var room=new Room(anchor.offset(6*(n%12),0,4*(n/12)),state,layers);
            rooms.add(room);
            buildRoom(l,room);
        }
        h.runAfterDelay(100,()->{
            var failures=new ArrayList<String>();
            for (var room:rooms) {
                var p=room.sample;
                int sky=l.getBrightness(LightLayer.SKY,p), emitted=l.getBrightness(LightLayer.BLOCK,p);
                int opacity=room.state.getLightBlock(l,p.above());
                LogUtils.getLogger().info("P11_LIGHT state={} layers={} opacity={} skyDown={} sky={} block={} roof={} wall={}",
                    room.state,room.layers,opacity,room.state.propagatesSkylightDown(l,p.above()),sky,emitted,l.getBlockState(p.above()),l.getBlockState(p.east()));
                var id=net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(room.state.getBlock()).getPath();
                int expectedOpacity=switch(id) {
                    case "air","wax","corrupted_sand","temp_meat","tangle_root_moss" -> 0;
                    case "dense_webbing","soft_quicksand" -> 3;
                    case "temp_vore" -> 4;
                    default -> 15;
                };
                int expectedSky=expectedOpacity==0?15:Math.max(0,14-room.layers*expectedOpacity);
                int expectedBlock=Math.max(0,14-room.layers*Math.max(1,expectedOpacity));
                if(opacity!=expectedOpacity || sky!=expectedSky || emitted!=expectedBlock)
                    failures.add(room.state+"/"+room.layers+"="+sky+","+emitted);
            }
            for (var room:rooms) for(var p:BlockPos.betweenClosed(room.sample.offset(-1,-1,-1),room.sample.offset(room.layers+1,room.layers,1)))
                l.setBlock(p,Blocks.AIR.defaultBlockState(),18);
            h.assertTrue(failures.isEmpty(),"sealed room "+failures);
            h.succeed();
        });
    }
}
