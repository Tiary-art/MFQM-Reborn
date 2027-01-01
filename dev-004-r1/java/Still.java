package dev004;

/**
 * Player only. Vertical slice before equipment, no upward intent, motion, suction or overburden.
 * Missing cases yield null, never a substitute curve.
 */
public record Still(double afterCallback, boolean web) {
  public double next() {
    double v = (afterCallback - .08) * (double) .98f;
    if (Math.abs(v) < .005) return 0;
    return web ? v * (double) .05f : v;
  }

  public static Still step(String material, double k, double incoming, long time) {
    if (!Double.isFinite(k) || !Double.isFinite(incoming) || k < .5 || k > 1.63 || incoming > 0)
      return null;
    boolean splash = incoming < -.1;
    double gate = Reference.entry(material, 0, 0, 0, 0, incoming, 0).y();
    switch (material) {
      case "quicksand":
        if (k >= 1.2 && splash) return new Still(gate, false);
        if (k >= .9) return null; // web depends on a random draw
        int period = (int) Math.floor(Math.min(4., Math.max(8. - k * 8., 1.)));
        return new Still(gate + .0725 * (time % period == 0 ? 1.01 : 1.05), true);
      case "soft_quicksand":
        if (k >= 1.2) return splash || k >= 1.3 ? new Still(gate, false) : null;
        if (k >= .9) {
          boolean web =
              (double) time % Math.max(Math.floor(Math.max(Math.pow(k + .1, 5.), 0.)), 1.) == 0.;
          return new Still(
              gate
                  + (web ? .0715 : .0735)
                      / Math.max(Math.max(k - .5, .75) * 1.6, 1.)
                      / Math.pow(Math.max(k / 1.25, 1.), 2.),
              web);
        }
        int softPeriod = (int) Math.floor(Math.min(2., Math.max(32. - k * 32., 1.)));
        return new Still(gate + .0725 * (time % softPeriod == 0 ? 1.01 : 1.05), true);
      case "mud":
        if (k < .9) return null;
        if (splash) return new Still(gate, false);
        double a = time % (k >= 1.3 ? 8L : 4L) == 0 ? .07485 : .075;
        return new Still(
            gate + a / Math.pow(Math.max(k / 1.25, 1.), 2.),
            (double) time % (1. + Math.floor(k * 10.)) == 0.);
      case "bog":
        if (k >= 1.35) return new Still(splash ? gate : 0, false);
        if (k >= 1.3) return splash ? new Still(gate, false) : null;
        if (k < .9) return null;
        double b = time % 3L == 0 ? .07485 : .075;
        return new Still(
            gate + b / Math.pow(Math.max(k / 1.25, 1.), 2.),
            !splash && (double) time % (1. + Math.floor(k * 10.)) == 0.);
      case "morass":
        return k >= .9 ? new Still(gate + .085, false) : null;
      default:
        return null;
    }
  }
}
