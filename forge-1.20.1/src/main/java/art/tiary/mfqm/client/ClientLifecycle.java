package art.tiary.mfqm.client;

import art.tiary.mfqm.MfqmReborn;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Client-only registration boundary. No custom renderers exist in Task 002. */
@Mod.EventBusSubscriber(modid = MfqmReborn.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientLifecycle {
    private ClientLifecycle() { }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        MfqmReborn.LOGGER.info("MFQM client boundary initialized; using vanilla block models/textures");
    }

    @SubscribeEvent
    public static void grassTint(net.minecraftforge.client.event.RegisterColorHandlersEvent.Block event) {
        event.register((s,world,pos,index) -> world==null || pos==null
                ? net.minecraft.world.level.GrassColor.getDefaultColor()
                : net.minecraft.client.renderer.BiomeColors.getAverageGrassColor(world,pos),
                art.tiary.mfqm.registry.ModBlocks.LEGACY.get("moor_grass").get());
    }

    @SubscribeEvent
    public static void grassItemTint(net.minecraftforge.client.event.RegisterColorHandlersEvent.Item event) {
        event.register((stack,index) -> net.minecraft.world.level.GrassColor.getDefaultColor(),
                art.tiary.mfqm.registry.ModBlocks.LEGACY.get("moor_grass").get());
    }
}
