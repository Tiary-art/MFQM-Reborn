package dev007;

import art.tiary.mfqm.client.coating.*;
import art.tiary.mfqm.coating.MudContact;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = "mfqm", value = Dist.CLIENT)
public final class MaidCoat extends RenderLayer<LivingEntity, EntityModel<LivingEntity>> {
  static final String ID = "touhou_little_maid";
  static final ResourceLocation SKIN =
      new ResourceLocation(ID, "textures/entity/hakurei_reimu.png");
  static final boolean TRACE = Boolean.getBoolean("dev007.trace");
  static final Map<UUID, State> states = new HashMap<>();
  static final Set<Object> installed = Collections.newSetFromMap(new WeakHashMap<>());
  static final Map<LivingEntity, Matrix4f> roots = new WeakHashMap<>();
  static boolean world;
  static EntityModel<?> target;

  static class Capture extends SurfaceMap.Sink {
    float[] data = new float[8 * 4096];
    int count;

    @Override
    public void vertex(
        float x,
        float y,
        float z,
        float r,
        float g,
        float b,
        float a,
        float u,
        float v,
        int overlay,
        int light,
        float nx,
        float ny,
        float nz) {
      if (count >= data.length) return;
      data[count++] = x;
      data[count++] = y;
      data[count++] = z;
      data[count++] = u;
      data[count++] = v;
      data[count++] = nx;
      data[count++] = ny;
      data[count++] = nz;
    }
  }

  static final Capture capture = new Capture();

  public static void body(
      EntityModel<?> model,
      PoseStack matrix,
      VertexConsumer original,
      int light,
      int overlay,
      float r,
      float g,
      float b,
      float a) {
    if (model == target) {
      target = null;
      capture.count = 0;
      original = VertexMultiConsumer.create(original, capture);
    }
    model.renderToBuffer(matrix, original, light, overlay, r, g, b, a);
  }

  static BitSet alpha;

  static class State {
    final Object model;
    final Map<String, Integer> surfaces = new HashMap<>();
    final Map<Long, Integer> stains = new HashMap<>();
    int tick = -1;

    State(Object model) {
      this.model = model;
    }
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  MaidCoat(RenderLayerParent renderer) {
    super(renderer);
  }

