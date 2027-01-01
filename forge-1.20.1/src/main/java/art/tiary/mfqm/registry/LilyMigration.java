package art.tiary.mfqm.registry;

import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

@Mod.EventBusSubscriber(modid="mfqm")
public final class LilyMigration {
    private LilyMigration() {}

    @SubscribeEvent
    public static void migrate(MissingMappingsEvent event) {
        for (var entry : event.getMappings(ForgeRegistries.Keys.BLOCKS, "mfqm"))
            if (entry.getKey().getPath().equals("custom_lily_pad")) entry.remap(Blocks.LILY_PAD);
        for (var entry : event.getMappings(ForgeRegistries.Keys.ITEMS, "mfqm"))
            if (entry.getKey().getPath().equals("custom_lily_pad")) entry.remap(Items.LILY_PAD);
    }
}
