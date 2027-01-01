package dev004;

import art.tiary.mfqm.content.LegacyFluids;
import art.tiary.mfqm.physics.*;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.CollisionContext;

public final class Vertical {
  static final Rates rates = new Rates(Rates.read("dev004.up", .25), Rates.read("dev004.down", .5));
  static final boolean climb = Boolean.parseBoolean(System.getProperty("dev004.climb", "true"));
  static final boolean trace = Boolean.getBoolean("dev004.trace");
  private static int owner = -1, spent;
  private static long time;
  private static double expected;
  private static boolean steady, active;

  public static void prepared(LivingEntity e, double y, boolean settled) {
    if (!Swim.enabled || !e.level().isClientSide || e != Minecraft.getInstance().player) return;
    owner = e.getId();
    time = e.level().getGameTime();
    expected = y;
    steady = settled;
  }

  // Local legacy contact. New climb and settling rules also cover registered granular
  // media outside R2, but never grant those media an R2 swim ability.
  static ContactSampler.Contact contact(Player p) {
    if (!Swim.enabled
        || !Motion.owner(p)
        || p.isCreative()
        || p.isSpectator()
        || p.getAbilities().flying
        || p.isPassenger()
        || p.isFallFlying()
        || p.isSleeping()
        || p.isDeadOrDying()
        || p.isAutoSpinAttack()) return null;
    var c = ContactSampler.sample(p.level(), p);
    if (c.definition() == null || c.depthBlocks() <= 0) return null;
    if (System.getProperty("dev004.materials") != null
        && !Motion.allowed.contains(c.definition().id())) return null;
    return c;
  }

  static boolean solid(Player p, ContactSampler.Contact c) {
    return c != null
        && !LegacyFluids.ALL.containsKey(c.definition().id())
        && !p.isInWater()
        && !p.isInLava();
  }

  public static float stepHeight(float vanilla, Entity e) {
    if (!climb
        || !Swim.enabled
        || !e.level().isClientSide
        || !(e instanceof Player p)
        || p != Minecraft.getInstance().player) return vanilla;
    return solid(p, contact(p)) ? 0 : vanilla;
  }

  static String status(Player p) {
    var c = contact(p);
    double depth = c == null ? 0 : c.immersion();
    return String.format(
        Locale.ROOT,
        "Y up=%.3f down=%.3f climb=%b active=%b depth=%.3f%% cap=%.6f",
        rates.swim(),
        rates.sink(),
        climb,
        active && spent == p.tickCount,
        100 * depth,
        climb && solid(p, c) ? rates.cap(Swim.limit, depth) : 0);
  }

  // Only a real shape face within numerical contact tolerance can support the player.
  static boolean wall(Player p, ContactSampler.Contact c) {
    var in = Minecraft.getInstance().player.input;
    var intent =
        new Vec3(in.leftImpulse, 0, in.forwardImpulse).yRot(-p.getYRot() * (float) Math.PI / 180);
    if (intent.horizontalDistanceSqr() < 1e-8) return false;
    var b = p.getBoundingBox();
    var level = p.level();
    final double eps = 1e-5;
    for (var pos :
        BlockPos.betweenClosed(
            BlockPos.containing(b.minX - eps, b.minY - 1, b.minZ - eps),
            BlockPos.containing(b.maxX + eps, b.maxY, b.maxZ + eps))) {
      if (!level.hasChunkAt(pos)) continue;
      var state = level.getBlockState(pos);
      // A shallower mud neighbour may have a real step face. Empty shapes still fail below.
      boolean mudStep = state.getBlock() instanceof MudBlock && c.definition().id().equals("mud");
      if (!mudStep && (state.getBlock() instanceof SinkingMedium || state.isAir() || state.canBeReplaced()))
        continue;
      for (var box : state.getCollisionShape(level, pos, CollisionContext.of(p)).toAabbs()) {
        var w = box.move(pos);
        if (w.maxY <= b.minY + 1e-7 || w.minY >= b.maxY - 1e-7) continue;
        if (w.maxX > b.minX + eps
            && w.minX < b.maxX - eps
            && ((intent.z > eps && Math.abs(w.minZ - b.maxZ) < eps)
                || (intent.z < -eps && Math.abs(w.maxZ - b.minZ) < eps))) return true;
        if (w.maxZ > b.minZ + eps
            && w.minZ < b.maxZ - eps
            && ((intent.x > eps && Math.abs(w.minX - b.maxX) < eps)
                || (intent.x < -eps && Math.abs(w.maxX - b.minX) < eps))) return true;
      }
    }
    return false;
  }

  private static Vec3 climbRequest;

  // Entity.move compares squared displacement AFTER vanilla collision resolution.
  // Match the exact SELF request, never a subsequent move on the same player.
  public static double threshold(double vanilla, Vec3 requested, Vec3 clipped) {
    if (requested == climbRequest && clipped.y > 0 && clipped.y <= requested.y) {
      climbRequest = null;
      return 0;
    }
    return vanilla;
  }

  public static Vec3 move(Entity e, MoverType type, Vec3 d) {
    if (!Swim.enabled
        || type != MoverType.SELF
        || !e.level().isClientSide
        || !(e instanceof Player p)
        || p != Minecraft.getInstance().player) return d;
    if (owner != p.getId() || time != p.level().getGameTime() || spent == p.tickCount) return d;
    var c = contact(p);
    if (c == null) return d;
    spent = p.tickCount;
    active = false;
    boolean own = Math.abs(d.y - expected) < 1e-7;
    boolean jump = Minecraft.getInstance().options.keyJump.isDown();
    double assist =
        jump && Motion.ids.contains(c.definition().id()) && c.depthBlocks() >= .5
            ? Swim.limit.step(d.y, c.depthBlocks())
            : d.y;
    double cap = rates.cap(Swim.limit, c.immersion());
    boolean hard = solid(p, c);
    boolean pushing = own && steady && climb && cap > 0 && hard && wall(p, c);
    double y = rates.choose(d.y, steady, assist, pushing ? cap : 0);
    if (!own) y = d.y;
    if (pushing && d.y <= 0) {
      var b = p.getBoundingBox();
      // Only inspect the newly swept volume. The existing body may overlap a
      // granular hard bottom. Never alternate a rejected climb and a sink at a roof.
      var head = new AABB(b.minX, b.maxY, b.minZ, b.maxX, b.maxY + y, b.maxZ);
      if (!p.level().noCollision(p, head)) y = 0;
      else active = true;
    }
    if (trace)
      System.out.println(
          "R6 MOVE "
              + p.tickCount
              + " "
              + c.definition().id()
              + " "
              + c.depthBlocks()
              + " "
              + c.immersion()
              + " "
              + expected
              + " "
              + d.y
              + " "
              + assist
              + " "
              + cap
              + " "
              + own
              + " "
              + steady
              + " "
              + jump
              + " "
              + active
              + " "
              + y
              + " "
              + hard
              + " "
              + pushing
              + " "
              + p.getYRot());
    var result = new Vec3(d.x, y, d.z);
    climbRequest = active ? result : null;
    return result;
  }
}
