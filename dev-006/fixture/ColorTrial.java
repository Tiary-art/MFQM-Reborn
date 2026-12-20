package trial;

import art.tiary.mfqm.registry.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "r2afixture")
public class ColorTrial {
  static volatile int clock;
  static final int N = 95;

  @SubscribeEvent
  public static void sample(TickEvent.PlayerTickEvent e) {
    if (!Boolean.getBoolean("colorTrial")
        || e.phase != TickEvent.Phase.END
        || !(e.player instanceof ServerPlayer p)
        || p.tickCount < 90
        || p.server.isDedicatedServer()
        || !p.server.isSingleplayerOwner(p.getGameProfile())
        || !p.server
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialFour")) return;
    int t = clock++, i = t / N % 8, u = t % N;
    if (t >= 32 * N) return;
    String color =
        new String[] {
              "quicksand",
              "white_sinking_concrete",
              "red_sinking_concrete",
              "black_sinking_concrete"
            }
            [t / (8 * N)];
    var f = p.getFoodData();
    if (u == 0) {
      p.server.getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false, p.server);
      p.setGameMode(i == 7 ? GameType.CREATIVE : GameType.SURVIVAL);
      p.removeAllEffects();
      p.getInventory().clearContent();
      p.setHealth(20);
      f.setFoodLevel(20);
      f.setSaturation(5);
      f.setExhaustion(0);
      for (int x = 19; x <= 21; x++)
        for (int z = 15; z < (i == 0 ? 74 : 28); z++)
          for (int y = 148; y <= 153; y++) {
            var block =
                y == 148 || i == 4 && z == 19 && y <= 150 || i == 0 && y <= 150
                    ? Blocks.STONE
                    : y <= 150 ? ModBlocks.LEGACY.get(color).get() : Blocks.AIR;
            p.level().setBlock(new BlockPos(x, y, z), block.defaultBlockState(), 2);
          }
    }
    if (u == 8) {
      p.connection.teleport(20.5, i == 0 ? 151 : 150.04, i == 4 ? 18.69999998 : 18.5, 0, 0);
      p.setDeltaMovement(0, 0, 0);
    }
    if (i == 6) {
      f.setFoodLevel(new int[] {7, 6, 5, 6, 7}[u / 19]);
      f.setSaturation(u < 50 ? 0 : 3);
    }
    System.out.println(
        "F1 "
            + color
            + " "
            + i
            + " "
            + u
            + " "
            + p.tickCount
            + " "
            + f.getFoodLevel()
            + " "
            + f.getExhaustionLevel()
            + " "
            + p.getZ()
            + " "
            + p.getY()
            + " "
            + p.isSprinting());
  }

  @Mod.EventBusSubscriber(modid = "r2afixture", value = Dist.CLIENT)
  public static class Keys {
    @SubscribeEvent
    public static void key(TickEvent.ClientTickEvent e) {
      if (clock == 0 || e.phase != TickEvent.Phase.END) return;
      var m = Minecraft.getInstance();
      int i = clock / N % 8;
      if (clock >= 32 * N) {
        m.stop();
        return;
      }
      if (m.player == null) return;
      m.player.setYRot(0);
      boolean go = clock % N >= 22;
      m.options.keyUp.setDown(go && i != 1 && i != 3);
      m.options.keySprint.setDown(go && i == 0);
      m.options.keyJump.setDown(go && (i == 3 || i == 5 || i == 6));
    }
  }
}
