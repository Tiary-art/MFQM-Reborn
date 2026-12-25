package pair;

/**
 * Non-null YSM overrides are normally off limits. Its two player-skin models explicitly supply a
 * vanilla skin instead of the manifest preview.
 */
public final class SkinSource {
  public static boolean accepts(String model, String source, String current) {
    String fallback =
        switch (model) {
          case "misc/1_alex" -> "minecraft:textures/entity/player/slim/alex.png";
          case "misc/2_steve" -> "minecraft:textures/entity/player/wide/steve.png";
          default -> null;
        };
    return fallback != null
        && (fallback.equals(source)
            || (source != null && source.startsWith("minecraft:skins/") && source.equals(current)));
  }
}
