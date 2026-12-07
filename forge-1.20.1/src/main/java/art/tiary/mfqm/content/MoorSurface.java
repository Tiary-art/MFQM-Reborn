package art.tiary.mfqm.content;

import art.tiary.mfqm.registry.ModBlocks;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only the loaded, server-owned Moor/Morass surface cells participate. No recursive neighbor calls. */
final class MoorSurface {
    private record Writes(long tick, Set<Long> positions) {}
    private static final Map<ServerLevel, Writes> writes = new WeakHashMap<>();

    private static boolean available(ServerLevel level, BlockPos pos) {
        return !level.isOutsideBuildHeight(pos) && level.getWorldBorder().isWithinBounds(pos) && level.hasChunkAt(pos);
    }

    private static boolean replace(ServerLevel level, BlockPos from, BlockPos pos, BlockState old, BlockState next) {
        if (!available(level, pos) || level.getBlockState(pos) != old || level.getBlockEntity(pos) != null) return false;
        long time = level.getGameTime();
        var frame = writes.compute(level, (world, prev) ->
                prev != null && prev.tick() == time ? prev : new Writes(time, new HashSet<>()));
        if (!frame.positions().add(pos.asLong())) return false;
        return SafeMaterialFluid.authorized(level, from, pos, next) && level.getBlockState(pos) == old
                && level.getBlockEntity(pos) == null && level.setBlockAndUpdate(pos, next);
    }

    static void mature(ServerLevel level, BlockPos pos, BlockState old, RandomSource random) {
        if (!available(level, pos.above())) return;
        var above = level.getBlockState(pos.above());
        var morass = ModBlocks.LEGACY.get("morass").get();
        if (above.is(old.getBlock()) || above.is(morass) || above.is(ModBlocks.LEGACY.get("mire").get())) {
            replace(level, pos, pos, old, mire());
            return;
        }
        int difficulty = 10;
        // The old seven iterations keep the last (south) coordinate on the last three passes.
        for (var neighbor : new BlockPos[]{pos.west(), pos.east(), pos.north(), pos.south()}) {
            if (!available(level, neighbor)) continue;
            var state = level.getBlockState(neighbor);
            if (state.is(morass)) difficulty = Math.max(1, difficulty -
                    (neighbor.equals(pos.south()) ? 4 : 1) * state.getValue(MoorBlocks.GRASS));
        }
        int variant;
        if (random.nextInt(5 * difficulty) == 0) variant = 7 + random.nextInt(2);
        else if (random.nextInt(3 * difficulty) == 0) variant = 3 + random.nextInt(4);
        else if (random.nextInt(2 * difficulty) == 0) variant = 2;
        else variant = random.nextInt(3 * difficulty) == 0 ? 0 : 1;
        replace(level, pos, pos, old, morass.defaultBlockState().setValue(MoorBlocks.GRASS, variant));
    }

    private static BlockState mire() {
        return ModBlocks.LEGACY.get("mire").get().defaultBlockState().setValue(MoorBlocks.RUPTURED, true);
    }

    static void contact(ServerLevel level, BlockPos pos, BlockState state, LivingEntity entity, RandomSource random) {
        int stage = state.getValue(MoorBlocks.GRASS);
        if (stage == 0) return;
        long tick = level.getGameTime();
        double dx = entity.getX() - entity.xo, dz = entity.getZ() - entity.zo;
        boolean moving = Math.abs(dx) > .0015 || Math.abs(dz) > .0015 || entity.yRotO != entity.getYRot();
        int interval = (int) (Math.max(16, 32 / (1 + 10 * Math.hypot(dx, dz))) / 2);
        boolean jump = entity.getY() - entity.yo > .2;
        boolean splash = entity.getDeltaMovement().y < -.1 / Math.max(1, (1 + stage / 3) / 2.0);
        if (!(tick % 128 == 0 || moving && tick % interval == 0 || jump && tick % 8 == 0 || splash)) return;
        boolean submerged = entity.getY() - pos.getY() + .5 < .9 || stage > 6;
        if (!submerged && !(stage > 4 && random.nextInt(20 - stage) == 0)) return;
        if (!advance(level, pos, pos, state) || stage == 9) return;
        for (int z = -1; z <= 1; z++) for (int x = -1; x <= 1; x++) {
            if (x == 0 && z == 0) continue;
            var neighbor = pos.offset(x, 0, z);
            if (!available(level, neighbor)) continue;
            var other = level.getBlockState(neighbor);
            if (other.is(state.getBlock()) && random.nextInt(x == 0 || z == 0 ? 4 : 6) == 0)
                advance(level, pos, neighbor, other);
        }
    }

    private static boolean advance(ServerLevel level, BlockPos from, BlockPos pos, BlockState old) {
        return replace(level, from, pos, old, old.getValue(MoorBlocks.GRASS) < 9
                ? old.setValue(MoorBlocks.GRASS, 9) : mire());
    }
    private MoorSurface() {}
}
