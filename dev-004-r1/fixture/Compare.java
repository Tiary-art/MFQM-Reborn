package trial;

import art.tiary.mfqm.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "r2afixture")
public class Compare {
  static volatile int n;
  static volatile String input = "none";
  static final BlockPos center = new BlockPos(20, 150, 18);
  static final String[] ids = {"quicksand", "soft_quicksand", "mud", "morass", "bog"};

  static void sample(Player p) {
    System.out.println(
        "R1 T "
            + (p.level().isClientSide ? "client" : "server")
            + " "
            + n
            + " "
            + p.tickCount
            + " "
            + p.getX()
            + " "
            + p.getY()
            + " "
            + p.getZ()
            + " "
            + p.getDeltaMovement().y
            + " "
            + p.getBoundingBox().minY
            + " "
            + input
            + " "
            + p.level().getBlockState(center)
            + " "
            + p.onGround()
            + " "
            + p.verticalCollision
            + " "
            + p.horizontalCollision);
  }

  @SubscribeEvent
  public static void server(TickEvent.LevelTickEvent e) {
    if (!Boolean.getBoolean("r1.matrix")
        || e.phase != TickEvent.Phase.END
        || e.level.isClientSide
        || e.level.dimension() != Level.OVERWORLD
        || e.level.players().isEmpty()) return;
    var p = (ServerPlayer) e.level.players().get(0);
    if (p.server.isDedicatedServer()
        || !p.server.isSingleplayerOwner(p.getGameProfile())
        || !p.server
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialFour")) return;
    n++;
    if (n == 1) {
      p.removeAllEffects();
      p.getInventory().clearContent();
      p.setGameMode(GameType.SURVIVAL);
    }
    int trial = (n - 65) / 100;
    if (n >= 65 && trial < 15 && (n - 65) % 100 == 0) {
      int layers = new int[] {1, 3, 6}[trial / 5];
      var block = ModBlocks.LEGACY.get(ids[trial % 5]).get();
      for (int i = -4; i <= 4; i++)
        for (int j = -4; j <= 4; j++)
          for (int y = -6; y <= 5; y++) {
            var target =
                y > 0
                    ? Blocks.AIR
                    : y <= -layers || Math.abs(i) == 4 || Math.abs(j) == 4 ? Blocks.STONE : block;
            e.level.setBlock(center.offset(i, y, j), target.defaultBlockState(), 2);
          }
      p.connection.teleport(20.5, 154, 18.5, 0, 0);
      p.setHealth(20);
    }
    sample(p);
  }

  @Mod.EventBusSubscriber(modid = "r2afixture", value = Dist.CLIENT)
  public static class Controls {
    @SubscribeEvent
    public static void client(TickEvent.ClientTickEvent e) {
      if (n < 1 || e.phase != TickEvent.Phase.END) return;
      var mc = net.minecraft.client.Minecraft.getInstance();
      if (mc.player == null) return;
      int u = (n - 65) % 100;
      input =
          u >= 35 && u < 50
              ? "forward"
              : u >= 50 && u < 75
                  ? "jump"
                  : u >= 75 && u < 85 ? "sneak" : u == 88 || u == 94 ? "jump" : "stop";
      mc.options.keyJump.setDown(input.equals("jump"));
      mc.options.keyUp.setDown(input.equals("forward"));
      mc.options.keyShift.setDown(input.equals("sneak"));
      sample(mc.player);
      if (n >= 1580) mc.stop();
    }
  }
}
