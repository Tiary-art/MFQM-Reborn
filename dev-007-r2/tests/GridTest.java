package dev007;

import java.util.*;

public class GridTest {
  public static void main(String[] args) {
    for (int[] pair :
        new int[][] {
          {128, 128}, {64, 64}, {256, 256}, {144, 144}, {256, 128}, {128, 64}, {224, 224},
          {128, 123}
        }) {
      int w = pair[0], h = pair[1];
      Grid g = new Grid(w, h, new BitSet());
      g.opaque().set(w * h - 1);
      assert g.visible(w - 1, h - 1)
          && !g.visible(w, h - 1)
          && !g.visible(-1, h)
          && !g.visible(w - 2, h - 1);
      assert g.dim(-1, 0) == w && g.dim(0, -1) == h;
      HashSet<Long> keys = new HashSet<>();
      for (int f = 0; f < 2; f++)
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) assert keys.add(Grid.key(f, x, y));
    }
    assert Grid.key(0, 0, 256) != Grid.key(1, 0, 0);
    System.out.println(
        "PASS 8 sizes, transparent edges, negative/out-of-range, mirrored faces, row 256");
  }
}
