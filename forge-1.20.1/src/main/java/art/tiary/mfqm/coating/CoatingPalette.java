package art.tiary.mfqm.coating;

import com.google.gson.JsonParser;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraftforge.registries.ForgeRegistries;

/** Append-only wire/save slots. Identities come from the shipped manifest, never registry order. */
public final class CoatingPalette {
  private static final Map<ResourceLocation, Spec> byId = new LinkedHashMap<>();
  private static final Spec[] slots = new Spec[32];

  public record Spec(
      int slot,
      ResourceLocation id,
      String property,
      int states,
      String evidence,
      double catalogHeight) {
    public boolean fallback() {
      return evidence.equals("UNKNOWN");
    }

    public boolean fluid() {
      return property.equals("level");
    }

    public int key(BlockState state) {
      if (property.isEmpty()) return slot * 16;
      Property<?> prop =
          Objects.requireNonNull(state.getBlock().getStateDefinition().getProperty(property));
      var value = state.getValue(prop);
      int n = value instanceof Boolean b ? (b ? 1 : 0) : (Integer) value;
      if (n < 0 || n >= states) throw new IllegalStateException("Unknown coating state " + state);
      return slot * 16 + n;
    }

    public BlockState state(int key) {
      var block = Objects.requireNonNull(ForgeRegistries.BLOCKS.getValue(id));
      var state = block.defaultBlockState();
      if (property.isEmpty()) return state;
      int n = key & 15;
      return with(
          state,
          block.getStateDefinition().getProperty(property),
          block.getStateDefinition().getProperty(property) instanceof net.minecraft.world.level.block.state.properties.BooleanProperty ? Boolean.toString(n != 0) : Integer.toString(n));
    }

    private static <T extends Comparable<T>> BlockState with(
        BlockState state, Property<T> p, String value) {
      return state.setValue(p, p.getValue(value).orElseThrow());
    }
  }

  static {
    try (var reader =
        new InputStreamReader(
            Objects.requireNonNull(
                CoatingPalette.class.getResourceAsStream("/data/mfqm/coating_palette_v2.json")),
            StandardCharsets.UTF_8)) {
      for (var e : JsonParser.parseReader(reader).getAsJsonArray()) {
        var j = e.getAsJsonObject();
        var s =
            new Spec(
                j.get("slot").getAsInt(),
                new ResourceLocation(j.get("id").getAsString()),
                j.get("property").getAsString(),
                j.get("states").getAsInt(),
                j.get("evidence").getAsString(),
                art.tiary.mfqm.content.LegacyCatalog.byId(j.get("id").getAsString().substring(5))
                    .height());
        if (slots[s.slot()] != null
            || byId.put(s.id(), s) != null
            || s.states() < 1
            || s.states() > 16) throw new IllegalStateException("Invalid palette " + s);
        slots[s.slot()] = s;
      }
    } catch (java.io.IOException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  public static Collection<Spec> entries() {
    return Collections.unmodifiableCollection(byId.values());
  }

  public static Spec forState(BlockState s) {
    return byId.get(ForgeRegistries.BLOCKS.getKey(s.getBlock()));
  }

  public static Spec spec(int key) {
    return slots[key >>> 4];
  }

  public static boolean valid(int value) {
    if (value == 0) return true;
    if (value < 0 || value > 0xfffff) return false;
    int key = value >>> 11, sample = value & 2047;
    var s = spec(key);
    return s != null && (key & 15) < s.states() && sample >= 1 && sample <= 1536;
  }

  private CoatingPalette() {}
}
