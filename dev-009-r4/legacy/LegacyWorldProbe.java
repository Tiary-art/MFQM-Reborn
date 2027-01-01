package mfqm.audit;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.util.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import com.google.gson.Gson;

/** Optional, separate 1.7.10 visual fixture. Run only with its own disposable game directory. */
@Mod(modid="mfqmworldaudit",name="MFQM placed state audit",version="1")
public final class LegacyWorldProbe {
    private volatile boolean place, ready;
    private int ticks, wait, x, y, z;
    private final List<String> names=new ArrayList<>();
    private static final Class<?>[] NONE={};
    static Class<?> mc(String name) throws Exception {return Class.forName("net.minecraft."+name);}
    static Object call(Object o,String method,Class<?>[] types,Object... args) throws Exception {
        return o.getClass().getMethod(method,types).invoke(o,args);
    }
    @Mod.EventHandler public void init(FMLInitializationEvent e) throws Exception {
        FMLCommonHandler.instance().bus().register(this);
    }
    @SubscribeEvent public void client(TickEvent.ClientTickEvent e)throws Exception{
        if(e.phase!=TickEvent.Phase.END)return;
        Object client=mc("client.Minecraft").getMethod("func_71410_x").invoke(null);
        if(++ticks==180){
            Class<?> settings=mc("world.WorldSettings"),mode=mc("world.WorldSettings$GameType"),type=mc("world.WorldType");
            Object config=settings.getConstructor(long.class,mode,boolean.class,boolean.class,type)
                .newInstance(42L,Enum.valueOf(mode.asSubclass(Enum.class),"SURVIVAL"),false,false,type.getField("field_77138_c").get(null));
            call(client,"func_71371_a",new Class<?>[]{String.class,String.class,settings},"R93World","R93World",config);
        }
        if(ready) call(client,"func_71400_g",NONE);
        if(field(client,"field_71439_g")==null)return;
        Object options=client.getClass().getField("field_71474_y").get(client);
        for(String k:new String[]{"field_74351_w","field_74314_A"}){
            Object key=options.getClass().getField(k).get(options);
            int code=(Integer)call(key,"func_151463_i",NONE);
            int phase=(time-1)/106;
            key.getClass().getMethod("func_74510_a",int.class,boolean.class).invoke(null,code,
                time>0 && (k.endsWith("w")?(phase==1||phase==4):phase==2));
        }
    }
    volatile int time;
    long start;
    static Object field(Object o,String name)throws Exception{return o.getClass().getField(name).get(o);}
    @SubscribeEvent public void server(TickEvent.PlayerTickEvent e)throws Exception{
        if(e.phase!=TickEvent.Phase.END || !e.side.isServer() || ready)return;
        Object p=field(e,"player"),world=field(p,"field_70170_p");
        if((Integer)field(p,"field_70173_aa")<45)return;
        Class<?> block=mc("block.Block");
        Object reg=block.getField("field_149771_c").get(null);
        Class<?>[] signature={int.class,int.class,int.class,block,int.class,int.class};
        int x=(int)Math.floor((Double)field(p,"field_70165_t")), y=220,z=(int)Math.floor((Double)field(p,"field_70161_v"));
        Object grass=call(reg,"func_82594_a",new Class<?>[]{String.class},"MFQM:Morass");
        for(String id:new String[]{"minecraft:grass","minecraft:stone","MFQM:Morass","MFQM:Mire","minecraft:air","minecraft:water","minecraft:tallgrass","minecraft:glass"}) {
            Object neighbor=call(reg,"func_82594_a",new Class<?>[]{String.class},id);
            boolean solid=(Boolean)call(call(neighbor,"func_149688_o",NONE),"func_76220_a",NONE);
            for(int i=0;i<10;i++){
                for(int[] d:new int[][]{{-1,0},{1,0},{0,-1},{0,1}})
                    call(world,"func_147465_d",signature,x+d[0],y,z+d[1],neighbor,0,2);
                call(world,"func_147465_d",signature,x,y,z,grass,i,2);
                Object box=call(grass,"func_149668_a",new Class<?>[]{mc("world.World"),int.class,int.class,int.class},world,x,y,z);
                System.out.println("FLOOR94|"+id+"|"+solid+"|"+i+"|"+(box==null?"empty":(Double)field(box,"field_72337_e")-y));
            }
        }
        ready=true;
    }
}
