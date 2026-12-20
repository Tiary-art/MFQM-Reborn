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
public class Walk {
  static volatile int clock;
  static final int N = Integer.getInteger("walk.length", 175);
  static final String[] ids =
      System.getProperty("walk.ids", "quicksand,soft_quicksand,mud,bog,morass,sinky_liquid")
          .split(",");

  static void log(Player p, String side, int t) {
    var c = ContactSampler.sample(p.level(), p);
    var d = p.getDeltaMovement();
    System.out.println(
        "W5 "
            + side
            + " "
            + t
            + " "
            + p.tickCount
            + " "
            + ids[t / N]
            + " "
            + p.getZ()
            + " "
            + p.getY()
            + " "
            + d.z
            + " "
            + d.y
            + " "
            + c.surface()
            + " "
            + c.depthBlocks()
            + " "
            + c.immersion()
            + " "
            + c.cells()
            + " "
            + p.zza
            + " "
            + p.getSpeed()
            + " "
            + p.onGround()
            + " "
            + p.horizontalCollision
            + " "
            + (c.definition() == null ? "-" : c.definition().id())
            + " "
            + p.getX()
            + " "
            + d.x
            + " "
            + p.getAirSupply()
            + " "
            + p.isSprinting());
  }

  @SubscribeEvent
  public static void tick(TickEvent.PlayerTickEvent e) {
    if (!Boolean.getBoolean("walk")
        || e.phase != TickEvent.Phase.END
        || !(e.player instanceof ServerPlayer p)
        || p.tickCount < 90
        || p.server.isDedicatedServer()
        || !p.server.isSingleplayerOwner(p.getGameProfile())
        || !p.server
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialFour")) return;
    int t = clock++, i = t / N, u = t % N;
    if (i >= ids.length) return;
    if (u == 0) {
      p.setGameMode(GameType.SURVIVAL);
      p.removeAllEffects();
      p.getInventory().clearContent();
      p.setHealth(20);
      p.getFoodData().setFoodLevel(20);
      for (int x = 18; x <= 22; x++)
        for (int z = 14; z <= 45; z++)
          for (int y = 148; y <= 153; y++) {
            String id = Boolean.getBoolean("walk.mix") && z >= 25 ? "mud" : ids[i];
            var b =
                y == 148 || z < 20 && y <= 150 || x == 18 || x == 22 || z == 45
                    ? Blocks.OBSIDIAN
                    : y <= 150 ? ModBlocks.LEGACY.get(id).get() : Blocks.AIR;
            p.level().setBlock(new BlockPos(x, y, z), b.defaultBlockState(), 2);
          }
    }
    if (u == 8) {
      p.connection.teleport(20.5, 151, 16.5, 0, 0);
      p.setDeltaMovement(0, 0, 0);
    }
    log(p, "S", t);
  }

  @Mod.EventBusSubscriber(modid = "r2afixture", value = Dist.CLIENT)
  public static class Keys {
    static int last = -1;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
      if (clock == 0 || e.phase != TickEvent.Phase.END) return;
      var m = Minecraft.getInstance();
      int t = clock - 1;
      if (t >= N * ids.length) {
        m.stop();
        return;
      }
      if (m.player == null || last == m.player.tickCount) return;
      last = m.player.tickCount;
      m.player.setYRot(0);
      m.options.keyUp.setDown(t % N >= 32);
      m.options.keySprint.setDown(Boolean.getBoolean("walk.run") && t % N >= 32);
      m.options.keyShift.setDown(Boolean.getBoolean("walk.sneak") && t % N >= 32);
      log(m.player, "C", t);
    }
  }
}
