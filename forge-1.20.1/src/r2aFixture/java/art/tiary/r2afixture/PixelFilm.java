package art.tiary.r2afixture;

import art.tiary.mfqm.client.coating.PixelSkin;
import com.mojang.blaze3d.platform.NativeImage;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "r2afixture", value = Dist.CLIENT)
public final class PixelFilm {
  private static java.util.concurrent.CompletableFuture<Void> reloading;
  private static int ticks, lastFrame = -1;
  private static String stage = "boot";

  private static void command(Minecraft mc, String s) {
    stage = s;
    mc.player.connection.sendCommand("pixel_scene " + s);
  }

  @SubscribeEvent
  public static void tick(TickEvent.ClientTickEvent e) {
    if (System.getProperty("mfqm.pixel.output") == null
        || !Boolean.getBoolean("mfqm.pixel.scene")
        || e.phase != TickEvent.Phase.END) return;
    var mc = Minecraft.getInstance();
    if (mc.player == null || mc.level == null) return;
    if (mc.screen instanceof net.minecraft.client.gui.screens.DeathScreen
        && Boolean.getBoolean("mfqm.pixel.networkLifecycle")) {
      mc.player.respawn();
      mc.setScreen(null);
    }
    if (mc.screen != null) return;
    if (ticks == 399 && reloading != null) {
      if (!reloading.isDone()) return;
      reloading.join();
    }
    ++ticks;
    if (Boolean.getBoolean("mfqm.boundary.room")) {
      BoundaryFilm.tick(mc);
      return;
    }
    if (mc.player.getGameProfile().getName().equals("MudObserver")) {
      if (ticks % 15 == 0)
        for (var other : mc.level.players())
          if (other != mc.player) {
            var mask = PixelSkin.mask(other);
            com.mojang.logging.LogUtils.getLogger()
                .info(
                    "PIXEL_OBSERVER {} dirty={} hash={} self={} skin={} {}",
                    other.getUUID(),
                    Arrays.stream(mask).filter(x -> x != 0).count(),
                    Arrays.hashCode(mask),
                    Arrays.stream(PixelSkin.mask(mc.player)).filter(x -> x != 0).count(),
                    other.getSkinTextureLocation(),
                    PixelSkin.metrics());
          }
      if (ticks > 3600) mc.stop();
      return;
    }
    if (Boolean.getBoolean("mfqm.pixel.oldExample")) {
      var old = art.tiary.mfqm.state.SinkCapability.get(mc.player);
      if (old != null) {
        old.residueType = "mud";
        old.residueTicks = 450;
      }
    }

    if(Boolean.getBoolean("mfqm.pixel.p1") && System.getProperty("mfqm.pixel.reopen")==null){
      P1Film.tick(mc);return;
    }
    if (System.getProperty("mfqm.pixel.reopen") != null) {
      if (ticks == 40) {
        mc.player.connection.sendCommand("pixel_scene record");
        dump(mc, "reopen");
      }
      if (ticks == 60) mc.stop();
      return;
    }
    switch (ticks) {
      case 15 -> {
        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        mc.options.hideGui = true;
        command(mc, "clean");
      }
      case 60 -> dump(mc, "clean");
      case 75 -> command(mc, "right");
      case 99 ->
          command(mc, "out"); // Wait for the last accepted contact before the reference export.
      case 110 -> dump(mc, "right");
      case 118 -> {
        command(mc, "lift");
        mc.player.swing(InteractionHand.MAIN_HAND);
      }
      case 124, 129, 134, 139, 144 -> mc.player.swing(InteractionHand.MAIN_HAND);
      case 150 -> dump(mc, "lift");
      case 165 -> command(mc, "ankle");
      case 198 -> dump(mc, "ankle");
      case 210 -> command(mc, "knee");
      case 242 -> dump(mc, "knee");
      case 250 -> command(mc, "waist");
      case 285 -> dump(mc, "waist");
      case 300 -> command(mc, "out");
      case 318 -> command(mc, "wash");
      case 330 -> command(mc, "out");
      case 345 -> dump(mc, "wash");
      case 365 -> {
        dump(mc, "out");
        mc.options.setCameraType(CameraType.FIRST_PERSON);
        mc.options.hideGui = false;
        reloading = mc.reloadResourcePacks();
      }
      case 400 -> {
        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        mc.options.hideGui = true;
      }
      case 430 -> {
        dump(mc, "reload");
        mc.player.connection.sendCommand("pixel_scene record");
      }
      case 435 -> {
        if (Boolean.getBoolean("mfqm.pixel.poseExperiment")) command(mc, "pose");
      }
      case 440, 445, 450 -> {
        if (Boolean.getBoolean("mfqm.pixel.poseExperiment"))
          mc.player.swing(InteractionHand.MAIN_HAND);
        else if (ticks == 450 && !Boolean.getBoolean("mfqm.pixel.networkLifecycle")) mc.stop();
      }
      case 470 -> {
        if (Boolean.getBoolean("mfqm.pixel.poseExperiment")) {
          dump(mc, "pose");
          mc.stop();
        }
      }
        /* mixed-session lifecycle */
      case 451 -> {
        if (!Boolean.getBoolean("mfqm.pixel.networkLifecycle")
            && !Boolean.getBoolean("mfqm.pixel.poseExperiment")) mc.stop();
      }
      case 465 -> {
        if (Boolean.getBoolean("mfqm.pixel.networkLifecycle"))
          mc.player.connection.sendCommand("pixel_scene dimension");
      }
      case 515 -> {
        dump(mc, "dimension");
        mc.player.connection.sendCommand("pixel_scene back");
      }
      case 550 -> mc.player.connection.sendCommand("pixel_scene death");
      case 610 -> {
        dump(mc, "respawn");
        mc.player.connection.sendCommand("pixel_scene record");
      }
      case 640 -> mc.stop();
    }
  }

