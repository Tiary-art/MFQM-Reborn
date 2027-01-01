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
            List<String> types=Arrays.asList("BlockHoney","BlockLiquidChocolate","BlockSlurry","BlockTar","BlockMucus","BlockSlime","BlockAcid","BlockSinkyLiquid");
            for(Object obj:(Iterable<?>)reg){
                int i=types.indexOf(obj.getClass().getSimpleName());
                if(i>=0 && obj.getClass().getName().contains("MoreFun"))media[i]=obj;
            }
            System.out.println("DEV10 TYPES "+Arrays.toString(media));
            Object stone=id("minecraft:stone");
            for(Object b:media) {Class<?> base=Class.forName("net.minecraftforge.fluids.BlockFluidBase"); java.lang.reflect.Field rate=base.getDeclaredField("tickRate");rate.setAccessible(true);System.out.println("DEV10 RATE "+b.getClass().getSimpleName()+" "+rate.get(b));}
            if(Boolean.getBoolean("samples")) {
                for(String name:"ice packed_ice snow snow_layer clay wool sand stone cobblestone gravel dirt obsidian sandstone soul_sand grass log grass_path".split(" ")){
                    Object b=id("minecraft:"+name);
                    if(b==null)continue;
                    Object mat=call(b,"func_149688_o",NONE);
                    for(java.lang.reflect.Field f:mc("block.material.Material").getFields())
                        if(java.lang.reflect.Modifier.isStatic(f.getModifiers())&&f.get(null)==mat)System.out.println("DEV10 MAP "+name+" "+f.getName());
                    for(java.lang.reflect.Field f:mc("init.Blocks").getFields())
                        if(java.lang.reflect.Modifier.isStatic(f.getModifiers())&&f.get(null)==b)System.out.println("DEV10 ID "+name+" "+f.getName());
                }
                for(int k=0;k<16;k++){
                    int a=-8,c=k*3;
                    for(int h=-3;h<=0;h++)for(int u=-1;u<=1;u++)for(int v=-1;v<=1;v++) put(a+u,h,c+v,stone,0);
                    if(k<12)put(a-1,0,c,id("minecraft:water"),0);
                    if(k>=12)put(a,-1,c,id("minecraft:dirt"),0);
                    if(k==13)put(a-1,-1,c,id("minecraft:air"),0);
                    if(k==14)put(a,-1,c,id("minecraft:sand"),0);
                    if(k==15)put(a,-1,c,id("minecraft:bedrock"),0);
                    put(a,0,c,media[k<12?1:7],0);
                }
            }
            for(int k=0;k<16;k++){
                int row=3*k;
                for(int a=-1;a<=10;a++)for(int b=-2;b<=0;b++)for(int c=-1;c<=1;c++)
                    if(a<0||a==10||c!=0||b< (k>=8 && a>=1?-1:0)) put(a,b,row+c,stone,0);
                if(media[k%8]!=null)put(0,0,row,media[k%8],0);
            }
            if(!Boolean.getBoolean("lanesOnly")){
                int a,baseZ=z;
                int[][] dirs={{-1,0,0},{1,0,0},{0,0,-1},{0,0,1},{0,-1,0},{0,1,0}};
                for(int i=0;i<8;i++)for(int m=0;m<2;m++)for(int q=0;q<17;q++){
                    a=-42+q*5; z=baseZ+4*(i*2+m);
                    put(a,0,0,stone,0);
                    for(int h=-3;h<=1;h++)for(int x0=-1;x0<=1;x0++)for(int z0=-1;z0<=1;z0++)
                        put(a+x0,h,z0,stone,0);
                    int[] v=dirs[q<6?q:0];
                    if(q<6)put(a+v[0],v[1],v[2],id(i==0?"minecraft:water":"minecraft:lava"),0);
                    if(q==6)put(a+1,0,1,id(i==0?"minecraft:water":"minecraft:lava"),0);
                    if(q==7||q==8){put(a-1,0,0,id(q==7?"minecraft:water":"minecraft:lava"),0);put(a+1,0,0,id(q==8?"minecraft:water":"minecraft:lava"),0);}
                    if(q==9)put(a-1,0,0,id("minecraft:flowing_lava"),3);
                    if(q==10) for(int[] u:dirs)put(a+u[0],u[1],u[2],id("minecraft:ice"),0);
                    if(q==11)put(a-1,0,0,id("minecraft:water"),0);
                    if(q==12||q==13)put(a,-1,0,id("minecraft:dirt"),0);
                    if(q==13)put(a-1,-1,0,id("minecraft:air"),0);
                    if(q==14)put(a,-1,0,id("minecraft:sand"),0);
                    if(q==15)put(a,-1,0,media[i],1);
                    if(q==16){put(a-1,0,0,id("minecraft:lava"),0);put(a,1,0,id("minecraft:air"),0);}
                    put(a,0,0,media[i],m);
                    String before=cell(a,0,0)+" "+cell(a+v[0],v[1],v[2])+" "+cell(a,-1,0);
                    call(media[i],"func_149674_a",new Class<?>[]{mc("world.World"),int.class,int.class,int.class,Random.class},w,x+a,220,z,new Random(0));
                    System.out.println("DEV10 CASE "+i+" "+m+" "+q+" "+before+" -> "+cell(a,0,0)+" "+cell(a+v[0],v[1],v[2])+" "+cell(a,-1,0)+" "+cell(a,1,0));
                }
                ready=true;return;
            }
        }
        for(int k=0;k<16;k++){
            int row=3*k;
            if(Boolean.getBoolean("samples")){
                System.out.println("DEV10 SAMPLE "+k+" "+t+" "+cell(-8,0,row)+" "+cell(-8,-1,row)+" "+cell(-8,-2,row));
                continue;
            }
            if(t==400)put(0,0,row,id("minecraft:air"),0);
            String s="";
            for(int a=0;a<=9;a++)for(int b=0;b>=(k>=8 && a>=1?-1:0);b--)
                if(read("func_147439_a",a,b,row)==media[k%8])s+=" "+a+","+b+":"+read("func_72805_g",a,b,row);
            System.out.println("DEV10 LANE "+k+" "+t+s);
        }
        if(++t>880)ready=true;
    }
}
