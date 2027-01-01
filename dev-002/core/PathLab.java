package dev002;

import static java.lang.Math.*;

import dev001.Contracts.*;
import java.util.*;

// Unit voxels in a complete synthetic scene. Touching only at an instant is not overlap.
public final class PathLab implements Server {
  public record Cell(int x, int y, int z, Material m) {}

  public record Hit(double enter, double leave, Cell c) {}

  public static List<Hit> trace(Bounds box, Point d, List<Cell> scene) {
    var a = box.min();
    var b = box.max();
    List<Hit> hits = new ArrayList<>();
    for (var c : scene) {
      double lo = 0, hi = 1;
      for (double[] s :
          new double[][] {
            {a.x(), b.x(), d.x(), c.x}, {a.y(), b.y(), d.y(), c.y}, {a.z(), b.z(), d.z(), c.z}
          }) {
        double near = s[3] - s[1], far = s[3] + 1 - s[0];
        if (s[2] == 0) {
          if (near >= 0 || far <= 0) hi = 0;
        } else {
          lo = max(lo, min(near / s[2], far / s[2]));
          hi = min(hi, max(near / s[2], far / s[2]));
        }
      }
      if (hi - lo > 1e-12) hits.add(new Hit(lo, hi, c));
    }
    hits.sort(
        Comparator.comparingDouble(Hit::enter)
            .thenComparingInt(h -> h.c.x)
            .thenComparingInt(h -> h.c.y)
            .thenComparingInt(h -> h.c.z));
    return List.copyOf(hits);
  }

  final State state;
  final Move key;
  final List<Cell> scene;
  final boolean admin;

  public PathLab(State s, Move k, List<Cell> cells, boolean privileged) {
    state = s;
    key = k;
    scene = List.copyOf(cells);
    admin = privileged;
  }

  public boolean authorized(Request r) {
    return key.equals(r.key()) && key.entity().equals(r.actor());
  }

  public boolean privilegedDestinationAllowed(Request r) {
    return admin && r.wanted().equals(new Point(8, 0, 0));
  }

  public Sweep scan(Request r) {
    var crossed =
        trace(state.box(), r.wanted(), scene).stream()
            .map(
                h ->
                    new Contact(
                        h.c.x,
                        h.c.y,
                        h.c.z,
                        h.c.m,
                        0,
                        "unit",
                        1 + h.c.y - state.box().min().y(),
                        state,
                        state,
                        List.of()))
            .toList();
    return new Sweep(state, crossed, true);
  }

  static double length(Point p) {
    return hypot(p.x(), hypot(p.y(), p.z()));
  }

  static Point scale(Point d, double f) {
    return new Point(d.x() * f, d.y() * f, d.z() * f);
  }

  public Optional<Point> constrained(Request r, Sweep s) {
    double n = length(r.wanted());
    if (!(n > 0 && n <= r.strength() && n <= 16 && abs(length(r.direction()) - 1) < 1e-8))
      return Optional.empty();
    Point a = scale(r.direction(), n), w = r.wanted();
    if (abs(a.x() - w.x()) + abs(a.y() - w.y()) + abs(a.z() - w.z()) > 1e-8)
      return Optional.empty();
    double cap = 1;
    for (Contact c : s.crossed()) {
      if (!c.material().modern().startsWith("mfqm:")
          || !Reference.IDS.contains(c.material().modern().substring(5))) return Optional.empty();
      cap = min(cap, drag(c.material().modern().substring(5), c.depth()));
    }
    return Optional.of(scale(w, min(1, 1 / n) * cap));
  }

  // MODERNIZED candidates only
  public static double drag(String id, double depth) {
    double factor =
        switch (id) {
          case "mud" -> .29;
          case "bog" -> .25;
          case "quicksand" -> .32;
          case "soft_quicksand" -> .42;
          case "morass" -> .5;
          default -> throw new IllegalArgumentException(id);
        };
    return factor / pow(1 + max(depth, 0), 2);
  }

  public static Point entry(String id, double depth, Point incoming) {
    double f = drag(id, depth);
    return new Point(incoming.x() * f, max(-.18, incoming.y() * f), incoming.z() * f);
  }

  public static double boat(String id, double heightError, double v) {
    return max(-.15, min(.15, .4 * v - heightError * .23 * drag(id, 0)));
  }
}
