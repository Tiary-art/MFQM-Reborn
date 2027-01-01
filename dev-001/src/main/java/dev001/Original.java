package dev001;

import static dev001.Contracts.Point;
import static java.lang.Math.*;

// Limited to the domains in evidence.tsv, never a fallback for other materials.
public final class Original {
  public static double k(double y, double pos, boolean player, double offset) {
    return -((y - pos + (player ? 1.0 : -.5)) + offset);
  }

  public record Web(Point motion, Point velocity, boolean pending) {}

  public static Web consume(boolean pending, Point motion, Point velocity) {
    if (!pending) return new Web(motion, velocity, false);
    return new Web(
        new Point(motion.x() * .25, motion.y() * (double) .05f, motion.z() * .25),
        new Point(0, 0, 0),
        false);
  }

  public static double gate(double v, double divisor) {
    return v > -.1 ? 0 : v / divisor;
  }

  private static double lift(double a, double drag, double k, double scale) {
    return a / max(drag, 1.0) / pow(max(k / scale, 1.0), 2.0);
  }

  // C deterministic pig cases only. Position delta already filtered for motion.
  public static double pig(String id, double k, double v, double dx, long time) {
    if (v > 0 || dx < 0) throw new IllegalArgumentException("unsupported movement");
    double h = max(k - .5, .75);
    double base = gate(v, 2);
    return switch (id) {
      case "MFQM:Mud" -> {
        if (k < 1.3) throw new IllegalArgumentException("deep mud");
        yield gate(v, 10)
            + (v < -.1
                ? 0
                : lift(
                    time % 8 == 0 ? .07485 : .075,
                    ((1 + dx * 5) / 3 - 1) * (h * 1.6 * 2) * 17.5,
                    k,
                    1.25));
      }
      case "MFQM:SoftQuicksand" -> {
        if (k < 1.2) throw new IllegalArgumentException("deep soft");
        yield base
            + (k < 1.3 && v >= -.1
                ? lift(.0735, ((1 + dx * 2) - 1) * (h * 1.01) * 17.5, k, 1.475)
                : 0);
      }
      case "MFQM:Quicksand" -> {
        if (k >= 1.2 && v < -.1) yield base;
        if (k >= .9) {
          double a = k >= 1.2 ? (time % 4 == 0 ? .07485 : .075) : (time % 2 == 0 ? .0748 : .075);
          yield base + lift(a, ((1 + dx / 2) - 1) * (h * 1.6), k, 1.25);
        }
        if (k < .5) yield base + .0725 * 1.05 / (dx > 0 ? 1 + dx / 2 + .025 : 1);
        int period = (int) floor(min(4, max(8 - 8 * k, 1)));
        yield base
            + (.0725 * (time % period == 0 ? 1.01 : 1.05)) / (dx > 0 ? 1 + dx / 2 + .075 : 1);
      }
      default -> throw new IllegalArgumentException(id);
    };
  }

  public static double softPosition(double previous, double current, double k) {
    if (k < .9 || k >= 1.2) throw new IllegalArgumentException("K");
    int stuck = (int) min(5 + floor(max(0, pow(12.5 * (1.5 - k), 1.75))), 175);
    return previous + (current - previous) / (1 + stuck / 10);
  }

  public record Drift(double x, double y, boolean setWeb) {}

  public static Drift morass(int meta, double k, double x, double v) {
    if (meta > 6) return new Drift(x, v, k < 1.25);
    return new Drift(x * 0.5880000114440918d, k < 1.4 ? .1 : (double) .04f, false);
  }

  public static double traction(
      String tool, int code, int hardness, double posY, boolean localPlayer) {
    int scale =
        switch (tool) {
          case "EntityHook" -> 10;
          case "EntityRescue", "EntityRope" -> 5;
          default -> throw new IllegalArgumentException(tool);
        };
    double f = 1;
    if (code != -1) {
      double d = localPlayer ? posY - floor(posY) : posY + 1.25 - floor(posY);
      f /= hardness * (code >= 100 ? .625 : max(1 / (max(d, .25) * 8), 1));
    }
    return min(max(f, .01) * scale, 1.);
  }
}
