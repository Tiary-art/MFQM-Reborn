package art.tiary.mfqm.coating;

import art.tiary.mfqm.physics.MudBlock;
import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** 0 clean; 1..1536 = material slot zero (mud), face ordinal and two 4-bit material coordinates. */
public final class MudContact {
  public static final int SIZE = 64 * 64;
  public static final int NO_CONTACT = -1;
  public static final int MUD = 1, WATER = 2;

  public record Cell(int kind, double height) {
    public int at(Vec3 point, BlockPos pos) {
      double x = point.x - pos.getX(), y = point.y - pos.getY(), z = point.z - pos.getZ();
      if (y < 0 || y >= height || x < 0 || x >= 1 || z < 0 || z >= 1) return NO_CONTACT;
      if (kind == WATER) return 0;
      double[] distances = {y, height - y, z, 1 - z, x, 1 - x};
      int face = 1;
      for (int i = 0; i < 6; i++) if (distances[i] < distances[face]) face = i;
      double u =
          switch (face) {
            case 2 -> 1 - x;
            case 4 -> z;
            case 5 -> 1 - z;
            default -> x;
          };
      double v =
          switch (face) {
            case 0 -> 1 - z;
            case 1 -> z;
            default -> 1 - y;
          };
      return 1 + face * 256 + bin(v) * 16 + bin(u);
    }
  }

  // Vanilla's box UV net has two horizontal strips. The arm width differs on slim skins.
  private static final int[][] NETS = {
    {0, 0, 8, 8, 8}, {32, 0, 8, 8, 8}, {16, 16, 8, 12, 4}, {16, 32, 8, 12, 4},
    {40, 16, 4, 12, 4}, {40, 32, 4, 12, 4}, {32, 48, 4, 12, 4}, {48, 48, 4, 12, 4},
    {0, 16, 4, 12, 4}, {0, 32, 4, 12, 4}, {16, 48, 4, 12, 4}, {0, 48, 4, 12, 4}
  };

  public static boolean validUV(int index, boolean slim) {
    if (index < 0 || index >= SIZE) return false;
    for (int i = 0; i < NETS.length; i++) {
      int[] net = NETS[i];
      int x = index % 64 - net[0], y = index / 64 - net[1];
      int w = slim && i >= 4 && i <= 7 ? 3 : net[2], h = net[3], d = net[4];
      if (y >= 0 && y < d && x >= d && x < d + 2 * w) return true;
      if (y >= d && y < d + h && x >= 0 && x < 2 * (d + w)) return true;
    }
    return false;
  }

  private static int bin(double a) {
    return Math.min(15, (int) (a * 16));
  }

  public static Cell cell(Level level, BlockPos pos) {
    if (!level.hasChunkAt(pos)) return null;
    var state = level.getBlockState(pos);
    if (state.getBlock() instanceof MudBlock mud)
      return new Cell(MUD, mud.surfaceHeight(state, level, pos));
    var fluid = state.getFluidState();
    return state.is(Blocks.WATER) ? new Cell(WATER, fluid.getHeight(level, pos)) : null;
  }

  private MudContact() {}
}
