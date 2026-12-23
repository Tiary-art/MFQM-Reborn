package dev007;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = "mfqm")
public final class SnapshotGate {
  static boolean attempted, active;
  static Matrix4f view;
  static Runnable reset = () -> {};
  static int calls, accepted, vertices, drawn, washed, dirty;
  static String status = "NO_BODY";

  static void log(String msg) {
    if (Boolean.getBoolean("dev007.ysmTrace")) System.out.println("[MFQM-S3] " + msg);
  }

  @SubscribeEvent
  public static void tick(TickEvent.ClientTickEvent e) {
    if (e.phase != TickEvent.Phase.END) return;
    if (!attempted) {
      attempted = true;
      if (!Boolean.getBoolean("dev007.ysm3") || !Boolean.getBoolean("dev004.coat")) return;
      var mod = ModList.get().getModContainerById("ysm");
      if (mod.isEmpty()
          || !mod.get().getModInfo().getVersion().toString().equals("3.0-snap2-forge+mc1.20.1")) {
        log("ABSENT_OR_UNSUPPORTED");
        return;
      }
      try {
        SnapshotCoat.install();
        active = true;
        log("REGISTERED");
      } catch (LinkageError | RuntimeException x) {
        log("DISABLED " + x.getClass().getSimpleName());
      }
    }
    var p = Minecraft.getInstance().player;
    if (active && p != null && p.tickCount % 40 == 0) {
      log(
          "events="
              + calls
              + " captured="
              + accepted
              + " vertices="
              + vertices
              + " dirty="
              + dirty
              + " drawn="
              + drawn
              + " washed="
              + washed
              + " "
              + status);
      calls = accepted = vertices = drawn = washed = 0;
      status = "NO_BODY";
    }
  }

  @SubscribeEvent
  public static void stage(RenderLevelStageEvent e) {
    if (!active) return;
    if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS)
      view = new Matrix4f(e.getPoseStack().last().pose()).invert();
    if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) view = null;
  }

  @SubscribeEvent
  public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
    view = null;
    reset.run();
  }

  @SubscribeEvent
  public static void reload(TextureStitchEvent.Post e) {
    reset.run();
  }

  @SubscribeEvent
  public static void vanilla(RenderPlayerEvent.Post e) {
    if (view != null && e.getEntity() == Minecraft.getInstance().player) reset.run();
  }
}
