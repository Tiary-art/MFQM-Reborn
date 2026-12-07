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
public final class MoorSurfaceGameTests {
    @GameTest(template = "pool_test", timeoutTicks = 80)
    public static void moorScheduledMaturity(GameTestHelper h) {
        var pos = new BlockPos(5, 3, 5);
        h.setBlock(pos.below(), Blocks.BARREL);
        h.setBlock(pos, ModBlocks.LEGACY.get("moor").get());
        h.runAfterDelay(16, () -> {
            var after = h.getBlockState(pos);
            h.assertTrue(after.is(ModBlocks.LEGACY.get("morass").get()) && after.getValue(MoorBlocks.GRASS) < 9,
                    "uncovered Moor matures into a grass surface");
            h.assertBlockPresent(Blocks.BARREL, pos.below());
            h.succeed();
        });
    }

    @GameTest(template = "pool_test")
    public static void ruptureAndNeighborLimits(GameTestHelper h) {
        var level = h.getLevel();
        var ref = h.absolutePos(new BlockPos(8, 2, 8));
        var pos = new BlockPos((ref.getX() >> 4) * 16, ref.getY(), ref.getZ());
        var block = (MoorBlocks.Morass) ModBlocks.LEGACY.get("morass").get();
        var grass = block.defaultBlockState().setValue(MoorBlocks.GRASS, 7);
        var random = RandomSource.create(0);
        var pig = EntityType.PIG.create(level);
        pig.setPos(pos.getX() + .5, pos.getY() + .1, pos.getZ() + .5);
        pig.setDeltaMovement(0, -.5, 0);
        level.setBlock(pos, grass, 2);
        var neighbor = pos.west();
        level.setBlock(neighbor, grass, 2);
        var outside = pos.west(2);
        level.setBlock(outside, grass, 2);
        level.setBlock(pos.north(), Blocks.AIR.defaultBlockState(), 2);
        h.assertTrue(Math.abs(grass.getCollisionShape(level, pos).max(net.minecraft.core.Direction.Axis.Y) - .51) < 1e-6,
                "intact open edge supports feet");
        h.assertTrue(block.definition(grass).retention() < block.definition(block.defaultBlockState()).retention()
                && block.definition(grass).depthOffset() == .15, "stage-dependent drag and depth");
        // Pick a reproducible first cardinal draw of zero (the only eligible neighbor is west).
        long seed = 0;
        while (RandomSource.create(seed).nextInt(4) != 0) seed++;
        random.setSeed(seed);
        MoorSurface.contact(level, pos, grass, pig, random);
        var broken = level.getBlockState(pos);
        h.assertTrue(broken.getValue(MoorBlocks.GRASS) == 9 && broken.getCollisionShape(level, pos).isEmpty(), "first rupture");
        // The surrounding template can contain other materials, none are eligible for propagation.
        h.assertTrue(level.getBlockState(neighbor).getValue(MoorBlocks.GRASS) == 9
                && level.getBlockState(outside) == grass, "one-ring propagation across chunk boundary");
        MoorSurface.contact(level, pos, broken, pig, random);
        h.assertTrue(level.getBlockState(pos) == broken, "one mutation per cell per tick");
        h.runAfterDelay(2, () -> {
            MoorSurface.contact(level, pos, broken, pig, random);
            var terminal = level.getBlockState(pos);
            h.assertTrue(terminal.is(ModBlocks.LEGACY.get("mire").get()) && terminal.getValue(MoorBlocks.RUPTURED), "Mire10");
            var lookup = level.holderLookup(net.minecraft.core.registries.Registries.BLOCK);
            for (var state : java.util.List.of(grass, broken, terminal)) {
                h.assertTrue(NbtUtils.readBlockState(lookup, NbtUtils.writeBlockState(state)) == state,
                        "world-state codec round trip " + state);
            }
            h.succeed();
        });
    }
    private MoorSurfaceGameTests() {}
}
