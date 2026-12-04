package art.tiary.mfqm.client.coating;

import art.tiary.mfqm.coating.*;
import art.tiary.mfqm.physics.SinkConfig;
import art.tiary.mfqm.registry.ModBlocks;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

@Mod.EventBusSubscriber(modid = "mfqm", value = Dist.CLIENT)
public final class PixelSkin {
  private record Key(UUID player, boolean slim) {}

  private static final Map<Key, int[]> masks = new HashMap<>();
  private static final Map<Key, Image> images = new HashMap<>();
  private static final Map<AbstractClientPlayer, Matrix4f> roots = new IdentityHashMap<>();
  private static final SurfaceMap.Sink DISCARD = new SurfaceMap.Sink();
  private static int lastTick = Integer.MIN_VALUE;
  private static boolean raw;
  private static final boolean TRACE = Boolean.getBoolean("mfqm.pixel.trace");
  private static long scans, samples, nanos, uploads, created, released, legacyDraws;

  public static void legacyDraw() {
    if (TRACE) legacyDraws++;
  }

  public static String metrics() {
    return "broad="
        + scans
        + " surface="
        + samples
        + " nanos="
        + nanos
        + " uploads="
        + uploads
        + " allocated="
        + created
        + " released="
        + released
        + " legacyDraws="
        + legacyDraws;
  }

  public static int[] mask(AbstractClientPlayer player) {
    var data = masks.get(key(player));
    return data == null ? new int[MudContact.SIZE] : data.clone();
  }

  public static NativeImage diagnosticImage(AbstractClientPlayer p, boolean original) {
    if (!TRACE) throw new IllegalStateException("diagnostics disabled");
    raw = true;
    ResourceLocation src;
    try {
      src = p.getSkinTextureLocation();
    } finally {
      raw = false;
    }
    var im = image(key(p), src);
    return original || !im.painted ? im.base : im.texture.getPixels();
  }

  private static Key key(AbstractClientPlayer p) {
    return new Key(p.getUUID(), p.getModelName().equals("slim"));
  }

  private static final class Image implements AutoCloseable {
    final ResourceLocation source, id;
    final int sourceGl;
    final NativeImage base;
    DynamicTexture texture;
    boolean changed = true, painted;

    Image(Key key, ResourceLocation source, int gl) {
      this.source = source;
      sourceGl = gl;
      id =
          new ResourceLocation(
              "mfqm", "pixel_skin/" + key.player + "/" + (key.slim ? "slim" : "classic"));
      int previous = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
      try {
        RenderSystem.bindTexture(gl);
        int w = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int h = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        if (w != 64 || h != 64) {
          base = null;
          return;
        }
        base = new NativeImage(w, h, false);
        base.downloadTexture(0, false);
      } finally {
        RenderSystem.bindTexture(previous);
      }
    }

    public void close() {
      if (texture != null) {
        Minecraft.getInstance().getTextureManager().release(id);
        if (TRACE) released++;
      }
      if (base != null) base.close();
    }
  }

  private static Image image(Key k, ResourceLocation source) {
    var manager = Minecraft.getInstance().getTextureManager();
    int gl = manager.getTexture(source).getId();
    var old = images.get(k);
    if (old != null && old.source.equals(source) && old.sourceGl == gl) return old;
    if (old != null) old.close();
    var entry = new Image(k, source, gl);
    images.put(k, entry);
    return entry;
  }

