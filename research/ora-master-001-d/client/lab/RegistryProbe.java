package ora.client;

import com.google.gson.Gson;
import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.*;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.nio.file.*;
import java.util.*;

@Mod(modid = "oradplayer", name = "ORA player", version = "1")
public class RegistryProbe {
  int ticks;
  volatile int frame;
  volatile String input = "none";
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

  void sample(String side, Object w, Object e) throws Exception {
    rows.add(
        Arrays.asList(
            side,
            n,
            frame,
            call(w, "func_82737_E", sig()),
            get(e, "field_70165_t"),
            get(e, "field_70163_u"),
            get(e, "field_70161_v"),
            get(e, "field_70159_w"),
            get(e, "field_70181_x"),
            get(e, "field_70179_y"),
            get(e, "field_70122_E"),
            get(e, "field_70143_R"),
            call(e, "func_70093_af", sig()),
            get(get(e, "field_70121_D"), "field_72338_b"),
            call(w, "func_147439_a", sig(int.class, int.class, int.class), x, y, z)
                .getClass()
                .getSimpleName(),
            System.nanoTime(),
            input,
            get(e, "field_70177_z"),
            get(e, "field_70154_o") != null,
            get(e, "field_70128_L")));
  }

  @SubscribeEvent
  public void world(TickEvent.WorldTickEvent event) throws Exception {
    if (event.phase != TickEvent.Phase.END || n >= 450) return;
    Object w = get(event, "world");
    if ((Boolean) get(w, "field_72995_K")
        || (Integer) get(get(w, "field_73011_w"), "field_76574_g") != 0) return;
    List<?> players = (List<?>) get(w, "field_73010_i");
    if (players.isEmpty()) return;
    Object p = players.get(0);
    if (++n == 1) {
      x = (int) Math.floor((Double) get(p, "field_70165_t"));
      z = (int) Math.floor((Double) get(p, "field_70161_v"));
      Object q =
          Class.forName("MoreFunQuicksandMod.main.MFQM").getField("QuicksandBlock").get(null);
      Object stone = mc("init.Blocks").getField("field_150348_b").get(null);
      for (int i = -4; i <= 4; i++)
        for (int j = -4; j <= 4; j++)
          for (int h = -3; h <= 0; h++)
            call(
                w,
                "func_147465_d",
                sig(int.class, int.class, int.class, mc("block.Block"), int.class, int.class),
                x + i,
                y + h,
                z + j,
                h == -3 ? stone : q,
                0,
                2);
    }
    if (n == 50)
      call(
          p,
          "func_70634_a",
          sig(double.class, double.class, double.class),
          x + .5,
          y + 4.0,
          z + .5);
    if (n == 210)
      call(
          p,
          "func_70634_a",
          sig(double.class, double.class, double.class),
          x + .5,
          y - .35,
          z + .5);
    if (n == 240) {
      for (int i = -3; i <= 3; i++)
        for (int j = -3; j <= 3; j++)
          for (int h = -2; h <= 0; h++)
            call(w, "func_147468_f", sig(int.class, int.class, int.class), x + i, y + h, z + j);
    }
    if (n == 285) {
      Object q =
          Class.forName("MoreFunQuicksandMod.main.MFQM").getField("QuicksandBlock").get(null);
      for (int i = -8; i <= 8; i++)
        for (int j = -8; j <= 8; j++)
          for (int h = -2; h <= 0; h++)
            call(
                w,
                "func_147465_d",
                sig(int.class, int.class, int.class, mc("block.Block"), int.class, int.class),
                x + i,
                y + h,
                z + j,
                q,
                0,
                2);
      Object boat = mc("entity.item.EntityBoat").getConstructor(mc("world.World")).newInstance(w);
      call(
          boat,
          "func_70107_b",
          sig(double.class, double.class, double.class),
          x + .5,
          y + 1.35,
          z + .5);
      call(w, "func_72838_d", sig(mc("entity.Entity")), boat);
      call(p, "func_70078_a", sig(mc("entity.Entity")), boat);
    }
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
      call(c, "func_71371_a", sig(String.class, String.class, s), "ora-d", "ora-d", settings);
    }
    if (n < 1) return;
    Object p = get(c, "field_71439_g");
    if (p == null) return;
    frame++;
    Object controls = get(c, "field_71474_y");
    int mark = n;
    input =
        mark >= 75 && mark < 110
            ? "forward"
            : mark >= 110 && mark < 145
                ? "jump"
                : mark >= 145 && mark < 180
                    ? "sneak"
                    : mark >= 310 && mark < 390 ? "drive" : "stop";
    if (mark >= 340 && mark < 370)
      p.getClass().getField("field_70177_z").setFloat(p, 3f * (mark - 340));
    for (String key : new String[] {"field_74314_A", "field_74311_E", "field_74351_w"}) {
      int code = (Integer) call(get(controls, key), "func_151463_i", sig());
      boolean pressed =
          key.endsWith("A")
              ? input.equals("jump")
              : key.endsWith("E")
                  ? input.equals("sneak")
                  : input.equals("forward") || input.equals("drive");
      mc("client.settings.KeyBinding")
          .getMethod("func_74510_a", int.class, boolean.class)
          .invoke(null, code, pressed);
    }
    sample("client", get(c, "field_71441_e"), p);
    if (n >= 450) {
      Files.write(Paths.get("observation.json"), new Gson().toJson(rows).getBytes("UTF-8"));
      System.out.println("ORA_D_PLAYER " + rows.size());
      System.out.println("ORA_B_COMPLETE client");
      call(c, "func_71400_g", sig());
    }
  }
}
