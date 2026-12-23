package trial;

import net.minecraft.client.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "r2afixture", value = Dist.CLIENT)
public class Trial {
  static int t;

  @SubscribeEvent
  public static void cycle(TickEvent.ClientTickEvent e) {
    var m = Minecraft.getInstance();
    if (!Boolean.getBoolean("trialYsm3")
        || e.phase != TickEvent.Phase.END
        || m.player == null
        || m.getSingleplayerServer() == null
        || !m.getSingleplayerServer()
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialSnapshot")) return;
    if (t == 70 || t == 190 || t == 290 || t == 430) stage(m, t);
    switch (++t) {
      case 1 -> m.options.setCameraType(CameraType.FIRST_PERSON);
      case 30 -> m.options.setCameraType(CameraType.THIRD_PERSON_BACK);
      case 500 -> m.stop();
    }
  }

  static void stage(Minecraft mc, int time) {
    var server = mc.getSingleplayerServer();
    var id = mc.player.getUUID();
    server.execute(
        () -> {
          var p = server.getPlayerList().getPlayer(id);
          if (p == null) return;
          var l = p.serverLevel();
          var source =
              time == 70 ? "mfqm:quicksand" : time == 290 ? "minecraft:water" : "minecraft:air";
          var block =
              net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(
                  new net.minecraft.resources.ResourceLocation(source));
          if (block == null) throw new IllegalStateException();
          for (int x = 18; x <= 22; x++)
            for (int z = 16; z <= 20; z++) {
              var base = new net.minecraft.core.BlockPos(x, 151, z);
              l.setBlockAndUpdate(
                  base, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
              l.setBlockAndUpdate(base.above(), block.defaultBlockState());
            }
          p.teleportTo(20.5, 152.1, 18.5);
          System.out.println("S3_TRIAL " + time + " " + source);
        });
  }
}
