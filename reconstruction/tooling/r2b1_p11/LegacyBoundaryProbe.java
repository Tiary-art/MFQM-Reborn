package mfqm.audit;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.nio.file.*;
import java.util.List;

/** Separate original-client fixture. Only run in a disposable copied game directory. */
@Mod(modid="mfqmboundaryaudit",name="Original material boundary audit",version="1")
public final class LegacyBoundaryProbe {
    private int clientTicks, age, index;
    private volatile boolean finished;
    private List<String> ids;
    private Object registry, candidate;
    private int x,z;
    private final int y=150;
    private static Class<?> mc(String name)throws Exception{return Class.forName("net.minecraft."+name);}
    private static Object call(Object o,String n,Class<?>[] types,Object... args)throws Exception{return o.getClass().getMethod(n,types).invoke(o,args);}
    @Mod.EventHandler public void init(FMLInitializationEvent e)throws Exception{
        ids=Files.readAllLines(Paths.get("ids.txt"));
        FMLCommonHandler.instance().bus().register(this);
    }
    @SubscribeEvent public void client(TickEvent.ClientTickEvent e)throws Exception{
        if(e.phase!=TickEvent.Phase.END)return;
        Object client=mc("client.Minecraft").getMethod("func_71410_x").invoke(null);
        if(++clientTicks==40){
            Class settings=mc("world.WorldSettings"),mode=mc("world.WorldSettings$GameType"),type=mc("world.WorldType");
            Object config=settings.getConstructor(long.class,mode,boolean.class,boolean.class,type).newInstance(42L,Enum.valueOf(mode,"CREATIVE"),false,false,type.getField("field_77138_c").get(null));
            call(client,"func_71371_a",new Class[]{String.class,String.class,settings},"R11LegacyGallery","R11LegacyGallery",config);
        }
        if(finished)call(client,"func_71400_g",new Class[]{});
    }
    private Object block(String name)throws Exception{return call(registry,"func_82594_a",new Class[]{String.class},name);}
    private void put(Object world,int dx,int dy,int dz,Object b)throws Exception{
        call(world,"func_147465_d",new Class[]{int.class,int.class,int.class,mc("block.Block"),int.class,int.class},x+dx,y+dy,z+dz,b,0,3);
    }
    @SubscribeEvent public void world(TickEvent.WorldTickEvent e)throws Exception{
        if(e.phase!=TickEvent.Phase.END || finished)return;
        Object w=e.getClass().getField("world").get(e);
        if(w.getClass().getField("field_72995_K").getBoolean(w))return;
        Object provider=w.getClass().getField("field_73011_w").get(w);
        if(provider.getClass().getField("field_76574_g").getInt(provider)!=0)return;
        List players=(List)w.getClass().getField("field_73010_i").get(w);
        if(players.isEmpty())return;
        if(registry==null){
            registry=mc("block.Block").getField("field_149771_c").get(null);
            Object p=players.get(0); x=(int)Math.floor(p.getClass().getField("field_70165_t").getDouble(p));z=(int)Math.floor(p.getClass().getField("field_70161_v").getDouble(p));
        }
        if(++age==1){
            candidate=block(ids.get(index));
            for(int dx=-1;dx<=5;dx++)for(int dy=-1;dy<=1;dy++)for(int dz=-1;dz<=1;dz++)put(w,dx,dy,dz,block("minecraft:stone"));
            put(w,0,0,0,block("minecraft:glass"));put(w,0,1,0,candidate);
            put(w,1,0,0,candidate);put(w,2,0,0,block("minecraft:glowstone"));
            put(w,4,0,0,candidate);put(w,3,0,0,block("minecraft:flowing_water"));
        }
        if(age<30)return;
        Class light=mc("world.EnumSkyBlock");
        Class[] axes={int.class,int.class,int.class};
        Object current=call(w,"func_147439_a",axes,x+4,y,z);
        Object roof=call(w,"func_147439_a",axes,x,y+1,z);
        System.out.println("P11_ORIGINAL id="+ids.get(index)+" opacity="+call(w,"getBlockLightOpacity",axes,x,y+1,z)
            +" sky="+call(w,"func_72972_b",new Class[]{light,int.class,int.class,int.class},light.getField("Sky").get(null),x,y,z)
            +" block="+call(w,"func_72972_b",new Class[]{light,int.class,int.class,int.class},light.getField("Block").get(null),x,y,z)
            +" waterAfter="+call(registry,"func_148750_c",new Class[]{Object.class},current)
            +" waterKept="+(current==candidate)+" roofKept="+(roof==candidate));
        age=0;if(++index==ids.size())finished=true;
    }
}
