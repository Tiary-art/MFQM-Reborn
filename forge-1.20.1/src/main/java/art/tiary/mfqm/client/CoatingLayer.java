package art.tiary.mfqm.client;

import art.tiary.mfqm.MfqmReborn;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Samples model-space contacts for the opaque dynamic skin. */
@Mod.EventBusSubscriber(modid=MfqmReborn.MOD_ID,value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class CoatingLayer extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> {
    public CoatingLayer(PlayerRenderer parent) { super(parent); }
    @SubscribeEvent public static void layers(EntityRenderersEvent.AddLayers e) {
        for(String skin:e.getSkins()) { PlayerRenderer r=e.getSkin(skin); if(r!=null) r.addLayer(new CoatingLayer(r)); }
    }
    @Override public void render(PoseStack poses,MultiBufferSource buffers,int light,AbstractClientPlayer p,float swing,float amount,float partial,float age,float yaw,float pitch) {
        if (art.tiary.mfqm.physics.SinkConfig.pixelMud())
            art.tiary.mfqm.client.coating.PixelSkin.sample(p, getParentModel(), poses, partial);
    }
}
