package ora.registry;

import com.google.gson.Gson;
import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.*;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import java.lang.reflect.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Observe real, post-initialization registry contents without registering any game object. */
@Mod(
    modid = "orabregistry",
    name = "ORA registry observer",
    version = "1",
    dependencies = "after:MFQM")
public final class RegistryProbe {
  private int ticks;
  private boolean finished;
  private final Map<String, List<List<Object>>> data = new TreeMap<>();

  private void row(String key, Object... cells) {
    data.computeIfAbsent(key, k -> new ArrayList<>()).add(Arrays.asList(cells));
  }

  private static Class<?> mc(String path) throws Exception {
    return Class.forName("net.minecraft." + path);
  }

  private static Object get(Class<?> owner, String name) throws Exception {
    Field f = owner.getDeclaredField(name);
    f.setAccessible(true);
    return f.get(null);
  }

  private static Object call(Object o, String n, Class<?>[] sig, Object... args) throws Exception {
    return o.getClass().getMethod(n, sig).invoke(o, args);
  }

  private static Object noarg(Object o, String n) throws Exception {
    return call(o, n, new Class<?>[0]);
  }

  private static String id(Object reg, Object obj) throws Exception {
    return String.valueOf(call(reg, "func_148750_c", new Class<?>[] {Object.class}, obj));
  }

  private static boolean owned(String id) {
    return id.startsWith("MFQM:");
  }

  private static boolean owned(Class<?> c) {
    return c.getName().startsWith("MoreFunQuicksandMod.");
  }

