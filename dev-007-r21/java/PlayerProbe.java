package dev007r21;

import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod.EventBusSubscriber(modid = "mfqm", value = Dist.CLIENT)
public final class PlayerProbe {
  static final boolean TRACE = Boolean.getBoolean("dev007.ysmTrace");
  static final Watch w = new Watch();
  static String version = "UNKNOWN", route = "", lastPhase = "";
  static boolean started, failed, warned;
  static Path file;
  static Object renderer;
  static final StringBuilder samples = new StringBuilder();

  static Watch.Gate gate() {
    var m = Minecraft.getInstance();
    var s = m.getSingleplayerServer();
    var camera = m.getCameraEntity();
    String scene =
        m.player != null && m.level != null
            ? "WORLD"
            : m.screen instanceof TitleScreen ? "MENU" : "LOAD";
    return new Watch.Gate(
        scene,
        m.player != null,
        m.level != null,
        FMLEnvironment.dist == Dist.CLIENT,
        s != null,
        s == null ? null : !s.isPublished(),
        dev004.Motion.local(),
        m.screen == null,
        m.options == null ? null : !m.options.getCameraType().isFirstPerson(),
        camera == null || m.player == null ? null : camera == m.player,
        !version.equals("UNSUPPORTED"),
        Meter.ENABLED);
  }

  static void line(String msg) {
    if (failed) return;
    try {
      if (file == null) {
        var dir = Minecraft.getInstance().gameDirectory.toPath().resolve("logs");
        Files.createDirectories(dir);
        file =
            Files.createFile(
                dir.resolve(
                    "mfqm-ysm-r21-"
                        + LocalDateTime.now()
                            .format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS"))
                        + ".log"));
        com.mojang.logging.LogUtils.getLogger().info("DEV-007-R2.1 logs/{}", file.getFileName());
      }
      Files.writeString(file, msg + "\n", StandardOpenOption.APPEND);
    } catch (Exception ex) {
      failed = true;
      com.mojang.logging.LogUtils.getLogger()
          .error("DEV-007-R2.1 日志写入失败，请检查 logs 权限和空间 {}", ex.getClass().getSimpleName());
    }
  }

  static void report(String tag) {
    line(
        samples.toString()
            + tag
            + " tick="
            + w.age
            + " scene="
            + gate()
            + " stop="
            + w.status()
            + " duration="
            + (w.age - w.since)
            + " previous="
            + w.lastFailure
            + " previousTicks="
            + w.lastDuration
            + " hooksSeen(buffer/full/end/split/bulk)="
            + Meter.bufferSeen
            + "/"
            + Meter.fullSeen
            + "/"
            + Meter.endSeen
            + "/"
            + Meter.splitSeen
            + "/"
            + Meter.bulkSeen
            + " windows="
            + w.get("windows")
            + " YSM="
            + w.get("YSM.post")
            + " VANILLA="
            + w.get("VANILLA.post")
            + " total="
            + w.total
            + " delta="
            + w.interval()
            + " "
            + hint());
    samples.setLength(0);
  }

