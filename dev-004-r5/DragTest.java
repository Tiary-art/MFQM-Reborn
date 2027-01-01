package dev004;

public class DragTest {
  public static void main(String[] args) {
    for (String s : new String[] {"-1", "0", "NaN", "Infinity", "bog", "1.1"})
      assert Drag.read(s) == 1;
    for (String m : new String[] {"r4", "reference", "temporary", "invalid"})
      for (String id :
          new String[] {
            "quicksand", "bog", "dry_quicksand", "water", "-", "mud", "soft_quicksand", "morass"
          })
        assert Drag.factor(m, id, .2) == (m.equals("temporary") && id.equals("quicksand") ? .2 : 1);
    assert Drag.scale(0, 1, .2) == .2;
    assert Math.abs(Drag.scale(1, 1, .2) * .98f * Math.sqrt(2) - .2) < 1e-8;
    assert Drag.scale(0, .3f, .2) == .2;
    var limit = new Limit(.025, 2);
    for (double depth : new double[] {1.5, 1.501, 2}) {
      assert limit.cap(depth) == 0;
      for (double y : new double[] {-.09, -.02, 0, .04}) assert limit.step(y, depth) == y;
    }
    assert limit.step(0, .75) > limit.step(0, 1.25);
    System.out.println("PASS offline R2 swim cap, deep cutoff and retained external Y");
    System.out.println("PASS input scope, invalid ratios, diagonal and crouch");
  }
}
