package trial;

import art.tiary.mfqm.physics.ContactSampler;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

// Paired one-tick displacement assay only. Never use for proving sustained escape.
@Mod.EventBusSubscriber(modid = "r2afixture", value = Dist.CLIENT)
public class PointTrial {
  static volatile int clock;
  static int index = -1;
  static double start, depth, immersion;
  static final String[] CASES = {
    "swim",
    "swimBog",
    "deep",
    "sink",
    "sinkBog",
    "sinkMud",
    "sinkSoft",
    "sinkMorass",
    "stone",
    "stone",
    "stone",
    "stone",
    "stone",
    "stone",
    "stone",
    "stone",
    "stone",
    "stone",
    "slab",
    "both",
    "roof",
    "stop"
  };
  static final double[] DEPTH = {
    .8, .8, 1.53, .8, .8, .8, .8, .8, 0, .1, .25, .35, .50, .60, .70, .74, .75, .80, .75, .8, .8, .5
  };

  static double y(int i) {
    return 151 - ((i >= 8 && i < 18) ? DEPTH[i] * 1.8 : DEPTH[i]);
  }

  @SubscribeEvent(priority = EventPriority.HIGHEST)
  public static void tick(TickEvent.PlayerTickEvent e) {
    if (!Boolean.getBoolean("r6.point")) return;
    if (e.player instanceof ServerPlayer p) {
      if (e.phase != TickEvent.Phase.END
          || p.tickCount < 80
          || p.server.isDedicatedServer()
          || !p.server.isSingleplayerOwner(p.getGameProfile())
          || !p.server
              .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
              .normalize()
              .endsWith("TrialFour")) return;
      int t = clock++, i = t / 25;
      if (i >= CASES.length) return;
      if (t % 25 == 0) {
        WallTrial.setup(p, CASES[i]);
        p.connection.teleport(20.5, y(i), WallTrial.z(CASES[i]), 0, 0);
      }
      return;
    }
    var m = Minecraft.getInstance();
    var p = e.player;
    if (p != m.player || clock == 0) return;
    if (e.phase == TickEvent.Phase.START) {
      int i = index = (clock - 1) / 25;
      if (i >= CASES.length) {
        m.stop();
        return;
      }
      var k = CASES[i];
      m.options.keyJump.setDown(k.startsWith("swim") || k.equals("both") || k.equals("deep"));
      m.options.keyUp.setDown(i >= 8 && !k.equals("stop"));
      p.setYRot(0);
      p.setPos(20.5, y(i), WallTrial.z(k));
      p.setDeltaMovement(0, 0, 0);
      var c = ContactSampler.sample(p.level(), p);
      start = p.getY();
      depth = c.depthBlocks();
      immersion = c.immersion();
    } else if (index >= 0 && index < CASES.length) {
      System.out.println(
          "P6 "
              + index
              + " "
              + CASES[index]
              + " "
              + clock
              + " "
              + p.tickCount
              + " "
              + start
              + " "
              + depth
              + " "
              + immersion
              + " "
              + (p.getY() - start)
              + " "
              + p.getZ()
              + " "
              + p.zza
              + " "
              + p.level().getBlockState(p.blockPosition()));
    }
  }
}
