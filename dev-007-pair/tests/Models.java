package pair;

import com.google.gson.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;

class Models {
  public static void main(String[] args) throws Exception {
    try (var fs = FileSystems.newFileSystem(Path.of(args[0]))) {
      Path root = fs.getPath("/assets/yes_steve_model/builtin");
      int ok = 0, total = 0;
      try (var paths = Files.walk(root)) {
        for (var file : paths.filter(p -> p.endsWith("ysm.json")).sorted().toList()) {
          String key = root.relativize(file.getParent()).toString();
          var textures =
              JsonParser.parseString(Files.readString(file))
                  .getAsJsonObject()
                  .getAsJsonObject("files")
                  .getAsJsonObject("player")
                  .getAsJsonArray("texture");
          for (int i = 0; i < textures.size(); i++) {
            total++;
            try {
              var pack = ModelPack.load(root, Path.of("."), key, i, textures.size());
              var pic = ImageIO.read(new ByteArrayInputStream(pack.png()));
              var a = pack.atlas();
              int low = 0, all = 0;
              for (var q : a.points) {
                if (pic.getRGB(q.index() % a.size, q.index() / a.size) >>> 24 == 0) continue;
                if (a.contact(q, v -> v.y() >= 0 && v.y() < .5 ? 1 : -1) > 0) low++;
                if (a.contact(q, v -> v.y() >= 0 && v.y() < 2 ? 1 : -1) > 0
                    && a.contact(q, v -> v.y() >= 0 && v.y() < 2 ? 0 : -1) == 0) all++;
              }
              System.out.printf(
                  "%s %d %dx%d %.3f uv=%d shallow=%d two=%d%n",
                  key, i, pack.width(), pack.height(), pack.scale(), a.points.length, low, all);
              if (all > low && low > 0) ok++;
            } catch (Exception e) {
              System.out.println(key + " " + i + " failed " + e);
            }
          }
        }
      }
      System.out.println("static " + ok + "/" + total);
      if (total == 0 || ok != total) throw new AssertionError("coverage regression");
    }
  }
}
