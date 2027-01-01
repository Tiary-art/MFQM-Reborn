package pair;

import com.google.gson.*;
import java.util.*;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Bedrock bind pose only. Never serialize the user's geometry or pixels. */
public final class Atlas {
  public record Sample(int index, float x, float y, float z) {}

  public final Sample[] points;
  public final int size;
  public int ambiguous;
  public final Map<Integer, List<Sample>> shared = new HashMap<>();

  // Bind-pose calibration for the first human Wine Fox only. This is not YSM animation data.
  static final float FOX_SCALE = .65f;

  public static float scaleFor(boolean fox) {
    if (!fox) return .7f;
    try {
      float scale =
          Float.parseFloat(System.getProperty("dev007.foxScale", Float.toString(FOX_SCALE)));
      return scale >= .5f && scale <= 1f ? scale : FOX_SCALE;
    } catch (NumberFormatException ignored) {
      return FOX_SCALE;
    }
  }

  public Atlas(JsonObject geo, int size, float scale) {
    this(geo, size, size, scale, scale);
  }

  public Atlas(JsonObject geo, int size, int heightPixels, float horizontal, float vertical) {
    this.size = size;
    var desc = geo.getAsJsonObject("description");
    float us = (float) size / desc.get("texture_width").getAsInt();
    float vs = (float) heightPixels / desc.get("texture_height").getAsInt();
    if (!(us > 0 && vs > 0 && us <= 64 && vs <= 64)) throw new IllegalArgumentException();
    int budget = 650000;
    var list = geo.getAsJsonArray("bones");
    if (list.size() > 4096) throw new IllegalArgumentException();
    boolean bodyOnly = false;
    for (var e : list)
      if (e.getAsJsonObject().get("name").getAsString().equals("AllBody")) bodyOnly = true;
    var seen = new Sample[size * heightPixels];
    boolean[] conflict = new boolean[seen.length];
    Map<String, Matrix4f> bones = new HashMap<>();
    for (var e : geo.getAsJsonArray("bones")) {
      var b = e.getAsJsonObject();
      String name = b.get("name").getAsString();
      var parent = b.has("parent") ? bones.get(b.get("parent").getAsString()) : null;
      if (parent == null && (bodyOnly ? !name.equals("AllBody") : b.has("parent"))) continue;
      if (name.contains("Locator") || name.equals("Elytra")) continue;
      var mat = rotate(parent == null ? new Matrix4f() : new Matrix4f(parent), b);
      bones.put(name, mat);
      if (!b.has("cubes")) continue;
      for (var ce : b.getAsJsonArray("cubes")) {
        var c = ce.getAsJsonObject();
        var m = rotate(new Matrix4f(mat), c);
        var o = vec(c, "origin");
        var s = vec(c, "size");
        var uv = c.get("uv");
        boolean mirror =
            (c.has("mirror") ? c : b).has("mirror")
                && (c.has("mirror") ? c : b).get("mirror").getAsBoolean();
        float inflate = c.has("inflate") ? c.get("inflate").getAsFloat() : 0;
        for (String face : List.of("north", "south", "west", "east", "up", "down")) {
          float u, v, w, h;
          if (uv.isJsonObject()) {
            var f = uv.getAsJsonObject().getAsJsonObject(face);
            if (f == null || !f.has("uv_size")) continue;
            u = num(f.get("uv"), 0);
            v = num(f.get("uv"), 1);
            w = num(f.get("uv_size"), 0);
            h = num(f.get("uv_size"), 1);
          } else {
            int width = (int) s.x, height = (int) s.y, depth = (int) s.z;
            u = num(uv, 0);
            v = num(uv, 1);
            w = width;
            h = height;
            switch (face) {
              case "north" -> {
                u += depth;
                v += depth;
              }
              case "south" -> {
                u += depth * 2 + width;
                v += depth;
              }
              case "east" -> {
                v += depth;
                w = depth;
              }
              case "west" -> {
                u += depth + width;
                v += depth;
                w = depth;
              }
              case "up" -> {
                u += depth;
                h = depth;
              }
              case "down" -> {
                u += depth + width;
                v += depth;
                h = -depth;
              }
            }
          }
          u *= us;
          w *= us;
          v *= vs;
          h *= vs;
          if (w == 0 || h == 0) continue;
          for (int j = Math.max(0, (int) Math.min(v, v + h));
              j < Math.min(heightPixels, Math.max(v, v + h));
              j++)
            for (int i = Math.max(0, (int) Math.min(u, u + w));
                i < Math.min(size, Math.max(u, u + w));
                i++) {
              float a = (i + .5f - u) / w, t = (j + .5f - v) / h;
              if (!(a >= 0 && a < 1 && t >= 0 && t < 1)) continue;
              if (--budget < 0) throw new IllegalArgumentException();
              Vector3f q =
                  switch (face) {
                    case "north" -> new Vector3f(1 - a, 1 - t, 0);
                    case "south" -> new Vector3f(a, 1 - t, 1);
                    case "east" -> new Vector3f(1, 1 - t, 1 - a);
                    case "west" -> new Vector3f(0, 1 - t, a);
                    case "up" -> new Vector3f(1 - a, 1, 1 - t);
                    default -> new Vector3f(1 - a, 0, 1 - t);
                  };
              if (mirror) q.x = 1 - q.x;
              q.mul(new Vector3f(s).add(2 * inflate, 2 * inflate, 2 * inflate))
                  .add(o)
                  .sub(inflate, inflate, inflate);
              m.transformPosition(q);
              q.mul(horizontal / 16, vertical / 16, horizontal / 16);
              int k = j * size + i;
              var old = seen[k];
              var point = new Sample(k, q.x, q.y, q.z);
              if (old == null) seen[k] = point;
              else {
                if (!conflict[k]) {
                  ambiguous++;
                  conflict[k] = true;
                }
                shared.computeIfAbsent(k, key -> new ArrayList<>()).add(point);
              }
            }
        }
      }
    }

    points = Arrays.stream(seen).filter(Objects::nonNull).toArray(Sample[]::new);
  }

  public int contact(Sample q, java.util.function.ToIntFunction<Sample> probe) {
    int value = probe.applyAsInt(q);
    if (value < 0) return -1;
    var others = shared.get(q.index);
    if (others != null)
      for (var other : others) {
        int next = probe.applyAsInt(other);
        if (next < 0 || (next == 0) != (value == 0) || (next >>> 11) != (value >>> 11)) return -1;
      }
    return value;
  }

  static float num(JsonElement a, int i) {
    return a.getAsJsonArray().get(i).getAsFloat();
  }

  static Vector3f vec(JsonObject j, String key) {
    var a = j.get(key);
    return a == null ? new Vector3f() : new Vector3f(num(a, 0), num(a, 1), num(a, 2));
  }

  static Matrix4f rotate(Matrix4f m, JsonObject b) {
    var p = vec(b, "pivot");
    var r = vec(b, "rotation").mul((float) Math.PI / 180);
    return m.translate(p).rotateZYX(r.z, r.y, r.x).translate(-p.x, -p.y, -p.z);
  }
}