  @SubscribeEvent
  public static void stage(RenderLevelStageEvent e) {
    if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) world = true;
    if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
      target = null;
      world = false;
      roots.clear();
    }
  }

  @SubscribeEvent
  public static void leave(net.minecraftforge.event.entity.EntityLeaveLevelEvent e) {
    if (e.getLevel().isClientSide) states.remove(e.getEntity().getUUID());
  }

  static void clear() {
    if (TRACE) System.out.println("CLEAR7 " + states.size() + " " + (alpha != null));
    target = null;
    capture.count = 0;
    states.clear();
    roots.clear();
    alpha = null;
    world = false;
  }

  @SubscribeEvent
  public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
    clear();
  }

  @Mod.EventBusSubscriber(modid = "mfqm", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
  public static class Reload {
    @SubscribeEvent
    public static void register(RegisterClientReloadListenersEvent e) {
      e.registerReloadListener(
          (net.minecraft.server.packs.resources.ResourceManagerReloadListener) manager -> clear());
    }
  }

  @SuppressWarnings({"rawtypes", "unchecked"})
  @SubscribeEvent
  public static void pre(RenderLivingEvent.Pre<?, ?> e) {
    var m = e.getEntity();
    if (!world
        || m.level() != Minecraft.getInstance().level
        || m.level().getEntity(m.getId()) != m
        || !Boolean.getBoolean("dev004.coat")
        || !Boolean.parseBoolean(System.getProperty("dev007.maid", "true"))
        || !dev004.Motion.local()
        || !m.getClass()
            .getName()
            .equals("com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid")) return;
    var r = e.getRenderer();
    if (!r.getClass().getName().endsWith(".EntityMaidRenderer")
        || !r.getModel().getClass().getName().endsWith(".bedrock.BedrockModel")
        || !SKIN.equals(
            Minecraft.getInstance()
                .getEntityRenderDispatcher()
                .getRenderer(m)
                .getTextureLocation(m))) {
      states.remove(m.getUUID());
      return;
    }
    if (installed.add(r))
      ((net.minecraft.client.renderer.entity.LivingEntityRenderer) r).addLayer(new MaidCoat(r));
    target = r.getModel();
    capture.count = 0;
    roots.put(m, new Matrix4f(e.getPoseStack().last().pose()).invert());
  }

  static BitSet skin() {
    if (alpha != null) return alpha;
    alpha = new BitSet();
    var rm = Minecraft.getInstance().getResourceManager();
    var res = rm.getResource(SKIN);
    try (var in =
            res.isPresent()
                ? res.get().open()
                : java.nio.file.Files.newInputStream(
                    ModList.get()
                        .getModFileById(ID)
                        .getFile()
                        .findResource(
                            "assets/"
                                + ID
                                + "/tlm_custom_pack/touhou_little_maid-1.0.0/assets/"
                                + ID
                                + "/"
                                + SKIN.getPath()));
        var image = NativeImage.read(in)) {
      if (image.getWidth() == 128 && image.getHeight() == 128)
        for (int i = 0; i < 16384; i++)
          if ((image.getPixelRGBA(i % 128, i / 128) >>> 24) == 255) alpha.set(i);
    } catch (Exception ex) {
      System.err.println("M7 mask unavailable " + ex);
    }
    return alpha;
  }

  @Override
  public void render(
      PoseStack pose,
      MultiBufferSource buffers,
      int light,
      LivingEntity maid,
      float swing,
      float amount,
      float partial,
      float age,
      float yaw,
      float pitch) {
    var root = roots.remove(maid);
    if (root == null
        || capture.count == 0
        || capture.count == capture.data.length
        || !world
        || maid.isInvisible()
        || skin().isEmpty()) return;
    long start = System.nanoTime();
    var model = getParentModel();
    var state =
        states.compute(
            maid.getUUID(), (k, v) -> v != null && v.model == model ? v : new State(model));
    boolean sample = state.tick != maid.tickCount && !Minecraft.getInstance().isPaused();
    if (sample) state.tick = maid.tickCount;
    var sink = new Faces(state, maid, root, maid.getPosition(partial), sample, buffers, light);
    target = null;
    var d = capture.data;
    for (int k = 0; k < capture.count; k += 8) {
      sink.vertex(d[k], d[k + 1], d[k + 2]);
      sink.uv(d[k + 3], d[k + 4]);
      sink.normal(d[k + 5], d[k + 6], d[k + 7]);
      sink.endVertex();
    }
    capture.count = 0;
    if (TRACE && sample)
      System.out.println(
          "M7 "
              + maid.getUUID()
              + " "
              + maid.tickCount
              + " "
              + maid.getY()
              + " "
              + sink.face
              + " "
              + state.stains.size()
              + " "
              + sink.washed
              + " "
              + sink.drawn
              + " "
              + (System.nanoTime() - start)
              + " "
              + alpha.cardinality()
              + " "
              + swing
              + " "
              + amount
              + " "
              + originX(maid, partial));
  }

  static double originX(LivingEntity e, float partial) {
    return e.getPosition(partial).x;
  }

  // Face UV winding, occurrence and local grid distinguish repeated skin addresses.
  static class Faces extends SurfaceMap.Sink {
    final Map<String, Integer> repeats = new HashMap<>();
    final State state;
    final LivingEntity maid;
    final Matrix4f inverse;
    final Vec3 origin;
    final boolean sample;
    final MultiBufferSource buffers;
    final int light;
    final Vector3f[] p = {new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f()};
    final float[] u = new float[4], v = new float[4];
    final Vector3f normal = new Vector3f(), point = new Vector3f();
    final Map<BlockPos, Optional<MudContact.Cell>> cells = new HashMap<>();
    final Map<Integer, MaterialBrush> brushes = new HashMap<>();
    VertexConsumer out;
    boolean logged;
    int n, face, washed, drawn;

    Faces(
        State s,
        LivingEntity m,
        Matrix4f inverse,
        Vec3 origin,
        boolean sample,
        MultiBufferSource b,
        int light) {
      state = s;
      maid = m;
      this.inverse = inverse;
      this.origin = origin;
      this.sample = sample;
      buffers = b;
      this.light = light;
    }

    public VertexConsumer vertex(double x, double y, double z) {
      p[n].set((float) x, (float) y, (float) z);
      return this;
    }

    public VertexConsumer uv(float a, float b) {
      u[n] = a;
      v[n] = b;
      return this;
    }

    public VertexConsumer normal(float x, float y, float z) {
      normal.set(x, y, z);
      return this;
    }

    public void endVertex() {
      if (++n == 4) {
        n = 0;
        face++;
        quad();
      }
    }

    Vector3f pos(float a, float b) {
      return point.set(p[0]).mul(1 - a - b).fma(a, p[1]).fma(b, p[3]);
    }

    int dim(int i) {
      return Math.round(128 * Math.max(Math.abs(u[i] - u[0]), Math.abs(v[i] - v[0])));
    }

    void quad() {
      int w = dim(1), h = dim(3);
      if (w < 1 || h < 1 || w > 128 || h > 128) return;
      String signature = Arrays.toString(u) + Arrays.toString(v);
      int ordinal = repeats.merge(signature, 1, Integer::sum);
      long part =
          (long)
                  state.surfaces.computeIfAbsent(
                      signature + "#" + ordinal, k -> state.surfaces.size())
              << 16;
      for (int y = 0; y < h; y++)
        for (int x = 0; x < w; x++) {
          float a = (x + .5f) / w, b = (y + .5f) / h;
          int tx = (int) (128 * (u[0] * (1 - a - b) + u[1] * a + u[3] * b)),
              ty = (int) (128 * (v[0] * (1 - a - b) + v[1] * a + v[3] * b));
          if (tx < 0 || ty < 0 || tx >= 128 || ty >= 128 || !alpha.get(ty * 128 + tx)) continue;
          long key = part | (y * 128L + x);
          int value = state.stains.getOrDefault(key, 0);
          if (sample) {
            var q = inverse.transformPosition(pos(a, b));
            var at = origin.add(q.x, q.y, q.z);
            var block = BlockPos.containing(at);
            var cell =
                cells
                    .computeIfAbsent(
                        block, k -> Optional.ofNullable(MudContact.cell(maid.level(), k)))
                    .orElse(null);
            if (cell != null && cell.permits(maid.getEyeY(), block)) {
              int code = cell.at(at, block);
              if (code > 0 && TRACE && !logged) {
                logged = true;
                System.out.println(
                    "HIT7 "
                        + maid.getUUID()
                        + " "
                        + maid.tickCount
                        + " "
                        + origin
                        + " "
                        + at
                        + " "
                        + face
                        + " "
                        + tx
                        + " "
                        + ty
                        + " "
                        + code
                        + " "
                        + p[0]
                        + " "
                        + w
                        + " "
                        + h);
              }
              if (code > 0 && (value == 0 || (code >>> 11) != (value >>> 11))) {
                state.stains.put(key, code);
                value = code;
              } else if (code == 0 && value > 0 && washed < 48) {
                state.stains.remove(key);
                value = 0;
                washed++;
              }
            }
          }
          if (value == 0) continue;
          var brush =
              brushes.computeIfAbsent(
                  value >>> 11,
                  k -> MaterialBrush.resolve((k << 11) + 1, Minecraft.getInstance().player));
          if (out == null)
            out = buffers.getBuffer(RenderType.entityCutoutNoCull(InventoryMenu.BLOCK_ATLAS));
          int color = brush.tint();
          int pixel = (value & 2047) - 1;
          float su = brush.sprite().getU((pixel & 15) + .5),
              sv = brush.sprite().getV(((pixel >> 4) & 15) + .5);
          for (int i = 0; i < 4; i++) {
            var t =
                pos(
                    (x + (i == 1 || i == 2 ? 1 : 0)) / (float) w,
                    (y + (i >= 2 ? 1 : 0)) / (float) h);
            t.fma(.001f, normal);
            out.vertex(t.x, t.y, t.z)
                .color(
                    (color >> 16 & 255) * 3 / 4,
                    (color >> 8 & 255) * 3 / 4,
                    (color & 255) * 3 / 4,
                    255)
                .uv(su, sv)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(light)
                .normal(normal.x, normal.y, normal.z)
                .endVertex();
          }
          drawn++;
        }
    }
  }
}
