import dev004.Bubble;
import dev004.Limit;
import java.util.Random;

public class Bounds {
  public static void main(String[] args) {
    var limit = new Limit(.025, 2);
    double prior = 1;
    for (int i = 0; i <= 2000; i++) {
      double depth = .5 + i * .001;
      double cap = limit.cap(depth);
      if (cap > prior || cap < 0 || depth >= 1.5 && cap != 0) throw new AssertionError();
      prior = cap;
      for (double requested : new double[] {-.15, -.08, -.025, 0, .025, .2}) {
        double v = limit.step(requested, depth);
        if (requested > 0 || depth >= 1.5 || requested < -.08) {
          if (requested != v) throw new AssertionError();
        } else if (v > cap) throw new AssertionError();
      }
    }
    if (limit.step(-.02, .499) != -.02) throw new AssertionError();
    Random rng = new Random(42);
    for (int i = 0; i < 10000; i++) {
      var b = Bubble.surface(rng, .401f, 10);
      if (b.growth(10) != 0
          || b.growth(10 + b.lifetime()) != .9375f
          || b.size() <= .75
          || b.size() > 2.5
          || !b.expired(11 + b.lifetime())
          || b.expired(10 + b.lifetime())) throw new AssertionError();
    }
    System.out.println(
        "PASS 2001 depth samples x 6 incoming steps, shallow bypass, 10000 bubble lifetime/growth"
            + " cases");
  }
}
