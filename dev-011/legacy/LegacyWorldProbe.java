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
            for(Object b:(Iterable<?>)reg) {
                if(b.getClass().getSimpleName().equals("BlockGas"))media[0]=b;
                if(b.getClass().getSimpleName().equals("BlockAcid"))media[1]=b;
            }
            Object ds=mc("util.DamageSource").getField("field_76377_j").get(null);
            System.out.println("DEV11 source="+field(ds,"field_76373_n")+" bypass="+call(ds,"func_76363_c",NONE)+" y="+field(p,"field_70163_u")+" feet="+field(field(p,"field_70121_D"),"field_72338_b"));
            Class<?> item=mc("item.Item"),stack=mc("item.ItemStack");
            Object mask=null;
            for(Object b:(Iterable<?>)item.getField("field_150901_e").get(null))
                if(b.getClass().getSimpleName().equals("ItemGasMask"))mask=b;
            Object helm=mc("init.Items").getField("field_151028_Y").get(null);
            Object ordinary=stack.getConstructor(item).newInstance(helm);
            Object resp=stack.getConstructor(item).newInstance(helm);
            Class<?> ench=mc("enchantment.Enchantment");
            Object oxygen=java.lang.reflect.Array.get(ench.getField("field_77331_b").get(null),5);
            call(resp,"func_77966_a",new Class[]{ench,int.class},oxygen,1);
            for(Object hat:new Object[]{null,ordinary,stack.getConstructor(item).newInstance(mask),resp,null}) {
                call(p,"func_70062_b",new Class[]{int.class,stack},4,hat);
                System.out.println("DEV11 head="+hat+" named="+call(media[0],"CheckBreathProtect",new Class[]{mc("entity.Entity")},p)+" respiration="+mc("enchantment.EnchantmentHelper").getMethod("func_77501_a",mc("entity.EntityLivingBase")).invoke(null,p));
            }
            for(int h=-1;h<4;h++)put(0,h,0,h<0?id("minecraft:stone"):id("minecraft:air"),0);
            call(p,"func_70634_a",new Class[]{double.class,double.class,double.class},x+.5,220.,z+.5);
        }
        long now=(Long)call(w,"func_82737_E",NONE);
        if(Boolean.getBoolean("controlled")) {
            if(now%80==0){
                Random rng=(Random)field(w,"field_73012_v");
                for(int m=0;m<=15;m++) {
                    put(0,0,0,media[0],m);
                    call(p,"func_70674_bp",NONE);
                    rng.setSeed(0);
                    call(media[0],"func_149670_a",new Class[]{mc("world.World"),int.class,int.class,int.class,mc("entity.Entity")},w,x,220,z,p);
                    System.out.println("DEV11 fixed "+now+" "+m+" "+call(p,"func_70651_bq",NONE));
                }
                put(0,0,0,media[1],0);
                rng.setSeed(4096);
                System.out.println("DEV11 shallow "+now+" "+field(p,"field_70163_u")+" "+call(p,"func_110143_aJ",NONE));
                call(media[1],"func_149670_a",new Class[]{mc("world.World"),int.class,int.class,int.class,mc("entity.Entity")},w,x,220,z,p);
                System.out.println("DEV11 hp "+call(p,"func_110143_aJ",NONE));
                if(Boolean.getBoolean("repeatShallow")) for(int seed=0;seed<8;seed++){
                    rng.setSeed(seed);
                    call(media[1],"func_149670_a",new Class[]{mc("world.World"),int.class,int.class,int.class,mc("entity.Entity")},w,x,220,z,p);
                    System.out.println("DEV11 repeat "+seed+" "+call(p,"func_110143_aJ",NONE));
                }
                ready=true;
            }
            t++; return;
        }
        if(t==0)put(0,0,0,media[0],0);
        if(t==410)put(0,0,0,media[0],5);
        if(t==700){
            put(0,0,0,id("minecraft:air"),0);
            for(int y0:new int[]{0,1,2,2}){
                put(0,y0,0,media[1],0);
                System.out.println("DEV11 acid "+now+" "+y0+" y="+field(p,"field_70163_u")+" hp="+call(p,"func_110143_aJ",NONE));
                call(media[1],"func_149670_a",new Class[]{mc("world.World"),int.class,int.class,int.class,mc("entity.Entity")},w,x,220+y0,z,p);
                System.out.println("DEV11 after "+call(p,"func_110143_aJ",NONE));
            }
            ready=true;
        }
        System.out.println("DEV11 contact "+t+" "+now+" "+cell(0,0,0)+" "+field(p,"field_70163_u")+" "+call(p,"func_70651_bq",NONE));
        t++;
    }
}
