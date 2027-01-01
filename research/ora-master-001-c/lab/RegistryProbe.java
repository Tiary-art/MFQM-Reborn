package ora.motion;

import com.google.gson.Gson;
import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.*;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

@Mod(modid = "oraphysics", name = "ORA C motion lab", version = "1", dependencies = "after:MFQM")
public class RegistryProbe {
  Object w, reg;
  Class<?> world, entity, block;
  int tick;
  final int y = 150;
  List<List<Object>> rows = new ArrayList<>();
  Map<Object, String> active = new LinkedHashMap<>();
  Map<Object, int[]> cells = new HashMap<>();

  static Class<?> mc(String s) throws Exception {
    return Class.forName("net.minecraft." + s);
  }

  static Object get(Object e, String f) throws Exception {
    return e.getClass().getField(f).get(e);
  }

  static void set(Object e, String f, Object v) throws Exception {
    e.getClass().getField(f).set(e, v);
  }

  static Object call(Object e, String n, Class<?>[] types, Object... args) throws Exception {
    return e.getClass().getMethod(n, types).invoke(e, args);
  }

  static Class<?>[] sig(Class<?>... s) {
    return s;
  }

  Object material(String key) throws Exception {
    return call(reg, "func_82594_a", sig(String.class), key);
  }

  Object at(int x, int z) throws Exception {
    return call(w, "func_147439_a", sig(int.class, int.class, int.class), x, y, z);
  }

  void place(int x, int z, String key, int layers, int meta) throws Exception {
    Object b = material(key);
    for (int i = -2; i <= 2; i++)
      for (int j = -2; j <= 2; j++)
        for (int h = layers - 1; h >= 0; h--)
          call(
              w,
              "func_147465_d",
              sig(int.class, int.class, int.class, block, int.class, int.class),
              x + i,
              y - h,
              z + j,
              b,
              meta,
              2);
  }

  Object make(String kind) throws Exception {
    if (kind.equals("Item")) {
      Class<?> stack = mc("item.ItemStack");
      Object item =
          stack
              .getConstructor(mc("item.Item"))
              .newInstance(mc("init.Items").getField("field_151055_y").get(null));
      return mc("entity.item.EntityItem")
          .getConstructor(world, double.class, double.class, double.class, stack)
          .newInstance(w, 0., 0., 0., item);
    }
    if (kind.startsWith("Player")) {
      Object p =
          Class.forName("net.minecraftforge.common.util.FakePlayerFactory")
              .getMethod("getMinecraft", mc("world.WorldServer"))
              .invoke(null, w);
      Object cap = get(p, "field_71075_bZ");
      set(cap, "field_75098_d", !kind.equals("Player"));
      set(cap, "field_75100_b", kind.equals("PlayerFlying"));
      call(p, "func_70095_a", sig(boolean.class), false);
      return p;
    }
    return (kind.equals("Blob")
            ? Class.forName("MoreFunQuicksandMod.main.entity.EntityMuddyBlob")
            : mc("entity." + kind))
        .getConstructor(world)
        .newInstance(w);
  }

  void pos(Object e, int x, int z, double height, double vx, double vy) throws Exception {
    call(e, "func_70107_b", sig(double.class, double.class, double.class), x + .5, height, z + .5);
    set(e, "field_70169_q", x + .5 - vx);
    set(e, "field_70167_r", height - vy);
    set(e, "field_70166_s", z + .5);
    set(e, "field_70159_w", vx);
    set(e, "field_70181_x", vy);
    set(e, "field_70179_y", 0.);
  }

  void sample(String id, String phase, Object e, int x, int z) throws Exception {
    Object b = at(x, z);
    rows.add(
        Arrays.asList(
            id,
            tick,
            call(w, "func_82737_E", sig()),
            phase,
            call(reg, "func_148750_c", sig(Object.class), b),
            call(w, "func_72805_g", sig(int.class, int.class, int.class), x, y, z),
            x,
            z,
            get(e, "field_70165_t"),
            get(e, "field_70163_u"),
            get(e, "field_70161_v"),
            get(e, "field_70159_w"),
            get(e, "field_70181_x"),
            get(e, "field_70179_y"),
            get(e, "field_70122_E"),
            get(e, "field_70143_R"),
            get(e, "field_70128_L"),
            get(get(e, "field_70121_D"), "field_72338_b"),
            get(e, "field_70173_aa")));
  }

  Map<Object, Object> riders = new HashMap<>();

  void init() throws Exception {
    world = mc("world.World");
    entity = mc("entity.Entity");
    block = mc("block.Block");
    reg = block.getField("field_149771_c").get(null);
    Object spawn = call(w, "func_72861_E", sig());
    int sx = (Integer) get(spawn, "field_71574_a"), sz = (Integer) get(spawn, "field_71573_c");
    String[] media = {
      "MFQM:Mud",
      "MFQM:Quicksand",
      "MFQM:SoftQuicksand",
      "MFQM:Bog",
      "MFQM:Morass",
      "minecraft:water",
      "minecraft:air"
    };
    int idx = 0;
    for (String mat : media) {
      for (String kind :
          new String[] {
            "item.EntityBoat",
            "Item",
            "passive.EntityPig",
            "item.EntityMinecartEmpty",
            "projectile.EntityArrow"
          }) {
        for (int layers : new int[] {1, 3}) {
          int x = sx + (idx % 10 - 5) * 8, z = sz + (idx / 10 - 4) * 8;
          idx++;
          for (int a = -2; a <= 2; a++)
            for (int b = -2; b <= 2; b++)
              call(
                  w,
                  "func_147465_d",
                  sig(int.class, int.class, int.class, block, int.class, int.class),
                  x + a,
                  y - layers,
                  z + b,
                  material("minecraft:stone"),
                  0,
                  2);
          place(x, z, mat, layers, 0);
          Object e = make(kind);
          pos(e, x, z, y + 1.4, 0., -.12);
          if (!(Boolean) call(w, "func_72838_d", sig(entity), e))
            throw new IllegalStateException(kind);
          if (Boolean.getBoolean("ora.details") && kind.equals("item.EntityBoat") && layers == 3) {
            Object rider = make("passive.EntityPig");
            pos(rider, x, z, y + 2., 0., 0.);
            if (!(Boolean) call(w, "func_72838_d", sig(entity), rider))
              throw new IllegalStateException("rider");
            call(rider, "func_70078_a", sig(entity), e);
            riders.put(e, rider);
          }
          active.put(e, mat + "/" + kind + "/" + layers);
          cells.put(e, new int[] {x, z});
        }
      }
    }
  }

