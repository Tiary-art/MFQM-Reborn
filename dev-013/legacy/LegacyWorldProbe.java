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
    }
    int t;
    Object[] media=new Object[8]; Object w,reg; Class<?> block;
    static Object field(Object o,String name)throws Exception{return o.getClass().getField(name).get(o);}
    Object id(String name)throws Exception{return call(reg,"func_82594_a",new Class<?>[]{String.class},name);}
    void put(int a,int b,int c,Object value,int meta)throws Exception {
        call(w,"func_147465_d",new Class<?>[]{int.class,int.class,int.class,block,int.class,int.class},x+a,220+b,z+c,value,meta,3);
    }
    Object read(String method,int a,int b,int c)throws Exception {
        return call(w,method,new Class<?>[]{int.class,int.class,int.class},x+a,220+b,z+c);
    }
    String cell(int a,int b,int c)throws Exception {
        return read("func_147439_a",a,b,c).getClass().getSimpleName()+":"+read("func_72805_g",a,b,c);
    }
    @SubscribeEvent public void server(TickEvent.PlayerTickEvent e)throws Exception{
        if(e.phase!=TickEvent.Phase.END || !e.side.isServer() || ready)return;
        Object p=field(e,"player");
        if((Integer)field(p,"field_70173_aa")<160)return;
        if(t==0){
            w=field(p,"field_70170_p"); block=mc("block.Block"); reg=block.getField("field_149771_c").get(null);
            x=(int)Math.floor((Double)field(p,"field_70165_t")); z=(int)Math.floor((Double)field(p,"field_70161_v"))-24;
            for(String f:"151103_aS 151032_g 151074_bl 151042_j 151043_k 151010_B 151052_q 151044_h 151144_bL".split(" "))
                System.out.println("DEV13 "+f+"="+call(mc("init.Items").getField("field_"+f).get(null),"func_77658_a",NONE));
            for(Object b:(Iterable<?>)reg) {
                String s=b.getClass().getSimpleName();
                if(s.equals("BlockBlossom"))media[0]=b;
                if(s.equals("BlockMeat"))media[1]=b;
            }
            for(int i=0;i<8;i++){
                int a=i*3-10;
                put(a,0,0,media[i/4],6+i%4);
                System.out.println("DEV13 "+cell(a,0,0)+" N E S W "+cell(a,0,-1)+" "+cell(a+1,0,0)+" "+cell(a,0,1)+" "+cell(a-1,0,0));
            }
        }
        if(t==20)for(int i=0;i<8;i++)put(i*3-10,0,0,id("minecraft:air"),0);
        if(++t==150){
            for(int a=-11;a<=12;a++)for(int c=-1;c<=1;c++)if(!cell(a,0,c).equals("BlockAir:0"))System.out.println("DEV13 left "+cell(a,0,c));
            System.out.println("DEV13 done");
            ready=true;
        }
    }
}
