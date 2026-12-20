package dev004;

import art.tiary.mfqm.physics.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** Singleplayer only. Server and client hold separate, transient histories. */
public final class Transition {
  static final Set<String> ids =
      Set.of(
          "quicksand",
          "soft_quicksand",
          "mud",
          "morass",
          "bog",
          "dry_quicksand",
          "jungle_quicksand",
          "mire",
          "wet_peat",
          "brown_clay",
          "sinking_clay",
          "wax",
          "soft_snow",
          "soft_gravel",
          "tangle_root_moss",
          "dense_webbing",
          "larvae",
          "corrupted_sand",
          "swallowing_flesh",
          "sinking_rug",
          "liquid_mire",
          "stable_liquid_mire",
          "sinking_slime",
          "mucus",
          "tar",
          "acid",
          "slurry",
          "honey",
          "liquid_chocolate");
  static final boolean enabled = Boolean.parseBoolean(System.getProperty("dev005.entry", "true"));
  static final boolean fixed = "A".equalsIgnoreCase(System.getProperty("dev005.acceleration", "B"));
  static final boolean dynamic = !"r6".equals(System.getProperty("dev005.drag", "soft"));
  static final Map<LivingEntity, Transition> client =
      Collections.synchronizedMap(new WeakHashMap<>());

  static Map<LivingEntity, Transition> states(LivingEntity e) {
    return e.level().isClientSide ? client : serverStates;
  }

  static final Map<LivingEntity, Transition> serverStates =
      Collections.synchronizedMap(new WeakHashMap<>());
  static final boolean trace = Boolean.getBoolean("dev004.trace");

  static String key(String id) {
    return id.equals("soft_ash") ? "soft_snow" : id;
  }

  static boolean accepts(String id) {
    return ids.contains(key(id))
        && (System.getProperty("dev004.materials") == null || Motion.allowed.contains(key(id)));
  }

  static boolean local(LivingEntity e) {
    return FMLEnvironment.dist == Dist.CLIENT
        && e instanceof Player p
        && Swim.enabled
        && Motion.owner(e)
        && !e.isPassenger()
        && !p.isCreative()
        && !p.isSpectator()
        && !p.getAbilities().flying
        && !p.isFallFlying()
        && !p.isSleeping()
        && p.isAlive()
        && !p.isInWater()
        && !p.isInLava();
  }

  static boolean floor(LivingEntity e) {
    if (!e.onGround()) return false;
    var b = e.getBoundingBox();
    var l = e.level();
    for (var q :
        BlockPos.betweenClosed(
            BlockPos.containing(b.minX, b.minY - 0.01, b.minZ),
            BlockPos.containing(b.maxX, b.minY, b.maxZ))) {
      if (!l.hasChunkAt(q)) continue;
      var s = l.getBlockState(q);
      if (s.getBlock() instanceof SinkingMedium) continue;
      for (var a : s.getCollisionShape(l, q).toAabbs()) {
        var w = a.move(q);
        if (Math.abs(w.maxY - b.minY) < 1e-5
            && w.maxX > b.minX
            && w.minX < b.maxX
            && w.maxZ > b.minZ
            && w.minZ < b.maxZ) return true;
      }
    }
    return false;
  }

  int tick = -100, hard = -100, age;
  double x, y, z, moved, initial, speed, accel, weight = 1;
  boolean inside, active, supported;
  String id = "-";

