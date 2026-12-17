package trial;

import art.tiary.mfqm.physics.ContactSampler;
import art.tiary.mfqm.registry.ModBlocks;
import art.tiary.mfqm.state.SinkCapability;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "r2afixture")
public class WallTrial {
  static volatile int count;
  static final int N = 36;
  static String[] ids = {
    "sink",
    "swim",
    "stone",
    "sand",
    "grass",
    "obsidian",
    "slab",
    "stairs",
    "corner",
    "roof",
    "away",
    "side",
    "stop",
    "both",
    "water",
    "air",
    "bog",
    "soft_quicksand",
    "mud",
    "morass",
    "sinkBog",
    "swimBog",
    "sinkMud",
    "sinkSoft",
    "sinkMorass",
    "deep",
    "escape"
  };

  static String id(int t) {
    return ids[Math.min(ids.length - 1, t / N)];
  }

  static double depth(String k) {
    if (k.equals("deep")) return 1.53;
    if (k.equals("air")) return 0;
    if (k.equals("slab") || k.equals("stairs")) return .75;
    if (k.startsWith("swim") || k.startsWith("sink") || k.equals("both")) return .8;
    return .5;
  }

  static boolean open(String k) {
    return k.startsWith("sink") || k.startsWith("swim") || k.equals("deep");
  }

  static double y(String k) {
    return 151 - depth(k) - (k.equals("roof") ? .3 : 0);
  }

  static double z(String k) {
    return open(k) ? 18.4 : 18.69999998;
  }

  static double x(String k) {
    return k.equals("corner") ? 20.69999998 : 20.5;
  }

  static void setup(ServerPlayer p, String k) {
    p.setGameMode(GameType.SURVIVAL);
    p.setHealth(20);
    p.removeAllEffects();
    p.getInventory().clearContent();
    var mat =
        switch (k) {
          case "sinkBog", "swimBog", "bog" -> "bog";
          case "sinkMud", "mud" -> "mud";
          case "sinkSoft", "soft_quicksand" -> "soft_quicksand";
          case "sinkMorass", "morass" -> "morass";
          default -> "quicksand";
        };
    var medium =
        k.equals("air")
            ? Blocks.AIR.defaultBlockState()
            : k.equals("water")
                ? Blocks.WATER.defaultBlockState()
                : ModBlocks.LEGACY.get(mat).get().defaultBlockState();
    var wall =
        switch (k) {
          case "sand" -> Blocks.SAND;
          case "grass" -> Blocks.GRASS_BLOCK;
          case "obsidian" -> Blocks.OBSIDIAN;
          case "slab" -> Blocks.STONE_SLAB;
          case "stairs" -> Blocks.STONE_STAIRS;
          default -> Blocks.STONE;
        };
    for (int a = -2; a <= 2; a++)
      for (int b = -2; b <= 3; b++)
        for (int h = -3; h <= 4; h++) {
          var s =
              h == -3 || Math.abs(a) == 2 || b == -2 || b == 3
                  ? Blocks.OBSIDIAN.defaultBlockState()
                  : h > 0
                      ? k.equals("roof") && h == 2
                          ? Blocks.STONE.defaultBlockState()
                          : Blocks.AIR.defaultBlockState()
                      : !open(k) && (b >= 1 || k.equals("corner") && a >= 1)
                          ? (h == 0 ? wall : Blocks.STONE).defaultBlockState()
                          : medium;
          p.level().setBlock(new BlockPos(20 + a, 150 + h, 18 + b), s, 2);
        }
  }

  static void log(Player p, String side, int t) {
    var c = ContactSampler.sample(p.level(), p);
    System.out.println(
        "W6 "
            + side
            + " "
            + t
            + " "
            + id(t)
            + " "
            + p.tickCount
            + " "
            + p.getX()
            + " "
            + p.getY()
            + " "
            + p.getZ()
            + " "
            + c.depthBlocks()
            + " "
            + c.immersion()
            + " "
            + p.getDeltaMovement().y
            + " "
            + p.horizontalCollision
            + " "
            + p.verticalCollision
            + " "
            + p.isSprinting()
            + " "
            + p.zza
            + " "
            + p.xxa
            + " "
            + p.level().getBlockState(p.blockPosition()));
  }

  @SubscribeEvent
  public static void server(TickEvent.PlayerTickEvent e) {
    if (!Boolean.getBoolean("r6.wall")
        || e.phase != TickEvent.Phase.END
        || !(e.player instanceof ServerPlayer p)
        || p.tickCount < 80
        || p.server.isDedicatedServer()
        || !p.server.isSingleplayerOwner(p.getGameProfile())
        || !p.server
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialFour")) return;
    int t = count++;
    String k = id(t);
    if (t % N == 0 && t / N < ids.length) setup(p, k);
    if (t % N < 16 && t / N < ids.length) {
      p.connection.teleport(x(k), y(k), z(k), 0, 0);
      p.setDeltaMovement(Vec3.ZERO);
      SinkCapability.get(p).hasPrevious = false;
    }
    log(p, "S", t);
  }

  @Mod.EventBusSubscriber(modid = "r2afixture", value = Dist.CLIENT)
  public static class WallKeys {
    static int last = -1;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
      if (count == 0 || e.phase != TickEvent.Phase.END) return;
      var m = Minecraft.getInstance();
      if (last == m.player.tickCount) return;
      last = m.player.tickCount;
      int t = count - 1;
      if (t >= N * ids.length + 150) {
        m.stop();
        return;
      }
      var k = id(t);
      boolean play = t % N >= 13 || t / N >= ids.length;
      if (t % N < 16 && t / N < ids.length) {
        m.player.setPos(x(k), y(k), z(k));
        m.player.setDeltaMovement(Vec3.ZERO);
      }
      m.player.setYRot(0);
      m.options.keyUp.setDown(
          play && !open(k) && !k.equals("away") && !k.equals("side") && !k.equals("stop"));
      m.options.keyRight.setDown(play && k.equals("side"));
      m.options.keyLeft.setDown(play && k.equals("corner"));
      m.options.keyDown.setDown(play && k.equals("away"));
      m.options.keyJump.setDown(
          play && (k.startsWith("swim") || k.equals("both") || k.equals("deep")));
      log(m.player, "C", t);
      if (t % N == 24)
        System.out.println(
            "W6 PROBE "
                + k
                + " "
                + m.player.level().getBlockState(new BlockPos(20, 150, 19))
                + " "
                + m.player.isInWater());
    }
  }
}
