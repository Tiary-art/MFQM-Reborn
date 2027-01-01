package dev004;

/** User-defined MODERNIZED entry. All times are game ticks, not frames. */
final class Flow {
  static double number(String key, double fallback, double min, double max) {
    try {
      double n = Double.parseDouble(System.getProperty("dev005." + key, ""));
      if (n >= min && n <= max) return n;
    } catch (NumberFormatException ignored) {
    }
    return fallback;
  }

  static final double end = number("end", 5, 1, 15) / 100, exponent = number("power", 2, 1, 5);
  static final double walk = number("walk", .21585, .01, 1);

  static double weight(double depth) {
    return Math.pow(Math.min(1, Math.max(0, depth / end)), exponent);
  }

  static double mix(double target, double w) {
    return 1 - w * (1 - target);
  }

  static double acceleration(double v) {
    return 2.0 / Math.max(.05, Math.min(4, Double.isFinite(v) ? v : 0));
  }

  static double ftrop(double k) {
    return Math.max(Math.min((k - 1.25) * 4, 1), 0);
  }

  static double vertical(double speed, double height, double regular, double weight) {
    // Blend the release into ordinary settling. No second down multiplier.
    double approach = Math.min(.03, height * speed / (100 * 20));
    return -approach * (1 - weight) + regular * weight;
  }

  static double dynamic(double depth, double moved, double scale) {
    // Modern mapping to the continuous part of Soft's ramp, never its zero branch.
    double k = 1.30 - .05 * Math.min(1, Math.max(0, depth));
    return (.01 + .71 * ftrop(k)) / (1 + Math.min(2, moved) * 2) / scale;
  }
}
