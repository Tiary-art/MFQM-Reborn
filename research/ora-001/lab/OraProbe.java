package ora.lab;

import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.lang.reflect.*;
import java.util.*;

/** Test fixture for a disposable 1.7.10 world. No transformer, no replacement movement. */
@Mod(modid="oralab",name="ORA original observation lab",version="1")
public final class OraProbe {
    private final String[] names={"Mud","SoftQuicksand","Bog","Morass","Moor"};
    private final int[] meta={2,0,0,7,0};
    private final Object[] pigs=new Object[names.length];
    private volatile int age;
    private int clientTicks, baseX, baseZ, inputTicks;
    private final int y=160;
    private volatile boolean finished;
    private Object registry;
    private static Class<?> mc(String n)throws Exception{return Class.forName("net.minecraft."+n);}
    private static Object call(Object o,String n,Class<?>[] sig,Object... args)throws Exception{
        return o.getClass().getMethod(n,sig).invoke(o,args);
    }
    private static Object field(Object o,String n)throws Exception{return o.getClass().getField(n).get(o);}
    private static Class<?>[] xyz(){return new Class[]{int.class,int.class,int.class};}
    private Object block(String name)throws Exception{return call(registry,"func_82594_a",new Class[]{String.class},name);}
    private void put(Object w,int x,int h,int z,Object b,int m)throws Exception{
        call(w,"func_147465_d", new Class[]{int.class,int.class,int.class,mc("block.Block"),int.class,int.class},x,h,z,b,m,3);
    }
    @Mod.EventHandler public void init(FMLInitializationEvent e){FMLCommonHandler.instance().bus().register(this);}
    @SubscribeEvent public void client(TickEvent.ClientTickEvent e)throws Exception{
        if(e.phase!=TickEvent.Phase.END)return;
        Object client=mc("client.Minecraft").getMethod("func_71410_x").invoke(null);
        if(++clientTicks==40){
            Class settings=mc("world.WorldSettings"),mode=mc("world.WorldSettings$GameType"),type=mc("world.WorldType");
            Object config=settings.getConstructor(long.class,mode,boolean.class,boolean.class,type)
                .newInstance(42L,Enum.valueOf(mode,"CREATIVE"),false,false,type.getField("field_77138_c").get(null));
            call(client,"func_71371_a",new Class[]{String.class,String.class,settings},"ora-lab","ora-lab",config);
        }
        if (Boolean.getBoolean("ora.input") && age>3 && field(client,"field_71439_g")!=null) {
            inputTicks++;
            if (inputTicks==1 || inputTicks==11) {
                Object key=field(field(client,"field_71474_y"),"field_74351_w");
                int code=(Integer)call(key,"func_151463_i",new Class[]{});
                key.getClass().getMethod("func_74510_a",int.class,boolean.class).invoke(null,code,inputTicks==1);
                Object player=field(client,"field_71439_g");
                System.out.println("ORA_INPUT "+inputTicks+" "+field(player,"field_70165_t")+" "+field(player,"field_70161_v"));
            }
        }
        if(finished)call(client,"func_71400_g",new Class[]{});
    }
    private String box(Object box)throws Exception{
        if(box==null)return "EMPTY";
        List<String> coordinates=new ArrayList<>();
        for(String f:new String[]{"field_72340_a","field_72338_b","field_72339_c","field_72336_d","field_72337_e","field_72334_f"})
            coordinates.add(field(box,f).toString());
        return String.join(",",coordinates);
    }
    private void start(Object w,int i,int x,int z)throws Exception{
        Object b=block("MFQM:"+names[i]);
        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)
            put(w,x+dx,y-1,z+dz,block("minecraft:stone"),0);
        put(w,x,y,z,b,meta[i]);
        Class<?>[] signature={mc("world.World"),int.class,int.class,int.class};
        call(b,"func_149719_a",new Class[]{mc("world.IBlockAccess"),int.class,int.class,int.class},w,x,y,z);
        for(String n:new String[]{"func_149668_a","func_149633_g"}){
            try{
                Method m=b.getClass().getMethod(n,signature);
                System.out.println("ORA_BOX\t"+names[i]+"\t"+n+"\t"+m.getDeclaringClass().getName()+"\t"+box(m.invoke(b,w,x,y,z)));
            }catch(NoSuchMethodException ex){
                System.out.println("ORA_BOX\t"+names[i]+"\t"+n+"\tUNAVAILABLE\tSIDE_ONLY");
            }
        }
        Object pig=mc("entity.passive.EntityPig").getConstructor(mc("world.World")).newInstance(w);
        call(pig,"func_70107_b",new Class[]{double.class,double.class,double.class},x+.5,y+1.01,z+.5);
        if(!Boolean.TRUE.equals(call(w,"func_72838_d",new Class[]{mc("entity.Entity")},pig)))throw new IllegalStateException("entity spawn "+names[i]);
        pigs[i]=pig;
    }
    @SubscribeEvent public void tick(TickEvent.WorldTickEvent e)throws Exception{
        if(e.phase!=TickEvent.Phase.END||finished)return;
        Object w=e.getClass().getField("world").get(e);
        if((Boolean)field(w,"field_72995_K") || ((Number)field(field(w,"field_73011_w"),"field_76574_g")).intValue()!=0)return;
        boolean dedicated=Boolean.getBoolean("ora.dedicated");
        if(!dedicated && ((List)field(w,"field_73010_i")).isEmpty())return;
        if(++age==1){
            registry=mc("block.Block").getField("field_149771_c").get(null);
            Object spawn=call(w,"func_72861_E",new Class[]{});
            baseX=(Integer)field(spawn,"field_71574_a");baseZ=(Integer)field(spawn,"field_71573_c");
            System.out.println("ORA_WORLD\t"+call(w,"func_72905_C",new Class[]{})+"\t"+dedicated+"\t"+baseX+"\t"+baseZ);
        }
        for(int i=0;i<names.length;i++){
            int x=baseX+i*4-8,z=baseZ;
            if(age==1)start(w,i,x,z);
            Object b=call(w,"func_147439_a",xyz(),x,y,z);
            List<String> row=new ArrayList<>(Arrays.asList("ORA_ROW",""+age,names[i],""+meta[i],""+x,""+y,""+z,
                ""+call(registry,"func_148750_c",new Class[]{Object.class},b),""+call(w,"func_72805_g",xyz(),x,y,z)));
            for(String f:new String[]{"field_70165_t","field_70163_u","field_70161_v","field_70159_w","field_70181_x","field_70179_y","field_70122_E","field_70128_L"})row.add(""+field(pigs[i],f));
            System.out.println(String.join("\t",row));
        }
        if(age==64){
            System.out.println("ORA_COMPLETE");finished=true;
            if(dedicated){
                Object server=mc("server.MinecraftServer").getMethod("func_71276_C").invoke(null);
                call(server,"func_71263_m",new Class[]{});
            }
        }
    }
}
