package art.tiary.r2afixture;

import art.tiary.mfqm.client.coating.PixelSkin;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Local single-player experiment only. Reuse the posed parent model at exactly unit scale. */
@Mod.EventBusSubscriber(
    modid = "r2afixture",
    value = Dist.CLIENT,
    bus = Mod.EventBusSubscriber.Bus.MOD)
public final class PixelLayerComparison
    extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
  private int[] previous;
  private DynamicTexture texture;
  private ResourceLocation id;

  private PixelLayerComparison(PlayerRenderer parent) {
    super(parent);
  }

  @SubscribeEvent
  public static void register(EntityRenderersEvent.AddLayers e) {
    if (!Boolean.getBoolean("mfqm.pixel.layerExperiment")
        || !Boolean.getBoolean("mfqm.pixel.trace")) return;
    for (String name : e.getSkins()) {
      PlayerRenderer r = e.getSkin(name);
      if (r != null) r.addLayer(new PixelLayerComparison(r));
    }
  }

  @Override
  public void render(
      PoseStack pose,
      MultiBufferSource buffers,
      int light,
      AbstractClientPlayer p,
      float swing,
      float speed,
      float partial,
      float age,
      float yaw,
      float pitch) {
    if (p != Minecraft.getInstance().player) return;
    var mask = PixelSkin.mask(p);
    if (Arrays.stream(mask).noneMatch(v -> v != 0)) return;
    if (!Arrays.equals(previous, mask)) {
      previous = mask;
      if (texture == null) {
        texture = new DynamicTexture(64, 64, true);
        id = Minecraft.getInstance().getTextureManager().register("pixel_layer_test", texture);
      }
      var paint = PixelSkin.diagnosticImage(p, false);
      for (int i = 0; i < 4096; i++)
        texture
            .getPixels()
            .setPixelRGBA(i % 64, i / 64, mask[i] == 0 ? 0 : paint.getPixelRGBA(i % 64, i / 64));
      texture.upload();
      com.mojang.logging.LogUtils.getLogger()
          .info(
              "PIXEL_LAYER_B draw same parent count={}",
              Arrays.stream(mask).filter(v -> v != 0).count());
    }
    getParentModel()
        .renderToBuffer(
            pose,
            buffers.getBuffer(RenderType.entityCutoutNoCull(id)),
            light,
            OverlayTexture.NO_OVERLAY,
            1,
            1,
            1,
            1);
  }
}
