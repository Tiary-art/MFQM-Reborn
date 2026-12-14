package dev003;

public final class Prototype {
  public static double drag(String id, double depth) {
    double f =
        switch (id) {
          case "quicksand" -> .32;
          case "soft_quicksand" -> .42;
          case "mud" -> .29;
          case "bog" -> .25;
          case "morass" -> .5;
          default -> throw new IllegalArgumentException();
        };
    return f / Math.pow(1 + Math.max(depth, 0), 2);
  }
}
