package ora.client;

import com.google.gson.Gson;
import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.*;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.nio.file.*;
import java.util.*;

@Mod(modid = "oraestate", name = "ORA state", version = "1")
public class RegistryProbe {
  int ticks;
  volatile int frame;
  volatile int n;
  int x, z, y = 150;
  List<List<Object>> rows = Collections.synchronizedList(new ArrayList<>());

  static Class<?> mc(String s) throws Exception {
    return Class.forName("net.minecraft." + s);
  }

  static Object get(Object e, String f) throws Exception {
    return e.getClass().getField(f).get(e);
  }

  static Object call(Object e, String name, Class<?>[] types, Object... args) throws Exception {
    return e.getClass().getMethod(name, types).invoke(e, args);
  }

  static Class<?>[] sig(Class<?>... s) {
    return s;
  }

  @Mod.EventHandler
  public void setup(FMLInitializationEvent e) {
    FMLCommonHandler.instance().bus().register(this);
  }

  Class<?> mod() throws Exception {
    return Class.forName("MoreFunQuicksandMod.main.MFQM");
  }

  Object props(Object p) throws Exception {
    return Class.forName("MoreFunQuicksandMod.main.CustomVarPlayer")
        .getMethod("get", mc("entity.player.EntityPlayer"))
        .invoke(null, p);
  }

  boolean controlled = System.getenv("ORA_E_CONTROL") != null;
  int end = controlled ? 260 : 620;

  void sample(String side, Object w, Object p) throws Exception {
    Object a = props(p);
    Object custom = mod().getMethod("getMuddyAir", mc("entity.Entity")).invoke(null, p);
    List<Object> row =
        Arrays.asList(
            side,
            n,
            frame,
            call(w, "func_82737_E", sig()),
            get(p, "field_70163_u"),
            call(p, "func_70047_e", sig()),
            call(p, "func_70086_ai", sig()),
            custom,
            call(p, "func_110143_aJ", sig()),
            call(p, "func_70026_G", sig()),
            a == null ? null : call(a, "getData", sig()),
            get(get(p, "field_71075_bZ"), "field_75102_a"),
            System.nanoTime());
    rows.add(row);
    if (side.equals("server") && n % 40 == 0) System.out.println("E_STATE " + row);
  }

  void stage(Object w, Object p, String mat, double h) throws Exception {
    Object b =
        mat.equals("water")
            ? mc("init.Blocks").getField("field_150355_j").get(null)
            : mat.equals("air")
                ? mc("init.Blocks").getField("field_150350_a").get(null)
                : mod().getField(mat).get(null);
    Object stone = mc("init.Blocks").getField("field_150348_b").get(null);
    for (int i = -2; i <= 2; i++)
      for (int j = -2; j <= 2; j++)
        for (int k = -3; k <= 0; k++)
          call(
              w,
              "func_147465_d",
              sig(int.class, int.class, int.class, mc("block.Block"), int.class, int.class),
              x + i,
              y + k,
              z + j,
              k == -3 ? stone : b,
              0,
              2);
    call(p, "func_70634_a", sig(double.class, double.class, double.class), x + .5, h, z + .5);
    System.out.println("E_STAGE " + n + " " + mat + " " + h);
  }

