package dev004;

import static dev004.Client.*;

import art.tiary.mfqm.physics.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.registries.ForgeRegistries;

// Read-only client observer. No shared world RNG, motion writes, oxygen writes or input simulation.
final class Natural {
  record Sample(Vec3 feet, double vy, float yaw, boolean inside) {}

  private static final Map<Entity, Sample> previous = new WeakHashMap<>();
  private static long last = Long.MIN_VALUE, click = Long.MIN_VALUE;

  static void reset() {
    last = click = Long.MIN_VALUE;
    previous.clear();
  }

  static boolean enabled() {
    return Boolean.getBoolean("dev004.bubbles") && Boolean.getBoolean("dev004.natural");
  }

  static boolean is(BlockState s, String id) {
    return s.is(art.tiary.mfqm.registry.ModBlocks.LEGACY.get(id).get());
  }

  static boolean supported(BlockState s) {
    return is(s, "quicksand") || is(s, "mud") || is(s, "bog");
  }

  static int mud(BlockPos p, BlockState s) {
    if (!world.hasChunksAt(p.offset(-2, 0, -2), p.offset(2, 0, 2))) return 0;
    return MudGeometry.effectiveDepth(MudBlock.grid(world, p), s.getValue(MudBlock.DEPTH));
  }

  static void tick(Minecraft m) {
    // Integrated-server time sync can replay a recently sampled time (see pilot).
    if (!enabled() || world.getGameTime() <= last && last - world.getGameTime() < 40) return;
    last = world.getGameTime();
    for (var e : world.entitiesForRendering()) {
      if (!(e instanceof LivingEntity l)
          || !l.isAlive()
          || l.isSpectator()
          || l.distanceToSqr(m.player) > 1024
          || (e != m.player
              && (!(e instanceof Mob)
                  || !"minecraft"
                      .equals(ForgeRegistries.ENTITY_TYPES.getKey(e.getType()).getNamespace()))))
        continue;
      observe(l);
    }
  }

  static boolean inside(BlockPos p, BlockState s, double y) {
    return supported(s) && y < p.getY() + ((SinkingMedium) s.getBlock()).surfaceHeight(s, world, p);
  }

  static void observe(LivingEntity e) {
    boolean player = e instanceof Player;
    var p = e.blockPosition();
    if (!world.hasChunkAt(p)) return;
    var s = world.getBlockState(p);
    boolean contact = inside(p, s, e.getY());
    // A fractional Bog top can oscillate across the feet while still in the same
    // block. Re-arm the entry gate only after actually leaving the medium cell.
    Sample old = previous.get(e);
    boolean latched = contact || old != null && old.inside() && supported(s);
    previous.put(e, new Sample(e.position(), e.getDeltaMovement().y, e.getYRot(), latched));
    var eye = BlockPos.containing(e.getEyePosition());
    var head = world.getBlockState(eye);
    if (inside(eye, head, e.getEyeY())
        && e.getAirSupply() <= 0
        && !e.isInvulnerable()
        && !(e instanceof Player pl && pl.getAbilities().invulnerable)
        && !e.hasEffect(net.minecraft.world.effect.MobEffects.WATER_BREATHING)
        && last % 48 == 0
        && rng.nextInt(2) == 0) {
      var from = BlockPos.containing(e.getX(), e.getEyeY() - (player ? .15 : 0), e.getZ());
      trace(
          "AIR "
              + last
              + " "
              + e.getId()
              + " "
              + e.getType()
              + " "
              + head
              + " "
              + e.getAirSupply()
              + " "
              + e.getEyeY());
      if (world.getBlockState(from).is(head.getBlock()))
        burst("drown", e, from, e.getX(), e.getZ(), 0);
    }
    if (!contact || old == null) return;
    boolean mud = is(s, "mud"), bog = is(s, "bog");
    int depth = mud ? mud(p, s) : 0;
    if (mud && depth == 0) return;
    Vec3 d = e.position().subtract(old.feet());
    if (d.lengthSqr() > 64) return;
    double eps = mud ? .001 : .0015;
    boolean moving =
        Math.abs(d.x) > eps
            || Math.abs(d.z) > eps
            || Math.abs(net.minecraft.util.Mth.wrapDegrees(e.getYRot() - old.yaw()))
                > (player ? 10 : 0);
    boolean jump = d.y > .2;
    // Client interpolation may not carry the server's incoming velocity.
    boolean splash = !old.inside() && Math.min(old.vy(), d.y) < -.1;
    long period = (long) Math.max(16, 32 / (1 + 10 * d.horizontalDistance()));
    if (last % 128 == 0 || moving && last % period == 0 || jump && last % 8 == 0 || splash) {
      double entry = old.feet().y - p.getY() + (player ? 1.62f - 1 : .5);
      trace(
          "GATE "
              + last
              + " "
              + e.getId()
              + " "
              + e.getType()
              + " "
              + s
              + " "
              + d
              + " incoming="
              + old.vy()
              + " splash="
              + splash
              + " moving="
              + moving
              + " jump="
              + jump
              + " air="
              + e.getAirSupply());
      if (splash && (!bog || entry > 1.5) && player && rng.nextInt(mud ? 3 : 2) == 0)
        body("entry", e, p, mud ? 2 : 3);
      if (!splash && moving && rng.nextInt(mud ? 7 : 5) == 0) body("move", e, p, 1);
      if (jump && player && rng.nextInt(mud ? 5 : 2) == 0) body("jump", e, p, 3);
      if (mud && depth > 2 && last % 32 == 0 && rng.nextInt(20) == 0) body("idle", e, p, 1);
    }
    if (!mud && last % 16 == 0 && rng.nextInt(10) == 0) body("idle", e, p, 1);
  }

