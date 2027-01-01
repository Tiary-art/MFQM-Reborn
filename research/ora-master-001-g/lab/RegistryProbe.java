package ora.motion;

import com.google.gson.Gson;
import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.*;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;

@Mod(modid = "oragprobe", name = "ORA G lab", version = "1", dependencies = "after:MFQM")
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

  @Mod.EventHandler
  public void setup(FMLInitializationEvent e) {
    FMLCommonHandler.instance().bus().register(this);
  }

  @SubscribeEvent
  public void sample(TickEvent.WorldTickEvent event) throws Exception {
    if (event.phase != TickEvent.Phase.END) return;
    boolean life = false;
    w = event.world;
    if ((Boolean) get(w, "field_72995_K")
        || (Integer) get(get(w, "field_73011_w"), "field_76574_g") != 0
        || ++tick > (life ? 32 : 1)) return;
    world = mc("world.World");
    entity = mc("entity.Entity");
    block = mc("block.Block");
    reg = block.getField("field_149771_c").get(null);
 Class<?> gen=Class.forName("MoreFunQuicksandMod.main.CustomWorldGen");
 Object instance=gen.newInstance();
 String[] keys={"minecraft:stone","minecraft:dirt","minecraft:grass","minecraft:sand","minecraft:water","minecraft:air","MFQM:Mud","MFQM:Quicksand","MFQM:Morass"};
 for(String key:keys){
 if(material(key)==null)throw new AssertionError(key);
 place(0,0,key,1,0);
 if(at(0,0)!=material(key))throw new AssertionError("replaced "+key);
 for(String test:new String[]{"validGroundMaterial","validCaveMaterial","validFallingMaterial","validWaterMaterial","validMorassMaterial","validSandMaterial"}){
 for(int variant=0;variant<(test.equals("validSandMaterial")?2:1);variant++){
 boolean sand=test.equals("validSandMaterial");
 Method m=gen.getDeclaredMethod(test,sand?sig(boolean.class,int.class,int.class,int.class,world):sig(int.class,int.class,int.class,world));
 m.setAccessible(true);
 rows.add(Arrays.asList(key,test,variant,m.invoke(instance,sand?new Object[]{variant==1,0,y,0,w}:new Object[]{0,y,0,w})));
 }
 }
 }
 for(String tool:new String[]{"Rope","Hook","Rescue"}){
 Class<?> message=Class.forName("MoreFunQuicksandMod.main."+tool+"Message");
 for(float len:new float[]{0,1.25f,24,64}){
 Object orig=message.getConstructor(float.class).newInstance(len),copy=message.newInstance();
 io.netty.buffer.ByteBuf buf=io.netty.buffer.Unpooled.buffer();
 try{
 call(orig,"toBytes",sig(io.netty.buffer.ByteBuf.class),buf);
 int bytes=buf.readableBytes();
 call(copy,"fromBytes",sig(io.netty.buffer.ByteBuf.class),buf);
 Field f=message.getDeclaredField("Len");f.setAccessible(true);
 if(f.getFloat(copy)!=len||bytes!=4||buf.readableBytes()!=0)throw new AssertionError(tool);
 rows.add(Arrays.asList(tool,len,bytes,f.getFloat(copy)));
 }finally{buf.release();}
 }
 }
    Files.write(Paths.get("observation.json"), new Gson().toJson(rows).getBytes("UTF-8"));
    System.out.println("ORA_B_COMPLETE server");
    call(
        mc("server.MinecraftServer").getMethod("func_71276_C").invoke(null), "func_71263_m", sig());
  }
}
