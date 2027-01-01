package art.tiary.mfqm.registry;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.minecraftforge.registries.*;

public final class ModTabs {
  static final Map<String, List<String>> pages = new LinkedHashMap<>();

  static {
    try (var reader =
        new BufferedReader(
            new InputStreamReader(
                Objects.requireNonNull(ModTabs.class.getResourceAsStream("/data/mfqm/tabs006.csv")),
                StandardCharsets.UTF_8))) {
      reader
          .lines()
          .skip(1)
          .forEach(
              line -> {
                var cols = line.split(",");
                pages.computeIfAbsent(cols[0], k -> new ArrayList<>()).add(cols[1]);
              });
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public static final DeferredRegister<CreativeModeTab> TABS =
      DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "mfqm");
  public static final RegistryObject<CreativeModeTab> CONTENT =
      register("materials", "quicksand", null);
  public static final RegistryObject<CreativeModeTab> ART =
      register("artificial", "red_sinking_concrete", "materials");
  public static final RegistryObject<CreativeModeTab> TOOLS =
      register("countermeasures", "grappling_hook", "artificial");

  public static List<String> concrete() {
    return dev006.Colors.IDS;
  }

  public static boolean sand(net.minecraft.world.level.block.state.BlockState state) {
    return state.getBlock() instanceof art.tiary.mfqm.physics.CoreSinkingBlock b
        && b.profile() == art.tiary.mfqm.physics.MaterialProfile.QUICKSAND;
  }

  public static ItemStack stack(String key) {
    var parts = key.split(":");
    var s =
        new ItemStack(
            Objects.requireNonNull(
                ForgeRegistries.ITEMS.getValue(new ResourceLocation("mfqm", parts[0]))));
    if (parts.length == 2) s.getOrCreateTagElement("BlockStateTag").putString("depth", parts[1]);
    if (s.isEmpty()) throw new IllegalStateException(key);
    return s;
  }

  static RegistryObject<CreativeModeTab> register(String id, String icon, String previous) {
    return TABS.register(
        id,
        () -> {
          var b =
              CreativeModeTab.builder()
                  .title(Component.translatable("itemGroup.mfqm." + id))
                  .icon(() -> stack(icon))
                  .displayItems((params, out) -> pages.get(id).forEach(k -> out.accept(stack(k))));
          if (previous != null) b.withTabsBefore(new ResourceLocation("mfqm", previous));
          return b.build();
        });
  }
}
