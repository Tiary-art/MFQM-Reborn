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
        var a = new Atlas(g, fox ? 256 : 128, fox ? 1 : .7f);
        var img =
            ImageIO.read(
                z.getInputStream(
                    z.getEntry(base + "textures/" + (fox ? "skin" : "default") + ".png")));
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
}
