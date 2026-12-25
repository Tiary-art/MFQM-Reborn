package pair;

import art.tiary.mfqm.client.coating.MaterialBrush;
import art.tiary.mfqm.coating.MudContact;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import java.io.ByteArrayInputStream;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL11;

@Mod.EventBusSubscriber(modid = "mfqm", value = Dist.CLIENT)
public final class Pair {
  static final String ID = "yes_steve_model";
  static final boolean ON = Boolean.getBoolean("dev007.ysm") && Boolean.getBoolean("dev004.coat");
  static boolean attempted, world, failed;
  static int events, callbacks, vanillaFrames, submitted, nearby, hits, water, samples, window;
  static final boolean TRACE = Boolean.getBoolean("dev007.ysmTrace");
  static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
  static boolean fileFailed;
  static int records;
  static final Path REPORT = Path.of("logs", "mfqm-pair.log");
  static int retryTick;
  static String waitKey;
  static String stage = "INIT";
  static Method player, model, cap, texture, override, skin, active, data, body, skins, first;
  static State state;
  static String rejectedKey, rejectedSkin;

  static void forgetRejected() {
    rejectedKey = null;
    rejectedSkin = null;
  }

  static String reason = "NO_EVENT";

  static void trace(String s) {
    if (!TRACE || records >= 1500) return;
    LOG.info("[MFQM-PAIR] {}", s);
    if (fileFailed) return;
    try {
      Files.createDirectories(REPORT.getParent());
      Files.writeString(
          REPORT,
          s + System.lineSeparator(),
          StandardOpenOption.CREATE,
          records++ == 0 ? StandardOpenOption.TRUNCATE_EXISTING : StandardOpenOption.APPEND);
    } catch (Exception failure) {
      fileFailed = true;
      LOG.warn("[MFQM-PAIR] file output unavailable, use latest.log");
    }
  }

  static void report() {
    var mc = Minecraft.getInstance();
    trace(
        "callbacks="
            + callbacks
            + " events="
            + events
            + " vanillaPost="
            + vanillaFrames
            + " local="
            + dev004.Motion.local()
            + " view="
            + mc.options.getCameraType()
            + " gui="
            + (mc.screen != null)
            + " status="
            + reason
            + " nearbyTicks="
            + nearby
            + " samples="
            + samples
            + " hits="
            + hits
            + " water="
            + water
            + " submitted="
            + submitted
            + (state == null ? "" : " " + state.summary()));
    callbacks = events = vanillaFrames = nearby = samples = hits = water = submitted = window = 0;
    reason = "NO_EVENT";
  }

