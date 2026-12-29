package art.tiary.mfqm.content;

import art.tiary.mfqm.registry.ModBlocks;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.*;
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
        if (!replace(level,pos,pos,old,morass.defaultBlockState().setValue(MoorBlocks.GRASS,variant))) return;
        if (substrate(level,pos,pos.below(),mire()))
            substrate(level,pos,pos.below(2),Blocks.DIRT.defaultBlockState());
        plant(level,pos,variant==0?3:variant>=2 && variant<=6?2:1,random);
    }

    // BlockMoor.SetBlockThere, restricted to natural substrates and empty space.
    private static boolean substrate(ServerLevel l, BlockPos origin, BlockPos p, BlockState target) {
        if (!available(l,p)) return false;
        var old=l.getBlockState(p);
        if (old.is(ModBlocks.LEGACY.get("mire").get())) return true;
        if (!old.isAir() && !old.is(Blocks.WATER) && !old.is(Blocks.DIRT) && !old.is(Blocks.GRASS_BLOCK)
                && !old.is(Blocks.MUD) && !old.is(Blocks.SAND)) return false;
        return old==target || replace(l,origin,p,old,target);
    }

    private static void plant(ServerLevel l, BlockPos p, int weight, RandomSource r) {
        if (r.nextInt(5)!=0) return;
        if (r.nextInt(100*weight)==0) {
            flowers(l,p,r);
            return;
        }
        int stage=-1;
        if (r.nextInt(4/weight)==0) stage=3;
        if (r.nextInt(30*weight)==0) stage=2;
        if (r.nextInt(40/(weight*weight))==0) stage=r.nextInt(10)==0?4:5;
        var top=p.above();
        if (stage>=0 && SafeMaterialFluid.vacant(l,top)) {
            var grass=ModBlocks.LEGACY.get("moor_grass").get().defaultBlockState().setValue(LegacySupport.Grass.STAGE,stage);
            if (grass.canSurvive(l,top)) replace(l,p,top,l.getBlockState(top),grass);
        }
    }

    private static void flowers(ServerLevel l, BlockPos p, RandomSource r) {
        attempts: for (int i=0;i<128;i++) {
            var q=p.above();
            for (int j=0;j<i/16;j++) {
                q=q.offset(r.nextInt(3)-1,(r.nextInt(3)-1)*r.nextInt(3)/2,r.nextInt(3)-1);
                if (!available(l,q) || !available(l,q.below())) continue attempts;
                var soil=l.getBlockState(q.below());
                if (!(soil.is(Blocks.GRASS_BLOCK) || soil.is(ModBlocks.LEGACY.get("morass").get()))
                        || l.getBlockState(q).isSolidRender(l,q)) continue attempts;
            }
            if (!SafeMaterialFluid.vacant(l,q) || r.nextInt(8)!=0) continue;
            // Prefer a local single-block flower from the biome. Never run a whole feature.
            var choices=l.getBiome(q).value().getGenerationSettings().getFlowerFeatures();
            if (choices.isEmpty()) continue;
            var feature=choices.get(r.nextInt(choices.size()));
            if (!(feature.config() instanceof net.minecraft.world.level.levelgen.feature.configurations.RandomPatchConfiguration patch)) continue;
            var config=patch.feature().value().feature().value().config();
            if (!(config instanceof net.minecraft.world.level.levelgen.feature.configurations.SimpleBlockConfiguration simple)) continue;
            var flower=simple.toPlace().getState(r,q);
            if (flower.getBlock() instanceof FlowerBlock && flower.canSurvive(l,q))
                replace(l,p,q,l.getBlockState(q),flower);
        }
    }

    private static BlockState mire() {
        return ModBlocks.LEGACY.get("mire").get().defaultBlockState().setValue(MoorBlocks.RUPTURED, true).setValue(MoorBlocks.MOISTURE,10);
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

    // Coalesce only eligible events, never a whole dimension or a whole entity.
    private record Source(int entity, long cell) {}
    private record Contacts(long tick, Set<Source> seen) {}
    private static final Map<ServerLevel, Contacts> contacts = new WeakHashMap<>();

    private static boolean first(ServerLevel l, LivingEntity e, BlockPos p) {
        long tick = l.getGameTime();
        var frame = contacts.compute(l, (world,prev) ->
                prev != null && prev.tick()==tick ? prev : new Contacts(tick,new HashSet<>()));
        return frame.seen().add(new Source(e.getId(),p.asLong()));
    }

    // Negative queue key is disjoint from grass metadata. Moisture can change while waiting.
    private static final int PALE = -1;
    private static boolean pale(BlockState s) {
        return s.getBlock() instanceof MoorBlocks.Mire && !s.getValue(MoorBlocks.RUPTURED);
    }

    // One P6 outcome per target. A neighbor does not fan out a second ring.
    private static boolean enqueue(ServerLevel l, BlockPos from, BlockPos p, BlockState state,
                                   LivingEntity e, RandomSource random) {
        if (!available(l,p) || l.getBlockState(p)!=state || l.getBlockEntity(p)!=null) return false;
        var data=MoorRuptures.get(l);
        if (data.at(p)!=null) return false;
        int stage=pale(state) ? PALE : state.getValue(MoorBlocks.GRASS);
        boolean single=stage==9 || stage==PALE;
        int draw=single ? -1 : random.nextInt(100);
        var step=single ? MoorRuptures.Step.FINISH : MoorRuptures.outcome(draw);
        if (step!=MoorRuptures.Step.COOLDOWN) {
            var next=step==MoorRuptures.Step.BREAK ? state.setValue(MoorBlocks.GRASS,9) : mire();
            if (!SafeMaterialFluid.authorized(l,from,p,next) || l.getBlockState(p)!=state || data.at(p)!=null) return false;
        }
        int delay=single || step==MoorRuptures.Step.BREAK ? 20 : 40;
        data.schedule(l,p,stage,step,delay,from,e.getUUID());
        if (TRACE_MIRE) com.mojang.logging.LogUtils.getLogger().info(
                "RupturePlan tick={} entity={} source={} target={} stage={} draw={} step={} delay={}",
                l.getGameTime(),e.getId(),from,p,stage,draw,step,delay);
        return !single && step!=MoorRuptures.Step.COOLDOWN;
    }

    private static void grassContact(ServerLevel level, BlockPos pos, BlockState state, LivingEntity e, RandomSource random) {
        int stage=state.getValue(MoorBlocks.GRASS);
        if (level.getBlockState(pos)!=state || !trigger(level.getGameTime(),stage,
                e.getY()-pos.getY(),e.getX()-e.xo,e.getY()-e.yo,e.getZ()-e.zo,e.getDeltaMovement().y,
                !(e instanceof net.minecraft.world.entity.player.Player) && e.yRotO!=e.getYRot(),random)
                || !first(level,e,pos) || !enqueue(level,pos,pos,state,e,random)) return;
        // Original Morass order, omitting the second center hit superseded by P6.
        for (int i=0;i<9;i++) {
            if (i==4) continue;
            int dx=(i%3-1)*(i/3==1?-1:1), dz=i/3-1;
            if (random.nextInt(dx*dz==0?4:6)!=0) continue;
            var q=pos.offset(dx,0,dz);
            if (!available(level,q)) continue;
            var target=level.getBlockState(q);
            if (target.is(state.getBlock()) || pale(target)) enqueue(level,pos,q,target,e,random);
        }
    }

    static void environment(ServerLevel level, BlockPos pos, BlockState state, RandomSource random) {
        if (MoorRuptures.get(level).at(pos)!=null || !available(level,pos.above())) return;
        if (stop(level,pos,state,nearby(level,pos,false))) return;
        var above=level.getBlockState(pos.above());
        if (above.is(state.getBlock()) || above.is(ModBlocks.LEGACY.get("mire").get())) {
            replace(level,pos,pos,state,mire());
            return;
        }
        if (random.nextInt(5)==0) {
            descend(level,pos,state);
        } else if (state.getValue(MoorBlocks.GRASS)==9 && random.nextInt(10)==0
                && bright(level,pos.above(),above)) {
            replace(level,pos,pos,state,state.setValue(MoorBlocks.GRASS,random.nextInt(9)));
        }
    }

    static void fill(ServerLevel l, BlockPos p, String id, int depth) {
        if (SafeMaterialFluid.vacant(l,p))
            replace(l,p,p,l.getBlockState(p),ModBlocks.LEGACY.get(id).get().defaultBlockState()
                    .setValue(LiquidBlock.LEVEL,depth));
    }

    private enum Nearby { NONE, WATER, LAVA, GRASS, UNLOADED }

    // Stop at the first match. Water blocks a later lava hit, even when it adds no moisture.
    private static Nearby nearby(ServerLevel l, BlockPos p, boolean grass) {
        for (var q : new BlockPos[]{p.west(),p.east(),p.north(),p.south(),p.below(),p.above()}) {
            if (!available(l,q)) return Nearby.UNLOADED;
            var b=l.getBlockState(q);
            if (b.is(Blocks.LAVA)) return Nearby.LAVA;
            if (b.is(Blocks.WATER)) return Nearby.WATER;
            if (grass && b.is(ModBlocks.LEGACY.get("morass").get())) return Nearby.GRASS;
        }
        return Nearby.NONE;
    }

    private static boolean stop(ServerLevel l, BlockPos p, BlockState state, Nearby near) {
        if (near==Nearby.UNLOADED) return true;
        if (near!=Nearby.LAVA) return false;
        if (replace(l,p,p,state,Blocks.DIRT.defaultBlockState())) {
            l.playSound(null,p,net.minecraft.sounds.SoundEvents.LAVA_EXTINGUISH,
                    net.minecraft.sounds.SoundSource.BLOCKS,.5f,2.6f+(l.random.nextFloat()-l.random.nextFloat())*.8f);
            l.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE,
                    p.getX()+.5,p.getY()+1.2,p.getZ()+.5,8,.25,0,.25,0);
        }
        return true;
    }

    private static boolean bright(ServerLevel l, BlockPos top, BlockState above) {
        return !above.blocksMotion() && l.getMaxLocalRawBrightness(top)>=4 && above.getLightBlock(l,top)<=2;
    }

    // BlockMire.func_149670_a, server-side terrain branch only. Previous position, not input keys.
    private static final boolean TRACE_MIRE = Boolean.getBoolean("dev009.mireTrace");
    static void mireContact(ServerLevel level, BlockPos pos, BlockState state, LivingEntity e,
                            long time, RandomSource random) {
        if (!available(level,pos) || level.getBlockState(pos) != state) return;
        int m = moisture(state);
        boolean player = e instanceof net.minecraft.world.entity.player.Player;
        double depth = -(pos.getY() - e.getY() + (player ? 1.0 : -.5));
        boolean under = depth < 1.2 && depth > 0;
        boolean rotate = under && !player && e.yRotO != e.getYRot();
        double dx = e.xo - e.getX(), dz = e.zo - e.getZ();
        boolean moving = rotate || Math.abs(dx) > .01 || Math.abs(dz) > .01;
        boolean jump = e.getY() - e.yo > .2;
        float factor = 1 + Math.min(m * 2, 12);
        boolean splash = e.getDeltaMovement().y < -.1 / Math.max(1f, factor / 2f);
        int interval = 16;
        if (moving) {
            double distance = Math.pow(Math.pow(dx,2) + Math.pow(dz,2),.5);
            interval = (int)Math.floor(Math.max(Math.min(32 / (1 + distance * 10),32),16));
        }
        // PC 1135 lrem BEFORE 1139 lmul. Both legal boot factors (1,2) preserve the zero test.
        boolean active = time % 128 == 0 || moving && time % interval == 0 || jump && time % 8 == 0 || splash;
        int hits = 0, changes = 0;
        boolean process = active && first(level,e,pos);
        if (process) {
            if (time % 32 == 0 || under) {
                int next = m;
                if (m == 15) next = 13;
                else if (random.nextInt(1 + m / 2) == 0 || m < 2 || !jump && !moving && !splash) next++;
                if (next != m && replace(level,pos,pos,state,state.setValue(MoorBlocks.MOISTURE,next))) m = next;
            }
            // PC 1328..1632 snakes across the middle row. Center consumes a roll too.
            for (int i=0; i<9; i++) {
                int dzCell = i / 3 - 1;
                int dxCell = (i % 3 - 1) * (dzCell == 0 ? -1 : 1);
                int divisor = dxCell != 0 && dzCell != 0 ? 4 : 2;
                if (random.nextInt(divisor) != 0) continue;
                hits |= 1 << i;
                if (mireBreaking(level,pos,pos.offset(dxCell,0,dzCell),m / divisor,e,random)) changes |= 1 << i;
            }
        }
        if (TRACE_MIRE) com.mojang.logging.LogUtils.getLogger().info(
                "MireContact tick={} entity={} box={} source={} moving={} interval={} jump={} splash={} under={} active={} process={} vy={} moisture={} hits={} changes={}",
                time,e.getId(),e.getBoundingBox(),pos,moving,interval,jump,splash,under,active,process,e.getDeltaMovement().y,m,hits,changes);
    }

    private static int moisture(BlockState state) {
        int value = state.getValue(MoorBlocks.MOISTURE);
        return value == 0 && state.getValue(MoorBlocks.RUPTURED) ? 10 : value;
    }

    private static boolean mireBreaking(ServerLevel level, BlockPos source, BlockPos target, int incoming, LivingEntity e, RandomSource random) {
        if (!available(level,target)) return false;
        var old = level.getBlockState(target);
        BlockState next;
        if (old.is(ModBlocks.LEGACY.get("mire").get())) {
            if (pale(old)) enqueue(level,source,target,old,e,random);
            if (incoming <= moisture(old)) return false;
            next = old.setValue(MoorBlocks.MOISTURE,Math.min(15,incoming));
        } else if (old.is(ModBlocks.LEGACY.get("morass").get())) {
            enqueue(level,source,target,old,e,random);
            return false; // Scheduled, no immediate state write.
        } else return false;
        return replace(level,source,target,old,next);
    }

    static void weather(ServerLevel l, BlockPos p, BlockState s, RandomSource r) {
        if (!available(l,p.above()) || !available(l,p.below())) return;
        var top=p.above();
        var above=l.getBlockState(top);
        int m=s.getValue(MoorBlocks.MOISTURE);
        // Old ruptures had no moisture property. The creation path was Mire metadata 10.
        if (m==0 && s.getValue(MoorBlocks.RUPTURED)) m=10;
        var grass=ModBlocks.LEGACY.get("morass").get();
        if (l.isRaining()) {
            if ((above.isAir() || above.is(Blocks.WATER) || above.is(Blocks.LAVA)) && l.isRainingAt(top))
                m=10+r.nextInt(4);
        } else {
            var near=nearby(l,p,true);
            if (stop(l,p,s,near)) return;
            if (near==Nearby.GRASS && m==0 && r.nextInt(10)==0 && bright(l,top,above)) {
                replace(l,p,p,s,grass.defaultBlockState().setValue(MoorBlocks.GRASS,9));
                return;
            }
            if (above.is(Blocks.WATER) && m<10) m+=3;
        }
        if (l.getBlockState(p.below()).isAir()) {
            replace(l,p,p,s,ModBlocks.LEGACY.get("liquid_mire").get().defaultBlockState());
            return;
        }
        if (above.is(s.getBlock()) || above.is(grass)) {
            if (m==0) m=3+r.nextInt(10);
        } else if (m>0) m-=m>5?2:1;
        var next=s.setValue(MoorBlocks.MOISTURE,m).setValue(MoorBlocks.RUPTURED,m>0 && s.getValue(MoorBlocks.RUPTURED));
        if (next!=s) replace(l,p,p,s,next);
    }

    static void peat(ServerLevel l, BlockPos p, BlockState s, RandomSource r) {
        if (stop(l,p,s,nearby(l,p,false))) return;
        if (r.nextInt(2)==0) descend(l,p,s);
        else l.scheduleTick(p,s.getBlock(),100);
    }

    private static void descend(ServerLevel level, BlockPos pos, BlockState state) {
            var below=pos.below();
            if (SafeMaterialFluid.vacant(level,below) && SafeMaterialFluid.authorized(level,pos,pos,
                    net.minecraft.world.level.block.Blocks.AIR.defaultBlockState())
                    && level.getBlockState(pos)==state && SafeMaterialFluid.vacant(level,below)
                    && replace(level,pos,below,level.getBlockState(below),state) && level.getBlockState(pos)==state)
                level.removeBlock(pos,false);
    }

    static void contact(ServerLevel level, BlockPos pos, BlockState state, LivingEntity entity, RandomSource random) {
        int stage = state.getValue(MoorBlocks.GRASS);
        if (stage == 0 || entity.getBoundingBox().minY >= pos.getY() + 1) return;
        if (TRACE_MIRE) com.mojang.logging.LogUtils.getLogger().info(
                "GrassContact tick={} entity={} source={} stage={} vy={} feet={} dx={} dy={} dz={}",
                level.getGameTime(),entity.getId(),pos,stage,entity.getDeltaMovement().y,entity.getY()-pos.getY(),
                entity.getX()-entity.xo,entity.getY()-entity.yo,entity.getZ()-entity.zo);
        var data = MoorRuptures.get(level);
        var current = data.at(pos);
        if (current != null && current.variant() == stage) return;
        if (current != null) data.remove(pos);
        grassContact(level,pos,state,entity,random);
    }

    static void tick(ServerLevel level, BlockPos pos, BlockState state) {
        var data = MoorRuptures.get(level);
        var job = data.at(pos);
        if (job == null) return;
        if (job.variant()==PALE ? !pale(state) : !state.hasProperty(MoorBlocks.GRASS) || state.getValue(MoorBlocks.GRASS)!=job.variant()) { data.remove(pos); return; }
        // Leaving cancels the pending transition, including a cracked surface's final step.
        if (!job.supported(level)) {
            data.remove(pos);
            if (TRACE_MIRE) com.mojang.logging.LogUtils.getLogger().info(
                    "RuptureCancel tick={} source={} target={} stage={}",level.getGameTime(),job.origin(),pos,job.variant());
            return;
        }
        long remaining = job.due() - level.getGameTime();
        if (remaining > 0) {
            level.scheduleTick(pos, state.getBlock(), job.step()==MoorRuptures.Step.COOLDOWN ? (int)Math.min(40, remaining) : 1);
            return;
        }
        data.remove(pos);
        if (job.step() == MoorRuptures.Step.COOLDOWN) return;
        var next = job.step() == MoorRuptures.Step.BREAK ? state.setValue(MoorBlocks.GRASS, 9) : mire();
        boolean changed=replace(level,job.origin(),pos,state,next);
        if (TRACE_MIRE) com.mojang.logging.LogUtils.getLogger().info(
                "RuptureWrite tick={} source={} target={} before={} after={} changed={}",
                level.getGameTime(),job.origin(),pos,state,level.getBlockState(pos),changed);
        if (!changed) return;
        if (job.step()==MoorRuptures.Step.BREAK)
            data.schedule(level,pos,9,MoorRuptures.Step.FINISH,20,job.origin(),job.actor());
        if (job.variant()!=9 && job.variant()!=PALE) {
            level.playSound(null,pos,net.minecraft.sounds.SoundEvents.PLAYER_SWIM,net.minecraft.sounds.SoundSource.BLOCKS,.15f,.1f+level.random.nextFloat()*.25f);
            level.playSound(null,pos,net.minecraft.sounds.SoundEvents.GRASS_BREAK,net.minecraft.sounds.SoundSource.BLOCKS,.15f,.75f+level.random.nextFloat()*.25f);
        }
    }
    private MoorSurface() {}
}
