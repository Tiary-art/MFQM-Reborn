package trial;

import net.minecraft.client.*;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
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
    if (!Boolean.getBoolean("trial7")
        || e.phase != TickEvent.Phase.END
        || m.player == null
        || m.getSingleplayerServer() == null
        || !m.getSingleplayerServer()
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialFour")) return;
    switch (++t) {
      case 1, 350 -> m.options.setCameraType(CameraType.FIRST_PERSON);
      case 90, 410 -> m.options.setCameraType(CameraType.THIRD_PERSON_BACK);
      case 195 -> m.setScreen(new InventoryScreen(m.player));
      case 270 -> m.setScreen(null);
      case 500 -> m.stop();
    }
  }
}
