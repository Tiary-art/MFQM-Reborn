package dev004;

final class Drag {
  static double read(String raw) {
    try {
      double k = Double.parseDouble(raw);
      return k > 0 && k <= 1 ? k : 1;
    } catch (NumberFormatException ex) {
      return 1;
    }
  }

  static double factor(String mode, String id, double k) {
    return mode.equals("temporary") && id.equals("quicksand") ? k : 1;
  }

  static double scale(float x, float z, double k) {
    return k / Math.max(1, Math.hypot(x, z) * .98f);
  }
}
