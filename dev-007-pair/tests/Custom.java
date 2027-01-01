package pair;

import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import javax.imageio.ImageIO;

class Custom {
  static Path root;

  static ModelPack load(String key, int i, int count) throws Exception {
    return ModelPack.load(root.resolve("builtin"), root, key, i, count);
  }

  static void reject(String key, int count) throws Exception {
    try {
      load(key, 0, count);
      throw new AssertionError(key);
    } catch (IOException expected) {
    }
  }

  public static void main(String[] args) throws Exception {
    root = Files.createTempDirectory("local-models");
    try {
      Path model = Files.createDirectories(root.resolve("group/测试"));
      Files.writeString(
          model.resolve("ysm.json"),
          """
{"files":{"player":{"model":{"main":"body.json"},"texture":["red.png",{"uv":"blue.png"}]}}}
""");
      Files.writeString(
          model.resolve("body.json"),
          """
          {"minecraft:geometry":[{"description":{"texture_width":16,"texture_height":8},"bones":[
          {"name":"base","cubes":[{"origin":[-2,0,-2],"size":[4,4,4],"uv":[0,0]}]}]}]}
          """);
      for (String name : List.of("red", "blue")) {
        BufferedImage pic = new BufferedImage(32, 16, BufferedImage.TYPE_INT_ARGB);
        pic.setRGB(1, 1, name.equals("red") ? 0xffff0000 : 0xff0000ff);
        ImageIO.write(pic, "png", model.resolve(name + ".png").toFile());
      }
      try (var zip = new ZipOutputStream(Files.newOutputStream(root.resolve("future.zip")));
          var files = Files.list(model)) {
        for (var f : files.toList()) {
          zip.putNextEntry(new ZipEntry("nested/" + f.getFileName()));
          Files.copy(f, zip);
          zip.closeEntry();
        }
      }
      var red = load("custom/group/测试", 0, 2);
      var blue = load("custom:future", 1, 2);
      if (red.width() != 32
          || red.height() != 16
          || red.atlas().points.length != 384
          || Arrays.equals(red.png(), blue.png())
          || !Arrays.equals(red.png(), load("future.zip", 0, 2).png())) throw new AssertionError();
      for (String k :
          List.of("../future", "/future", "foo/../future", "missing", "custom:/bad", "D:/future"))
        reject(k, 2);
      reject("future", 1);
      Files.writeString(
          model.resolve("ysm.json"),
          Files.readString(model.resolve("ysm.json")).replace("red.png", "../red.png"));
      reject("group/测试", 2);
      System.out.println(
          "PASS custom directory, nested ZIP, non-AllBody, 2 skins, rectangular 2x UV, invalid"
              + " paths, skin count mismatch");
    } finally {
      try (var walk = Files.walk(root)) {
        for (var f : walk.sorted(Comparator.reverseOrder()).toList()) Files.delete(f);
      }
    }
  }
}