  private static Path dir() {
    return Path.of(System.getProperty("mfqm.pixel.output"));
  }

  static void dump(Minecraft mc, String label) {
    try {
      Files.createDirectories(dir());
      mc.player.getSkinTextureLocation(); // Resolve any accepted delta before comparing its frame
      // texture.
      var data = PixelSkin.mask(mc.player);
      var skin = PixelSkin.diagnosticImage(mc.player, true);
      var painted = PixelSkin.diagnosticImage(mc.player, false);
      int opacityErrors = 0, cleanErrors = 0, dirty = 0;
      StringBuilder rows = new StringBuilder("u,v,sample,rgba\n");
      try (var mask = new NativeImage(64, 64, true)) {
        for (int i = 0; i < 4096; i++) {
          int x = i % 64, y = i / 64, v = data[i];
          int rgba = painted.getPixelRGBA(x, y);
          if (v != 0) {
            dirty++;
            if (rgba >>> 24 != 255) opacityErrors++;
            rows.append(x + "," + y + "," + v + "," + Integer.toUnsignedString(rgba) + "\n");
            mask.setPixelRGBA(x, y, 0xff00ff00);
          } else if (rgba != skin.getPixelRGBA(x, y)) cleanErrors++;
        }
        mask.writeToFile(dir().resolve(label + "-mask.png").toFile());
      }
      Files.writeString(dir().resolve(label + ".csv"), rows.toString());
      painted.writeToFile(dir().resolve(label + "-derived.png").toFile());
      com.mojang.logging.LogUtils.getLogger()
          .info(
              "PIXEL_RESULT {} model={} dirty={} hash={} alphaErrors={} cleanErrors={} {}",
              label,
              mc.player.getModelName(),
              dirty,
              Arrays.hashCode(data),
              opacityErrors,
              cleanErrors,
              PixelSkin.metrics());
    } catch (Exception ex) {
      throw new RuntimeException(ex);
    }
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void frame(TickEvent.RenderTickEvent e) throws Exception {
    if (System.getProperty("mfqm.pixel.output") == null
        || !Boolean.getBoolean("mfqm.pixel.scene")
        || e.phase != TickEvent.Phase.END
        || System.getProperty("mfqm.pixel.reopen") != null
        || ticks < 50
        || (Boolean.getBoolean("mfqm.pixel.p1") ? ticks-lastFrame<6 : ticks % 4 != 0)
        || ticks == lastFrame) return;
    lastFrame = ticks;
    var mc = Minecraft.getInstance();
    Files.createDirectories(dir().resolve("frames"));
    try (var image = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
      image.writeToFile(dir().resolve(String.format("frames/%04d-%s.png", ticks, Boolean.getBoolean("mfqm.pixel.p1") ? P1Film.label : stage)).toFile());
    }
  }
}
