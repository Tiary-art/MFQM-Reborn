package art.tiary.mfqm.registry;

import art.tiary.mfqm.MfqmReborn;
import com.google.gson.JsonParser;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.*;

public final class ModTabs {
    // Visible stacks follow the original runtime tab/position. R1.1 supplementary stacks follow them.
    private static final List<String> ORDER = loadOrder();
    private static List<String> loadOrder() {
        try (var stream=Objects.requireNonNull(ModTabs.class.getResourceAsStream("/data/mfqm/creative_order.json"));
             var reader=new InputStreamReader(stream,StandardCharsets.UTF_8)) {
            var entries=new ArrayList<String>();
            JsonParser.parseReader(reader).getAsJsonArray().forEach(row->entries.add(row.getAsString()));
            return List.copyOf(entries);
        } catch(IOException ex) { throw new UncheckedIOException(ex); }
    }
    public static final DeferredRegister<CreativeModeTab> TABS=DeferredRegister.create(Registries.CREATIVE_MODE_TAB,MfqmReborn.MOD_ID);
    public static final RegistryObject<CreativeModeTab> CONTENT=TABS.register("materials",()->CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.mfqm")).icon(()->new ItemStack(ModItems.QUICKSAND.get()))
            .displayItems((params,out)->{
                for(String key:ORDER) {
                    String[] entry=key.split(":");
                    var id=new ResourceLocation(MfqmReborn.MOD_ID,entry[0]);
                    var item=Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(id),key);
                    var stack=new ItemStack(item);
                    if(entry.length==2) stack.getOrCreateTagElement("BlockStateTag").putString("depth",entry[1]);
                    out.accept(stack);
                }
            }).build());
    private ModTabs() { }
}
