package ora.client;

import com.google.gson.Gson;
import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.*;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.nio.file.*;
import java.util.*;

@Mod(modid = "orafvisual", name = "ORA visual", version = "1")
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
    net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(this);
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


  int end = 448;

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
    if (side.equals("server") && n % 40 == 0) System.out.println("F_STATE " + row);
  }

  void stage(Object w, Object p, String mat, double h) throws Exception {
    Object b =
        mat.equals("stone") ? mc("init.Blocks").getField("field_150348_b").get(null) : mat.equals("water")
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
              k == -3 ? stone : (n<315 && Math.max(Math.abs(i),Math.abs(j))<2 ? mc("init.Blocks").getField("field_150350_a").get(null) : b),
              0,
              2);
    call(p, "func_70634_a", sig(double.class, double.class, double.class), x + .5, h, z + .5);
    System.out.println("F_STAGE " + n + " " + mat + " " + h);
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

    if(n>=45 && (n-45)%45==0) stage(w,p,new String[]{"air","air","stone","QuicksandBlock","MudBlock","SoftQuicksandBlock","QuicksandBlock","MudBlock","air"}[(n-45)/45],148.1);
    sample("server",w,p);
  }

  int view;
  @SubscribeEvent(priority=cpw.mods.fml.common.eventhandler.EventPriority.HIGHEST) public void early(net.minecraftforge.client.event.RenderWorldLastEvent e)throws Exception{matrix("before");}
 @SubscribeEvent(priority=cpw.mods.fml.common.eventhandler.EventPriority.LOWEST) public void late(net.minecraftforge.client.event.RenderWorldLastEvent e)throws Exception{matrix("after");}
 void matrix(String when)throws Exception{
    if(n<45)return;
    java.nio.FloatBuffer m=org.lwjgl.BufferUtils.createFloatBuffer(16);
    org.lwjgl.opengl.GL11.glGetFloat(2982,m);
    rows.add(Arrays.asList(when,n,frame,view,get(get(mc("client.Minecraft").getMethod("func_71410_x").invoke(null),"field_71474_y"),"field_74320_O"),mod().getField("QSThirdPerson").getBoolean(null),m.get(12),m.get(13),m.get(14)));
  }
  @SubscribeEvent public void sound(net.minecraftforge.client.event.sound.PlaySoundEvent17 e)throws Exception{
    rows.add(Arrays.asList("sound",n,frame,get(e,"name")));
  }
  @SubscribeEvent public void pixels(TickEvent.RenderTickEvent e)throws Exception{
    if(n<45||e.phase!=TickEvent.Phase.END)return;
    java.nio.ByteBuffer rgb=org.lwjgl.BufferUtils.createByteBuffer(4);
    org.lwjgl.opengl.GL11.glReadPixels(300,180,1,1,6408,5121,rgb);
    rows.add(Arrays.asList("pixel",n,frame,view,rgb.get(0)&255,rgb.get(1)&255,rgb.get(2)&255));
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
      call(c, "func_71371_a", sig(String.class, String.class, s), "ora-f", "ora-f", settings);
    }
    if (n < 1) return;
    Object p = get(c, "field_71439_g");
    if (p == null) return;
    frame++;
    Object w=get(c,"field_71441_e");
    if(n>=180 && n<225 && !fired && call(w,"func_147439_a",sig(int.class,int.class,int.class),x+2,150,z)==mod().getField("QuicksandBlock").get(null)){
     fired=true;
     for(float volume:new float[]{.4f,.401f}){
       rows.add(Arrays.asList("pre",n,volume,count(w),System.nanoTime()));
       mod().getMethod("spawnQSBubble",mc("world.World"),double.class,double.class,double.class,mc("block.Block"),int.class,float.class)
       .invoke(null,w,x+2.5,151.0,z+.5,mod().getField("QuicksandBlock").get(null),0,volume);
       rows.add(Arrays.asList("post",n,volume,count(w),System.nanoTime()));
     }
    }
    if(fired && n<=315)rows.add(Arrays.asList("live",n,frame,count(w),System.nanoTime()));
    Object opt=get(c,"field_71474_y");
    view=(n/15)%3;
    opt.getClass().getField("field_74320_O").setInt(opt,view);
    sample("client", get(c, "field_71441_e"), p);
    if (n >= end) {
      Files.write(Paths.get("observation.json"), new Gson().toJson(rows).getBytes("UTF-8"));
      System.out.println("ORA_F_PLAYER " + rows.size());
      System.out.println("ORA_B_COMPLETE client");
      call(c, "func_71400_g", sig());
    }
  }

 boolean fired;
 int count(Object w)throws Exception {
  int count=0;
  for(Object e:(List<?>)get(w,"field_72996_f")){
   if(e.getClass().getName().endsWith(".EntityBubble")){
     rows.add(Arrays.asList("bubble",n,frame,get(e,"field_70165_t"),get(e,"field_70163_u"),get(e,"field_70161_v"),get(e,"size"),get(e,"liveTime"),get(e,"ticksWorld"),org.lwjgl.Sys.getTime()));
     count++;
   }
  }
  return count;
 }
}