  void tools() throws Exception {
    Class<?> living = mc("entity.EntityLivingBase");
    int x = 360;
    for (String key :
        new String[] {
          "minecraft:air",
          "MFQM:Mud",
          "MFQM:Quicksand",
          "MFQM:SoftQuicksand",
          "MFQM:Bog",
          "MFQM:Morass"
        }) {
      x += 8;
      place(x, 200, key, 3, 0);
      for (String name : new String[] {"EntityHook", "EntityRope", "EntityRescue"}) {
        Object tool =
            Class.forName("MoreFunQuicksandMod.main.entity." + name)
                .getConstructor(world)
                .newInstance(w);
        for (double depth : new double[] {.08, .45, .9, 1.3}) {
          Object e = make("passive.EntityPig");
          pos(e, x, 200, 151 - depth, 0, 0);
          int code = (Integer) call(tool, "isInsideOfQuicksand", sig(living), e);
          double factor = (Double) call(tool, "getMovFactor", sig(living, int.class), e, code);
          for (double speed : new double[] {-.2, .01, .2}) {
            Object capped = call(tool, "getMaxYSpeed", sig(double.class, int.class), speed, code);
            System.out.println(
                "TOOL_C " + key + " " + name + " " + depth + " " + code + " " + factor + " " + speed
                    + " " + capped);
          }
        }
      }
    }
  }

  void direct() throws Exception {
    int i = 0;
    for (String mat :
        new String[] {
          "MFQM:Mud", "MFQM:Quicksand", "MFQM:SoftQuicksand", "MFQM:Bog", "MFQM:Morass"
        }) {
      for (int meta : new int[] {0, 3}) {
        if (meta == 3 && !mat.equals("MFQM:Mud")) continue;
        int x = 200 + 8 * i++, z = 200;
        place(x, z, mat, 3, meta);
        for (String kind :
            new String[] {
              "passive.EntityPig",
              "item.EntityBoat",
              "Item",
              "Blob",
              "Player",
              "PlayerCreative",
              "PlayerFlying"
            }) {
          for (double depth : new double[] {.08, .45, .9, 1.3})
            for (double vy : new double[] {-.6, -.1, -.09, 0., .24})
              for (double vx : new double[] {0., .12}) {
                Object e = make(kind);
                pos(e, x, z, y + 1 - depth, vx, vy);
                set(e, "field_70126_B", 0f);
                set(e, "field_70177_z", 0f);
                String id = mat + "/" + kind + "/" + meta + "/" + depth + "/" + vy + "/" + vx;
                sample(id, "before", e, x, z);
                call(
                    at(x, z),
                    "func_149670_a",
                    sig(world, int.class, int.class, int.class, entity),
                    w,
                    x,
                    y,
                    z,
                    e);
                sample(id, "after", e, x, z);
              }
        }
      }
    }
  }

  @Mod.EventHandler
  public void setup(FMLInitializationEvent e) {
    FMLCommonHandler.instance().bus().register(this);
  }

  @SubscribeEvent
  public void observe(TickEvent.WorldTickEvent event) throws Exception {
    if (event.phase != TickEvent.Phase.END) return;
    w = event.world;
    if ((Boolean) get(w, "field_72995_K")
        || (Integer) get(get(w, "field_73011_w"), "field_76574_g") != 0) return;
    if (++tick == 1) init();
    for (Object e : active.keySet()) {
      int[] c = cells.get(e);
      sample(active.get(e), "world", e, c[0], c[1]);
      if (Boolean.getBoolean("ora.details") && active.get(e).contains("EntityBoat")) {
        Field web = entity.getDeclaredField("field_70134_J");
        web.setAccessible(true);
        Object rider = riders.get(e);
        System.out.println(
            "BOAT_C "
                + tick
                + " "
                + active.get(e)
                + " "
                + web.getBoolean(e)
                + " "
                + (rider != null && get(rider, "field_70154_o") == e)
                + " "
                + (rider == null ? "NA" : get(rider, "field_70163_u")));
      }
    }
    if (tick == 61) {
      for (Object e : active.keySet()) {
        int[] c = cells.get(e);
        if (active.get(e).endsWith("/3")) place(c[0], c[1], "minecraft:air", 3, 0);
      }
    }
    if (tick == 80) {
      direct();
      if (Boolean.getBoolean("ora.details")) tools();
      Files.write(Paths.get("observation.json"), new Gson().toJson(rows).getBytes("UTF-8"));
      System.out.println("ORA_C_COMPLETE " + rows.size());
      System.out.println("ORA_B_COMPLETE server");
      call(
          mc("server.MinecraftServer").getMethod("func_71276_C").invoke(null),
          "func_71263_m",
          sig());
    }
  }
}