  @SubscribeEvent
  public static void tick(TickEvent.ClientTickEvent e) {
    if (!TRACE || e.phase != TickEvent.Phase.END) return;
    if (!started) {
      started = true;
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
          "DEV-007-R2.1 DIAGNOSTIC_ONLY START ysm="
              + version
              + " sample="
              + Boolean.getBoolean("dev007.ysm")
              + " trace="
              + TRACE
              + " coat="
              + Boolean.getBoolean("dev004.coat")
              + " maid="
              + System.getProperty("dev007.maid", "true").equalsIgnoreCase("true")
              + " skins="
              + Boolean.getBoolean("dev007.skins")
              + " ?=UNKNOWN");
    }
    w.heartbeat(gate());
    if (w.age % 100 == 0) report("PERIODIC");
    var p = Minecraft.getInstance().player;
    if (failed && !warned && p != null) {
      warned = true;
      p.displayClientMessage(Component.literal("MFQM R2.1 日志写入失败，请检查 logs 权限和空间"), false);
    }
  }

  static String hint() {
    String c = w.cause;
    if (c.contains("SWITCH")) return "请开启 dev007.ysm";
    if (c.contains("VERSION")) return "请核对 YSM 版本";
    if (c.contains("PLAYER") || c.contains("LEVEL")) return "等待进入世界";
    if (c.contains("LOCAL")) return "请进入未开放局域网的单人世界";
    if (c.contains("SCREEN")) return "请关闭菜单";
    if (c.contains("THIRD")) return "请按 F5 切第三人称";
    if (c.contains("CAMERA")) return "请恢复玩家相机";
    return switch (w.status()) {
      case "NO_CUTOUT_OR_SAFE_FALLBACK", "NO_WINDOW" -> "等待世界渲染入口";
      case "NO_SCOPE", "UNPAIRED" -> "主体未配对，请回传日志";
      case "NO_BUFFER" -> "未见缓冲请求，请回传日志";
      case "NO_GEOMETRY" -> "未见写入，请回传日志";
      default -> "已记录写入，可接触流沙";
    };
  }

  @SubscribeEvent
  public static void hud(RenderGuiEvent.Post e) {
    if (!TRACE || !started) return;
    var g = e.getGuiGraphics();
    var f = Minecraft.getInstance().font;
    g.drawString(f, "R2.1 " + hint(), 5, 30, 0xffffff);
    g.drawString(
        f,
        "窗口 "
            + w.get("windows")
            + " YSM "
            + w.get("YSM.post")
            + " 原版 "
            + w.get("VANILLA.post")
            + " "
            + (failed ? "日志失败" : w.status()),
        5,
        41,
        0xffdb75);
  }

  static void close() {
    if (w.armed && w.entered) w.inc(route + ".unpaired");
    Meter.stop();
    renderer = null;
    w.close();
  }

  @SubscribeEvent
  public static void frame(TickEvent.RenderTickEvent e) {
    if (!TRACE) return;
    close();
    if (e.phase == TickEvent.Phase.START) w.frame();
  }

  @SubscribeEvent
  public static void level(RenderLevelStageEvent e) {
    if (!TRACE) return;
    w.inc("level");
    if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) {
      w.inc("cutout");
      if (gate().check(w, "stage").isEmpty()) w.open(true, true);
    }
    if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
      w.inc("afterEntities");
      close();
    }
  }

  @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
  public static void player(RenderPlayerEvent.Pre e) {
    if (!TRACE) return;
    w.inc("playerPre");
    if (e.isCanceled()) w.inc("playerCancel");
    if (e.getEntity() == Minecraft.getInstance().player) w.inc("selfPlayerPre");
  }

  @SubscribeEvent
  public static void playerPost(RenderPlayerEvent.Post e) {
    if (TRACE) w.inc("playerPost");
  }

  static boolean worldStack() {
    try {
      return StackWalker.getInstance()
          .walk(
              s ->
                  s.limit(100)
                      .anyMatch(
                          f ->
                              f.getClassName().equals("net.minecraft.client.renderer.LevelRenderer")
                                  && (f.getMethodName().equals("renderEntity")
                                      || f.getMethodName().equals("m_109517_"))));
    } catch (RuntimeException ex) {
      return false;
    }
  }

  @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
  public static void begin(RenderLivingEvent.Pre<?, ?> e) {
    if (!TRACE) return;
    w.inc("livingPre");
    if (e.isCanceled()) w.inc("livingCancel");
    if (e.getEntity() != Minecraft.getInstance().player) return;
    w.inc("selfLiving");
    var r = e.getRenderer();
    boolean custom = version.equals("2.6.5") && r.getClass().getName().equals(Meter.PLAYER);
    String kind = custom ? "YSM" : r instanceof PlayerRenderer ? "VANILLA" : "OTHER";
    w.inc(kind + ".match");
    if (e.isCanceled() || kind.equals("OTHER") || w.entered || !gate().check(w, "body").isEmpty())
      return;
    if (!w.armed && (w.used || w.age < w.next)) {
      w.inc(w.used ? "duplicate" : "interval");
      return;
    }
    if (!worldStack()) {
      w.inc("unsafeStack");
      return;
    }
    if (!w.armed && !w.open(false, true)) return;
    renderer = r;
    route = kind;
    w.enter(route);
    Meter.start(custom);
  }

  @SubscribeEvent(priority = EventPriority.HIGHEST)
  public static void end(RenderLivingEvent.Post<?, ?> e) {
    if (!TRACE) return;
    w.inc("livingPost");
    if (renderer == null
        || e.getRenderer() != renderer
        || e.getEntity() != Minecraft.getInstance().player) return;
    Meter.stop();
    renderer = null;
    w.finish(route, Meter.returned, Meter.pos + Meter.uv + Meter.full + Meter.bulk + Meter.end);
    int[] counts = {
      Meter.returned,
      Meter.builder,
      Meter.pos,
      Meter.uv,
      Meter.end,
      Meter.full,
      Meter.bulk,
      Meter.finiteXYZ,
      Meter.finiteUV,
      Meter.draw,
      Meter.checked
    };
    String[] names = {
      "requests",
      "builders",
      "pos",
      "uv",
      "end",
      "full",
      "bulk",
      "finiteXYZ",
      "finiteUV",
      "drawStack",
      "checked"
    };
    samples.append(
        "tick=" + w.age + " phase=" + phase() + " route=" + route + " result=" + w.lastResult);
    for (int i = 0; i < names.length; i++) {
      w.add(route + "." + names[i], counts[i]);
      samples.append(" " + names[i] + "=" + counts[i]);
    }
    samples.append(" faces=UNKNOWN contacts=UNKNOWN overlayDrawn=0\n");
  }

  @SubscribeEvent
  public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
    if (TRACE && started) {
      close();
      report("EXIT");
      lastPhase = "";
      w.next = 0;
    }
  }

  static String phase() {
    var p = Minecraft.getInstance().player;
    if (p.isInWater()) return "WATER";
    var box = p.getBoundingBox().deflate(.0001);
    for (var b :
        net.minecraft.core.BlockPos.betweenClosed(
            net.minecraft.core.BlockPos.containing(box.minX, box.minY, box.minZ),
            net.minecraft.core.BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
      var c = art.tiary.mfqm.coating.MudContact.cell(p.level(), b);
      if (c != null
          && c.kind() == 1
          && box.minY < b.getY() + c.height()
          && box.maxY > b.getY() + c.floor()) {
        lastPhase = "CONTACT";
        return "CONTACT";
      }
    }
    return !lastPhase.isEmpty() ? "LEFT" : "DRY";
  }
}
