package art.tiary.r2afixture;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL11;

// Separate test mod only, never shipped. No YSM class loading.
@Mod.EventBusSubscriber(modid = "r2afixture", value = Dist.CLIENT)
public class SkinProbe {
  static boolean done;

  @SubscribeEvent
  public static void check(RenderLevelStageEvent event) {
    if (done || event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
    done = true;
    try {
      var read = Class.forName("pair.Pair").getDeclaredMethod("readSkin", ResourceLocation.class);
      read.setAccessible(true);
      for (String path : new String[] {"slim/alex", "wide/steve"}) {
        var id = new ResourceLocation("minecraft", "textures/entity/player/" + path + ".png");
        int pack = GL11.glGetInteger(GL11.GL_PACK_ALIGNMENT);
        try (var pixels = (AutoCloseable) read.invoke(null, id)) {
          if (pixels == null || pack != GL11.glGetInteger(GL11.GL_PACK_ALIGNMENT))
            throw new IllegalStateException();
          System.out.println("SKIN46 " + path + " read64 PASS");
        }
      }
    } catch (Throwable bad) {
      bad.printStackTrace();
      System.out.println("SKIN46 FAIL");
    }
  }
}
