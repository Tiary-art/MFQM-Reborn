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

    static boolean trigger(long time, int stage, double feet, double dx, double dy, double dz,
                           double vy, boolean rotating, RandomSource random) {
        if (stage == 0) return false;
        boolean moving = rotating || Math.abs(dx) > .0015 || Math.abs(dz) > .0015;
        double interval = Math.max(Math.min(32 / (1 + Math.sqrt(dx*dx + dz*dz)*10), 32), 16);
        boolean splash = vy < -.1 / Math.max(1f, (1 + stage / 3) / 2f);
        if (!(time % 128 == 0 || moving && time % (int)Math.floor(interval / 2) == 0
                || dy > .2 && time % 8 == 0 || splash)) return false;
        return feet + .5 < .9 || stage > 6 || stage > 4 && random.nextInt(20-stage) == 0;
    }

    static void originalContact(ServerLevel level, BlockPos pos, BlockState state, LivingEntity e, RandomSource random) {
        int stage = state.getValue(MoorBlocks.GRASS);
        if (level.getBlockState(pos) != state || !trigger(level.getGameTime(), stage,
                e.getY()-pos.getY(), e.getX()-e.xo, e.getY()-e.yo, e.getZ()-e.zo, e.getDeltaMovement().y,
                !(e instanceof net.minecraft.world.entity.player.Player) && e.yRotO != e.getYRot(), random)) return;
        if (stage == 9) {
            replace(level,pos,pos,state,mire());
            return;
        }
        // BlockMorass 427–465 includes a second center draw. Fold it into a single authorized write.
        int mask = 0;
        for (int i=0;i<9;i++) if (random.nextInt(i%2==0 && i!=4 ? 6 : 4)==0) mask |= 1<<i;
        if (!replace(level,pos,pos,state,(mask&16)!=0 ? mire() : state.setValue(MoorBlocks.GRASS,9))) return;
        level.playSound(null,pos,net.minecraft.sounds.SoundEvents.PLAYER_SWIM,net.minecraft.sounds.SoundSource.BLOCKS,.15f,.1f+random.nextFloat()*.25f);
        level.playSound(null,pos,net.minecraft.sounds.SoundEvents.GRASS_BREAK,net.minecraft.sounds.SoundSource.BLOCKS,.15f,.75f+random.nextFloat()*.25f);
        for (int i=0;i<9;i++) {
            if (i==4 || (mask&(1<<i))==0) continue;
            var q=pos.offset(i%3-1,0,i/3-1);
            if (!available(level,q) || MoorRuptures.get(level).at(q)!=null) continue;
            var target=level.getBlockState(q);
            if (target.is(state.getBlock())) replace(level,pos,q,target,
                    target.getValue(MoorBlocks.GRASS)==9 ? mire() : target.setValue(MoorBlocks.GRASS,9));
        }
    }

    static void environment(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (MoorRuptures.get(level).at(pos)!=null || !available(level,pos.above())) return;
        for (var q : new BlockPos[]{pos.west(),pos.east(),pos.north(),pos.south(),pos.below(),pos.above()}) {
            if (!available(level,q)) return;
            var b=level.getBlockState(q);
            if (b.is(net.minecraft.world.level.block.Blocks.WATER)) break;
            if (b.is(net.minecraft.world.level.block.Blocks.LAVA)) {
                replace(level,pos,pos,state,net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState());
                return;
            }
        }
        var above=level.getBlockState(pos.above());
        if (above.is(state.getBlock()) || above.is(ModBlocks.LEGACY.get("mire").get())) {
            replace(level,pos,pos,state,mire());
            return;
        }
        if (random.nextInt(5)==0) {
            var below=pos.below();
            if (SafeMaterialFluid.vacant(level,below) && SafeMaterialFluid.authorized(level,pos,pos,
                    net.minecraft.world.level.block.Blocks.AIR.defaultBlockState())
                    && level.getBlockState(pos)==state && SafeMaterialFluid.vacant(level,below)
                    && replace(level,pos,below,level.getBlockState(below),state) && level.getBlockState(pos)==state)
                level.removeBlock(pos,false);
        } else if (state.getValue(MoorBlocks.GRASS)==9 && random.nextInt(10)==0
                && !above.blocksMotion() && level.getMaxLocalRawBrightness(pos.above())>=4
                && above.getLightBlock(level,pos.above())<=2) {
            replace(level,pos,pos,state,state.setValue(MoorBlocks.GRASS,random.nextInt(9)));
        }
    }

    static void contact(ServerLevel level, BlockPos pos, BlockState state, LivingEntity entity, RandomSource random) {
        int stage = state.getValue(MoorBlocks.GRASS);
        if (stage == 0 || entity.getBoundingBox().minY >= pos.getY() + 1) return;
        var data = MoorRuptures.get(level);
        var current = data.at(pos);
        if (current != null && current.variant() == stage) return;
        if (current != null) data.remove(pos);
        originalContact(level,pos,state,entity,random);
    }

    static void tick(ServerLevel level, BlockPos pos, BlockState state) {
        var data = MoorRuptures.get(level);
        var job = data.at(pos);
        if (job == null) return;
        if (state.getValue(MoorBlocks.GRASS) != job.variant()) { data.remove(pos); return; }
        long remaining = job.due() - level.getGameTime();
        if (remaining > 0) {
            level.scheduleTick(pos, state.getBlock(), (int)Math.min(40, remaining));
            return;
        }
        data.remove(pos);
        if (job.step() == MoorRuptures.Step.COOLDOWN) return;
        var next = job.step() == MoorRuptures.Step.BREAK ? state.setValue(MoorBlocks.GRASS, 9) : mire();
        if (replace(level, job.origin(), pos, state, next) && job.step() == MoorRuptures.Step.BREAK)
            data.schedule(level, pos, 9, MoorRuptures.Step.FINISH, 20, job.origin());
    }
    private MoorSurface() {}
}
