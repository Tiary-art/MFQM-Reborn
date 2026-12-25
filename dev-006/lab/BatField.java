package field;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod("batlab")
@Mod.EventBusSubscriber(modid = "batlab")
public class BatField {
  static volatile int clock;

  @SubscribeEvent
  public static void run(TickEvent.PlayerTickEvent e) {
    if (!Boolean.getBoolean("batlab")
        || e.phase != TickEvent.Phase.END
        || !(e.player instanceof ServerPlayer p)
        || p.tickCount < 90
        || p.server.isDedicatedServer()
        || !p.server
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialFour")) return;
    var w = p.serverLevel();
    int t = clock++, step = t / 160, u = t % 160;
    if (step >= 6) return;
    int y = step % 2 == 0 ? 48 : 100;
    boolean material = Boolean.getBoolean("batlab.material");
    if (u == 0) {
      w.setDayTime(6000);
      w.setWeatherParameters(300, 0, false, false);
      w.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(step < 4, p.server);
      p.setGameMode(GameType.CREATIVE);
      p.connection.teleport(20.5, y + 1, 16.5, 0, 0);
      w.setBlockAndUpdate(new BlockPos(20, y, 16), Blocks.STONE.defaultBlockState());
      System.out.println(
          "FIELD "
              + step
              + " "
              + w.getSeed()
              + " "
              + w.getDifficulty()
              + " "
              + w.getSeaLevel()
              + " "
              + w.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)
              + " "
              + java.time.LocalDate.now());
    }
    String[] ids = {
      "minecraft:grass_block",
      "minecraft:white_concrete",
      "mfqm:quicksand",
      "mfqm:mud",
      "mfqm:sinking_rug",
      "mfqm:white_sinking_concrete",
      "mix"
    };
    if (u == 6)
      for (int i = 0; i < 7; i++)
        for (int dx = -2; dx <= 2; dx++)
          for (int dz = -2; dz <= 2; dz++) {
            var pos = new BlockPos(2 + 6 * i + dx, y, 48 + dz);
            if (!w.hasChunkAt(pos)) continue;
            var id = ids[i == 6 ? Math.floorMod(dx + dz, 6) : i];
            var b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
            if (b == null || b == Blocks.AIR || (!material && id.startsWith("mfqm")))
              b = Blocks.GRASS_BLOCK;
            w.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 2);
            w.setBlock(pos, b.defaultBlockState(), 2);
            for (int a = 1; a <= 4; a++)
              w.setBlock(pos.above(a), Blocks.AIR.defaultBlockState(), 2);
          }
    if (u == 30 || u == 150)
      for (int i = 0; i < 7; i++) {
        var pos = new BlockPos(2 + 6 * i, y + 1, 48);
        if (!w.hasChunkAt(pos)) {
          System.out.println("FIELD UNLOADED " + step + " " + u + " " + i);
          continue;
        }
        System.out.println(
            "FIELD SAMPLE "
                + step
                + " "
                + u
                + " "
                + i
                + " "
                + w.getBlockState(pos.below())
                + " "
                + w.getBrightness(LightLayer.SKY, pos)
                + " "
                + w.getBrightness(LightLayer.BLOCK, pos)
                + " "
                + w.getMaxLocalRawBrightness(pos)
                + " "
                + w.canSeeSky(pos)
                + " "
                + w.getHeight(
                    net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING,
                    pos.getX(),
                    pos.getZ())
                + " "
                + p.distanceToSqr(pos.getCenter()));
      }
  }

  @Mod.EventBusSubscriber(modid = "batlab", value = net.minecraftforge.api.distmarker.Dist.CLIENT)
  public static class Stop {
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
      if (clock >= 960) net.minecraft.client.Minecraft.getInstance().stop();
    }
  }
}
