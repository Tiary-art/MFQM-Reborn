package pair;

import com.google.gson.*;
import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;

record ModelPack(Atlas atlas, int width, int height, byte[] png, float scale) {
  interface Source {
    byte[] read(String name, int limit) throws IOException;
  }

  static String safe(String name) throws IOException {
    if (name.length() > 512 || name.contains(":") || name.contains("\\") || name.indexOf(0) >= 0)
      throw new IOException();
    for (String part : name.split("/", -1))
      if (part.isBlank() || part.equals(".") || part.equals("..")) throw new IOException();
    return name;
  }

  static byte[] limited(InputStream in, int limit) throws IOException {
    try (in) {
      byte[] bytes = in.readNBytes(limit + 1);
      if (bytes.length > limit) throw new IOException();
      return bytes;
    }
  }

  static Source directory(Path root) {
    return (name, limit) -> {
      Path file = root.resolve(safe(name));
      if (root.getFileSystem() == FileSystems.getDefault()
          && !file.toRealPath().startsWith(root.toRealPath())) throw new IOException();
      if (!Files.isRegularFile(file)) throw new IOException();
      return limited(Files.newInputStream(file), limit);
    };
  }

  static ModelPack load(Path builtin, Path custom, String key, int index, int count)
      throws IOException {
    String path = safe(key.replaceFirst("^(yes_steve_model:)?(builtin[:/]|custom[:/])?", ""));
    Path def = builtin.resolve(path);
    if (!key.matches("^(yes_steve_model:)?custom[:/].*")
        && Files.isRegularFile(def.resolve("ysm.json")))
      return parse(directory(def), index, count, path.equals("wine_fox/01_taisho_maid"));
    if (key.matches("^(yes_steve_model:)?builtin[:/].*")) throw new IOException();
    Path root = custom.toRealPath();
    Path folder = root.resolve(path);
    if (Files.isDirectory(folder) && folder.toRealPath().startsWith(root))
      return parse(directory(folder), index, count, false);
    Path archive = root.resolve(path.endsWith(".zip") ? path : path + ".zip").toRealPath();
    if (!archive.startsWith(root)
        || !Files.isRegularFile(archive)
        || Files.size(archive) > 256L * 1024 * 1024) throw new IOException();
    try (var zip = new ZipFile(archive.toFile())) {
      if (zip.size() > 10000) throw new IOException();
      var defs =
          zip.stream()
              .map(e -> e.getName())
              .filter(n -> n.equals("ysm.json") || n.matches("[^/]+/ysm[.]json"))
              .toList();
      if (defs.size() != 1) throw new IOException();
      String prefix = defs.get(0).substring(0, defs.get(0).length() - 8);
      return parse(
          (name, limit) -> {
            var e = zip.getEntry(safe(prefix + safe(name)));
            if (e == null || e.getSize() > limit) throw new IOException();
            return limited(zip.getInputStream(e), limit);
          },
          index,
          count,
          false);
    }
  }

  static JsonObject json(Source src, String file) throws IOException {
    return JsonParser.parseString(
            new String(src.read(file, 4 << 20), java.nio.charset.StandardCharsets.UTF_8))
        .getAsJsonObject();
  }

  static ModelPack parse(Source src, int index, int count, boolean calibrated) throws IOException {
    var manifest = json(src, "ysm.json");
    var player = manifest.getAsJsonObject("files").getAsJsonObject("player");
    var textures = player.getAsJsonArray("texture");
    if (count != textures.size() || index < 0 || index >= count) throw new IOException();
    var entry = textures.get(index);
    String image = (entry.isJsonObject() ? entry.getAsJsonObject().get("uv") : entry).getAsString();
    String model = player.getAsJsonObject("model").get("main").getAsString();
    if (!image.endsWith(".png") || !model.endsWith(".json")) throw new IOException();
    var geo = json(src, model).getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
    var png = src.read(image, 20 << 20);
    if (png.length < 33) throw new IOException();
    var buf = ByteBuffer.wrap(png);
    if (buf.getLong() != 0x89504e470d0a1a0aL || buf.getInt() != 13 || buf.getInt() != 0x49484452)
      throw new IOException();
    int w = buf.getInt(), h = buf.getInt();
    if (w < 1 || w > 2048 || h < 1 || h > 2048) throw new IOException();
    var props = manifest.getAsJsonObject("properties");
    float sy =
        props != null && props.has("height_scale") ? props.get("height_scale").getAsFloat() : 0;
    if (calibrated) sy = Atlas.scaleFor(true);
    if (sy == 0) {
      var samples = new Atlas(geo, w, h, 1, 1).points;
      double[] heights = Arrays.stream(samples).mapToDouble(Atlas.Sample::y).sorted().toArray();
      if (heights.length == 0) throw new IOException();
      sy = (float) Math.min(1, 1.8 / Math.max(1, heights[(int) (heights.length * .995)]));
    }
    float sx =
        props != null && props.has("width_scale") ? props.get("width_scale").getAsFloat() : sy;
    if (!(sx > 0 && sx <= 4 && sy > 0 && sy <= 4)) throw new IOException();
    var atlas = new Atlas(geo, w, h, sx, sy);
    if (atlas.points.length == 0) throw new IOException();
    return new ModelPack(atlas, w, h, png, sy);
  }
}