  private void collect(boolean client) throws Exception {
    Class<?> mod = Class.forName("MoreFunQuicksandMod.main.MFQM"),
        block = mc("block.Block"),
        item = mc("item.Item");
    Object blocks = get(block, "field_149771_c"), items = get(item, "field_150901_e");
    for (Object b : (Iterable<?>) blocks)
      if (owned(id(blocks, b))) row("blocks", id(blocks, b), b.getClass().getName());
    for (Object it : (Iterable<?>) items)
      if (owned(id(items, it)))
        row("items", id(items, it), it.getClass().getName(), mc("item.ItemBlock").isInstance(it));
    Class<?> fluid = Class.forName("net.minecraftforge.fluids.Fluid");
    Map<?, ?> fluids =
        (Map<?, ?>)
            Class.forName("net.minecraftforge.fluids.FluidRegistry")
                .getMethod("getRegisteredFluids")
                .invoke(null);
    for (Field f : mod.getDeclaredFields()) {
      if (!Modifier.isStatic(f.getModifiers())) continue;
      f.setAccessible(true);
      if (fluid.isAssignableFrom(f.getType())) {
        Object v = f.get(null);
        Object name = noarg(v, "getName"), bound = noarg(v, "getBlock");
        row(
            "fluids",
            f.getName(),
            name,
            fluids.get(name) == v,
            bound == null ? "" : id(blocks, bound));
      }
      if (f.getType().isPrimitive()) row("fields", f.getName(), String.valueOf(f.get(null)));
    }
    if (Boolean.getBoolean("ora.details")) {
      for (Field f : mod.getDeclaredFields()) {
        if (!Modifier.isStatic(f.getModifiers())) continue;
        Class<?> t = f.getType();
        boolean b = block.isAssignableFrom(t), it = item.isAssignableFrom(t);
        if (!b && !it) continue;
        f.setAccessible(true);
        Object value = f.get(null);
        row(
            "objectFields",
            f.getName(),
            t.getName(),
            value == null ? "null" : id(b ? blocks : items, value));
      }
      Class<?> biome = mc("world.biome.BiomeGenBase"), kind = mc("entity.EnumCreatureType");
      for (Object b : (Object[]) biome.getMethod("func_150565_n").invoke(null)) {
        if (b == null) continue;
        for (Object k : kind.getEnumConstants()) {
          List<?> pool = (List<?>) call(b, "func_76747_a", new Class<?>[] {kind}, k);
          for (Object entry : pool) {
            Class<?> entity = (Class<?>) entry.getClass().getField("field_76300_b").get(entry);
            if (owned(entity))
              row(
                  "spawnPools",
                  biome.getField("field_76756_M").get(b),
                  String.valueOf(k),
                  entity.getName(),
                  entry.getClass().getField("field_76292_a").get(entry),
                  entry.getClass().getField("field_76301_c").get(entry),
                  entry.getClass().getField("field_76299_d").get(entry));
          }
        }
      }
      data.computeIfAbsent("spawnPools", k -> new ArrayList<>());
    }
    Class<?> list = mc("entity.EntityList");
    Map<?, ?> eggMap = (Map<?, ?>) get(list, "field_75627_a"),
        idMap = (Map<?, ?>) get(list, "field_75623_d");
    Set<Integer> eggs = new HashSet<>();
    for (Map.Entry<?, ?> e : eggMap.entrySet()) {
      Object c = idMap.get(e.getKey());
      if (!(c instanceof Class) || !owned((Class<?>) c)) continue;
      Object info = e.getValue();
      eggs.add((Integer) e.getKey());
      row(
          "eggs",
          e.getKey(),
          ((Class<?>) c).getName(),
          info.getClass().getField("field_75611_b").get(info),
          info.getClass().getField("field_75612_c").get(info));
    }
    for (Map.Entry<?, ?> e : ((Map<?, ?>) get(list, "field_75625_b")).entrySet()) {
      Class<?> c = (Class<?>) e.getValue();
      if (owned(c)) row("entityNames", e.getKey(), c.getName());
    }
    ModContainer mc = Loader.instance().getIndexedModList().get("MFQM");
    if (mc == null) throw new IllegalStateException("MFQM not loaded");
    Field registrations = EntityRegistry.class.getDeclaredField("entityRegistrations");
    registrations.setAccessible(true);
    com.google.common.collect.Multimap<?, ?> map =
        (com.google.common.collect.Multimap<?, ?>) registrations.get(EntityRegistry.instance());
    for (Map.Entry<?, ?> e : map.entries())
      if (e.getKey() == mc) {
        EntityRegistry.EntityRegistration reg = (EntityRegistry.EntityRegistration) e.getValue();
        row(
            "entities",
            reg.getEntityName(),
            reg.getEntityClass().getName(),
            reg.getModEntityId(),
            reg.getTrackingRange(),
            reg.getUpdateFrequency(),
            reg.sendsVelocityUpdates());
      }
    for (Map.Entry<?, ?> e :
        ((Map<?, ?>) get(mc("tileentity.TileEntity"), "field_145855_i")).entrySet()) {
      Class<?> c = (Class<?>) e.getValue();
      if (owned(c)) row("tiles", e.getKey(), c.getName());
    }
    Object crafting = mc("item.crafting.CraftingManager").getMethod("func_77594_a").invoke(null);
    for (Object recipe : (List<?>) noarg(crafting, "func_77592_b")) {
      Object stack = noarg(recipe, "func_77571_b");
      if (stack == null) continue;
      String key = id(items, noarg(stack, "func_77973_b"));
      if (owned(key))
        row("recipeOutputs", key, noarg(stack, "func_77960_j"), recipe.getClass().getName());
    }
    if (client) {
      for (Object tab : (Object[]) get(mc("creativetab.CreativeTabs"), "field_78032_a")) {
        if (tab == null) continue;
        List<Object> stacks = new ArrayList<>();
        call(tab, "func_78018_a", new Class<?>[] {List.class}, stacks);
        for (int i = 0; i < stacks.size(); i++) {
          Object stack = stacks.get(i);
          String key = id(items, noarg(stack, "func_77973_b"));
          int damage = (Integer) noarg(stack, "func_77960_j");
          if (!owned(key) && !(key.equals("minecraft:spawn_egg") && eggs.contains(damage)))
            continue;
          row(
              "creative",
              noarg(tab, "func_78013_b"),
              i + 1,
              key,
              damage,
              noarg(stack, "func_77977_a"),
              noarg(stack, "func_82833_r"),
              stack.getClass().getField("field_77994_a").get(stack),
              String.valueOf(noarg(stack, "func_77978_p")));
        }
      }
    }
    Files.write(
        Paths.get("observation.json"), new Gson().toJson(data).getBytes(StandardCharsets.UTF_8));
    System.out.println("ORA_B_COMPLETE " + (client ? "client" : "server"));
  }

  @Mod.EventHandler
  public void init(FMLInitializationEvent event) {
    FMLCommonHandler.instance().bus().register(this);
  }

  @SubscribeEvent
  public void client(TickEvent.ClientTickEvent event) throws Exception {
    if (event.phase != TickEvent.Phase.END || finished || ++ticks != 40) return;
    finished = true;
    collect(true);
    noarg(mc("client.Minecraft").getMethod("func_71410_x").invoke(null), "func_71400_g");
  }

  @Mod.EventHandler
  public void server(FMLServerStartedEvent e) throws Exception {
    collect(false);
    noarg(mc("server.MinecraftServer").getMethod("func_71276_C").invoke(null), "func_71263_m");
  }
}
