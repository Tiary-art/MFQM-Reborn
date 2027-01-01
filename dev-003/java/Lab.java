package dev003;

import art.tiary.mfqm.registry.ModBlocks;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "mfqm")
public final class Lab {
  static final boolean enabled = Boolean.getBoolean("dev003.disposable");
  static final List<String> ids = List.of("quicksand", "soft_quicksand", "mud", "bog", "morass");
  static final List<String> run =
      Arrays.asList(System.getProperty("dev003.materials", "").split(","));
  static volatile UUID actor;
  static volatile int n;
  static volatile BlockPos center;
  static Boat boat;

  static int duration() {
    return run.size() * 125;
  }

  public static boolean owns(Entity e) {
    return enabled
        && actor != null
        && actor.equals(e.getUUID())
        && n > 0
        && n < duration()
        && !e.isPassenger()
        && Boolean.getBoolean("dev003.motion");
  }

  public static boolean tracked(Entity e) {
    return enabled && actor != null && (actor.equals(e.getUUID()) || e == boat);
  }

  static void log(Entity e, String s) {
    System.out.println(
        "D3 "
            + (e.level().isClientSide ? "C" : "S")
            + " "
            + n
            + " "
            + e.level().getGameTime()
            + " "
            + e.getUUID()
            + " "
            + s
            + " "
            + e.position()
            + " "
            + e.getDeltaMovement()
            + " "
            + e.fallDistance);
  }

  // Discontinuities only: match the integrated client's exact fixture teleport destination.
  static volatile Vec3 resetDestination;
  static final ThreadLocal<Integer> seq = ThreadLocal.withInitial(() -> 0);

  public static Vec3 start(Entity e, Vec3 d) {
    if (!tracked(e)) return d;
    var target = resetDestination;
    if (e.level().isClientSide && target != null && e.position().distanceToSqr(target) < 1e-8) {
      log(e,"RESET_ACK");
      e.fallDistance = 0;
      resetDestination = null;
    }
    seq.set(seq.get() + 1);
    Vec3 out = d;
    String cells = "";
    if (owns(e) && e.level().isClientSide && (!Double.isFinite(d.length()) || d.length() >= 10)) {
      log(e, "REJECT " + seq.get());
      return Vec3.ZERO;
    }
    if (d.length() < 10) {
      var b = e.getBoundingBox();
      double f = 1;
      for (var p :
          BlockPos.betweenClosedStream(b.expandTowards(d).deflate(.001))
              .map(BlockPos::immutable)
              .toList()) {
        if (!e.level().hasChunkAt(p)) {
          if (owns(e) && e.level().isClientSide) f = 0;
          continue;
        }
        var state = e.level().getBlockState(p);
        for (String id : run)
          if (state.is(ModBlocks.LEGACY.get(id).get())) {
            var region = new AABB(p).inflate(b.getXsize() / 2, b.getYsize() / 2, b.getZsize() / 2);
            if (!region.contains(b.getCenter())
                && region.clip(b.getCenter(), b.getCenter().add(d)).isEmpty()) continue;
            double depth = Math.max(0, p.getY() + 1 - e.getY());
            f = Math.min(f, Prototype.drag(id, depth));
            cells += id + "@" + p.asLong() + ";";
          }
      }
      if (f < 1 && owns(e) && e.level().isClientSide) {
        out = new Vec3(d.x * f, Math.max(-.18, d.y * f), d.z * f);
        e.setDeltaMovement(out);
      }
    }
    log(e, "MOVE " + seq.get() + " " + d + " " + out + " " + e.getBoundingBox() + " " + cells);
    return out;
  }

  public static void end(Entity e) {
    if (tracked(e)) log(e, "END " + seq.get());
  }

  @SubscribeEvent
  public static void tick(TickEvent.PlayerTickEvent event) {
    if (!enabled
        || !ids.containsAll(run)
        || !(event.player instanceof ServerPlayer p)
        || p.server.isDedicatedServer()
        || !p.server.isSingleplayerOwner(p.getGameProfile())
        || !p.server
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("D3Scratch")) return;
    if (event.phase != TickEvent.Phase.END) return;
    if (actor == null) {
      actor = p.getUUID();
      center = new BlockPos(p.getBlockX(), 190, p.getBlockZ());
      p.setGameMode(GameType.SURVIVAL);
    }
    int t = ++n;
    var l = p.serverLevel();
    int step = t % 125;
    if (t < duration() && step == 1) {
      String id = run.get(t / 125);
      for (int x = -4; x <= 4; x++)
        for (int z = -4; z <= 4; z++)
          for (int y = -4; y <= 0; y++) {
            String mat = x >= 2 ? run.get((t / 125 + 1) % run.size()) : id;
            l.setBlock(
                center.offset(x, y, z),
                y == -4
                    ? Blocks.STONE.defaultBlockState()
                    : ModBlocks.LEGACY.get(mat).get().defaultBlockState(),
                2);
          }
      tp(p, 0, 4);
      p.setAirSupply(300);
      p.setHealth(20);
      log(p, "POOL " + id);
    }
    if (t < duration() && step == 73) tp(p, 0, -1.6);
    if (t < duration() && step == 101) tp(p, 0, 3);
    if (t == duration() + 1) {
      for (int x = -3; x <= 3; x++)
        for (int z = -3; z <= 3; z++)
          for (int y = -3; y <= 0; y++)
            l.setBlock(center.offset(x, y, z), Blocks.WATER.defaultBlockState(), 2);
      tp(p, 0, -1.5);
    }
    if (t == duration() + 62) tp(p, 0, 4);
    if (t == duration() + 62) {
      for (int x = -4; x <= 4; x++)
        for (int z = -4; z <= 4; z++)
          for (int y = -3; y <= 0; y++)
            l.setBlock(
                center.offset(x, y, z),
                ModBlocks.LEGACY.get(z < 2 ? "quicksand" : "mud").get().defaultBlockState(),
                2);
      boat = new Boat(l, center.getX() + .5, 192, center.getZ() + .5);
      l.addFreshEntity(boat);
    }
    if (boat != null) {
      if (t == duration() + 262) log(p, "mount=" + p.startRiding(boat, true));
      if (t == duration() + 306) p.stopRiding();
      log(boat, "BOAT " + boat.getYRot() + " " + boat.getPassengers().size());
    }
    log(p, "TICK " + p.getAirSupply() + " " + p.isShiftKeyDown());
  }

  static void tp(ServerPlayer p, double x, double h) {
    p.teleportTo(center.getX() + .5 + x, 190 + h, center.getZ() + .5);
    if (Boolean.getBoolean("dev003.resetControl")) resetDestination = p.position();
    p.setDeltaMovement(Vec3.ZERO);
    p.fallDistance = 0;
    log(p, "RESET");
  }
}