  public static ResourceLocation select(AbstractClientPlayer p, ResourceLocation original) {
    if (raw || !SinkConfig.pixelMud() || !RenderSystem.isOnRenderThread()) return original;
    var k = key(p);
    var mask = masks.get(k);
    if (mask == null) return original;
    var im = image(k, original);
    if (im.base == null) return original;
    if (im.changed) {
      im.painted = false;
      for (int value : mask)
        if (value != 0) {
          im.painted = true;
          break;
        }
      if (im.painted) {
        var mc = Minecraft.getInstance();
        if (im.texture == null) {
          im.texture = new DynamicTexture(64, 64, false);
          if (TRACE) created++;
          mc.getTextureManager().register(im.id, im.texture);
        }
        var pixels = im.texture.getPixels();
        pixels.copyFrom(im.base);
        var state = ModBlocks.MUD.get().defaultBlockState();
        var model = mc.getBlockRenderer().getBlockModel(state);
        var faces = new TextureAtlasSprite[6];
        var tints = new int[6];
        for (var face : Direction.values()) {
          var quads = model.getQuads(state, face, RandomSource.create(0));
          var quad =
              quads.isEmpty()
                  ? model.getQuads(state, null, RandomSource.create(0)).stream()
                      .filter(q -> q.getDirection() == face)
                      .findFirst()
                      .orElse(null)
                  : quads.get(0);
          faces[face.ordinal()] = quad == null ? model.getParticleIcon() : quad.getSprite();
          tints[face.ordinal()] =
              quad != null && quad.isTinted()
                  ? mc.getBlockColors()
                      .getColor(state, mc.level, p.blockPosition(), quad.getTintIndex())
                  : 0xffffff;
        }
        for (int i = 0; i < mask.length; i++)
          if (mask[i] != 0 && (im.base.getPixelRGBA(i % 64, i / 64) >>> 24) != 0) {
            int v = mask[i] - 1, f = v >> 8;
            var sprite = faces[f];
            int color =
                sprite.getPixelRGBA(
                    0,
                    (v & 15) * sprite.contents().width() / 16,
                    ((v >> 4) & 15) * sprite.contents().height() / 16);
            int tint = tints[f];
            int r = (color & 255) * (tint >> 16 & 255) / 255,
                g = (color >> 8 & 255) * (tint >> 8 & 255) / 255,
                b = (color >> 16 & 255) * (tint & 255) / 255;
            pixels.setPixelRGBA(i % 64, i / 64, 0xff000000 | b << 16 | g << 8 | r);
          }
        im.texture.upload();
        if (TRACE) uploads++;
      }
      im.changed = false;
    }
    return im.painted
            && !(TRACE
                && Boolean.getBoolean("mfqm.pixel.layerExperiment")
                && net.minecraftforge.fml.ModList.get().isLoaded("r2afixture"))
        ? im.id
        : original;
  }

  public static void receive(PixelPackets.Update p) {
    var k = new Key(p.owner(), p.slim());
    if (p.reset() && p.values().length == 0) {
      masks.remove(k);
      var im = images.get(k);
      if (im != null) im.changed = true;
      return;
    }
    var mask = masks.computeIfAbsent(k, x -> new int[MudContact.SIZE]);
    if (p.reset()) Arrays.fill(mask, 0);
    for (int change : p.values()) {
      int index = change >>> 12, value = change & 4095;
      if (MudContact.validUV(index, p.slim()) && value <= 6 * 256) mask[index] = value;
    }
    var im = images.get(k);
    if (im != null) im.changed = true;
  }

  @SubscribeEvent
  public static void pre(RenderPlayerEvent.Pre e) {
    if (SinkConfig.pixelMud() && e.getEntity() == Minecraft.getInstance().player)
      roots.put(
          (AbstractClientPlayer) e.getEntity(),
          new Matrix4f(e.getPoseStack().last().pose()).invert());
  }

  @SubscribeEvent
  public static void post(RenderPlayerEvent.Post e) {
    roots.remove(e.getEntity());
  }

  private static Map<BlockPos, MudContact.Cell> nearby(AbstractClientPlayer p) {
    if (TRACE) scans++;
    var cells = new HashMap<BlockPos, MudContact.Cell>();
    var box = p.getBoundingBox().inflate(1.25, 1.25, 1.25);
    for (var pos :
        BlockPos.betweenClosed(
            BlockPos.containing(box.minX, box.minY, box.minZ),
            BlockPos.containing(box.maxX, box.maxY, box.maxZ))) {
      var cell = MudContact.cell(p.level(), pos);
      if (cell != null) cells.put(pos.immutable(), cell);
    }
    return cells;
  }

