package ora.motion;

import com.google.gson.Gson;
import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.*;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

@Mod(modid = "oraestate", name = "ORA E state lab", version = "1", dependencies = "after:MFQM")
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

  @Mod.EventHandler
  public void setup(FMLInitializationEvent e) {
    FMLCommonHandler.instance().bus().register(this);
  }

  @SubscribeEvent
  public void sample(TickEvent.WorldTickEvent event) throws Exception {
    if (event.phase != TickEvent.Phase.END) return;
    boolean life = System.getenv("ORA_E_LIFE") != null;
    w = event.world;
    if ((Boolean) get(w, "field_72995_K")
        || (Integer) get(get(w, "field_73011_w"), "field_76574_g") != 0
        || ++tick > (life ? 32 : 1)) return;
    world = mc("world.World");
    entity = mc("entity.Entity");
    block = mc("block.Block");
    reg = block.getField("field_149771_c").get(null);
    Class<?> mod = Class.forName("MoreFunQuicksandMod.main.MFQM");
    Class<?> pc = mc("entity.player.EntityPlayer");
    Object p = make("Player");
    Object a =
        Class.forName("MoreFunQuicksandMod.main.CustomVarPlayer")
            .getMethod("get", pc)
            .invoke(null, p);
    Class<?> ev =
        Class.forName("net.minecraftforge.event.entity.living.LivingEvent$LivingUpdateEvent");
    Object air = Class.forName("MoreFunQuicksandMod.main.AirEvent").newInstance();
    if (life) {
      long t = (Long) call(w, "func_82737_E", sig());
      Object muddy = Class.forName("MoreFunQuicksandMod.main.MuddyEvent").newInstance();
      Object update = ev.getConstructor(mc("entity.EntityLivingBase")).newInstance(p);
      Field wet = entity.getDeclaredField("field_70171_ac");
      wet.setAccessible(true);
      for (String id : new String[] {"minecraft:air", "MFQM:LiquidMire0", "MFQM:LiquidMire1"}) {
        int x = id.equals("minecraft:air") ? 600 : id.endsWith("0") ? 610 : 620;
        if (tick == 1) place(x, 304, id, 3, 0);
        pos(p, x, 304, 149.25, 0, 0);
        for (boolean flag : new boolean[] {false, true}) {
          wet.setBoolean(p, flag);
          call(a, "setMuddyTime", sig(int.class), 1200);
          call(a, "setMuddyLevel", sig(int.class), 9);
          call(a, "setMuddyType", sig(int.class), 4);
          call(muddy, "onLivingUpdateEvent", sig(ev), update);
          rows.add(
              Arrays.asList(
                  "wash",
                  t,
                  id,
                  flag,
                  call(p, "func_70026_G", sig()),
                  call(a, "getMuddyLevel", sig()),
                  call(a, "getMuddyTime", sig())));
        }
      }
      for (boolean creative : new boolean[] {false, true}) {
        set(get(p, "field_71075_bZ"), "field_75102_a", creative);
        mod.getMethod("setMuddyAir", entity, int.class).invoke(null, p, -1);
        Object hit = mod.getMethod("isDrowning", entity).invoke(null, p);
        rows.add(
            Arrays.asList(
                "drown", t, creative, hit, mod.getMethod("getMuddyAir", entity).invoke(null, p)));
      }
      if (tick < 32) return;
      set(get(p, "field_71075_bZ"), "field_75102_a", false);
      Class<?> death = Class.forName("net.minecraftforge.event.entity.living.LivingDeathEvent"),
          damage = mc("util.DamageSource");
      Object eventDeath =
          death
              .getConstructor(mc("entity.EntityLivingBase"), damage)
              .newInstance(p, damage.getField("field_76369_e").get(null));
      call(muddy, "onLivingDeathEvent", sig(death), eventDeath);
      rows.add(
          Arrays.asList(
              "death",
              t,
              call(a, "getData", sig()),
              call(a, "getMuddyLevel", sig()),
              call(a, "getMuddyType", sig()),
              call(a, "getMuddyTime", sig())));
    } else {
      int ix = 0;
      for (String id :
          new String[] {
            "Quicksand",
            "SoftQuicksand",
            "Mud",
            "Morass",
            "Bog",
            "LiquidMire0",
            "LiquidMire1",
            "Acid",
            "SoftSnow",
            "SinkingClay",
            "Tar",
            "Honey",
            "Larvae",
            "Wax",
            "DryQuicksand"
          }) {
        int x = 304 + 8 * ix++, z = 304;
        place(x, z, "MFQM:" + id, 3, 0);
        Object b = at(x, z);
        if (b != material("MFQM:" + id)) throw new IllegalStateException(id);
        for (String kind : new String[] {"pig", "player", "boots"}) {
          Object e = kind.equals("pig") ? make("passive.EntityPig") : p;
          if (e == p) {
            Object item = mod.getField("WadingBoots").get(null);
            Object stack = mc("item.ItemStack").getConstructor(mc("item.Item")).newInstance(item);
            Array.set(
                get(get(p, "field_71071_by"), "field_70460_b"),
                0,
                kind.equals("boots") ? stack : null);
          }
          for (double d : new double[] {.05, .45, 1.1, 1.8, 2.4}) {
            pos(e, x, z, 151 - d, 0, 0);
            mod.getMethod("setMuddyAir", entity, int.class).invoke(null, e, 120);
            Object update = ev.getConstructor(mc("entity.EntityLivingBase")).newInstance(e);
            call(air, "onLivingUpdateEvent", sig(ev), update);
            Object after = mod.getMethod("getMuddyAir", entity).invoke(null, e);
            Object first = null, second = null;
            if (e == p) {
              call(a, "setMuddyTime", sig(int.class), 0);
              call(a, "setMuddyLevel", sig(int.class), 0);
              call(a, "setMuddyType", sig(int.class), 0);
              try {
                Method m =
                    b.getClass()
                        .getMethod("checkPlayerMuddy", pc, int.class, int.class, int.class, world);
                m.invoke(b, p, x, y, z, w);
                first = call(a, "getData", sig());
                m.invoke(b, p, x, y, z, w);
                second = call(a, "getData", sig());
              } catch (NoSuchMethodException absent) {
              }
            }
            rows.add(
                Arrays.asList(
                    id,
                    kind,
                    d,
                    call(e, "func_70047_e", sig()),
                    after,
                    first,
                    second,
                    call(w, "func_72805_g", sig(int.class, int.class, int.class), x, y, z)));
          }
        }
      }
    }
    Files.write(Paths.get("observation.json"), new Gson().toJson(rows).getBytes("UTF-8"));
    System.out.println("ORA_B_COMPLETE server");
    call(
        mc("server.MinecraftServer").getMethod("func_71276_C").invoke(null), "func_71263_m", sig());
  }
}
