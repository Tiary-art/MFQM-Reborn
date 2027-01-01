package dev007;

import java.util.BitSet;

record Grid(int width, int height, BitSet opaque) {
  int dim(float du, float dv) {
    return Math.round(Math.max(Math.abs(du) * width, Math.abs(dv) * height));
  }

  int index(int x, int y) {
    return x < 0 || x >= width || y < 0 || y >= height ? -1 : y * width + x;
  }

  boolean visible(int x, int y) {
    int i = index(x, y);
    return i >= 0 && opaque.get(i);
  }

  static long key(int face, int x, int y) {
    return ((long) face << 32) | ((long) y << 16) | x;
  }
}