  @SubscribeEvent
  public static void firstPerson(RenderLevelStageEvent e) {
    var mc = Minecraft.getInstance();
    var p = mc.player;
    if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES
        || !SinkConfig.pixelMud()
        || p == null
        || !mc.options.getCameraType().isFirstPerson()
        || mc.isPaused()
        || p.tickCount == lastTick) return;
    if (p.isSpectator() || nearby(p).isEmpty()) {
      lastTick = p.tickCount;
      return;
    }
    // Vanilla normally omits the local body here. Evaluate its actual renderer into a discard
    // consumer.
    var r = (PlayerRenderer) mc.getEntityRenderDispatcher().getRenderer(p);
    r.render(p, p.getYRot(), e.getPartialTick(), new PoseStack(), type -> DISCARD, 0);
  }

  public static void sample(
      AbstractClientPlayer player,
      PlayerModel<AbstractClientPlayer> model,
      PoseStack poses,
      float partial) {
    var mc = Minecraft.getInstance();
    if (player != mc.player
        || player.isSpectator()
        || mc.isPaused()
        || lastTick == player.tickCount
        || !roots.containsKey(player)) return;
    lastTick = player.tickCount;
    var cells = nearby(player);
    if (cells.isEmpty()) return;
    if (!masks.containsKey(key(player))
        && cells.values().stream().noneMatch(c -> c.kind() == MudContact.MUD)) return;
    long start = TRACE ? System.nanoTime() : 0;
    var k = key(player);
    ResourceLocation original;
    raw = true;
    try {
      original = player.getSkinTextureLocation();
    } finally {
      raw = false;
    }
    var im = image(k, original);
    if (im.base == null) return;
    var body = new Matrix4f(roots.get(player)).mul(poses.last().pose());
    var renderer = (PlayerRenderer) mc.getEntityRenderDispatcher().getRenderer(player);
    var origin = player.getPosition(partial).add(renderer.getRenderOffset(player, partial));
    var hits = new ArrayList<PixelPackets.Touch>();
    var mask = masks.computeIfAbsent(k, x -> new int[MudContact.SIZE]);
    var inner =
        List.of(
            model.head, model.body, model.rightArm, model.leftArm, model.rightLeg, model.leftLeg);
    var outer =
        List.of(
            model.hat,
            model.jacket,
            model.rightSleeve,
            model.leftSleeve,
            model.rightPants,
            model.leftPants);
    for (int part = 0; part < inner.size(); part++) {
      var a = inner.get(part);
      var b = outer.get(part);
      if (!a.visible) continue;
      var base = SurfaceMap.points(a);
      var layer = SurfaceMap.points(b);
      if (base.size() != layer.size()) continue;
      var baseMatrix = matrix(body, a);
      var layerMatrix = matrix(body, b);
      for (int i = 0; i < base.size(); i++) {
        if (TRACE) samples++;
        var q = layer.get(i);
        boolean jacket = b.visible && (im.base.getPixelRGBA(q.uv() % 64, q.uv() / 64) >>> 24) != 0;
        if (!jacket) q = base.get(i);
        if ((im.base.getPixelRGBA(q.uv() % 64, q.uv() / 64) >>> 24) == 0) continue;
        var xyz =
            (jacket ? layerMatrix : baseMatrix)
                .transformPosition(q.x(), q.y(), q.z(), new Vector3f());
        var v = origin.add(xyz.x, xyz.y, xyz.z);
        var pos = BlockPos.containing(v);
        var cell = cells.get(pos);
        if (cell == null) continue;
        int value = cell.at(v, pos);
        if (value < 0 || (value == 0) == (mask[q.uv()] == 0)) continue;
        hits.add(PixelPackets.Touch.make(q.uv(), pos, v));
        if (TRACE)
          art.tiary.mfqm.MfqmReborn.LOGGER.info(
              "PIXEL_HIT tick={} part={} face={} uv={} xyz={} pos={} kind={}",
              lastTick,
              part,
              q.face(),
              q.uv(),
              v,
              pos,
              cell.kind());
      }
    }
    if (TRACE) nanos += System.nanoTime() - start;
    if (!hits.isEmpty() && PixelPackets.CHANNEL.isRemotePresent(mc.getConnection().getConnection()))
      PixelPackets.CHANNEL.sendToServer(new PixelPackets.Proposal(k.slim, hits));
  }

  private static Matrix4f matrix(Matrix4f body, ModelPart part) {
    var pose = new PoseStack();
    pose.mulPoseMatrix(body);
    part.translateAndRotate(pose);
    return pose.last().pose();
  }

  public static void reload() {
    images.values().forEach(Image::close);
    images.clear();
  }

  @SubscribeEvent
  public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
    reload();
    masks.clear();
    roots.clear();
    lastTick = Integer.MIN_VALUE;
  }

  @SubscribeEvent
  public static void leave(EntityLeaveLevelEvent e) {
    if (!e.getLevel().isClientSide() || !(e.getEntity() instanceof AbstractClientPlayer p)) return;
    for (boolean slim : new boolean[] {false, true}) {
      var k = new Key(p.getUUID(), slim);
      var im = images.remove(k);
      if (im != null) im.close();
      masks.remove(k);
    }
    roots.remove(p);
  }

  @Mod.EventBusSubscriber(modid = "mfqm", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
  public static final class Reload {
    @SubscribeEvent
    public static void register(RegisterClientReloadListenersEvent e) {
      e.registerReloadListener(
          (net.minecraft.server.packs.resources.ResourceManagerReloadListener)
              manager -> PixelSkin.reload());
    }
  }
}
