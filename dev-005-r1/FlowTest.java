package dev004;

public class FlowTest {
  public static void main(String[] args) {
    double[] d = {0, 1, 2, 2.5, 3, 4, 5, 6};
    double[] w = {0, .04, .16, .25, .36, .64, 1, 1};
    for (int i = 0; i < d.length; i++) {
      assert Math.abs(Flow.weight(d[i] / 100) - w[i]) < 1e-12;
      assert Math.abs(Flow.mix(.2, w[i]) - (1 - w[i] * .8)) < 1e-12;
    }
    assert Flow.ftrop(1.2) == 0 && Math.abs(Flow.ftrop(1.275) - .1) < 1e-12;
    for (double v :
        new double[] {0, .0001, .25, .5, 1, 1.3, 2, 3, 4, 99, Double.NaN, Double.POSITIVE_INFINITY}) {
      double a = Flow.acceleration(v);
      assert a >= .5 && a <= 40;
      if (v >= .25 && v <= 3) assert Math.abs(a * v - 2) < 1e-10;
      assert Flow.vertical(0, 1.8, -.003, 0) == 0;
      for (double height : new double[] {1.5, 1.8}) {
        double depth = 0, s = 0, delta = 0;
        int tick = 0;
        while (depth < .05 && tick < 240) {
          double prev = delta;
          delta = -Flow.vertical(s, height, -.003, Flow.weight(depth));
          if (tick == 1) assert Math.abs(delta - a * height / 40000) < 1e-12;
          assert delta >= 0 && Double.isFinite(delta) && Math.abs(delta - prev) < .003;
          depth += delta / height;
          s += a / 20;
          tick++;
        }
        System.out.println(v + "," + a + "," + height + "," + tick + "," + depth + "," + delta);
        assert tick < 240;
      }
    }
    for (int i = 0; i <= 100; i++) assert Flow.dynamic(i / 100., .5, 1) > 0;
  }
}
