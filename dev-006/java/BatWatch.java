package dev006;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.LightLayer;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "mfqm")
public final class BatWatch {
  static final boolean enabled = Boolean.getBoolean("dev006.bats");
  static final Map<Bat, String> reasons = new WeakHashMap<>();

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void spawn(MobSpawnEvent.FinalizeSpawn e) {
    if (enabled && e.getEntity() instanceof Bat b && !b.level().isClientSide)
      reasons.put(b, e.getSpawnType().name());
  }

  @SubscribeEvent
  public static void join(EntityJoinLevelEvent e) {
    if (enabled && e.getEntity() instanceof Bat b)
      log(b, e.loadedFromDisk() ? "DISK" : "JOIN", reasons.remove(b));
  }

  @SubscribeEvent
  public static void leave(EntityLeaveLevelEvent e) {
    if (enabled && e.getEntity() instanceof Bat b) log(b, "UNLOAD", null);
  }

  @SubscribeEvent
  public static void tick(LivingEvent.LivingTickEvent e) {
    if (enabled && e.getEntity() instanceof Bat b && b.tickCount % 20 == 0) log(b, "TRACK", null);
  }

  static void log(Bat b, String kind, String reason) {
    if (!(b.level() instanceof ServerLevel w)) return;
    var p = b.blockPosition();
    var user = w.getNearestPlayer(b, -1);
    var around = new StringBuilder();
    for (var d : net.minecraft.core.Direction.values()) {
      var n = p.relative(d);
      around.append(w.hasChunkAt(n) ? w.getBlockState(n) : "?").append(';');
    }
    System.out.println(
        "BAT6 "
            + kind
            + " "
            + b.getUUID()
            + " "
            + w.getGameTime()
            + " "
            + w.getDayTime()
            + " "
            + w.dimension().location()
            + " "
            + (reason == null ? "UNKNOWN" : reason)
            + " "
            + b.getX()
            + " "
            + b.getY()
            + " "
            + b.getZ()
            + " "
            + w.getSeaLevel()
            + " "
            + w.getBrightness(LightLayer.SKY, p)
            + " "
            + w.getBrightness(LightLayer.BLOCK, p)
            + " "
            + w.getMaxLocalRawBrightness(p)
            + " "
            + w.canSeeSky(p)
            + " "
            + (user == null ? -1 : b.distanceTo(user))
            + " "
            + around);
  }
}
