package dev004;

public record Limit(double speed, double exponent) {
  public Limit {
    if (!(speed > 0 && speed <= .05 && exponent >= 1 && exponent <= 5))
      throw new IllegalArgumentException("swim range");
  }

  public double cap(double depth) {
    return speed * Math.pow(Math.max(0, Math.min(1, 1.5 - depth)), exponent);
  }

  public double step(double d, double depth) {
    if (!(depth >= .5 && depth < 1.5) || d > 0 || d < -.08) return d;
    // Move request only. Leave residual sinking drag and fade the assist out near the deep cutoff.
    double taper = Math.min(1, (1.5 - depth) * 10);
    // Approach the shallow handoff from below without alternating across it.
    return Math.min((depth - .5) * .5, d * (1 - .97 * taper) + cap(depth));
  }
}
