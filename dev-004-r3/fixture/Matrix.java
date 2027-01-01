package trial;

import art.tiary.mfqm.physics.ContactSampler;
import art.tiary.mfqm.registry.ModBlocks;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "r2afixture")
public class Matrix {
  static volatile int t;
  static final BlockPos center = new BlockPos(20, 150, 18);
  static final String[] ids = {
    "quicksand", "soft_quicksand", "mud", "bog", "morass", "water", "air"
  };
  static final double[] depths = {.5, .75, 1, 1.25, 1.5, 2};
  static final int START = 40, PERIOD = 68, END = START + 13 * PERIOD + 430;

  static void log(Player p, String input) {
    var c = ContactSampler.sample(p.level(), p);
    System.out.println(
        "R3 T "
            + (p.level().isClientSide ? "C" : "S")
            + " "
            + t
            + " "
            + p.tickCount
            + " "
            + input
            + " "
            + p.getX()
            + " "
            + p.getY()
            + " "
            + p.getZ()
            + " "
            + p.getDeltaMovement().y
            + " "
            + c.depthBlocks()
            + " "
            + (c.definition() == null ? "none" : c.definition().id())
            + " "
            + p.isSprinting()
            + " "
            + p.isSwimming()
            + " "
            + p.getPose()
            + " "
            + p.verticalCollision
            + " "
            + p.isInWater());
  }

  static final boolean WALK = Boolean.getBoolean("r3.walk");

  static void pool(ServerPlayer p, int id) {
    pool(p, id, 0);
  }

  static void pool(ServerPlayer p, int id, int lane) {
    var state =
        id == 5
            ? Blocks.WATER.defaultBlockState()
            : id == 6
                ? Blocks.AIR.defaultBlockState()
                : ModBlocks.LEGACY.get(ids[id]).get().defaultBlockState();
    for (int x = -4; x <= 4; x++)
      for (int z = -4; z <= 4; z++)
        for (int y = -4; y <= 4; y++) {
          var s =
              y > 0
                  ? Blocks.AIR.defaultBlockState()
                  : y == -4 || Math.abs(x) == 4 || Math.abs(z) == 4
                      ? Blocks.STONE.defaultBlockState()
                      : state;
          p.level().setBlock(center.offset(x + lane, y, z), s, 2);
        }
  }

  @SubscribeEvent
  public static void server(TickEvent.PlayerTickEvent e) {
    if (!Boolean.getBoolean("r3.matrix")
        || e.phase != TickEvent.Phase.END
        || !(e.player instanceof ServerPlayer p)
        || p.server.isDedicatedServer()
        || !p.server.isSingleplayerOwner(p.getGameProfile())
        || !p.server
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialFour")
        || p.tickCount < 80) return;
    t++;
    if (WALK) {
      if (t >= 40 && (t - 40) % 100 == 0 && t < 640) {
        int i = (t - 40) / 100, lane = i % 2 * 24;
        pool(p, new int[] {0, 2, 3}[i % 3], lane);
        for (int j = -3; j < 4; j++) {
          p.level().setBlock(center.offset(lane + j, 0, -3), Blocks.STONE.defaultBlockState(), 2);
          p.level().setBlock(center.offset(lane + j, 0, -2), Blocks.STONE.defaultBlockState(), 2);
        }
        p.setGameMode(GameType.SURVIVAL);
        p.connection.teleport(20.5 + lane, 151, 16.4, 0, 30);
        art.tiary.mfqm.state.SinkCapability.get(p).hasPrevious = false;
        p.setDeltaMovement(Vec3.ZERO);
        System.out.println("R3 WALK " + i);
      }
      log(p, "server");
      return;
    }
    int n = (t - START) / PERIOD;
    if (t >= START && n <= 13 && (t - START) % PERIOD == 0) {
      int id = new int[] {0, 3, 2, 0, 3, 2, 0, 3, 2, 0, 3, 2, 0, 0}[n];
      int lane = n % 2 * 24;
      pool(p, id, lane);
      p.setGameMode(GameType.SURVIVAL);
      p.setHealth(20);
      p.setAirSupply(300);
      p.removeAllEffects();
      double y = n == 13 ? 148.05 : n == 12 ? 151.02 : 155;
      p.connection.teleport(20.5 + lane, y, 18.5, 0, 40);
      art.tiary.mfqm.state.SinkCapability.get(p).hasPrevious = false;
      p.setDeltaMovement(Vec3.ZERO);
      if (n < 6)
        for (int j = 0; j < 3; j++) {
          var pig = net.minecraft.world.entity.EntityType.PIG.create(p.level());
          pig.moveTo(19.5 + j + lane, 154, 17.2, 0, 0);
          p.level().addFreshEntity(pig);
        }
      System.out.println("R3 RESET " + n + " " + ids[id] + " " + y);
    }
    log(p, "server");
  }

  @Mod.EventBusSubscriber(modid = "r2afixture", value = Dist.CLIENT)
  public static class Keys {
    static int last;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void tick(TickEvent.ClientTickEvent e) {
      if (t < 1 || e.phase != TickEvent.Phase.END) return;
      var m = net.minecraft.client.Minecraft.getInstance();
      var p = m.player;
      if (p == null) return;
      if (WALK) {
        int phase = (t - 40) % 100;
        boolean walk = phase >= 10 && phase < 46, jump = phase >= 32 && phase < 86;
        m.options.keyUp.setDown(walk);
        m.options.keyJump.setDown(jump);
        m.options.keyShift.setDown(phase >= 46 && phase < 59);
        log(p, "walk=" + walk + ",jump=" + jump + ",sneak=" + m.options.keyShift.isDown());
        if (t >= 640) m.stop();
        return;
      }
      int u = (t - START) % PERIOD;
      boolean active = t < START + 13 * PERIOD;
      boolean jump = active && u >= 35 && u < 55, forward = active && u >= 16 && u < 43;
      m.options.keyUp.setDown(forward);
      m.options.keyJump.setDown(jump);
      log(p, forward ? "forward" + (jump ? "jump" : "") : jump ? "jump" : "idle");
      if (t >= END) m.stop();
    }
  }
}
