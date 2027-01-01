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
        call(w,"func_147465_d",new Class<?>[]{int.class,int.class,int.class,block,int.class,int.class},x+a,220+b,z+c,value,meta,t==400 || c>=0 && a==0 ?3:2);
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
            String[] names={"BlockChocolate","BlockHoneycomb","BlockWaxWood","BlockWax","BlockSolidHoney","BlockLiquidChocolate","BlockHoney"};
            for(Object b:(Iterable<?>)reg) for(int i=0;i<names.length;i++)
                if(b.getClass().getSimpleName().equals(names[i]))media[i]=b;
            for(int i=0;i<names.length;i++)System.out.println("DEV12 "+names[i]+" rate="+call(media[i],"func_149738_a",new Class[]{mc("world.World")},w));
            for(String k:new String[]{"fire","ice","snow","snow_layer","packed_ice","air","stone"}){
                Object m=call(id("minecraft:"+k),"func_149688_o",NONE);
                for(java.lang.reflect.Field f:mc("block.material.Material").getFields())
                    if(java.lang.reflect.Modifier.isStatic(f.getModifiers()) && f.get(null)==m)
                        System.out.println("DEV12 "+k+" "+f.getName()+" replaceable="+call(m,"func_76222_j",NONE));
            }
            for(int i=0;i<6;i++){
                int a=i*4;
                for(int h=-1;h<1;h++)for(int b=-1;b<=2;b++)for(int c=-1;c<=1;c++)put(a+b,h,c,id("minecraft:stone"),0);
                put(a+1,0,0,id("minecraft:"+new String[]{"lava","lava","water","ice","lava","stone"}[i]),0);
                put(a,0,0,media[new int[]{0,4,6,5,3,1}[i]],i==5?3:0);
            }
            put(0,4,0,media[1],3); put(2,4,0,media[4],2);
        }
        if(t<=110){
            String s=cell(0,4,0)+"/"+cell(2,4,0);
            for(int i=0;i<6;i++)s+=" "+cell(i*4,0,0);
            if(!s.equals(last))System.out.println("DEV12 t="+t+" "+s);
            last=s;
        }
        if(t==120){
            Class<?> item=mc("item.Item"),stack=mc("item.ItemStack"),ench=mc("enchantment.Enchantment");
            Object axe=call(item.getField("field_150901_e").get(null),"func_82594_a",new Class[]{String.class},"minecraft:diamond_axe");
            for(int silk=0;silk<=1;silk++){
                Object tool=stack.getConstructor(item).newInstance(axe);
                if(silk==1)call(tool,"func_77966_a",new Class[]{ench,int.class},java.lang.reflect.Array.get(ench.getField("field_77331_b").get(null),33),1);
                call(p,"func_70062_b",new Class[]{int.class,stack},0,tool);
                for(int i=1;i<=3;i++)for(int m=0;m<(i==1?3:i==2?8:1);m++){
                    put(0,0,6,id("minecraft:air"),0);
                    put(0,0,6,media[i],m);
                    System.out.println("DEV12 before="+cell(0,0,6));
                    List<?> entities=(List<?>)field(w,"field_72996_f");
                    int start=entities.size();
                    Object ok=call(field(p,"field_71134_c"),"func_73084_b",new Class[]{int.class,int.class,int.class},x,220,z+6);
                    String s="";
                    for(Object drop:entities.subList(start,entities.size()))
                        s+=" "+(mc("entity.item.EntityItem").isInstance(drop)?call(drop,"func_92059_d",NONE):drop.getClass().getSimpleName());
                    System.out.println("DEV12 harvest "+i+" m="+m+" silk="+silk+" ok="+ok+" left="+cell(0,0,6)+s);
                }
            }
        }
        if(++t>130)ready=true;
    }
    String last="";
}
