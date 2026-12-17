package trial;

import art.tiary.mfqm.physics.ContactSampler;
import art.tiary.mfqm.registry.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "r2afixture")
public class Lane {
  static volatile int t;
  static final boolean SHORT = Boolean.getBoolean("r5.short");
  static final int LEN = SHORT ? 300 : 180;

  static void log(Player p, String side, int tick) {
    var c = ContactSampler.sample(p.level(), p);
    var v = p.getDeltaMovement();
    System.out.println(
        "R5 "
            + side
            + " "
            + tick
            + " "
            + p.tickCount
            + " "
            + System.nanoTime()
            + " "
            + p.getX()
            + " "
            + p.getY()
            + " "
            + p.getZ()
            + " "
            + v.x
            + " "
            + v.y
            + " "
            + v.z
            + " "
            + c.surface()
            + " "
            + c.depthBlocks()
            + " "
            + p.horizontalCollision
            + " "
            + p.verticalCollision
            + " "
            + p.zza
            + " "
            + p.isSprinting()
            + " "
            + p.getHealth()
            + " "
            + p.getPose()
            + " "
            + p.level().getBlockState(p.blockPosition()));
  }

  @SubscribeEvent
  public static void server(TickEvent.PlayerTickEvent e) {
    if (!Boolean.getBoolean("r5.lane")
        || e.phase != TickEvent.Phase.END
        || !(e.player instanceof ServerPlayer p)
        || p.tickCount < 80
        || p.server.isDedicatedServer()
        || !p.server.isSingleplayerOwner(p.getGameProfile())
        || !p.server
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialFour")) return;
    int i = t++, u = i % LEN, n = i / LEN % (SHORT ? 2 : 6);
    if (SHORT && u == 0) {
      for (int x = -1; x <= 1; x++)
        for (int z = -1; z <= 5; z++)
          for (int h = 0; h <= 2; h++)
            p.level()
                .setBlock(new BlockPos(20 + x, 150 + h, 18 + z), Blocks.AIR.defaultBlockState(), 2);
    }
    if (u == (SHORT ? 3 : 0)) {
      p.setGameMode(GameType.SURVIVAL);
      p.removeAllEffects();
      p.setHealth(20);
      p.getInventory().clearContent();
      var s =
          ModBlocks.LEGACY
              .get(new String[] {"quicksand", "bog", "dry_quicksand"}[n / 2])
              .get()
              .defaultBlockState();
      for (int x = -2; x <= 2; x++)
        for (int z = -2; z <= 6; z++)
          for (int h = -1; h <= 3; h++)
            p.level()
                .setBlock(
                    new BlockPos(20 + x, 150 + h, 18 + z),
                    h < 0 || Math.abs(x) == 2 || z == -2 || z == 6
                        ? Blocks.OBSIDIAN.defaultBlockState()
                        : h <= n % 2 ? s : Blocks.AIR.defaultBlockState(),
                    2);
    }
    if (u == 10) p.connection.teleport(20.5, SHORT ? 150.0 : 150.01, 18.5, 0, 0);
    log(p, "S", i);
  }

  @Mod.EventBusSubscriber(modid = "r2afixture", value = Dist.CLIENT)
  public static class Controls {
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
      if (t == 0 || e.phase != TickEvent.Phase.END) return;
      var m = Minecraft.getInstance();
      if (t >= (SHORT ? 1200 : 2160)) {
        m.stop();
        return;
      }
      int i = t - 1;
      m.player.setYRot(0);
      m.options.keyUp.setDown(
          i % LEN >= (SHORT ? 60 : 30) && m.player.getZ() < (SHORT ? 18.75 : 19.5));
      log(m.player, "C", i);
    }
  }
}
