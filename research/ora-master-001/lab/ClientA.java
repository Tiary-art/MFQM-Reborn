package ora.master;

import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.lang.reflect.*;
import java.util.*;

/** Integrated world spawns a real blob. Client listener observes ordinary world particle dispatch. */
@Mod(modid="oramasterclient",name="ORA Stage A client observer",version="1")
public class ClientA {
    private volatile boolean ready;
    private boolean hooked,spawned;
    private int clientTicks, observedTicks, particles;
    private static Class<?> mc(String s)throws Exception{return Class.forName("net.minecraft."+s);}
    private static Class<?> mod(String s)throws Exception{return Class.forName("MoreFunQuicksandMod.main."+s);}
    private static Object field(Object o,String n)throws Exception{return o.getClass().getField(n).get(o);}
    private static Object call(Object o,String n,Class<?>[] sig,Object... args)throws Exception{return o.getClass().getMethod(n,sig).invoke(o,args);}
    private static Class<?>[] types(Class<?>... s){return s;}
    @Mod.EventHandler public void init(FMLInitializationEvent e){FMLCommonHandler.instance().bus().register(this);}
    @SubscribeEvent public void worldTick(TickEvent.WorldTickEvent e)throws Exception{
        if(e.phase!=TickEvent.Phase.END || !ready || spawned)return;
        Object w=e.getClass().getField("world").get(e);
        if((boolean)field(w,"field_72995_K") || (int)field(field(w,"field_73011_w"),"field_76574_g")!=0)return;
        List<?> players=(List<?>)field(w,"field_73010_i");if(players.isEmpty())return;
        Object p=players.get(0);
        int x=(int)Math.floor((Double)field(p,"field_70165_t"))+3,y=(int)Math.floor((Double)field(p,"field_70163_u"))+1,z=(int)Math.floor((Double)field(p,"field_70161_v"));
        Object soft=mod("MFQM").getField("SoftQuicksandBlock").get(null);
        Object stone=mc("init.Blocks").getField("field_150348_b").get(null);
        for(int dx=-3;dx<=3;dx++)for(int dz=-3;dz<=3;dz++)for(int h=-2;h<=0;h++)
            call(w,"func_147465_d",types(int.class,int.class,int.class,mc("block.Block"),int.class,int.class),x+dx,y+h,z+dz,h==-2?stone:soft,0,2);
        Object blob=mod("entity.EntitySandBlob").getConstructor(mc("world.World")).newInstance(w);
        call(blob,"func_70107_b",types(double.class,double.class,double.class),x+.5,y+.45,z+.5);
        boolean ok=(boolean)call(w,"func_72838_d",types(mc("entity.Entity")),blob);
        System.out.println("CLIENT_A_SERVER_SPAWN "+x+" "+y+" "+z+" "+ok);
        if(!ok)throw new IllegalStateException("spawn failed");spawned=true;
    }
    @SubscribeEvent public void client(TickEvent.ClientTickEvent e)throws Exception{
        if(e.phase!=TickEvent.Phase.END)return;
        Object client=mc("client.Minecraft").getMethod("func_71410_x").invoke(null);
        if(++clientTicks==40){
            Class<?> settings=mc("world.WorldSettings"),mode=mc("world.WorldSettings$GameType"),type=mc("world.WorldType");
            Object config=settings.getConstructor(long.class,mode,boolean.class,boolean.class,type).newInstance(42L,mode.getField("CREATIVE").get(null),false,false,type.getField("field_77138_c").get(null));
            call(client,"func_71371_a",types(String.class,String.class,settings),"ora-lab","ora-lab",config);
        }
        Object world=field(client,"field_71441_e");if(world==null || field(client,"field_71439_g")==null)return;
        if(!hooked){
            Object mud=mod("MFQM").getField("MudBlock").get(null);
            Method can=mod("MFQM").getMethod("CanBeMudTentacles",mc("world.World"),int.class,int.class,int.class,mc("block.Block"),int.class);
            System.out.println("CLIENT_A_REMOTE "+can.invoke(null,world,1064,160,808,mud,3));
            Object manager=mc("client.renderer.entity.RenderManager").getField("field_78727_a").get(null);
            for(String name:new String[]{"EntityTentacles","EntityMudTentacles"}){
                Object tent=mod("entity."+name).getConstructor(mc("world.World")).newInstance(world);
                Object render=call(manager,"func_78713_a",types(mc("entity.Entity")),tent);
                Method texture=render.getClass().getDeclaredMethod("func_110775_a",mc("entity.Entity"));texture.setAccessible(true);
                for(int age:new int[]{0,60,61,80,81,10020,10040,10100}){
                    tent.getClass().getField("AnimLifeTime").setInt(tent,age);
                    System.out.println("CLIENT_A_TEXTURE "+name+" "+age+" "+texture.invoke(render,tent));
                }
            }
            Class<?> access=mc("world.IWorldAccess");
            Object listener=Proxy.newProxyInstance(access.getClassLoader(),new Class<?>[]{access},(proxy,m,args)->{
                if(m.getName().equals("equals"))return proxy==args[0];
                if(m.getName().equals("hashCode"))return System.identityHashCode(proxy);
                if(m.getName().equals("func_72708_a") && args[0].equals("mobSpell")){
                    for(StackTraceElement frame:Thread.currentThread().getStackTrace()){
                        if(frame.getClassName().endsWith(".EntitySandBlob") && frame.getMethodName().equals("func_70071_h_")){
                            System.out.println("CLIENT_A_BLOB "+observedTicks+" "+args[4]+" "+args[5]+" "+args[6]);particles++;break;
                        }
                    }
                }
                return null;
            });
            call(world,"func_72954_a",types(access),listener);hooked=true;ready=true;
        }
        if(++observedTicks==180){
            System.out.println("CLIENT_A_COMPLETE "+particles);call(client,"func_71400_g",types());
        }
    }
}
