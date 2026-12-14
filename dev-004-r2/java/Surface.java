package dev004;

import art.tiary.mfqm.physics.SinkingMedium;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

final class Surface {
  static double height(Level level, BlockPos at, BlockState state, double u, double v) {
    if (!level.hasChunkAt(at)
        || !level.getBlockState(at).equals(state)
        || !level.getBlockState(at.above()).isAir()
        || !(state.getBlock() instanceof SinkingMedium medium)
        || u < 0
        || u >= 1
        || v < 0
        || v >= 1) return Double.NaN;
    var fluid = state.getFluidState();
    if (fluid.isEmpty()) return at.getY() + medium.surfaceHeight(state, level, at);
    Fluid f = fluid.getType();
    double nw = corner(level, at, f, -1, -1),
        ne = corner(level, at, f, 1, -1),
        sw = corner(level, at, f, -1, 1),
        se = corner(level, at, f, 1, 1);
    // LiquidBlockRenderer top quad NW, SW, SE, NE. Interpolate either side of NW-SE.
    return at.getY()
        - .001
        + (u > v ? nw * (1 - u) + ne * (u - v) + se * v : nw * (1 - v) + sw * (v - u) + se * u);
  }

  static double sample(Level l, BlockPos p, Fluid f) {
    if (!l.hasChunkAt(p)) return Double.NaN;
    var s = l.getBlockState(p);
    if (!f.isSame(s.getFluidState().getType())) return s.isSolid() ? -1 : 0;
    return s.getFluidState().getHeight(l, p);
  }

  static double corner(Level l, BlockPos p, Fluid f, int x, int z) {
    double h = sample(l, p, f),
        a = sample(l, p.offset(x, 0, 0), f),
        b = sample(l, p.offset(0, 0, z), f);
    double diag = (a > 0 || b > 0) ? sample(l, p.offset(x, 0, z), f) : -1;
    double sum = 0, weight = 0;
    for (double y : new double[] {h, a, b, diag}) {
      if (y >= 1) return 1;
      if (y < 0) continue;
      double w = y >= .8f ? 10 : 1;
      sum += y * w;
      weight += w;
    }
    return sum / weight;
  }
}
