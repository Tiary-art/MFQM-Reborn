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
                LogUtils.getLogger().info("P11_WATER mode={} before={} after={} drops={} pos={}",attack,state,after,drops,pos);
                if (after!=state || drops!=0) bad.add(attack+" "+state);
            }
        }
        h.assertTrue(bad.isEmpty(),"water replaced "+bad.size()+" states/attacks "+bad.stream().limit(3).toList());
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
                if ((room.state.is(Blocks.AIR) && (sky!=15 || emitted<12))
                    || (room.state.is(Blocks.SAND) || room.state.is(Blocks.STONE) || room.state.is(ModBlocks.MUD.get()) || room.state.is(ModBlocks.QUICKSAND.get())) && (sky!=0 || emitted!=0))
                    failures.add(room.state+"/"+room.layers+"="+sky+","+emitted);
            }
            for (var room:rooms) for(var p:BlockPos.betweenClosed(room.sample.offset(-1,-1,-1),room.sample.offset(room.layers+1,room.layers,1)))
                l.setBlock(p,Blocks.AIR.defaultBlockState(),18);
            h.assertTrue(failures.isEmpty(),"sealed room "+failures);
            h.succeed();
        });
    }
}
