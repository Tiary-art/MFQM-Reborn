package trial;

import art.tiary.mfqm.physics.*;
import art.tiary.mfqm.registry.ModBlocks;
import art.tiary.mfqm.state.SinkCapability;
import java.util.Locale;
import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "r2afixture")
public class EyeTrial {
  static volatile int tick;
  static final boolean HOLD = Boolean.getBoolean("r4.hold");

  // Fixed input on both sides for an independent threshold assay. Never force the HUD,
  // eye flags, render outcome or air. Not a movement trial.
  static void hold(Player p, int t) {
    int u = t % LEN;
    double top = t < LEN ? 151 : 150 + 8. / 9;
    double depth = u < 60 || u >= 140 ? (t < LEN ? 1.424 : 1.314) : u < 80 ? 1.61 : 1.63;
    p.setPos(20.5, top - depth, 18.5);
    p.xo = p.xOld = p.getX();
    p.yo = p.yOld = p.getY();
    p.zo = p.zOld = p.getZ();
    p.setDeltaMovement(Vec3.ZERO);
  }

  static final String[] IDS = {
    "quicksand", "soft_quicksand", "mud", "bog", "morass", "bog", "quicksand", "bog"
  };
  static final int LEN = 158;

  static String sample(Player p) {
    var c = ContactSampler.sample(p.level(), p);
    var pos = BlockPos.containing(p.getEyePosition());
    var state = p.level().getBlockState(pos);
    var data = SinkCapability.get(p);
    double top =
        state.getBlock() instanceof SinkingMedium b
            ? pos.getY()
                + (p.level().getBlockState(pos.above()).is(b instanceof Block a ? a : Blocks.AIR)
                    ? 1
                    : b.surfaceHeight(state, p.level(), pos))
            : Double.NaN;
    return String.format(
        Locale.ROOT,
        "%d %.0f %.4f %.5f %.5f %.5f %.5f %b %d %s %s %.1f %b",
        p.tickCount,
        data.immersion * 100,
        c.depthBlocks(),
        p.getY(),
        p.getEyeY(),
        c.surface(),
        top,
        c.eyes(),
        p.getAirSupply(),
        p.getPose(),
        state,
        p.getHealth(),
        p.hasEffect(MobEffects.WATER_BREATHING));
  }

  static void pool(ServerPlayer p, int n) {
    var s = ModBlocks.LEGACY.get(IDS[n]).get().defaultBlockState();
    for (int y = -4; y <= 4; y++)
      for (int x = -3; x <= 3; x++)
        for (int z = -3; z <= 3; z++) {
          var state =
              y > 0
                  ? Blocks.AIR.defaultBlockState()
                  : y == -4 || Math.abs(x) == 3 || Math.abs(z) == 3
                      ? Blocks.STONE.defaultBlockState()
                      : s;
          if (n == 5 && y == 0 && state == s) state = s.setValue(LiquidBlock.LEVEL, 3);
          if (n == 6 && y == 0 && state == s)
            state = ModBlocks.LEGACY.get("soft_quicksand").get().defaultBlockState();
          p.level().setBlock(new BlockPos(20 + x, 150 + y, 18 + z), state, 2);
        }
  }

