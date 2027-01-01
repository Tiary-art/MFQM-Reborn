package dev004;

import static dev004.Client.*;

import art.tiary.mfqm.physics.SinkingMedium;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

/** Only corroborated body gates. No inferred stick or air ports. */
final class Additional {
  static String id(BlockState s) {
    if (!(s.getBlock() instanceof SinkingMedium b)) return "";
    var id = b.definition(s).id();
    return Transition.accepts(id) ? id : "";
  }

  static int period(String id) {
    return switch (id) {
      case "brown_clay" -> 32;
      case "jungle_quicksand", "liquid_chocolate", "slurry" -> 16;
      default -> 0;
    };
  }

  static boolean supported(BlockState s) {
    return period(id(s)) > 0;
  }

  static void observe(LivingEntity e, BlockPos p, BlockState s, Natural.Sample old, long time) {
    var id = id(s);
    int rate = period(id);
    if (rate == 0
        || old == null
        || !s.getFluidState().isEmpty() && !s.getFluidState().isSource()
        || e.getY() >= p.getY() + ((SinkingMedium) s.getBlock()).surfaceHeight(s, world, p)) return;
    var d = e.position().subtract(old.feet());
    if (d.lengthSqr() > 64) return;
    boolean jungle = id.equals("jungle_quicksand");
    if (jungle || id.equals("brown_clay") || id.equals("slurry")) {
      var prev = BlockPos.containing(old.feet());
      boolean wasInside = world.hasChunkAt(prev) && id(world.getBlockState(prev)).equals(id);
      boolean splash = !wasInside && Math.min(old.vy(), d.y) < -.1;
      boolean player = e instanceof Player;
      boolean jump = d.y > .2;
      boolean moving =
          Math.abs(d.x) > .0015
              || Math.abs(d.z) > .0015
              || Math.abs(net.minecraft.util.Mth.wrapDegrees(e.getYRot() - old.yaw()))
                  > (player ? 10 : 0);
      long interval = (long) Math.max(16, 32 / (1 + 10 * d.horizontalDistance()));
      if (time % 128 == 0 || moving && time % interval == 0 || jump && time % 8 == 0 || splash) {
        boolean entryGate = !id.equals("slurry") || old.feet().y + 1.62f - p.getY() - 1 > 1.5;
        if (splash && entryGate && player && rng.nextInt(2) == 0) Natural.body("entry", e, p, 3);
        if (!splash && moving && rng.nextInt(5) == 0) Natural.body("move", e, p, 1);
        if (jump && player && rng.nextInt(2) == 0) Natural.body("jump", e, p, 3);
      }
    }
    if (time % rate == 0 && rng.nextInt(jungle || id.equals("liquid_chocolate") ? 5 : 10) == 0)
      Natural.body("idle", e, p, 1);
  }
}
