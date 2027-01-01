package dev007;

import static dev007.SnapshotGate.*;

import com.elfmcys.ysm.YesSteveModel;
import com.elfmcys.ysm.api.rendering.event.RenderModelEvent;
import com.elfmcys.ysm.natives.render.NativeModelState;
import com.elfmcys.ysm.natives.render.NativeRenderer;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.*;
import org.lwjgl.opengl.GL11;

public final class SnapshotCoat {
  private final MaidCoat.Capture capture = new MaidCoat.Capture();
  private MaidCoat.State state;
  private Object owner;
  private boolean busy;

  static void install() {
    var instance = new SnapshotCoat();
    YesSteveModel.registerEventHandler(instance);
    reset =
        () -> {
          instance.state = null;
          instance.owner = null;
          dirty = 0;
        };
  }

  // Cache only alpha visibility. No texture export, no model or event retained.
  static Grid mask(ResourceLocation skin) {
    var texture = Minecraft.getInstance().getTextureManager().getTexture(skin);
    int prev = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
    try {
      GlStateManager._bindTexture(texture.getId());
      int w = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
      int h = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
      if (w < 2 || h < 2 || w > 1024 || h > 1024) return null;
      BitSet opaque = new BitSet(w * h);
      try (var pixels = new NativeImage(w, h, false)) {
        pixels.downloadTexture(0, false);
        for (int y = 0; y < h; y++)
          for (int x = 0; x < w; x++)
            if ((pixels.getPixelRGBA(x, y) >>> 24) >= 128) opaque.set(y * w + x);
      }
      return opaque.isEmpty() ? null : new Grid(w, h, opaque);
    } finally {
      GlStateManager._bindTexture(prev);
    }
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public void before(RenderModelEvent e) {
    if (!active || busy) return;
    var mc = Minecraft.getInstance();
    var p = mc.player;
    if (p == null || e.target() != p) return;
    calls++;
    var d = e.renderData();
    if (view == null
        || !dev004.Motion.local()
        || mc.screen != null
        || mc.getCameraEntity() != p
        || mc.options.getCameraType().isFirstPerson()
        || p.isSpectator()
        || p.isInvisible()
        || d == null
        || d.ctx == null
        || !d.ctx.isWorldBody()
        || d.texture == null
        || !d.modelState.isValid()) return;
    busy = true;
    try {
      var model = d.modelState.getModel().identity();
      if (state == null
          || !model.equals(state.model)
          || !d.texture.equals(state.skin)
          || owner != p) {
        reset.run();
        var grid = mask(d.texture);
        if (grid == null) {
          status = "NO_MASK";
          return;
        }
        state = new MaidCoat.State(model, d.texture, grid);
        owner = p;
        log("MASK " + grid.width() + "x" + grid.height());
      }
      var nativeState = d.modelState.getNativeState();
      int count = nativeState.getTotalVertexCount();
      if (count < 4 || count % 4 != 0 || count > 32768) {
        status = "SIZE_REJECT";
        return;
      }
      capture.count = 0;
      // Synchronous separate output. Do not cancel or reenter the default YSM draw.
      if (!NativeRenderer.render(
              capture,
              e.pose().last(),
              nativeState,
              e.light(),
              e.overlay(),
              e.color(),
              d.ctx.nativeType())
          || capture.count != count * 8) {
        status = "OUTPUT_REJECT";
        return;
      }
      accepted++;
      vertices += count;
      int[] ids = parts(nativeState, count);
      if (ids == null) {
        status = "RANGE_REJECT";
        return;
      }
      boolean sample = state.tick != p.tickCount;
      state.tick = p.tickCount;
      var sink =
          new MaidCoat.Faces(
              state,
              p,
              view,
              mc.gameRenderer.getMainCamera().getPosition(),
              sample,
              e.buffer(),
              e.light());
      float[] a = capture.data;
      for (int k = 0; k < capture.count; k += 32) {
        // Stable bone, partition and quad within partition distinguish identical mirrored UVs.
        for (int j = 0; j < 4; j++) {
          int i = k + j * 8;
          sink.u[j] = a[i + 3];
          sink.v[j] = a[i + 4];
        }
        String key = Arrays.toString(sink.u) + Arrays.toString(sink.v);
        sink.repeats.put(key, ids[k / 32]);
        for (int i = k; i < k + 32; i += 8) {
          sink.vertex(a[i], a[i + 1], a[i + 2]);
          sink.uv(a[i + 3], a[i + 4]);
          sink.normal(a[i + 5], a[i + 6], a[i + 7]);
          sink.endVertex();
        }
      }
      dirty = state.stains.size();
      drawn += sink.drawn;
      washed += sink.washed;
      status = "OK";
      if (state.surfaces.size() > 65536 || state.stains.size() > 131072) {
        reset.run();
        status = "BUDGET";
      }
    } catch (RuntimeException | LinkageError x) {
      active = false;
      reset.run();
      log("DISABLED " + x.getClass().getSimpleName());
    } finally {
      busy = false;
      Arrays.fill(capture.data, 0, capture.count, 0f);
      capture.count = 0;
    }
  }

  static int[] parts(NativeModelState s, int vertices) {
    var info = s.calculateRenderBoneInfo();
    var bones = s.getRenderBoneIndices();
    int[] ids = new int[vertices / 4];
    Arrays.fill(ids, -1);
    for (int i = 0; i < info.boneCount(); i++) {
      int bone = Short.toUnsignedInt(bones.get(i));
      int group = 0;
      for (var range :
          List.of(
              info.getCutout(i),
              info.getCutoutNoCulling(i),
              info.getTranslucent(i),
              info.getTranslucentCulling(i))) {
        long start = range.vertexOffset(), n = range.expectedVertexCount();
        if (n > 0) {
          if (start % 4 != 0 || n % 4 != 0 || start < 0 || start + n > vertices) return null;
          for (int j = 0; j < n / 4; j++) {
            int at = (int) (start / 4) + j;
            if (ids[at] != -1) return null;
            ids[at] = (bone << 15) | (group << 13) | j;
          }
        }
        group++;
      }
    }
    for (int id : ids) if (id < 0) return null;
    return ids;
  }
}
