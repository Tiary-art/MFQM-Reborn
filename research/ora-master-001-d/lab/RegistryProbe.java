package ora.motion;

import com.google.gson.Gson;
import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.*;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

@Mod(modid = "oraphysics", name = "ORA D motion lab", version = "1", dependencies = "after:MFQM")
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

  void put(int x, int h, int z, String key, int meta) throws Exception {
    call(
        w,
        "func_147465_d",
        sig(int.class, int.class, int.class, block, int.class, int.class),
        x,
        h,
        z,
        material(key),
        meta,
        2);
  }

  void metaTests() throws Exception {
    int i = 0;
    for (Object b : (Iterable<?>) reg) {
      String key = (String) call(reg, "func_148750_c", sig(Object.class), b);
      if (!key.startsWith("MFQM:")) continue;
      for (int meta = 0; meta < 16; meta++, i++) {
        int x = 640 + 4 * (i % 32), z = 640 + 4 * (i / 32);
        String id = key + "/" + meta;
        try {
          put(x, y - 1, z, "minecraft:stone", 0);
          if (key.startsWith("MFQM:Temp"))
            put(x, y, z + 1, key.endsWith("Meat") ? "MFQM:MeatWall" : "MFQM:BlossomBlock", 6);
          put(x, y, z, key, meta);
          if (at(x, z) != b) {
            System.out.println("D_REPLACED " + id);
            continue;
          }
          Object e = make("passive.EntityPig");
          pos(e, x, z, 150.88, .09, -.32);
          set(e, "field_70126_B", 0f);
          set(e, "field_70177_z", 0f);
          sample(id, "pre", e, x, z);
          call(
              b,
              "func_149670_a",
              sig(world, int.class, int.class, int.class, entity),
              w,
              x,
              y,
              z,
              e);
          sample(id, "post", e, x, z);
          Field web = entity.getDeclaredField("field_70134_J");
          web.setAccessible(true);
          System.out.println("META_D " + id + " " + web.getBoolean(e));
        } catch (Exception ex) {
          System.out.println("D_META_ERROR " + id + " " + ex + " " + ex.getCause());
        }
      }
    }
  }

  void depthTests() throws Exception {
    int index = 0;
    for (Object b : (Iterable<?>) reg) {
      String key = (String) call(reg, "func_148750_c", sig(Object.class), b);
      if (!key.startsWith("MFQM:")) continue;
      int x = 416 + 8 * (index % 10), z = 416 + 8 * (index / 10);
      index++;
      if (key.startsWith("MFQM:Temp")) {
        put(x, y, z + 1, key.endsWith("Meat") ? "MFQM:MeatWall" : "MFQM:BlossomBlock", 6);
        put(x, y, z, key, 0);
      } else place(x, z, key, 3, 0);
      if (at(x, z) != b) {
        System.out.println("REPLACED " + key);
        continue;
      }
      for (double d : new double[] {.12, .55, .96}) {
        for (double vx : new double[] {0, .09}) {
          for (double vy : new double[] {-.32, 0, .25}) {
            Object e = make("passive.EntityPig");
            pos(e, x, z, 151 - d, vx, vy);
            set(e, "field_70126_B", 0f);
            set(e, "field_70177_z", 0f);
            String id = key + "/" + d + "/" + vx + "/" + vy;
            sample(id, "pre", e, x, z);
            call(
                at(x, z),
                "func_149670_a",
                sig(world, int.class, int.class, int.class, entity),
                w,
                x,
                y,
                z,
                e);
            sample(id, "post", e, x, z);
            Field web = entity.getDeclaredField("field_70134_J");
            web.setAccessible(true);
            System.out.println("DEPTH_D " + id + " " + web.getBoolean(e));
          }
        }
      }
    }
  }

  void sweep() throws Exception {
    int i = 0;
    for (Object b : (Iterable<?>) reg) {
      String key = (String) call(reg, "func_148750_c", sig(Object.class), b);
      if (!key.startsWith("MFQM:")) continue;
      for (int meta : new int[] {0, 1, 3, 7, 15}) {
        int x = 320 + 4 * (i % 20), z = 320 + 4 * (i / 20);
        i++;
        try {
          put(x, y - 1, z, "minecraft:stone", 0);
          put(x, y, z, key, meta);
          Object actual = at(x, z);
          Object box =
              call(
                  actual, "func_149668_a", sig(world, int.class, int.class, int.class), w, x, y, z);
          call(
              actual,
              "func_149719_a",
              sig(mc("world.IBlockAccess"), int.class, int.class, int.class),
              w,
              x,
              y,
              z);
          String id = key + "/" + meta;
          System.out.println(
              "SHAPE "
                  + id
                  + " "
                  + call(reg, "func_148750_c", sig(Object.class), actual)
                  + " "
                  + call(w, "func_72805_g", sig(int.class, int.class, int.class), x, y, z)
                  + " "
                  + call(actual, "func_149669_A", sig())
                  + " "
                  + (box == null ? "none" : get(box, "field_72337_e")));
          if (meta != 0 || b != actual) continue;
          for (String kind : new String[] {"passive.EntityPig", "Item", "item.EntityBoat"}) {
            Object e = make(kind);
            pos(e, x, z, 150.65, .08, -.22);
            set(e, "field_70126_B", 0f);
            set(e, "field_70177_z", 0f);
            sample(id + "/" + kind, "before", e, x, z);
            call(
                actual,
                "func_149670_a",
                sig(world, int.class, int.class, int.class, entity),
                w,
                x,
                y,
                z,
                e);
            sample(id + "/" + kind, "after", e, x, z);
          }
        } catch (Exception problem) {
          System.out.println(
              "FAILED_SHAPE " + key + " " + meta + " " + problem + " " + problem.getCause());
        }
      }
    }
  }

  void move(Object e, double x, double dy, double z) throws Exception {
    call(e, "func_70091_d", sig(double.class, double.class, double.class), x, dy, z);
  }

  void matrix() throws Exception {
    boolean shallow = "shift".equals(System.getenv("ORA_D_CASE"));
    String q = "MFQM:Quicksand", s = "MFQM:SoftQuicksand";
    for (int i = 0; i < 6; i++) {
      int x = 128 + i * 8, z = 128;
      put(x, y, z, i == 3 ? s : q, 0);
      if (i < 2) put(x, y + 1, z, i == 0 ? q : s, 0);
      if (i == 2 || i == 3 || i == 5) put(x + 1, y, z, i == 3 ? q : s, 0);
      if (i == 4) put(x, y, z, s, 0);
      if (i == 5)
        for (int a = 0; a < 2; a++)
          for (int h = 0; h < 2; h++)
            for (int c = 0; c < 2; c++) put(x + a, y + h, z + c, (a + h + c) % 2 == 0 ? q : s, 0);
      Object e = make("passive.EntityPig");
      pos(e, x, z, i < 2 || i == 5 ? 150.6 : 150.35, .12, -.4);
      if (i == 2 || i == 3 || i == 5)
        call(
            e,
            "func_70107_b",
            sig(double.class, double.class, double.class),
            x + 1.,
            i == 5 ? 150.6 : 150.35,
            z + (i == 5 ? 1. : .5));
      if (shallow) {
        call(
            e,
            "func_70107_b",
            sig(double.class, double.class, double.class),
            (Double) get(e, "field_70165_t"),
            150.89,
            (Double) get(e, "field_70161_v"));
        set(e, "field_70167_r", 151.28);
      }
      for (int m = 0; m < 2; m++) {
        sample("case" + i, "in" + m, e, x, z);
        move(e, .04, -.01, 0.);
        sample("case" + i, "out" + m, e, x, z);
      }
    }
    System.out.println("END_MATRIX");
  }

  void pull() throws Exception {
    if ("shift".equals(System.getenv("ORA_D_CASE"))) return;
    int idx = 0;
    for (String name : new String[] {"Hook", "Rope", "Rescue"})
      for (String scene : new String[] {"air", "shallow", "deep", "edge"}) {
        int x = 224 + idx++ * 6, z = 256;
        if (!scene.equals("air")) place(x, z, "MFQM:Quicksand", 3, 0);
        if (scene.equals("edge"))
          for (int h = 0; h < 3; h++) put(x + 1, y - h, z, "MFQM:SoftQuicksand", 0);
        Object e = make("passive.EntityPig"), p = make("Player");
        double py = scene.equals("deep") ? 149.7 : 150.55;
        pos(e, x, z, py, 0., 0.);
        if (scene.equals("edge"))
          call(
              e, "func_70107_b", sig(double.class, double.class, double.class), x + 1., py, z + .5);
        pos(p, x + 2, z, py + 1., 0., 0.);
        Object tool =
            Class.forName("MoreFunQuicksandMod.main.entity.Entity" + name)
                .getConstructor(world)
                .newInstance(w);
        Object item =
            Class.forName("MoreFunQuicksandMod.main.MFQM")
                .getField((name.equals("Hook") ? "GrapplingHook" : name) + "Item")
                .get(null);
        Object stack = mc("item.ItemStack").getConstructor(mc("item.Item")).newInstance(item);
        Array.set(get(get(p, "field_71071_by"), "field_70462_a"), 0, stack);
        set(tool, "curPlayer", p);
        set(tool, "curGrabbed", e);
        set(tool, "curLen", 1.25);
        set(tool, "GrabType", 5);
        String id = name + "/" + scene;
        for (int step = 0; step < 4; step++) {
          sample(id, "before" + step, e, x, z);
          call(tool, "livingGrab", sig());
          sample(id, "pull" + step, e, x, z);
          move(
              e,
              (Double) get(e, "field_70159_w"),
              (Double) get(e, "field_70181_x"),
              (Double) get(e, "field_70179_y"));
          sample(id, "move" + step, e, x, z);
        }
      }
  }

  Object shooter, target, line, stack, item;
  int castX, castZ;

  boolean hand() {
    return "hand".equals(System.getenv("ORA_D_CASE"));
  }

  void fire() throws Exception {
    if (tick == 1) {
      world = mc("world.World");
      entity = mc("entity.Entity");
      block = mc("block.Block");
      reg = block.getField("field_149771_c").get(null);
      Object spawn = call(w, "func_72861_E", sig());
      castX = (Integer) get(spawn, "field_71574_a");
      castZ = (Integer) get(spawn, "field_71573_c");
      shooter = make("Player");
      set(get(shooter, "field_71075_bZ"), "field_75102_a", false);
    }
    int k = (tick - 1) / 36, phase = (tick - 1) % 36, x = castX + (k - 4) * 9, z = castZ;
    String name =
        ("rescue".equals(System.getenv("ORA_D_CASE")) || hand())
            ? "Rescue"
            : k < 4 ? "Hook" : "Rope";
    String id = name + "/" + new String[] {"air", "shallow", "deep", "edge"}[k % 4];
    if (phase == 0) {
      line = null;
      for (int a = -3; a <= 3; a++)
        for (int c = -3; c <= 3; c++) put(x + a, y, z + c, "minecraft:stone", 0);
      target = make("passive.EntityPig");
      pos(target, x, z, 151, 0, 0);
      call(w, "func_72838_d", sig(entity), target);
      pos(shooter, x, z - 4, 151, 0, 0);
      set(shooter, "field_70177_z", 0f);
      set(shooter, "field_70125_A", 14f);
      item =
          Class.forName("MoreFunQuicksandMod.main.MFQM")
              .getField((name.equals("Hook") ? "GrapplingHook" : name) + "Item")
              .get(null);
      stack = mc("item.ItemStack").getConstructor(mc("item.Item")).newInstance(item);
      Array.set(get(get(shooter, "field_71071_by"), "field_70462_a"), 0, stack);
      if (hand()) {
        pos(shooter, x, z - 2, 151, 0, 0);
        call(shooter, "func_70095_a", sig(boolean.class), true);
        Array.set(get(get(shooter, "field_71071_by"), "field_70462_a"), 0, null);
        Object ev =
            Class.forName("net.minecraftforge.event.entity.player.EntityInteractEvent")
                .getConstructor(mc("entity.player.EntityPlayer"), entity)
                .newInstance(shooter, target);
        Object bus =
            Class.forName("net.minecraftforge.common.MinecraftForge")
                .getField("EVENT_BUS")
                .get(null);
        call(bus, "post", sig(cpw.mods.fml.common.eventhandler.Event.class), ev);
        stack = Array.get(get(get(shooter, "field_71071_by"), "field_70462_a"), 0);
      } else use();
      for (Object e : (List<?>) get(w, "field_72996_f"))
        if (e.getClass().getSimpleName().equals("Entity" + name) && get(e, "curPlayer") == shooter)
          line = e;
    }
    if (phase == 7 && k % 4 != 0) {
      place(x, z, "MFQM:Quicksand", 3, 0);
      if (k % 4 == 3) for (int h = 0; h < 3; h++) put(x, y - h, z - 1, "MFQM:SoftQuicksand", 0);
      pos(target, x, z, k % 4 == 2 ? 149.7 : 150.6, 0, 0);
      if (k % 4 == 3)
        call(
            target,
            "func_70107_b",
            sig(double.class, double.class, double.class),
            x + .5,
            150.6,
            (double) z);
    }
    if (phase >= 9 && phase <= 17) move(shooter, 0, 0, -.12);
    if (phase == 28) {
      if (hand()) Array.set(get(get(shooter, "field_71071_by"), "field_70462_a"), 0, null);
      else use();
    }
    sample(id, "target", target, x, z);
    sample(id, "actor", shooter, x, z);
    if (line != null)
      System.out.println(
          "CAST_D "
              + id
              + " "
              + phase
              + " "
              + get(line, "GrabType")
              + " "
              + (get(line, "curGrabbed") == target)
              + " "
              + get(line, "curLen")
              + " "
              + get(line, "field_70128_L")
              + " "
              + call(stack, "func_77960_j", sig()));
  }

  void use() throws Exception {
    call(
        item,
        "func_77659_a",
        sig(mc("item.ItemStack"), world, mc("entity.player.EntityPlayer")),
        stack,
        w,
        shooter);
  }

  void init() throws Exception {
    world = mc("world.World");
    entity = mc("entity.Entity");
    block = mc("block.Block");
    reg = block.getField("field_149771_c").get(null);
    if (!Boolean.getBoolean("ora.details")) {
      if ("meta".equals(System.getenv("ORA_D_CASE"))) {
        metaTests();
        return;
      }
      if ("depth".equals(System.getenv("ORA_D_CASE"))) {
        depthTests();
        return;
      }
      matrix();
      pull();
      if (!"shift".equals(System.getenv("ORA_D_CASE"))) sweep();
      return;
    }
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
          }) {
        for (int layers : new int[] {4, 5}) {
          int x = sx + (idx % 10 - 5) * 8, z = sz + (idx / 10 - 4) * 8;
          idx++;
          for (int a = -2; a <= 2; a++)
            for (int b = -2; b <= 2; b++)
              call(
                  w,
                  "func_147465_d",
                  sig(int.class, int.class, int.class, block, int.class, int.class),
                  x + a,
                  y - 4,
                  z + b,
                  material("minecraft:stone"),
                  0,
                  2);
          place(x, z, mat, 4, 0);
          Object e = make(kind);
          pos(e, x, z, y + 1.4, 0., -.12);
          if (!(Boolean) call(w, "func_72838_d", sig(entity), e))
            throw new IllegalStateException(kind);
          if (Boolean.getBoolean("ora.details") && kind.equals("item.EntityBoat") && layers == 5) {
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
    boolean rescue = ("rescue".equals(System.getenv("ORA_D_CASE")) || hand());
    boolean cast = rescue || "cast".equals(System.getenv("ORA_D_CASE"));
    boolean idle = "idle".equals(System.getenv("ORA_D_CASE"));
    tick++;
    if (cast) {
      fire();
      if (tick < (rescue ? 144 : 288)) return;
    } else if (tick == 1) init();
    if (Boolean.getBoolean("ora.details") && !idle && tick % 500 == 0)
      call(w, "func_82742_i", sig());
    for (Object e : active.keySet()) {
      int[] c = cells.get(e);
      sample(active.get(e), "world", e, c[0], c[1]);
      if (Boolean.getBoolean("ora.details") && active.get(e).contains("EntityBoat")) {
        Field web = entity.getDeclaredField("field_70134_J");
        web.setAccessible(true);
        Object rider = riders.get(e);
        System.out.println(
            "BOAT_D "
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
    if (tick == (idle ? 1400 : 2300) || !Boolean.getBoolean("ora.details")) {
      Files.write(Paths.get("observation.json"), new Gson().toJson(rows).getBytes("UTF-8"));
      System.out.println("ORA_D_COMPLETE " + rows.size());
      System.out.println("ORA_B_COMPLETE server");
      call(
          mc("server.MinecraftServer").getMethod("func_71276_C").invoke(null),
          "func_71263_m",
          sig());
    }
  }
}
