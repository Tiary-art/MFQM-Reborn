package art.tiary.mfqm.client.coating;

import com.mojang.blaze3d.vertex.*;
import java.util.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

/**
 * Read the vanilla baked cube vertices (including slim/mirror/deformation) without accessing
 * private fields.
 */
public final class SurfaceMap {
  public record Point(int uv, int face, float x, float y, float z) {}

  private static final Map<ModelPart, List<Point>> cache = new WeakHashMap<>();

  public static List<Point> points(ModelPart part) {
    return cache.computeIfAbsent(part, SurfaceMap::bake);
  }

  private static List<Point> bake(ModelPart part) {
    var result = new ArrayList<Point>();
    var sink =
        new Sink() {
          final Vector3f[] corners = new Vector3f[4];
          final int[] us = new int[4], vs = new int[4];
          int index, face;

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
            corners[index] = new Vector3f(x, y, z);
            us[index] = Math.round(u * 64);
            vs[index] = Math.round(v * 64);
            if (++index != 4) return;
            index = 0;
            // Walk from vertex 0 along edges 0->1 and 0->3. Actual UVs define handedness.
            int du = us[1] - us[0], dv = vs[1] - vs[0], eu = us[3] - us[0], ev = vs[3] - vs[0];
            int width = Math.abs(du) + Math.abs(dv), height = Math.abs(eu) + Math.abs(ev);
            for (int row = 0; row < height; row++)
              for (int col = 0; col < width; col++) {
                float s = (col + .5f) / width, t = (row + .5f) / height;
                int px = (int) Math.floor(us[0] + s * du + t * eu),
                    py = (int) Math.floor(vs[0] + s * dv + t * ev);
                var q =
                    new Vector3f(corners[0])
                        .fma(s, new Vector3f(corners[1]).sub(corners[0]))
                        .fma(t, new Vector3f(corners[3]).sub(corners[0]));
                result.add(new Point(py * 64 + px, face, q.x, q.y, q.z));
              }
            face++;
          }
        };
    part.getRandomCube(RandomSource.create(0))
        .compile(new PoseStack().last(), sink, 0, 0, 1, 1, 1, 1);
    return List.copyOf(result);
  }

  public static class Sink implements VertexConsumer {
    public VertexConsumer vertex(double x, double y, double z) {
      return this;
    }

    public VertexConsumer color(int r, int g, int b, int a) {
      return this;
    }

    public VertexConsumer uv(float u, float v) {
      return this;
    }

    public VertexConsumer overlayCoords(int u, int v) {
      return this;
    }

    public VertexConsumer uv2(int u, int v) {
      return this;
    }

    public VertexConsumer normal(float x, float y, float z) {
      return this;
    }

    public void endVertex() {}

    public void defaultColor(int r, int g, int b, int a) {}

    public void unsetDefaultColor() {}
  }
}
