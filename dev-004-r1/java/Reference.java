package dev004;

/**
 * Original player arithmetic at the first velocity gate only. See evidence.csv. posY must be
 * supplied in the caller's 1.7 coordinate system.
 */
public record Reference(double k, double x, double y, double z) {
  public static Reference entry(
      String id, int blockY, double posY, int meta, double x, double v, double z) {
    if (meta != 0) throw new IllegalArgumentException("unreviewed state");
    double oy = (double) blockY - posY + 1.0;
    return switch (id) {
      case "quicksand" -> new Reference(-oy, 0, v > -.1 ? 0 : v / 2., 0);
      case "soft_quicksand" -> new Reference(-(oy + .2), x * .71, v > -.1 ? 0 : v / 2., z * .71);
      case "mud" -> new Reference(-oy, x * .71, v > -.1 ? 0 : v / 10., z * .71);
      case "bog" -> new Reference(-(oy - meta), x * .25, v > -.1 ? 0 : v / 5., z * .25);
      case "morass" ->
          new Reference(-oy, x * .5, v > -.1 ? 0 : (v < -.1 ? v / 1.25 : v) / 1.01, z * .5);
      default -> throw new IllegalArgumentException(id);
    };
  }
}
