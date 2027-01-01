import com.google.gson.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import pair.Atlas;

class Check {
  public static void main(String[] args) throws Exception {
    try (var z = new ZipFile(args[0])) {
      for (String model : List.of("default", "wine_fox/01_taisho_maid")) {
        String base = "assets/yes_steve_model/builtin/" + model + "/";
        var g =
            JsonParser.parseReader(
                    new InputStreamReader(z.getInputStream(z.getEntry(base + "models/main.json"))))
                .getAsJsonObject()
                .getAsJsonArray("minecraft:geometry")
                .get(0)
                .getAsJsonObject();
        boolean fox = model.contains("fox");
        var a = new Atlas(g, fox ? 256 : 128, Atlas.scaleFor(fox));
        var img =
            ImageIO.read(
                z.getInputStream(
                    z.getEntry(base + "textures/" + (fox ? "skin" : "default") + ".png")));
        if (fox) {
          if (Atlas.scaleFor(true) != .65f) throw new AssertionError();
          compareDepth(new Atlas(g, 256, 1), a, img);
          for (String bad : List.of("NaN", "bad", "Infinity", "-1", "2")) {
            System.setProperty("dev007.foxScale", bad);
            if (Atlas.scaleFor(true) != .65f) throw new AssertionError();
          }
          System.setProperty("dev007.foxScale", "1");
          if (Atlas.scaleFor(true) != 1 || Atlas.scaleFor(false) != .7f) throw new AssertionError();
          System.clearProperty("dev007.foxScale");
        }
        int low = 0, high = 0;
        Set<Integer> keys = new HashSet<>();
        for (var q : a.points) {
          if (!keys.add(q.index())) throw new AssertionError();
          if (img.getRGB(q.index() % a.size, q.index() / a.size) >>> 24 == 0) continue;
          if (q.y() >= 0 && q.y() < .4) {
            low++;
          }
          if (q.y() > 1) high++;
        }
        System.out.printf(
            "%s samples=%d shared=%d opaqueLowUnique=%d high=%d%n",
            model, a.points.length, a.ambiguous, low, high);
        if (high == 0) throw new AssertionError();
        int paired = 0, single = 0;
        Set<Integer> dirty = new HashSet<>();
        for (var q : a.points) {
          if (q.y() < 0
              || q.y() > .4
              || img.getRGB(q.index() % a.size, q.index() / a.size) >>> 24 == 0) continue;
          if (a.contact(q, v -> v.x() > 0 && v.y() < .4 ? 1 : -1) > 0) single++;
          if (a.contact(q, v -> v.y() < .4 ? 1 : -1) > 0) {
            paired++;
            dirty.add(q.index());
          }
          if (a.shared.containsKey(q.index())
              && a.shared.get(q.index()).stream().anyMatch(v -> v.x() * q.x() < 0)
              && a.contact(q, v -> v.x() > 0 ? 1 : -1) > 0) throw new AssertionError();
        }
        System.out.println("both legs depth .4 mapped=" + paired);
        if (paired < 100 || single >= paired) throw new AssertionError();
        // Independent offline wash scenario, not a game render.
        for (var q : a.points) if (a.contact(q, v -> -1) != -1) throw new AssertionError();
        int ticks = 0;
        while (!dirty.isEmpty()) {
          int washed = 0;
          for (var q : a.points)
            if (dirty.contains(q.index()) && a.contact(q, v -> 0) == 0) {
              dirty.remove(q.index());
              if (++washed == 48) break;
            }
          if (washed == 0) throw new AssertionError();
          ticks++;
        }
        System.out.printf("one side=%d simulated full water ticks=%d%n", single, ticks);
      }
    }
  }

  // Wide flat bath, feet at the bottom. A top water source exposes 8/9 block.
  static void compareDepth(Atlas old, Atlas now, java.awt.image.BufferedImage skin) {
    if (old.points.length != now.points.length) throw new AssertionError();
    for (Atlas a : List.of(old, now)) {
      int total = 0, mud = 0, water = 0, both = 0;
      double top = 0;
      Set<Integer> bath = new LinkedHashSet<>();
      for (var q : a.points) {
        if ((skin.getRGB(q.index() % 256, q.index() / 256) >>> 24) == 0) continue;
        total++;
        top = Math.max(q.y(), top);
        boolean dyed = a.contact(q, v -> v.y() >= 0 && v.y() < 2 ? 1 : -1) > 0;
        boolean washed = a.contact(q, v -> v.y() >= 0 && v.y() < 1 + 8.0 / 9 ? 0 : -1) == 0;
        if (dyed) {
          mud++;
          bath.add(q.index());
        }
        if (washed) water++;
        if (dyed && washed) both++;
        if (a == now && q.y() > 1 && a.contact(q, v -> v.y() < 1 ? 1 : -1) > 0)
          throw new AssertionError("dry head marked");
      }
      System.out.printf(
          "%s opaque=%d twoSolid=%d twoWater=%d washableAfterTwoSolid=%d maxY=%.4f%n",
          a == now ? "calibrated" : "legacy", total, mud, water, both, top);
      var washable = new ArrayDeque<Integer>();
      for (var q : a.points)
        if (bath.contains(q.index()) && a.contact(q, v -> v.y() >= 0 && v.y() < 1 + 8.0 / 9 ? 0 : -1) == 0)
          washable.add(q.index());
      int ticks = 0;
      while (!washable.isEmpty()) {
        ticks++;
        for (int i = 0; i < 48 && !washable.isEmpty(); i++) bath.remove(washable.remove());
      }
      System.out.printf("simulated wash ticks=%d left=%d%n", ticks, bath.size());
      if (a == now && (!bath.isEmpty() || ticks != 240)) throw new AssertionError();
      if (a == old && mud >= total * .9) throw new AssertionError("missing reproduction");
      if (a == now && (mud < total * .99 || both != mud)) throw new AssertionError("coverage");
    }
  }
}
