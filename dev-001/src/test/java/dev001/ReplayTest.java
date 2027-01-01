package dev001;

import static dev001.Contracts.*;
import static dev001.Original.*;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.*;
import java.util.*;
import org.junit.jupiter.api.Test;

class ReplayTest {
  static List<String[]> rows(String file) throws Exception {
    return Files.readAllLines(Path.of("../research/ora-master-001-" + file + ".csv")).stream()
        .skip(1)
        .map(s -> s.split(",", -1))
        .toList();
  }

  static double d(String s) {
    return Double.parseDouble(s);
  }

  @Test
  void replay() throws Exception {
    var input = new HashMap<String, String[]>();
    for (var a : rows("c/ledger/depth-speed")) {
      assertNull(input.put(a[0], a));
      for (int i = 1; i <= 7; i++) assertTrue(Double.isFinite(d(a[i])));
    }
    assertEquals(1680, input.size());
    int count = 0;
    for (var ref : rows("c/ledger/predictions")) {
      var a = input.get(ref[0]);
      var key = a[0].split("/");
      assertEquals("passive.EntityPig", key[1]);
      assertTrue(key[2].equals("0") || (key[0].equals("MFQM:Mud") && key[2].equals("3")));
      double k = k(150, 151 - d(a[2]), false, key[0].endsWith("SoftQuicksand") ? .2 : 0);
      assertEquals(d(ref[1]), k, 1e-12, ref[0]);
      double actual = pig(key[0], k, d(a[5]), Math.abs(d(a[4])), Long.parseLong(a[1]));
      String message = "pig " + a[0] + " K=" + k + " t=" + a[1];
      for (double expected : new double[] {d(a[7]), d(ref[3]), d(ref[4])})
        assertEquals(expected, actual, 1e-10, message);
      count++;
    }
    assertEquals(56, count);
    System.out.println("C callback rows 1680, deterministic Y comparisons 56");
  }

  @Test
  void tools() throws Exception {
    int[] h = {
      7, 1, 2, 20, 20, 25, 5, 5, 25, 25, 28, 15, 30, 5, 3, 5, 20, 25, 30, 25, 25, 5, 30, 15, 15, 10,
      25, 25, 15, 2, 25, 30, 5
    };
    var data = rows("c/ledger/traction");
    assertEquals(216, data.size());
    for (var a : data) {
      int q = Integer.parseInt(a[3]);
      int hardness = q == -1 ? 1 : h[(q >= 100 ? q / 100 : q) - 1];
      assertEquals(
          d(a[4]), traction(a[1], q, hardness, 151 - d(a[2]), false), 1e-12, Arrays.toString(a));
    }
  }

  @Test
  void ordered() throws Exception {
    var j = rows("d/logs/jdi/callbacks");
    assertEquals(34, j.size());
    var a = consume(true, new Point(.04, -.01, 0), new Point(.12, -.4, 0));
    assertFalse(a.pending());
    for (int i = 1; i <= 12; i += 2) {
      int n = i;
      var first = j.stream().filter(r -> Integer.parseInt(r[0]) == n).findFirst().orElseThrow();
      var second =
          j.stream().filter(r -> Integer.parseInt(r[0]) == n + 1).findFirst().orElseThrow();
      assertEquals(a.motion().x(), d(second[5]) - d(first[5]), 1e-10);
      assertEquals(a.motion().y(), d(second[6]) - d(first[6]), 1e-10);
      assertEquals(a.velocity(), new Point(d(second[7]), d(second[8]), d(second[9])));
      assertEquals("false", second[10]);
    }
    int cases = 0;
    for (var r : rows("d/ledger/depth"))
      if (r[0].equals("MFQM:SoftQuicksand") && d(r[2]) == .12) {
        assertEquals(d(r[9]), softPosition(-d(r[3]), 0, 1.18), 1e-10, Arrays.toString(r));
        cases++;
      }
    assertEquals(6, cases);
    int entities = 0;
    for (var r : rows("d/ledger/entities"))
      if (r[0].equals("MFQM:Morass") && !r[2].contains("Pig")) {
        var o = morass(0, 1.15, .08, -.22);
        assertEquals(d(r[3]), o.x(), 1e-12);
        assertEquals(d(r[4]), o.y(), 1e-12);
        entities++;
      }
    assertEquals(2, entities);
    assertTrue(morass(7, 1.2, 0, 0).setWeb());
    assertEquals(-.05, gate(-.1, 2));
    assertEquals(0, gate(Math.nextUp(-.1), 2));
    assertThrows(IllegalArgumentException.class, () -> pig("unknown", 1, 0, 0, 1));
  }

  @Test
  void contracts() throws Exception {
    var m = catalog(Path.of("catalog.tsv"));
    assertEquals(49, m.size());
    assertEquals("UNKNOWN", m.get("MFQM:Wax").strategy());
    var v = new Point(0, 0, 0);
    var s = new State(v, new Bounds(v, new Point(1, 2, 1)), v, "player", Set.of());
    var w = new Write("callback", v);
    var contacts =
        List.of(
            new Contact(0, 0, 0, m.get("MFQM:Mud"), 0, "mud", .8, s, s, List.of(w, w)),
            new Contact(1, 0, 0, m.get("MFQM:Quicksand"), 0, "q", .6, s, s, List.of(w)));
    var trace = new Trace();
    var id = UUID.randomUUID();
    var key = new Move("overworld", id, Side.SERVER, 4, 0);
    var one = new Stroke(key, s, contacts, s);
    trace.record(one);
    trace.record(new Stroke(new Move("overworld", id, Side.SERVER, 4, 1), s, contacts, s));
    assertThrows(IllegalArgumentException.class, () -> trace.record(one));
    assertEquals(2, trace.snapshot().size());
    assertEquals(2, trace.snapshot().get(0).ordered().get(0).writes().size());
    class Mock implements Server {
      boolean complete, admin;

      public boolean authorized(Request r) {
        return r.actor().equals(id);
      }

      public boolean privilegedDestinationAllowed(Request r) {
        return admin;
      }

      public Sweep scan(Request r) {
        return new Sweep(s, contacts, complete);
      }

      public Optional<Point> constrained(Request r, Sweep path) {
        assertEquals(2, path.crossed().size());
        return Optional.of(v);
      }
    }
    var server = new Mock();
    var target = new Point(75, 0, 0);
    var req = new Request(key, Source.HOOK, id, target, 1, target);
    assertTrue(resolve(req, server).isEmpty());
    server.complete = true;
    assertEquals(v, resolve(req, server).orElseThrow());
    var tp = new Request(key, Source.TELEPORT, id, target, 1, target);
    assertTrue(resolve(tp, server).isEmpty());
    server.admin = true;
    assertEquals(target, resolve(tp, server).orElseThrow());
    assertThrows(IllegalArgumentException.class, () -> new Point(Double.NaN, 0, 0));
  }
}
