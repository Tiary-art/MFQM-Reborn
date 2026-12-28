package art.tiary.mfqm.coating;

import art.tiary.mfqm.physics.SinkingMedium;
import net.minecraft.core.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Occupied material volume and world-projected first-contact sample. */
public final class MudContact {
  // Clean and depth-zero mud share the high bits, but only clean has no sample.
  public static boolean sameCoating(int a, int b) {
    return (a == 0) == (b == 0) && (a >>> 11) == (b >>> 11);
  }

  public static final int SIZE = 64 * 64;
  public static final int NO_CONTACT = -1;
  public static final int MUD = 1, WATER = 2;

  public record Cell(int kind, double height, int stateKey, double floor) {
    public Cell(int kind, double height, int stateKey) {
      this(kind, height, stateKey, 0);
    }

    public Cell(int kind, double height) {
      this(kind, height, 0);
    }

    /**
     * Positive legacy coverage level requires eyeY-blockY < 2.4. Preserve the accepted mud P0
     * contact rule.
     */
    public boolean permits(double eyeY, BlockPos pos) {
      if (kind == WATER) return true;
      var spec = CoatingPalette.spec(stateKey);
      return spec.slot() == 0 || spec.fallback() || eyeY - pos.getY() < 2.4;
    }

    public int at(Vec3 point, BlockPos pos) {
      double x = point.x - pos.getX(), y = point.y - pos.getY(), z = point.z - pos.getZ();
      if (y < floor || y >= height || x < 0 || x >= 1 || z < 0 || z >= 1) return NO_CONTACT;
      if (kind == WATER) return 0;
      double[] distances = {y - floor, height - y, z, 1 - z, x, 1 - x};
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
      return (stateKey << 11) | (1 + face * 256 + bin(v) * 16 + bin(u));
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
    // The modern moss represents metadata 0: its body hangs 0.8 blocks below its anchor.
    // An actual material or structure in that lower cell takes precedence.
    if (state.isAir()) {
      var anchor = level.getBlockState(pos.above());
      if (anchor.is(art.tiary.mfqm.registry.ModBlocks.LEGACY.get("tangle_root_moss").get())
          && art.tiary.mfqm.physics.SinkConfig.includeUnconfirmed())
        return new Cell(MUD, 1, CoatingPalette.forState(anchor).key(anchor), .2);
      return null;
    }
    if (state.getBlock() instanceof SinkingMedium medium) {
      var spec = CoatingPalette.forState(state);
      if (spec == null
          || (spec.fallback() && !art.tiary.mfqm.physics.SinkConfig.includeUnconfirmed()))
        return null;
      if (spec.id().getPath().equals("tangle_root_moss")) return null;
      double height;
      if (spec.fluid()) height = state.getFluidState().getHeight(level, pos);
      else if (spec.id().getPath().equals("dense_webbing"))
        height = level.getBlockState(pos.above()).is(state.getBlock()) ? 1 : .8;
      else if (spec.id().getPath().equals("soft_quicksand")
          || spec.id().getPath().equals("quicksand")
          || spec.id().getPath().equals("mud")) height = medium.surfaceHeight(state, level, pos);
      else height = spec.catalogHeight();
      return new Cell(MUD, height, spec.key(state));
    }
    var fluid = state.getFluidState();
    return state.is(Blocks.WATER) ? new Cell(WATER, fluid.getHeight(level, pos)) : null;
  }

  private MudContact() {}
}