  @SubscribeEvent
  public void world(TickEvent.WorldTickEvent event) throws Exception {
    if (event.phase != TickEvent.Phase.END || n >= end) return;
    Object w = get(event, "world");
    if ((Boolean) get(w, "field_72995_K")
        || (Integer) get(get(w, "field_73011_w"), "field_76574_g") != 0) return;
    List<?> players = (List<?>) get(w, "field_73010_i");
    if (players.isEmpty()) return;
    Object p = players.get(0);
    n++;
    if (n == 1) {
      x = (int) Math.floor((Double) get(p, "field_70165_t"));
      z = (int) Math.floor((Double) get(p, "field_70161_v"));
    }
    if (controlled) {
      boolean enabled = mod().getField("QSAir").getBoolean(null);
      if (n == 55) {
        stage(w, p, "QuicksandBlock", 148.1);
        if (enabled)
          mod().getMethod("setMuddyAir", mc("entity.Entity"), int.class).invoke(null, p, 4);
      }
      if (n == 95) stage(w, p, "air", 148.1);
      if (n == 120) {
        get(p, "field_71075_bZ")
            .getClass()
            .getField("field_75102_a")
            .setBoolean(get(p, "field_71075_bZ"), true);
        stage(w, p, "QuicksandBlock", 148.1);
        if (enabled)
          mod().getMethod("setMuddyAir", mc("entity.Entity"), int.class).invoke(null, p, 0);
      }
      if (n == 155) {
        get(p, "field_71075_bZ")
            .getClass()
            .getField("field_75102_a")
            .setBoolean(get(p, "field_71075_bZ"), false);
        Class<?> pot = mc("potion.PotionEffect");
        call(
            p,
            "func_70690_d",
            sig(pot),
            pot.getConstructor(int.class, int.class, int.class).newInstance(13, 90, 0));
        if (enabled)
          mod().getMethod("setMuddyAir", mc("entity.Entity"), int.class).invoke(null, p, 3);
      }
      if (n == 190) stage(w, p, "air", 148.1);
      if (n == 225) {
        for (int i = 0; i <= 30; i++) {
          double delta = i / 10.;
          double ref =
              (Double) get(p, "field_70163_u") + (Float) call(p, "func_70047_e", sig()) - delta;
          System.out.println(
              "E_LEVEL "
                  + delta
                  + " "
                  + mod()
                      .getMethod(
                          "getMuddyLevel",
                          mc("entity.player.EntityPlayer"),
                          double.class,
                          mc("world.World"))
                      .invoke(null, p, ref, w));
        }
      }
      sample("server", w, p);
      return;
    }
    if (n == 45) stage(w, p, "QuicksandBlock", 150.9);
    if (n == 65) stage(w, p, "QuicksandBlock", 148.1);
    if (n == 150 && props(p) != null) {
      Object a = props(p), nbt = mc("nbt.NBTTagCompound").getConstructor().newInstance();
      call(a, "saveNBTData", sig(nbt.getClass()), nbt);
      Object before = call(a, "getData", sig());
      call(a, "setMuddyTime", sig(int.class), 0);
      Object cleared = call(a, "getData", sig());
      call(a, "loadNBTData", sig(nbt.getClass()), nbt);
      System.out.println("E_NBT " + before + " " + cleared + " " + call(a, "getData", sig()));
    }
    if (n == 400) stage(w, p, "air", 148.1);
    if (n == 470) stage(w, p, "water", 148.1);
    if (n == 590) stage(w, p, "SoftQuicksandBlock", 148.1);
    sample("server", w, p);
  }

  @SubscribeEvent
  public void client(TickEvent.ClientTickEvent e) throws Exception {
    if (e.phase != TickEvent.Phase.END) return;
    Object c = mc("client.Minecraft").getMethod("func_71410_x").invoke(null);
    if (++ticks == 40) {
      Object settingsObject = get(c, "field_71474_y");
      settingsObject.getClass().getField("field_82881_y").setBoolean(settingsObject, false);
      Class<?> s = mc("world.WorldSettings"),
          m = mc("world.WorldSettings$GameType"),
          t = mc("world.WorldType");
      Object settings =
          s.getConstructor(long.class, m, boolean.class, boolean.class, t)
              .newInstance(
                  42L,
                  m.getField("SURVIVAL").get(null),
                  false,
                  false,
                  t.getField("field_77138_c").get(null));
      call(c, "func_71371_a", sig(String.class, String.class, s), "ora-e", "ora-e", settings);
    }
    if (n < 1) return;
    Object p = get(c, "field_71439_g");
    if (p == null) return;
    frame++;
    sample("client", get(c, "field_71441_e"), p);
    if (n >= end) {
      Files.write(Paths.get("observation.json"), new Gson().toJson(rows).getBytes("UTF-8"));
      System.out.println("ORA_E_PLAYER " + rows.size());
      System.out.println("ORA_B_COMPLETE client");
      call(c, "func_71400_g", sig());
    }
  }
}