  public static void begin(
      LivingEntity e, ContactSampler.Contact c, ContactSampler.Contact predicted) {
    if (!local(e)) {
      if (e instanceof Player) states(e).remove(e);
      return;
    }
    var t = states(e).computeIfAbsent(e, a -> new Transition());
    if (t.tick == e.tickCount) return;
    boolean next = t.tick + 1 == e.tickCount;
    t.tick = e.tickCount;
    t.moved = Math.hypot(e.getX() - t.x, e.getZ() - t.z);
    boolean continuous = next && t.moved < 1.1 && Math.abs(e.getY() - t.y) < .25;
    t.x = e.getX();
    t.z = e.getZ();
    t.y = e.getY();
    if (!continuous) {
      t.hard = -100;
      t.inside = false;
      t.active = false;
    }
    boolean support = t.supported = floor(e);
    if (c.definition() == null && predicted != null) c = predicted;
    if (c == null || c.definition() == null) {
      t.active = false;
      t.weight = 1;
      t.id = "-";
      if (support) {
        t.hard = t.tick;
        t.inside = false;
      }
      return;
    }
    t.id = c.definition().id();
    if (!accepts(t.id)) {
      t.inside = true;
      t.active = false;
      t.weight = 1;
      t.hard = -100;
      return;
    }
    var v = e.getDeltaMovement();
    double ratio = (e.zza == 0 && e.xxa == 0 && e.level().isClientSide) ? 0 : t.moved / Flow.walk;
    if (!t.inside) {
      t.active =
          enabled
              && continuous
              && (support || t.tick - t.hard <= 4)
              && ratio > 0
              && c.immersion() < Flow.end
              && v.y >= -.24
              && v.y <= 0;
      t.initial = ratio;
      t.age = 0;
      t.speed = 0;
    }
    t.inside = true;
    if (!continuous || v.y < -.24 || v.y > 0 || c.immersion() >= Flow.end || t.age >= 240)
      t.active = false;
    t.weight = t.active ? Flow.weight(c.immersion()) : 1;
    t.accel = t.active ? Flow.acceleration(fixed ? t.initial : ratio) : 0;
    if (t.active && !support && e.getY() <= c.surface() + 1e-7) {
      if (t.age++ > 0) t.speed += t.accel / 20;
    }
  }

  static Transition state(LivingEntity e, String id) {
    var t = states(e).get(e);
    return t != null && t.tick == e.tickCount && t.id.equals(id) && accepts(id) ? t : null;
  }

  static double input(Player p, String id, double k) {
    var t = state(p, id);
    return t == null ? k : Flow.mix(k, t.weight);
  }

  public static double attribute(LivingEntity e, String id, double k) {
    var t = state(e, id);
    return t == null ? k : Flow.mix(k, t.weight);
  }

  public static Vec3 adjust(
      LivingEntity e, ContactSampler.Contact c, double x, double y, double z, boolean server) {
    if (c == null || c.definition() == null) return new Vec3(x, y, z);
    var m = c.definition();
    var t = state(e, m.id());
    if (t == null) return new Vec3(x, y, z);
    var old = e.getDeltaMovement();
    double k = Flow.number("viscosity." + m.id(), 1, .75, 4);
    boolean replace = dynamic && (m.retention() == 0 || m.centerDeep() && c.immersion() >= .5);
    double r =
        replace ? Math.min(.85, Flow.dynamic(c.immersion(), t.moved, k) * c.motionScale()) : 0;
    double w = t.weight;
    // For centering the solver result is the independent attraction vector.
    x = old.x * (1 - w) + w * (replace ? old.x * r + x : x / k);
    z = old.z * (1 - w) + w * (replace ? old.z * r + z : z / k);
    if (t.active && !server && y <= 0) {
      double gap = e.getY() - c.surface();
      // Still on the launch floor: keep vanilla ground collision and traction.
      // The floor clips gravity; no additional sink is applied here.
      y =
          t.supported && gap == 0
              ? old.y
              : gap > 1e-7
                  ? -Math.min(gap, Math.abs(old.y))
                  : Flow.vertical(t.speed, e.getBbHeight(), y * Vertical.rates.sink(), w);
    }
    if (trace)
      System.out.println(
          "E5 "
              + (e.level().isClientSide ? "C" : "S")
              + " "
              + t.tick
              + " "
              + t.id
              + " "
              + c.immersion()
              + " "
              + t.active
              + " "
              + t.age
              + " "
              + t.accel
              + " "
              + w
              + " "
              + t.moved
              + " "
              + old.x
              + " "
              + old.z
              + " "
              + x
              + " "
              + z
              + " "
              + y
              + " "
              + r
              + " "
              + c.cells());
    return new Vec3(x, y, z);
  }

  // LivingEntity snaps components below .003 to zero before SELF movement.
  static boolean micro(Player p) {
    var t = client.get(p);
    return t != null && t.tick == p.tickCount && t.active;
  }

  static boolean entering(Player p, String id) {
    var t = state(p, id);
    return t != null && t.active;
  }

  static String status(Player p) {
    var t = states(p).get(p);
    return "entry="
        + enabled
        + " "
        + (fixed ? "A" : "B")
        + " end="
        + 100 * Flow.end
        + "% p="
        + Flow.exponent
        + " drag="
        + (dynamic ? "soft" : "r6")
        + (t == null
            ? ""
            : " here="
                + t.id
                + " active="
                + t.active
                + " w="
                + t.weight
                + " viscosity="
                + Flow.number("viscosity." + t.id, 1, .75, 4));
  }
}
