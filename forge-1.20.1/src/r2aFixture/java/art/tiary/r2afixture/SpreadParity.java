package art.tiary.r2afixture;

import art.tiary.mfqm.content.LegacyFluids;
import art.tiary.mfqm.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public final class SpreadParity {
    private enum Rule { STRUCTURE, WASH, WATERLOGGABLE, CHANNEL, PROTECT, VETO, WATER_CONTROL }
    private record Target(BlockState state, Rule rule) {
        Target(Block block, Rule rule) { this(block.defaultBlockState(),rule); }
    }

    @GameTest(template="pool_test")
    public static void compareRealWaterAndMaterialSpreads(GameTestHelper h) {
        var dst=h.absolutePos(new BlockPos(6,5,6));
        var targets=List.of(
                new Target(Blocks.STONE,Rule.STRUCTURE),new Target(Blocks.DIRT_PATH,Rule.STRUCTURE),
                new Target(Blocks.OAK_FENCE,Rule.WATERLOGGABLE),new Target(Blocks.STONE_SLAB,Rule.WATERLOGGABLE),
                new Target(Blocks.OAK_STAIRS,Rule.WATERLOGGABLE),
                new Target(Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.WATERLOGGED,true),Rule.WATERLOGGABLE),
                new Target(Blocks.REDSTONE_WIRE,Rule.WASH),new Target(Blocks.TORCH,Rule.WASH),
                new Target(Blocks.DANDELION,Rule.WASH),new Target(Blocks.OAK_SAPLING,Rule.WASH),
                new Target(Blocks.REPEATER,Rule.WATER_CONTROL),new Target(Blocks.COMPARATOR,Rule.PROTECT),
                new Target(Blocks.RAIL,Rule.WATER_CONTROL),new Target(Blocks.STONE_BUTTON,Rule.WATER_CONTROL),
                new Target(Blocks.STONE_PRESSURE_PLATE,Rule.WATER_CONTROL),new Target(Blocks.RED_CARPET,Rule.WATER_CONTROL),
                new Target(Blocks.LADDER,Rule.WATER_CONTROL),
                new Target(Fixture.DEVICE.get().defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING,Direction.WEST),Rule.WATER_CONTROL),new Target(Fixture.WIRE.get(),Rule.WASH),
                new Target(Fixture.FRAME.get(),Rule.WATERLOGGABLE),new Target(Fixture.PART.get(),Rule.PROTECT),
                new Target(Fixture.MACHINE.get(),Rule.PROTECT),new Target(ModBlocks.QUICKSAND.get(),Rule.PROTECT),
                new Target(ModBlocks.MUD.get(),Rule.PROTECT),new Target(Fixture.CHANNEL.get(),Rule.CHANNEL),
                new Target(Blocks.TORCH,Rule.VETO));
        for(var direction:List.of(Direction.EAST,Direction.DOWN)) {
            for(var target:targets) {
                var water=run(h,dst,direction,target,Fluids.WATER);
                for(var f:LegacyFluids.ALL.values()) {
                    var material=run(h,dst,direction,target,f.source().get());
                    if(target.rule==Rule.WATER_CONTROL) h.assertTrue(water.equals(material),"vanilla water comparison "+target+" "+direction);
                }
            }
        }
        h.succeed();
    }

    private record Outcome(boolean washed, int drops) {}

    private static Outcome run(GameTestHelper h,BlockPos dst,Direction direction,Target target,FlowingFluid liquid) {
        var level=h.getLevel();
        var src=dst.relative(direction.getOpposite());
        // One outlet, solid support for wire/torch, soil for the flower. No command places fluid at dst.
        for(var p:BlockPos.betweenClosed(dst.offset(-2,-1,-1),dst.offset(1,2,1)))
            level.setBlock(p,Blocks.STONE.defaultBlockState(),2);
        level.setBlock(dst.below(),Blocks.DIRT.defaultBlockState(),2);
        level.setBlock(dst,target.state,2);
        boolean sinky=liquid==LegacyFluids.ALL.get("sinky_liquid").source().get();
        if(sinky && direction==Direction.EAST) level.setBlock(src.below(),Blocks.GLASS.defaultBlockState(),18);
        level.setBlock(src,liquid.getSource(false).createLegacyBlock(),2);
        var box=new AABB(dst).inflate(.5);
        level.getEntitiesOfClass(ItemEntity.class,box).forEach(ItemEntity::discard);
        var machine=level.getBlockEntity(dst);
        CompoundTag before;
        if(machine instanceof Fixture.Memory memory) {
            memory.marker=0x12345678;
        }
        before=machine==null?null:machine.saveWithFullMetadata();
        boolean water=liquid==Fluids.WATER;
        int denials=Fixture.denials;
        if(target.rule==Rule.VETO && !water) Fixture.denied=dst;
        try {
            for(int i=0;i<100;i++) level.getFluidState(src).tick(level,src);
        } finally { Fixture.denied=null; }
        var after=level.getBlockState(dst);
        var drops=level.getEntitiesOfClass(ItemEntity.class,box);
        int count=drops.stream().mapToInt(e->e.getItem().getCount()).sum();
        var name=ForgeRegistries.FLUIDS.getKey(liquid)+" "+direction+" "+target.state;
        switch(target.rule) {
            case WASH, VETO -> {
                if(!water && target.rule==Rule.VETO) {
                    h.assertTrue(after==target.state && count==0 && Fixture.denials>denials,"veto "+name);
                } else {
                    h.assertTrue(liquid.isSame(after.getFluidState().getType()) && !after.is(target.state.getBlock()),"wash "+name);
                    var expected=target.state.is(Blocks.REDSTONE_WIRE) || target.state.is(Fixture.WIRE.get()) ? Items.REDSTONE : target.state.getBlock().asItem();
                    h.assertTrue(count==1 && drops.get(0).getItem().is(expected),"single drop "+name+" "+count);
                }
            }
            case WATERLOGGABLE -> {
                h.assertTrue(after.is(target.state.getBlock()) && count==0,"structure "+name);
                if(!water) h.assertTrue(after==target.state,"wrong waterlogging "+name);
            }
            case WATER_CONTROL -> { /* Compared with the water run for this block and direction. */ }
            case STRUCTURE -> {
                boolean rock=sinky && direction==Direction.DOWN && target.state.is(Blocks.STONE);
                h.assertTrue((rock?after.is(ModBlocks.LEGACY.get("tar").get()):after==target.state) && count==0,"structure "+name);
            }
            case CHANNEL -> h.assertTrue(after.is(Fixture.CHANNEL.get()) && after.getValue(BlockStateProperties.POWERED) && count==0,"callback "+name);
            case PROTECT -> {
                boolean mud=sinky && direction==Direction.DOWN && target.state.is(ModBlocks.MUD.get());
                if(!water) h.assertTrue((mud?after==target.state.setValue(art.tiary.mfqm.physics.MudBlock.DEPTH,3):after==target.state) && count==0 && (before==null ||
                        (level.getBlockEntity(dst)==machine && before.equals(machine.saveWithFullMetadata()))),"protected "+name);
            }
        }
        com.mojang.logging.LogUtils.getLogger().info("SPREAD_COMPARE fluid={} direction={} rule={} before={} after={} drops={} machine_marker_preserved={}",
                ForgeRegistries.FLUIDS.getKey(liquid),direction,target.rule,target.state,after,count,
                before==null ? "n/a" : (level.getBlockEntity(dst)==machine && before.equals(machine.saveWithFullMetadata())));
        return new Outcome(!after.is(target.state.getBlock()),count);
    }
}
