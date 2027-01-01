package dev007r2;

import java.io.IOException;
import java.nio.file.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "mfqm", value = Dist.CLIENT)
public final class PlayerProbe {
  static int age, next, windows, ysm, vanilla, unknown;
  static boolean ready, blocked, world, armed, custom;
  static String version = "UNKNOWN", last = "", phase = "DRY";
  static Path file;
  static Object renderer, lastTexture;
  static boolean touched;

  static void line(String msg) {
    if (blocked) return;
    try {
      if (!ready) {
        file = Minecraft.getInstance().gameDirectory.toPath().resolve("logs/mfqm-ysm-r2.log");
        Files.createDirectories(file.getParent());
        if (Files.exists(file))
          Files.copy(
              file,
              file.resolveSibling("mfqm-ysm-r2.previous.log"),
              StandardCopyOption.REPLACE_EXISTING);
        Files.writeString(file, "DEV-007-R2 DIAGNOSTIC_ONLY\n");
        com.mojang.logging.LogUtils.getLogger().info("DEV-007-R2 diagnostic: logs/mfqm-ysm-r2.log");
        ready = true;
      }
      Files.writeString(file, msg + "\n", StandardOpenOption.APPEND);
    } catch (IOException | RuntimeException ex) {
      blocked = true;
      com.mojang.logging.LogUtils.getLogger()
          .warn("DEV-007-R2 diagnostic unavailable: {}", ex.getClass().getSimpleName());
    }
  }

  @SubscribeEvent
  public static void tick(TickEvent.ClientTickEvent e) {
    if (!Boolean.getBoolean("dev007.ysmTrace") || e.phase != TickEvent.Phase.END || blocked) return;
    if (!ready) {
      version =
          ModList.get()
              .getModContainerById("yes_steve_model")
              .map(
                  c ->
                      c.getModInfo().getVersion().toString().equals("2.6.5-forge+mc1.20.1")
                          ? "2.6.5"
                          : "UNSUPPORTED")
              .orElse("ABSENT");
      line(
          "START ysm="
              + version
              + " enabled="
              + Meter.ENABLED
              + " coat="
              + Boolean.getBoolean("dev004.coat"));
    }
    age++;
    if (renderer != null || armed) close();
    if (age % 100 == 0 && Minecraft.getInstance().player != null) summary("PERIODIC");
  }

  static boolean valid() {
    var mc = Minecraft.getInstance();
    return ready
        && !blocked
        && Meter.ENABLED
        && !version.equals("UNSUPPORTED")
        && mc.player != null
        && dev004.Motion.local()
        && mc.screen == null
        && !mc.options.getCameraType().isFirstPerson()
        && mc.getCameraEntity() == mc.player;
  }

  static String phase() {
    var p = Minecraft.getInstance().player;
    if (p.isInWater()) return "WATER";
    var box = p.getBoundingBox().deflate(.0001);
    for (var b : net.minecraft.core.BlockPos.betweenClosed(net.minecraft.core.BlockPos.containing(box.minX,box.minY,box.minZ),net.minecraft.core.BlockPos.containing(box.maxX,box.maxY,box.maxZ))) {
      var c = art.tiary.mfqm.coating.MudContact.cell(p.level(), b);
      if (c != null
          && c.kind() == 1
          && box.minY < b.getY() + c.height()
          && box.maxY > b.getY() + c.floor()) {
        touched = true;
        return "CONTACT";
      }
    }
    return touched ? "LEFT" : "DRY";
  }

  static void close() {
    Meter.stop();
    if (armed) {
      unknown++;
      line(
          "tick="
              + age
              + " phase="
              + phase
              + " route=UNKNOWN reason="
              + (renderer != null ? "UNPAIRED" : "NO_SCOPE")
              + " faces=UNKNOWN contacts=UNKNOWN overlayDrawn=0");
    }
    renderer = null;
    world = armed = false;
  }

  @SubscribeEvent
  public static void level(RenderLevelStageEvent e) {
    if (!ready) return;
    if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) {
      close();
      world = valid();
      if (world && age >= next) {
        phase = phase();
        armed = true;
        next = age + 20;
        windows++;
      }
    }
    if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) close();
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void begin(RenderLivingEvent.Pre<?, ?> e) {
    if (!armed || renderer != null || e.getEntity() != Minecraft.getInstance().player) return;
    var r = e.getRenderer();
    custom = version.equals("2.6.5") && r.getClass().getName().equals(Meter.PLAYER);
    if (!custom && !(r instanceof PlayerRenderer)) return;
    renderer = r;
    Meter.start(custom);
  }

  @SubscribeEvent(priority = EventPriority.HIGHEST)
  public static void end(RenderLivingEvent.Post<?, ?> e) {
    if (!armed
        || renderer == null
        || renderer != e.getRenderer()
        || e.getEntity() != Minecraft.getInstance().player) return;
    Meter.stop();
    armed = false;
    renderer = null;
    String route = custom ? "YSM" : "VANILLA";
    if (custom) ysm++;
    else vanilla++;
    Object id = null;
    try {
      id =
          ((net.minecraft.client.renderer.entity.EntityRenderer) e.getRenderer())
              .getTextureLocation(e.getEntity());
    } catch (RuntimeException ignored) {
    }
    if (!last.equals(route) || !java.util.Objects.equals(id, lastTexture))
      line("SEGMENT tick=" + age + " route=" + route + " reason=ROUTE_OR_TEXTURE model=UNKNOWN");
    last = route;
    lastTexture = id;
    line(
        "tick="
            + age
            + " phase="
            + phase
            + " route="
            + route
            + " returns="
            + Meter.returned
            + " builders="
            + Meter.builder
            + " otherConsumer="
            + (Meter.returned - Meter.builder)
            + " pos="
            + Meter.pos
            + " uv="
            + Meter.uv
            + " end="
            + Meter.end
            + " full="
            + Meter.full
            + " bulk="
            + Meter.bulk
            + " drawStack="
            + Meter.draw
            + "/"
            + Meter.checked
            + " faces=UNKNOWN contacts=UNKNOWN overlayDrawn=0 reason=DIAGNOSTIC_ONLY");
  }

  static void summary(String tag) {
    line(
        tag
            + " tick="
            + age
            + " windows="
            + windows
            + " YSM="
            + ysm
            + " VANILLA="
            + vanilla
            + " UNKNOWN="
            + unknown);
  }

  @SubscribeEvent
  public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
    if (ready) {
      close();
      summary("EXIT");
      lastTexture = null;
      last = "";
      touched = false;
      windows = ysm = vanilla = unknown = 0;
    }
  }
}
