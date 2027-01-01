package dev002;

import static java.lang.Math.*;

import dev001.Original;
import java.util.*;

public record Reference(double x, double y, double correction) {
  public static final List<String> IDS =
      List.of("quicksand", "soft_quicksand", "mud", "bog", "morass");

  // Dedicated D depth.csv pig fixture only, no equipment, single cell, time=1, Z=0.
  public static Optional<Reference> pig(String id, int meta, double inset, double x, double v) {
    if (meta != 0 || inset != .12 || x != .09 || v != -.32) return Optional.empty();
    double k = Original.k(0, 1 - inset, false, id.equals("soft_quicksand") ? .2 : 0);
    return Optional.ofNullable(
        switch (id) {
          case "quicksand" -> new Reference(0, Original.pig("MFQM:Quicksand", k, v, x, 1), 0);
          case "mud" -> new Reference(x * .71, Original.pig("MFQM:Mud", k, v, x, 1), 0);
          case "soft_quicksand" ->
              new Reference(
                  x * .71,
                  Original.gate(v, 2)
                      + .0735
                          / max(((1 + x * 2) * 2 - 1) * (max(k - .5, .75) * 1.6), 1)
                          / pow(max(k / 1.25, 1), 2),
                  Original.softPosition(0, x, k) - x);
          case "bog" -> new Reference(x * .25, Original.gate(v, 5), 0);
          case "morass" -> new Reference(x * .5, v / 1.25 / 1.01 + min(1.45 - k, .0855), 0);
          default -> null;
        });
  }
}
