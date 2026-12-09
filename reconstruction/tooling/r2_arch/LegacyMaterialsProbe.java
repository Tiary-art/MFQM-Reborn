package mfqm.audit;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.util.List;

/** Separate original-client fixture. Only run in a disposable copied game directory. */
@Mod(modid="mfqmmaterialaudit",name="Original material boundary audit",version="1")
public final class LegacyMaterialsProbe {
    private int clientTicks, age;
    private volatile boolean finished;
    private Object registry;
    private int x,z;
    private final int y=150;
    private static Class<?> mc(String name)throws Exception{return Class.forName("net.minecraft."+name);}
    private static Object call(Object o,String n,Class<?>[] types,Object... args)throws Exception{return o.getClass().getMethod(n,types).invoke(o,args);}
    @Mod.EventHandler public void init(FMLInitializationEvent e)throws Exception{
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
    private void geometry(Object world) throws Exception {
        int dx=8, dy=4;
        for(int xx=-1;xx<=1;xx++)for(int zz=-1;zz<=1;zz++)
            put(world,dx+xx,dy,zz,block("minecraft:stone"));
        Object mud=block("MFQM:Mud"),soft=block("MFQM:SoftQuicksand");
        Class[] boxArgs={mc("world.World"),int.class,int.class,int.class};
        for(int depth=0;depth<=3;depth++) {
            call(world,"func_147465_d",new Class[]{int.class,int.class,int.class,mc("block.Block"),int.class,int.class},
                    x+dx,y+dy,z,mud,depth,3);
            Object box=call(mud,"func_149668_a",boxArgs,world,x+dx,y+dy,z);
            System.out.println("ARCH_GEOMETRY mud="+depth+" floor="+
                    (box==null?"none":Double.toString(box.getClass().getField("field_72337_e").getDouble(box)-y-dy)));
        }
        put(world,dx,dy,0,soft);
        for(int stacked=0;stacked<=1;stacked++){
            put(world,dx,dy+1,0,stacked==0?block("minecraft:air"):soft);
            call(soft,"func_149719_a",new Class[]{mc("world.IBlockAccess"),int.class,int.class,int.class},world,x+dx,y+dy,z);
            Object box=call(soft,"func_149633_g",boxArgs,world,x+dx,y+dy,z);
            System.out.println("ARCH_GEOMETRY soft_stacked="+stacked+" outline="+
                    (box.getClass().getField("field_72337_e").getDouble(box)-y-dy));
        }
    }
    private final java.util.List<Object> pigs=new java.util.ArrayList<>();
    private void moorTrial(Object w) throws Exception {
        int sample=0;
        for(int meta=-1;meta<=8;meta++) for(int closed=0;closed<=1;closed++) for(int bottom=0;bottom<=1;bottom++){
            int dx=(meta+1)*4-18, dz=(closed*2+bottom)*4-6;
            Object b=block(meta<0?"MFQM:Moor":"MFQM:Morass");
            if(age==1){
                for(int a=-1;a<=1;a++)for(int z1=-1;z1<=1;z1++)
                    put(w,dx+a,0,dz+z1,block(closed==1?"minecraft:stone":"minecraft:air"));
                put(w,dx,-1,dz,block(bottom==1?"minecraft:stone":"minecraft:air"));
                call(w,"func_147465_d",new Class[]{int.class,int.class,int.class,mc("block.Block"),int.class,int.class},x+dx,y,z+dz,b,Math.max(0,meta),3);
                Object box=call(b,"func_149668_a",new Class[]{mc("world.World"),int.class,int.class,int.class},w,x+dx,y,z+dz);
                Object pig=mc("entity.passive.EntityPig").getConstructor(mc("world.World")).newInstance(w);
                call(pig,"func_70107_b",new Class[]{double.class,double.class,double.class},x+dx+.5,y+1.01,z+dz+.5);
                call(w,"func_72838_d",new Class[]{mc("entity.Entity")},pig);
                pigs.add(pig);
                System.out.println("P6_OLD_FLOOR meta="+meta+" closed="+closed+" bottom="+bottom+" floor="+
                    (box==null?"none":box.getClass().getField("field_72337_e").getDouble(box)-y));
            }
            if(age==1||age==10||age==40){
                Object pig=pigs.get(sample);
                Object actual=call(w,"func_147439_a",new Class[]{int.class,int.class,int.class},x+dx,y,z+dz);
                System.out.println("P6_OLD_ENTITY age="+age+" meta="+meta+" closed="+closed+" bottom="+bottom+" feet="+
                    (pig.getClass().getField("field_70163_u").getDouble(pig)-y)+" onGround="+pig.getClass().getField("field_70122_E").getBoolean(pig)+
                    " block="+call(registry,"func_148750_c",new Class[]{Object.class},actual));
            }
            sample++;
        }
        if(age==40) finished=true;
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

        Class[] xyz={int.class,int.class,int.class};
        if(Boolean.getBoolean("mfqm.audit.moor")){age++;moorTrial(w);return;}
        if(++age==1){
            if(Boolean.getBoolean("mfqm.audit.geometry")){
                geometry(w);
                finished=true;
                return;
            }
            for(int dx=-4;dx<=4;dx++)for(int dz=-4;dz<=4;dz++) {
                put(w,dx,-1,dz,block("minecraft:stone"));
                put(w,dx,0,dz,block("minecraft:air"));
            }
            put(w,0,0,0,block("MFQM:Bog"));
            put(w,0,3,3,block("MFQM:Bog"));
            Object morass=block("MFQM:Morass");
            put(w,3,1,0,morass);
            Class[] breaking={mc("world.World"),int.class,int.class,int.class,java.util.Random.class};
            for(int n=0;n<2;n++){
                Object result=call(morass,"Breaking",breaking,w,x+3,y+1,z,new java.util.Random(1));
                Object actual=call(w,"func_147439_a",xyz,x+3,y+1,z);
                System.out.println("ARCH_OLD break="+result+" target="+call(registry,"func_148750_c",new Class[]{Object.class},actual)+" meta="+call(w,"func_72805_g",xyz,x+3,y+1,z));
            }
        }
        if(age==200){
            for(int dx=0;dx<=3;dx++){
                Object actual=call(w,"func_147439_a",xyz,x+dx,y,z);
                System.out.println("ARCH_OLD flat="+dx+" block="+call(registry,"func_148750_c",new Class[]{Object.class},actual)+" meta="+call(w,"func_72805_g",xyz,x+dx,y,z));
            }
            for(int dy=0;dy<=3;dy++){
                Object actual=call(w,"func_147439_a",xyz,x,y+dy,z+3);
                System.out.println("ARCH_OLD vertical="+dy+" block="+call(registry,"func_148750_c",new Class[]{Object.class},actual));
            }
            finished=true;
        }
    }
}