  static void body(String path, LivingEntity e, BlockPos p, int count) {
    for (int i = 0; i < count; i++) burst(path, e, p, e.getX(), e.getZ(), 1);
  }

  static void burst(String path, LivingEntity e, BlockPos p, double x, double z, int n) {
    var block = world.getBlockState(p).getBlock();
    boolean stick = path.equals("stick"), drown = path.equals("drown");
    String tag = path + "#" + e.getId();
    long start = now();
    for (int i = 0; i < (drown ? 4 + rng.nextInt(6) : n); i++) {
      double a = x + (rng.nextFloat() - .5f) * (stick || drown ? 1 : 2),
          b = z + (rng.nextFloat() - .5f) * (stick || drown ? 1 : 2);
      var at = BlockPos.containing(a, p.getY(), b);
      if (!world.hasChunkAt(at) || !world.getBlockState(at).is(block)) {
        trace("ATTEMPT " + tag + " mismatch");
        return;
      }
      var bubble =
          stick || drown
              ? Bubble.delayed(rng, stick, i, start)
              : Bubble.body(rng, !path.equals("idle"), start);
      boolean ok = enqueue(tag, at, a, b, bubble, start);
      trace("ATTEMPT " + tag + " " + (ok ? "queued" : "blocked"));
    }
  }

  static void stick(PlayerInteractEvent event) {
    if (!enabled()
        || world == null
        || event.getLevel() != world
        || !Motion.local()
        || event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND
        || click == world.getGameTime()
        || !"mfqm:long_stick"
            .equals(String.valueOf(ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem()))))
      return;
    var e = event.getEntity();
    Vec3 eye = e.getEyePosition();
    var hit =
        world.clip(
            new ClipContext(
                eye,
                eye.add(e.getLookAngle().scale(5)),
                ClipContext.Block.OUTLINE,
                ClipContext.Fluid.ANY,
                e));
    if (hit.getType() != HitResult.Type.BLOCK) return;
    var p = hit.getBlockPos();
    var s = world.getBlockState(p);
    if (!supported(s) || is(s, "mud") && mud(p, s) <= 2) return;
    click = world.getGameTime();
    var lower = world.getBlockState(p.below());
    int n = 4 + rng.nextInt(6);
    if (!supported(lower) || !lower.getCollisionShape(world, p.below()).isEmpty())
      n = 2 + rng.nextInt(3);
    burst("stick", e, p, hit.getLocation().x, hit.getLocation().z, n);
  }
}
