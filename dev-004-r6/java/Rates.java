package dev004;

record Rates(double swim, double sink) {
  static double read(String key, double fallback) {
    try {
      double k = Double.parseDouble(System.getProperty(key, ""));
      if (k > 0 && k <= 1) return k;
    } catch (NumberFormatException ignored) {
    }
    return fallback;
  }

  double cap(Limit limit, double immersion) {
    double r = Math.max(0, Math.min(1, (.75 - immersion) / .5));
    return limit.speed() * swim * Math.pow(r, limit.exponent());
  }

  double choose(double original, boolean steady, double assist, double climb) {
    if (original > 0) return original;
    if (climb > 0 || assist > 0) return Math.max(climb, assist * swim);
    return steady ? assist * sink : assist;
  }
}
