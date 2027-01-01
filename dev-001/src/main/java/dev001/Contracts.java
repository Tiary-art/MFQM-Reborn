package dev001;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public final class Contracts {
  public enum Side {
    CLIENT,
    SERVER
  }

  public enum Mode {
    SOLID,
    FLUID,
    SPECIAL,
    OTHER
  }

  public enum Status {
    UNKNOWN,
    PARTIAL,
    VERIFIED
  }

  public record Point(double x, double y, double z) {
    public Point {
      if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z))
        throw new IllegalArgumentException("non-finite");
    }
  }

  public record Bounds(Point min, Point max) {
    public Bounds {
      if (min.x > max.x || min.y > max.y || min.z > max.z)
        throw new IllegalArgumentException("bounds");
    }
  }

  public record Material(
      String original,
      String modern,
      Mode mode,
      Map<Integer, String> legacyStates,
      String config,
      String shape,
      String strategy,
      String evidence,
      Status status) {
    public Material {
      legacyStates = Map.copyOf(legacyStates);
    }
  }

  public static Map<String, Material> catalog(Path path) throws IOException {
    var out = new LinkedHashMap<String, Material>();
    var lines = Files.readAllLines(path);
    for (String line : lines.subList(1, lines.size())) {
      var f = line.split("\t", -1);
      Map<Integer, String> states = new HashMap<>();
      for (String kv : f[3].split(";")) {
        var pair = kv.split("=", 2);
        states.put(Integer.parseInt(pair[0]), pair[1]);
      }
      var m =
          new Material(
              f[0], f[1], Mode.valueOf(f[2]), states, f[4], f[5], f[6], f[7], Status.valueOf(f[8]));
      if (out.put(m.original, m) != null) throw new IOException("duplicate " + m.original);
    }
    return Collections.unmodifiableMap(out);
  }

  public record Move(String dimension, UUID entity, Side side, long tick, int sequence) {}

  public record State(
      Point position, Bounds box, Point velocity, String entityKind, Set<String> flags) {
    public State {
      flags = Set.copyOf(flags);
    }
  }

  public record Write(String source, Point velocity) {}

  public record Contact(
      int x,
      int y,
      int z,
      Material material,
      int metadata,
      String blockState,
      double depth,
      State before,
      State after,
      List<Write> writes) {
    public Contact {
      writes = List.copyOf(writes);
      if (!Double.isFinite(depth)) throw new IllegalArgumentException("depth");
    }
  }

  public record Stroke(Move key, State before, List<Contact> ordered, State after) {
    public Stroke {
      ordered = List.copyOf(ordered);
    }
  }

  // Supplied by an observer after each move. Equal coordinates and equal writes are meaningful.
  public static final class Trace {
    private final Map<Move, Stroke> moves = new LinkedHashMap<>();

    public void record(Stroke s) {
      if (moves.putIfAbsent(s.key, s) != null)
        throw new IllegalArgumentException("duplicate move " + s.key);
    }

    public List<Stroke> snapshot() {
      return List.copyOf(moves.values());
    }
  }

  @FunctionalInterface
  public interface Strategy {
    Optional<State> evaluate(Move move, Contact contact, State input);
  }

  public enum Source {
    HOOK,
    ROPE,
    RESCUE,
    VEHICLE,
    BOOST,
    TELEPORT,
    ADMIN
  }

  public record Request(
      Move key, Source source, UUID actor, Point direction, double strength, Point wanted) {
    public Request {
      Objects.requireNonNull(actor);
      Objects.requireNonNull(source);
      Objects.requireNonNull(direction);
      Objects.requireNonNull(wanted);
      if (!Double.isFinite(strength) || strength < 0)
        throw new IllegalArgumentException("strength");
    }
  }

  public record Sweep(State entity, List<Contact> crossed, boolean complete) {
    public Sweep {
      crossed = List.copyOf(crossed);
    }
  }

  public interface Server {
    boolean authorized(Request r);

    boolean privilegedDestinationAllowed(Request r);

    Sweep scan(Request r);

    Optional<Point> constrained(Request r, Sweep path);
  }

  // Server owns the sweep, sequence/rights check and destination validation.
  public static Optional<Point> resolve(Request r, Server server) {
    if (r.key.side != Side.SERVER || !server.authorized(r)) return Optional.empty();
    if (r.source == Source.TELEPORT || r.source == Source.ADMIN)
      return server.privilegedDestinationAllowed(r) ? Optional.of(r.wanted) : Optional.empty();
    var sweep = server.scan(r);
    if (!sweep.complete
        || sweep.crossed.stream().anyMatch(c -> c.material.status == Status.UNKNOWN))
      return Optional.empty();
    return server.constrained(r, sweep);
  }
}
