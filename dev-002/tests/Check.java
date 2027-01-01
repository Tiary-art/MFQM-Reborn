package dev002;

import static dev002.PathLab.*;

import dev001.Contracts;
import dev001.Contracts.*;
import dev001.Original;
import java.nio.file.*;
import java.util.*;

public class Check {
  static void eq(double a, double b) {
    if (!(Math.abs(a - b) < 1e-12)) throw new AssertionError(a + " vs " + b);
  }

  public static void main(String[] args) throws Exception {
    var catalog = Contracts.catalog(Path.of("../dev-001/catalog.tsv"));
    Set<String> found = new HashSet<>();
    for (String row :
        Files.readAllLines(Path.of("../research/ora-master-001-d/ledger/depth.csv"))) {
      var f = row.split(",");
      if (!row.contains(",0,0.12,0.09,-0.32,")) continue;
      String id = catalog.get(f[0]).modern().substring(5);
      var out = Reference.pig(id, 0, .12, .09, -.32);
      if (out.isEmpty()) continue;
      var r = out.get();
      eq(r.x(), Double.parseDouble(f[5]));
      eq(r.y(), Double.parseDouble(f[6]));
      eq(r.correction(), Double.parseDouble(f[9]));
      assert found.add(id)
          && Reference.pig(id, 1, .12, .09, -.32).isEmpty()
          && Reference.pig(id, 0, .13, .09, -.32).isEmpty();
      double h = .8, v = -4;
      int flips = 0;
      for (int i = 0; i < 300; i++) {
        double prev = h;
        v = boat(id, h, v);
        assert Math.abs(v) <= .15;
        h += v;
        if (h * prev < 0) flips++;
      }
      eq(h, 0);
      assert flips == 0 && drag(id, 3) < drag(id, 0);
      System.out.println(
          id
              + " errorY="
              + (r.y() - Double.parseDouble(f[6]))
              + " boat300="
              + h
              + " crossings="
              + flips);
    }
    assert found.size() == 5;
    var q = catalog.get("MFQM:Quicksand");
    var m = catalog.get("MFQM:Mud");
    var zero = new Point(0, 0, 0);
    var box = new Bounds(zero, new Point(.8, .8, .8));
    var cells =
        List.of(
            new Cell(2, 0, 0, m), new Cell(1, 0, 0, q), new Cell(1, 1, 0, q), new Cell(2, 1, 0, q));
    var dx = new Point(8, 0, 0);
    var dy = new Point(0, -8, 0);
    var hits = trace(box, dx, cells);
    assert hits.size() == 2 && hits.get(0).c().m() == q;
    eq(hits.get(0).enter(), .025);
    for (int i = 1; i <= 2; i++)
      assert trace(new Bounds(new Point(i, 4, 0), new Point(i + .8, 5, .8)), dy, cells).size() == 2;
    assert trace(new Bounds(new Point(1.8, .8, 0), new Point(2.2, 1.2, .5)), zero, cells).size()
        == 4;
    assert trace(box, new Point(.2, 0, 0), cells).isEmpty();
    var k = new Move("lab", UUID.randomUUID(), Side.SERVER, 42, 0);
    var state = new State(zero, box, zero, "pig", Set.of());
    var s = new PathLab(state, k, cells, false);
    var right = new Point(1, 0, 0);
    for (Source source : List.of(Source.HOOK, Source.ROPE, Source.BOOST, Source.RESCUE)) {
      var req = new Request(k, source, k.entity(), right, 8, dx);
      var v = Contracts.resolve(req, s).orElseThrow();
      assert v.x() > 0 && v.x() < .2;
      assert Contracts.resolve(req, new PathLab(state, k, List.of(), false)).orElseThrow().x() == 1;
      assert Contracts.resolve(new Request(k, source, k.entity(), right, 8, dy), s).isEmpty();
    }
    var down = new Request(k, Source.BOOST, k.entity(), new Point(0, -1, 0), 8, dy);
    assert Contracts.resolve(down, new PathLab(state, k, List.of(new Cell(0, -2, 0, q)), false))
            .orElseThrow()
            .y()
        > -1;
    double pos = 0;
    for (int tick = 0; tick < 80; tick++) {
      var step = new Move("lab", k.entity(), Side.SERVER, tick, 1);
      var at = new Point(pos, 0, 0);
      var now = new State(at, new Bounds(at, new Point(pos + .8, .8, .8)), zero, "pig", Set.of());
      var reel = new Request(step, Source.ROPE, k.entity(), right, 8, dx);
      var stepV = Contracts.resolve(reel, new PathLab(now, step, cells, false)).orElseThrow().x();
      assert stepV > 0;
      if (pos < 3) assert stepV < .2;
      else eq(stepV, 1);
      pos += stepV;
    }
    assert pos > 4;
    for (String id : Reference.IDS) {
      var fast = new Point(.3, -5, 0);
      assert entry(id, 0, fast).y() >= -.18 && entry(id, 4, fast).x() < .01;
    }
    var tp = new Request(k, Source.ADMIN, k.entity(), right, 8, dx);
    assert Contracts.resolve(tp, s).isEmpty()
        && Contracts.resolve(tp, new PathLab(state, k, cells, true)).orElseThrow().equals(dx);
    var web = Original.consume(true, dx, dx);
    assert !web.pending() && web.motion().x() == 2 && web.velocity().equals(zero);
    eq(Original.morass(0, 1.15, .08, -.22).y(), .1);
    System.out.println(
        "PASS reference, domain, boat candidate, swept boxes, simulated forces, web, nonliving");
  }
}