  @SubscribeEvent
  public static void run(TickEvent.PlayerTickEvent event) {
    if (!Boolean.getBoolean("r4.eye")
        || event.phase != TickEvent.Phase.END
        || !(event.player instanceof ServerPlayer p)
        || p.tickCount < 80
        || p.server.isDedicatedServer()
        || !p.server.isSingleplayerOwner(p.getGameProfile())
        || !p.server
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialFour")) return;
    int t = tick++, n = t / LEN, u = t % LEN;
    if (HOLD) {
      if (n >= 2) return;
      if (u == 0) {
        p.setGameMode(GameType.SURVIVAL);
        p.removeAllEffects();
        p.serverLevel().setDayTime(6000);
        pool(p, n == 0 ? 0 : 3);
        p.connection.teleport(20.5, 149.57, 18.5, 0, -10);
      }
      hold(p, t);
      SinkCapability.get(p).hasPrevious = false;
      System.out.println("E4 S " + t + " " + sample(p));
      return;
    }
    if (n >= IDS.length) return;
    if (u == 0) {
      p.setGameMode(n == 7 ? GameType.CREATIVE : GameType.SURVIVAL);
      p.removeAllEffects();
      p.setHealth(20);
      p.serverLevel().setDayTime(6000);
      pool(p, n);
    }
    if (n == 5 && u % 3 == 0) pool(p, n);
    if (u == 62) p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 25));
    if (u == 89 && n != 7) p.setAirSupply(2);
    double top = 151 - (n == 1 || n == 6 ? .15 : n == 3 || n == 7 ? 1. / 9 : n == 5 ? 4. / 9 : 0);
    // Controlled sections, then release to the unchanged game loop.
    double depth =
        u < 24
            ? (n == 3 || n == 7 ? 1.32 : 1.43)
            : u < 42 ? 1.58 : u < 88 ? 1.68 : u < 112 ? 1.75 : u < 128 ? 1.2 : .78;
    if (u < 24 || u == 24 || u >= 42 && u < 64 || u == 88 || u >= 112 && u <= 128) {
      p.connection.teleport(20.5, top - depth, 18.5, 0, -10);
      p.setDeltaMovement(Vec3.ZERO);
      SinkCapability.get(p).hasPrevious = false;
    }
    System.out.println("E4 S " + t + " " + sample(p));
  }

  @Mod.EventBusSubscriber(modid = "r2afixture", value = Dist.CLIENT)
  public static class Frames {
    static final java.util.Set<String> captured = new java.util.HashSet<>();

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
      if (tick == 0 || e.phase != TickEvent.Phase.END) return;
      var mc = Minecraft.getInstance();
      int u = (tick - 1) % LEN;
      if (HOLD) {
        if (tick > 2 * LEN) {
          mc.stop();
          return;
        }
        hold(mc.player, tick - 1);
        mc.options.setCameraType(
            u >= 20 && u < 40 || u >= 100 && u < 120
                ? CameraType.THIRD_PERSON_BACK
                : u >= 40 && u < 60 || u >= 120 && u < 140
                    ? CameraType.THIRD_PERSON_FRONT
                    : CameraType.FIRST_PERSON);
        return;
      }
      mc.options.setCameraType(
          u >= 10 && u < 16 || u >= 49 && u < 56
              ? CameraType.THIRD_PERSON_BACK
              : u >= 16 && u < 22 || u >= 56 && u < 62
                  ? CameraType.THIRD_PERSON_FRONT
                  : CameraType.FIRST_PERSON);
      mc.options.keyShift.setDown(u >= 72 && u < 85);
      mc.options.keyJump.setDown(u >= 129);
      if (tick > LEN * IDS.length) mc.stop();
    }

    static int light() {
      var buf = org.lwjgl.BufferUtils.createByteBuffer(16 * 16 * 4);
      var win = Minecraft.getInstance().getWindow();
      org.lwjgl.opengl.GL11.glReadPixels(
          win.getWidth() / 4, win.getHeight() * 3 / 4, 16, 16, 6408, 5121, buf);
      int max = 0;
      for (int i = 0; i < 1024; i++) if (i % 4 != 3) max = Math.max(max, buf.get(i) & 255);
      return max;
    }

    static int before;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void pre(RenderGuiEvent.Pre e) {
      if (tick > 0) before = light();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void post(RenderGuiEvent.Pre e) throws Exception {
      int t = tick - 1;
      if (t < 0 || t >= LEN * IDS.length) return;
      var mc = Minecraft.getInstance();
      var p = mc.player;
      e.getGuiGraphics().flush();
      int after = light();
      int u = t % LEN, n = t / LEN;
      String key = n + "-" + (u < 24 ? "shallow" : "deep") + "-" + mc.options.getCameraType();
      System.out.println(
          "E4 F "
              + t
              + " "
              + sample(p)
              + " "
              + mc.options.getCameraType()
              + " "
              + p.getEyePosition(e.getPartialTick()).y
              + " "
              + mc.gameRenderer.getMainCamera().getPosition().y
              + " "
              + before
              + " "
              + after
              + " "
              + mc.hitResult.getType()
              + " "
              + mc.options.keyJump.isDown());
      if (HOLD) key = n + "-" + (u < 60 ? "shallow" : "deep") + "-" + mc.options.getCameraType();
      if ((HOLD
              ? (u < 60 || u >= 80 && u < 140) && u % 20 >= 9
              : ((u >= 5 && u <= 21) || (u >= 46 && u <= 61)))
          && captured.add(key)) {
        try (var img = Screenshot.takeScreenshot(mc.getMainRenderTarget());
            var small = new com.mojang.blaze3d.platform.NativeImage(256, 144, false)) {
          img.resizeSubRectTo(0, 0, img.getWidth(), img.getHeight(), small);
          small.writeToFile(new java.io.File(System.getProperty("r4.out"), key + ".png"));
        }
      }
    }
  }
}
