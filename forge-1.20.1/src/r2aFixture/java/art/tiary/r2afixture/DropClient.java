package art.tiary.r2afixture;

import java.nio.file.Path;
import net.minecraft.client.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="r2afixture",value=Dist.CLIENT)
public final class DropClient {
    private static int seen;
    @SubscribeEvent public static void client(TickEvent.ClientTickEvent event) throws java.io.IOException {
        var mc=Minecraft.getInstance();
        if(event.phase!=TickEvent.Phase.END || mc.level==null || mc.player==null || !Boolean.getBoolean("r2afixture.dropScene")) return;
        var drops=mc.level.getEntitiesOfClass(ItemEntity.class,new AABB(DropScene.POS).inflate(.7));
        if(drops.size()!=1 || mc.player.distanceToSqr(8.5,94,11.5)>0.3 || ++seen!=45) return;
        var stack=drops.get(0).getItem();
        var transforms=mc.getItemRenderer().getModel(stack,mc.level,null,0).getTransforms();
        for(var ctx:new ItemDisplayContext[]{ItemDisplayContext.GROUND,ItemDisplayContext.GUI,ItemDisplayContext.FIXED,
                ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,ItemDisplayContext.THIRD_PERSON_RIGHT_HAND})
            com.mojang.logging.LogUtils.getLogger().info("R2A_DROP_RENDER context={} scale={} rotation={} translation={}",ctx,
                    transforms.getTransform(ctx).scale,transforms.getTransform(ctx).rotation,transforms.getTransform(ctx).translation);
        try(var shot=Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            shot.writeToFile(Path.of(System.getProperty("r2afixture.publicScreenshot")).toFile());
        }
        mc.stop();
    }
}
