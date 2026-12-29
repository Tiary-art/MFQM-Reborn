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
        int t=++time,phase=(t-1)/106,a=(t-1)%106;
        if(phase>=6){ready=true;return;}
        Class<?> block=mc("block.Block");Object registry=block.getField("field_149771_c").get(null);
        Class<?>[] signature={int.class,int.class,int.class,block,int.class,int.class};
        if(a==0){
            start=System.nanoTime();
            if(t==1){x=(int)Math.floor((Double)field(p,"field_70165_t"))-15;y=220;z=(int)Math.floor((Double)field(p,"field_70161_v"));}
            else x+=6;
            for(int dx=-2;dx<=2;dx++)for(int dz=-2;dz<=4;dz++)for(int dy=-1;dy<=1;dy++){
                String id=dy<0 || dy==0 && phase==1 && dz<0?"minecraft:stone":dy>0?"minecraft:air":
                    phase==4 && dx==0 && dz==0?"MFQM:Mire":"MFQM:Morass";
                Object b=call(registry,"func_82594_a",new Class<?>[]{String.class},id);
                call(world,"func_147465_d",signature,x+dx,y+dy,z+dz,b,id.endsWith("Mire")?10:id.endsWith("Morass")?(phase==5?9:7):0,2);
            }
            call(field(p,"field_71135_a"),"func_147364_a",new Class<?>[]{double.class,double.class,double.class,float.class,float.class},
                x+.5,phase==3?224.:221.,z+(phase==1?-.5:.5),0f,0f);
        }
        StringBuilder row=new StringBuilder();
        for(int dz=-1;dz<=1;dz++)for(int dx=-1;dx<=1;dx++){
            Class<?>[] pos={int.class,int.class,int.class};
            Object b=call(world,"func_147439_a",pos,x+dx,y,z+dz);
            String id=(String)call(registry,"func_148750_c",new Class<?>[]{Object.class},b);
            row.append("MFQM:Mire".equals(id)?"M":"minecraft:stone".equals(id)?"S":
                "MFQM:Morass".equals(id)?(Integer)call(world,"func_72805_g",pos,x+dx,y,z+dz)==9?"9":"G":"?");
        }
        System.out.println("SERVER93|"+phase+"|"+a+"|"+call(world,"func_82737_E",NONE)+"|"+(System.nanoTime()-start)+"|"+field(p,"field_70163_u")+"|"+((Double)field(p,"field_70161_v")-z)+"|"+field(p,"field_70181_x")+"|"+row);
    }
}
