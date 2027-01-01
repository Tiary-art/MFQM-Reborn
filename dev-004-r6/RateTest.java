package dev004;

public final class RateTest {
  public static void main(String[] args) {
    var def = new Limit(.025, 2);
    var rates = new Rates(.25, .5);
    System.out.println("depth,cap");
    double prev = 1;
    for (double depth : new double[] {0, .1, .25, .35, .5, .6, .7, .74, .75, .8, 1}) {
      double cap = rates.cap(def, depth);
      System.out.println(depth + "," + cap);
      assert cap <= prev && cap >= 0;
      if (depth <= .25) assert cap == .00625;
      if (depth >= .75) assert cap == 0;
      prev = cap;
    }
    for (double depth : new double[] {.5, .6, .75, 1, 1.25, 1.49, 1.5, 1.75}) {
      double last = -.008;
      double raw = def.step(last, depth);
      double out = rates.choose(last, true, raw, 0);
      if (raw > 0) assert out == raw * .25;
      if (depth >= 1.5) assert out <= 0;
      assert rates.choose(last, true, raw, .00625) == .00625;
    }
    assert rates.choose(-.01, true, -.01, 0) == -.005;
    assert rates.choose(-.01, false, -.01, 0) == -.01;
    assert rates.choose(.08, true, .08, .00625) == .08;
    assert rates.cap(new Limit(.04, 3), .5) == .00125;
  }
}
