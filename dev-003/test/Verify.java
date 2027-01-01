package dev003;

import java.util.*;

public final class Verify {
  public static void main(String[] args) {
    var a = new Random(42);
    var control = new Random(42);
    assert Bubble.surface(a, .4f, 0) == null;
    var q = Bubble.surface(a, .401f, 100);
    float size = 2.5f - control.nextFloat() * 1.75f;
    assert q.size() == size
        && q.lifetime() == (int) Math.floor((1000 + control.nextInt(500)) * size);
    assert q.growth(99) == 0 && q.growth(100 + q.lifetime()) == .9375f;
    assert !q.expired(100 + q.lifetime()) && q.expired(101 + q.lifetime());
    for (int i = 0; i < 128; i++) {
      var body = Bubble.body(a, true, 123);
      assert body.size() > .75
          && body.size() <= 1.25
          && body.birth() >= 123
          && body.birth() <= 2023;
      for (boolean stick : new boolean[] {true, false}) {
        var d = Bubble.delayed(a, stick, i, 0);
        assert d.birth() >= i * (stick ? 200 : 100) && d.size() > .25 && d.size() <= 1.25;
      }
    }
    for (String id : List.of("quicksand", "soft_quicksand", "mud", "bog", "morass")) {
      double v = Prototype.drag(id, 0);
      for (int i = 1; i <= 50; i++) {
        double next = Prototype.drag(id, i / 10.);
        assert next < v && next > 0;
        v = next;
      }
    }
    System.out.println(
        "PASS bubble threshold, seeded lifetime, delayed entries, growth boundary, five depth"
            + " curves");
  }
}
