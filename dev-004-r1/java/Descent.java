package dev004;

import art.tiary.mfqm.registry.ModBlocks;
import java.lang.ref.WeakReference;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Single integrated client. A lease lasts one native self move, not the whole tick. */
final class Descent {
  private static volatile Lease lease;
  private static Lease active;
  private static Next next;

  private record Lease(
      WeakReference<Player> player,
      int tick,
      long time,
      BlockPos pos,
      String id,
      double dy,
      boolean web) {}

  private record Next(Lease previous, Still result, double feet) {}

  static boolean serverOwns(Player p) {
    var l = lease;
    if (l == null) return false;
    var client = l.player.get();
    return client != null
        && client.getUUID().equals(p.getUUID())
        && p.level().dimension() == client.level().dimension()
        && Math.abs(p.level().getGameTime() - l.time) <= 3
        && p.position().distanceToSqr(Vec3.atCenterOf(l.pos)) < 4
        && p.level().hasChunkAt(l.pos)
        && p.level().getBlockState(l.pos).is(ModBlocks.LEGACY.get(l.id).get());
  }

  static boolean prepare(Player p, boolean jump) {
    if (!p.level().isClientSide) return serverOwns(p);
    var last = next;
    next = null;
    lease = null;
    active = null;
    var o = Minecraft.getInstance().options;
    var v = p.getDeltaMovement();
    if (jump
        || p.isShiftKeyDown()
        || p.isInWater()
        || o.keyUp.isDown()
        || o.keyDown.isDown()
        || o.keyLeft.isDown()
        || o.keyRight.isDown()
        || o.keyShift.isDown()
        || p.isSprinting()
        || p.isSwimming()
        || p.isSleeping()
        || p.isUsingItem()
        || p.isNoGravity()
        || !p.getActiveEffects().isEmpty()
        || !Double.isFinite(v.lengthSqr())
        || v.horizontalDistanceSqr() > 1e-12
        || v.y > 0
        || v.y < -1.2) return false;
    for (var item : p.getArmorSlots()) if (!item.isEmpty()) return false;
    var c = Motion.contact(p, v.y);
    if (c == null || c.cells() > 1) return false;
    String id = c.definition().id();
    var pos = BlockPos.containing(p.getX(), c.surface() - .001, p.getZ());
    var box = p.getBoundingBox();
    if (box.minX < pos.getX()
        || box.maxX > pos.getX() + 1
        || box.minZ < pos.getZ()
        || box.maxZ > pos.getZ() + 1
        || !p.level().hasChunkAt(pos)
        || !p.level().getBlockState(pos.above()).isAir()
        || !p.level().getBlockState(pos).equals(ModBlocks.LEGACY.get(id).get().defaultBlockState()))
      return false;
    boolean resume =
        last != null
            && last.previous.player.get() == p
            && last.previous.tick + 1 == p.tickCount
            && last.previous.pos.equals(pos)
            && last.previous.id.equals(id)
            && Math.abs(last.feet - p.getY()) < 1e-7;
    if (!resume && (p.getY() < c.surface() || v.y >= -.1)) return false;
    double dy = resume ? last.result.next() : v.y;
    if (dy > 0 || p.getY() + dy < pos.getY()) return false;
    lease =
        new Lease(
            new WeakReference<>(p),
            p.tickCount,
            p.level().getGameTime(),
            pos,
            id,
            dy,
            resume && last.result.web());
    return true;
  }

  static Vec3 start(Player p, Vec3 d) {
    active = null;
    var l = lease;
    if (l == null
        || l.player.get() != p
        || l.tick != p.tickCount
        || d.horizontalDistanceSqr() > 1e-12
        || d.y > 0
        || Math.abs(d.y - p.getDeltaMovement().y) > 1e-6) return d;
    active = l;
    return new Vec3(d.x, l.dy, d.z);
  }

  static void finish(Player p) {
    var l = active;
    active = null;
    if (l == null || l.player.get() != p) return;
    lease = new Lease(l.player, -1, l.time, l.pos, l.id, l.dy, l.web);
    if (p.getY() >= l.pos.getY() + 1
        || p.getY() < l.pos.getY()
        || !p.level().getBlockState(l.pos).is(ModBlocks.LEGACY.get(l.id).get())) return;
    p.fallDistance = 0;
    double incoming = p.verticalCollision || l.web ? 0 : l.dy;
    var gate = Reference.entry(l.id, l.pos.getY(), p.getY() + (double) 1.62f, 0, 0, incoming, 0);
    var slice = Still.step(l.id, gate.k(), incoming, l.time);
    Motion.trace(p, "REFERENCE_POST " + l.id + " K=" + gate.k() + " in=" + incoming + " " + slice);
    if (slice == null || p.verticalCollision) return;
    next = new Next(l, slice, p.getY());
    p.setDeltaMovement(0, slice.afterCallback(), 0);
  }
}
