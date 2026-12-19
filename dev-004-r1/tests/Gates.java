import dev004.Reference;

public class Gates {
  public static void main(String[] args) {
    String[] ids = {"quicksand", "soft_quicksand", "mud", "bog", "morass"};
    double[] horizontal = {0, .71, .71, .25, .5};
    double[] falling = {-.16, -.16, -.032, -.064, -.32 / 1.25 / 1.01};
    for (int i = 0; i < 5; i++) {
      var r = Reference.entry(ids[i], 150, 152.5, 0, .09, -.32, -.08);
      if (r.y() != falling[i]
          || r.k() != (i == 1 ? 1.3 : 1.5)
          || r.x() != .09 * horizontal[i]
          || r.z() != -.08 * horizontal[i]) throw new AssertionError(r);
      System.out.println(ids[i] + " " + r);
      if (Reference.entry(ids[i], 150, 152, 0, 0, Math.nextUp(-.1), 0).y() != 0)
        throw new AssertionError();
      try {
        Reference.entry(ids[i], 150, 152, 1, 0, 0, 0);
        throw new AssertionError();
      } catch (IllegalArgumentException expected) {
      }
    }
    if (Reference.entry("morass", 0, 1, 0, 0, -.1, 0).y() != -.1 / 1.01) throw new AssertionError();
    System.out.println("PASS velocity gates only");
  }
}