  @SubscribeEvent
  public static void phase(RenderLevelStageEvent e) {
    if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) world = true;
    if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) world = false;
  }

  @SubscribeEvent
  public static void tick(TickEvent.ClientTickEvent e) {
    if (failed || e.phase != TickEvent.Phase.END) return;
    var mc = Minecraft.getInstance();
    if (!attempted) {
      attempted = true;
      var c = ModList.get().getModContainerById(ID);
      String info =
          "build=pair46 coat="
              + Boolean.getBoolean("dev004.coat")
              + " ysm="
              + Boolean.getBoolean("dev007.ysm")
              + " trace="
              + TRACE
              + " installed="
              + c.isPresent()
              + " supported="
              + c.map(v -> v.getModInfo().getVersion().toString().equals("2.6.5-forge+mc1.20.1"))
                  .orElse(false);
      if (TRACE) trace(info + " file=logs/mfqm-pair.log");
      else LOG.info("[MFQM-PAIR] {}", info);
      if (!ON) {
        trace("OFF");
        return;
      }
      if (c.isEmpty()
          || !c.get().getModInfo().getVersion().toString().equals("2.6.5-forge+mc1.20.1")) {
        trace("absent or unsupported");
        return;
      }
      try {
        install(
            Class.forName("com.elfmcys.yesstevemodel.oo0o0oOo0O0o00o0oO0O0OO0")
                .asSubclass(Event.class));
        trace("registered");
      } catch (Exception | LinkageError x) {
        disable(x);
      }
    }
    if (!ON) return;
    if (state != null && (mc.player != state.owner || !dev004.Motion.local())) clear();
    if (TRACE && mc.player != null && !mc.isPaused() && ++window >= 60) report();
  }

  static <T extends Event> void install(Class<T> type) throws Exception {
    player = type.getMethod("Oo0Oo0o00O00Oo0OOoOOoooo");
    model = type.getMethod("O00OOOooOoooOoo0o0o0oO0O");
    cap = type.getMethod("o0OOooo0o0OO00OoOOOo0o0O");
    skin = cap.getReturnType().getMethod("oOoO0Oo0oO0o00O0oO0ooooo");
    active = cap.getReturnType().getMethod("oOOo0Ooo0oOoo0O0OOOOo0oo");
    data = cap.getReturnType().getMethod("O0ooooOO0oOo000O0Oo00OOO");
    body = data.getReturnType().getMethod("Oo0Oo0o00O00Oo0OOoOOoooo");
    skins = body.getReturnType().getMethod("oooooooOOoOOoO00OooOo00O");
    first = skins.getReturnType().getMethod("Oo0Oo0o00O00Oo0OOoOOoooo", int.class);
    texture = type.getMethod("oOOOo0OOO0ooooo0O00OO0o0");
    override = type.getMethod("Oo0Oo0o00O00Oo0OOoOOoooo", ResourceLocation.class);
    MinecraftForge.EVENT_BUS.addListener(
        EventPriority.LOWEST, false, type, (Consumer<T>) Pair::render);
  }

  static void disable(Throwable x) {
    failed = true;
    trace("disabled " + x.getClass().getSimpleName());
    clear();
  }

  static void clear() {
    if (state != null) {
      Minecraft.getInstance().getTextureManager().release(state.id);
      state = null;
    }
  }

  @SubscribeEvent
  public static void vanilla(RenderPlayerEvent.Post e) {
    if (TRACE && world && e.getEntity() == Minecraft.getInstance().player) vanillaFrames++;
    if (world
        && state != null
        && e.getEntity() == state.owner
        && state.last != e.getEntity().tickCount) clear();
  }

  @SubscribeEvent
  public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
    if (TRACE && window > 0) report();
    world = false;
    forgetRejected();
    clear();
  }

  @SubscribeEvent
  public static void reload(net.minecraftforge.client.event.TextureStitchEvent.Post e) {
    forgetRejected();
    clear();
  }

  static void render(Event e) {
    callbacks++;
    var mc = Minecraft.getInstance();
    if (failed
        || !world
        || mc.player == null
        || mc.screen != null
        || mc.getCameraEntity() != mc.player
        || mc.options.getCameraType().isFirstPerson()
        || !dev004.Motion.local()) return;
    try {
      if (player.invoke(e) != mc.player) return;
      events++;
      String key = String.valueOf(model.invoke(e)).replace('\\', '/');
      ResourceLocation source = (ResourceLocation) texture.invoke(e);
      if (source != null
          && !SkinSource.accepts(
              key, source.toString(), mc.player.getSkinTextureLocation().toString())) {
        reason = "OTHER_OVERRIDE";
        clear();
        return;
      }
      var client = cap.invoke(e);
      if (!Boolean.TRUE.equals(active.invoke(client))) {
        reason = "INACTIVE";
        clear();
        return;
      }
      String image = source == null ? (String) skin.invoke(client) : source.toString();
      if (source != null
          && key.equals(waitKey)
          && mc.player.tickCount < retryTick
          && retryTick - mc.player.tickCount <= 20) {
        reason = "SKIN_PENDING";
        return;
      }
      if (key.equals(rejectedKey) && Objects.equals(image, rejectedSkin)) {
        reason = "UNSUPPORTED_PACK";
        return;
      }
      if (state == null
          || !state.key.equals(key)
          || state.owner != mc.player
          || !state.image.equals(image)) {
        clear();
        forgetRejected();
        try {
          int index = 0, count = 1;
          if (source == null) {
            stage = "SKIN_TABLE";
            var table = (Map<?, ?>) skins.invoke(body.invoke(data.invoke(client)));
            index = -1;
            count = table.size();
            if (image != null && table.size() <= 256)
              for (int i = 0; i < table.size(); i++)
                if (image.equals(first.invoke(table, i))) {
                  index = i;
                  break;
                }
            stage = "SKIN_INDEX_" + table.size();
            if (index < 0) throw new IllegalArgumentException();
          }
          stage = "BUILTIN_ROOT";
          var builtin =
              ModList.get().getModFileById(ID).getFile().findResource("assets", ID, "builtin");
          var custom =
              Path.of(System.getProperty("dev007.modelRoot", "config/yes_steve_model/custom"));
          stage = "PACK";
          var pack = ModelPack.load(builtin, custom, key, index, count);
          stage = "TEXTURE";
          try (var pic =
              source == null
                  ? NativeImage.read(new ByteArrayInputStream(pack.png()))
                  : readSkin(source)) {
            if (pic == null) {
              waitKey = key;
              retryTick = mc.player.tickCount + 20;
              reason = "SKIN_PENDING";
              return;
            }
            waitKey = null;
            state = new State(key, image, index, pack, pic, source != null);
          }
        } catch (Exception | StackOverflowError bad) {
          reason = "UNSUPPORTED_PACK";
          rejectedKey = key;
          rejectedSkin = image;
          int line =
              Arrays.stream(bad.getStackTrace())
                  .filter(t -> t.getClassName().equals("pair.ModelPack"))
                  .mapToInt(StackTraceElement::getLineNumber)
                  .findFirst()
                  .orElse(-1);
          trace(
              reason + " stage=" + stage + " line=" + line + " " + bad.getClass().getSimpleName());
          return;
        }
      }
      state.update(mc);
      if (state.count > 0) {
        override.invoke(e, state.id);
        submitted++;
        reason = "SUBMITTED";
      } else reason = "CLEAN";
    } catch (Exception | LinkageError ex) {
      disable(ex);
    }
  }

  // Read once on the render thread. Never modify or export the source texture.
  static NativeImage readSkin(ResourceLocation source) {
    var texture = Minecraft.getInstance().getTextureManager().getTexture(source);
    int previous = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
    int alignment = GL11.glGetInteger(GL11.GL_PACK_ALIGNMENT);
    try {
      GlStateManager._bindTexture(texture.getId());
      int w = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
      int h = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
      if (w != 64 || h != 64) return null;
      var pic = new NativeImage(64, 64, false);
      try {
        pic.downloadTexture(0, false);
        return pic;
      } catch (RuntimeException ex) {
        pic.close();
        throw ex;
      }
    } finally {
      GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, alignment);
      GlStateManager._bindTexture(previous);
    }
  }

  static final class State {
    final String key, image;
    final Object owner = Minecraft.getInstance().player;
    final Atlas atlas;
    final int[] base, mask;
    final DynamicTexture target;
    final ResourceLocation id;
    int count, last = -1, washed, added;

    int cursor;

    State(String key, String image, int index, ModelPack pack, NativeImage pic, boolean live)
        throws Exception {
      this.image = image;
      this.key = key;
      atlas = pack.atlas();
      int n = pack.width(), h = pack.height();
      base = new int[n * h];
      mask = new int[n * h];

      if (pic.getWidth() != n || pic.getHeight() != h) throw new IllegalArgumentException();
      for (int i = 0; i < base.length; i++) base[i] = pic.getPixelRGBA(i % n, i / n);
      target = new DynamicTexture(n, h, false);
      target.getPixels().copyFrom(pic);
      id = Minecraft.getInstance().getTextureManager().register("mfqm_pair", target);
      trace(
          (live ? "profile=player_skin" : "profile=manifest")
              + " skinIndex="
              + index
              + " scale="
              + pack.scale()
              + " uv="
              + atlas.points.length);
    }

    String summary() {
      return "dirty=" + count + " added=" + added + " washed=" + washed;
    }

    void update(Minecraft mc) {
      var p = mc.player;
      if (last == p.tickCount) return;
      last = p.tickCount;
      var cells = new HashMap<BlockPos, MudContact.Cell>();
      var center = p.blockPosition();
      for (var pos : BlockPos.betweenClosed(center.offset(-2, -1, -2), center.offset(2, 3, 2))) {
        var c = MudContact.cell(p.level(), pos);
        if (c != null && c.permits(p.getEyeY(), pos)) cells.put(pos.immutable(), c);
      }
      if (cells.isEmpty()) return;
      if (TRACE && cells.values().stream().anyMatch(c -> c.kind() == MudContact.MUD)) nearby++;
      double yaw = Math.toRadians(p.yBodyRot), cs = Math.cos(yaw), sn = Math.sin(yaw);
      var origin = p.position();
      java.util.function.ToIntFunction<Atlas.Sample> probe =
          q -> {
            var v = origin.add(q.x() * cs + q.z() * sn, q.y(), q.x() * sn - q.z() * cs);
            var pos = BlockPos.containing(v);
            var cell = cells.get(pos);
            return cell == null ? -1 : cell.at(v, pos);
          };
      int budget = Math.max(48, atlas.points.length / 250), changed = 0, n = atlas.size;
      var brushes = new HashMap<Integer, MaterialBrush>();
      int work = Math.min(40000, atlas.points.length);
      for (int i = 0; i < work; i++) {
        var q = atlas.points[cursor++];
        if (cursor == atlas.points.length) cursor = 0;
        int k = q.index();
        if ((base[k] >>> 24) == 0) continue;
        int value = atlas.contact(q, probe), old = mask[k], color;
        if (TRACE) {
          samples++;
          if (value > 0) hits++;
          else if (value == 0) water++;
        }
        if (value > 0 && (old == 0 || old >>> 11 != value >>> 11)) {
          int pixel = (value & 2047) - 1;
          var brush = brushes.computeIfAbsent(value >>> 11, v -> MaterialBrush.resolve(value, p));
          color = brush.color(pixel & 15, (pixel >> 4) & 15);
          if (old == 0) count++;
          added++;
        } else if (value == 0 && old != 0 && budget > 0) {
          budget--;
          washed++;
          count--;
          color = base[k];
        } else continue;
        mask[k] = value;
        target.getPixels().setPixelRGBA(k % n, k / n, color);
        changed++;
      }
      if (changed > 0) target.upload();
    }
  }
}
