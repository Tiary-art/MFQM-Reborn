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
  static final int START = 320, PERIOD = 55, END = START + 38 * PERIOD;

  static void log(Player p, String input) {
    var c = ContactSampler.sample(p.level(), p);
    System.out.println(
        "R2 T "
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

  static final boolean LANES = Boolean.getBoolean("r2.lanes");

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
    if (!Boolean.getBoolean("r2.matrix")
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
    if (t == 1) {
      p.getInventory().clearContent();
      p.setGameMode(GameType.CREATIVE);
      p.connection.teleport(20.5, 151, 18.5, 0, 30);
      pool(p, 1);
    }
    if (t == 100) pool(p, 3);
    if (t == 200) {
      pool(p, 3);
      for (int i = -1; i <= 1; i++)
        for (int j = -1; j <= 1; j++)
          p.level()
              .setBlock(
                  center.offset(i, 0, j),
                  ModBlocks.LEGACY
                      .get("bog")
                      .get()
                      .defaultBlockState()
                      .setValue(LiquidBlock.LEVEL, 3),
                  2);
    }
    int n = (t - START) / PERIOD;
    if (t >= START && t < END && (t - START) % PERIOD == 0) {
      int id = n / 6;
      if (n % 6 == 0) {
        pool(p, id);
        if (LANES) pool(p, id, 24);
      }
      p.setGameMode(GameType.SURVIVAL);
      p.setHealth(20);
      p.setAirSupply(300);
      p.removeAllEffects();
      double y = id == 6 ? 147 : 150 + (id == 1 ? .85 : id == 3 ? 8. / 9 : 1) - depths[n % 6];
      p.connection.teleport(20.5 + (LANES && n % 2 == 0 ? 24 : 0), y, 18.5, 0, 0);
      // The previous case is not a movement from which to compute a fall budget.
      art.tiary.mfqm.state.SinkCapability.get(p).hasPrevious = false;
      p.setDeltaMovement(Vec3.ZERO);
      System.out.println("R2 RESET " + n + " " + ids[id] + " " + depths[n % 6] + " " + y);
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
      if (t < START) {
        if (t != last && t % 100 >= 20 && t % 100 <= 50 && t % 3 == 0) {
          m.hitResult = new BlockHitResult(Vec3.atCenterOf(center), Direction.UP, center, false);
          net.minecraft.client.KeyMapping.click(
              com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(66));
          last = t;
        }
        return;
      }
      int u = (t - START) % PERIOD;
      boolean run = u >= 29 && u < 40, forward = run || u >= 40 && u < 48;
      boolean jump = u >= 3 && u < 20 || u >= 20 && u < 29 && u % 3 == 0 || forward;
      if (LANES && (t - START) / PERIOD == 35 && u < 29) jump = false;
      m.options.keyJump.setDown(jump);
      m.options.keySprint.setDown(run);
      m.options.keyUp.setDown(forward);
      log(p, run ? "sprint_jump" : forward ? "forward_jump" : jump ? "jump" : "stop");
      if (t >= END) m.stop();
    }
  }
}
