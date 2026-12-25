package ora.master;

import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.lang.reflect.*;
import java.util.*;

@Mod(modid="oramastera",name="ORA Stage A research fixture",version="1")
public class StageA {
    private Object w, mud, air, stone, soft, jungle, pig;
    private Class<?> api, world, block, entity;
    private int tick;
    private long time;
    private boolean enabled;
    private final int x=1064, y=160, z=808;
    private static Class<?> mc(String name) throws Exception { return Class.forName("net.minecraft."+name); }
    private static Object get(Object target,String field) throws Exception { return target.getClass().getField(field).get(target); }
    private static Object invoke(Object target,String name,Class<?>[] signature,Object... values) throws Exception {
        return target.getClass().getMethod(name,signature).invoke(target,values);
    }
    private Object original(String name,Class<?>[] signature,Object... values) throws Exception {
        return api.getMethod(name,signature).invoke(null,values);
    }
    private static Class<?>[] sig(Class<?>... types) { return types; }
    private void record(String name,Object value) { System.out.println("STAGE_A\t"+tick+"\t"+time+"\t"+name+"\t"+value); }
    private Object registered(String name) throws Exception {
        return invoke(block.getField("field_149771_c").get(null),"func_82594_a",sig(String.class),name);
    }
    private void put(int a,int b,int c,Object material,int meta) throws Exception {
        invoke(w,"func_147465_d",sig(int.class,int.class,int.class,block,int.class,int.class),a,b,c,material,meta,2);
    }
    private void cross(int a,Object material) throws Exception {
        for(int[] offset:new int[][]{{0,0,0},{0,-1,0},{-1,0,0},{1,0,0},{0,0,-1},{0,0,1}})
            put(a+offset[0],y+offset[1],z+offset[2],material,0);
    }
    private boolean can(int a,Object b,int meta) throws Exception {
        StringBuilder layout=new StringBuilder();
        Object registry=block.getField("field_149771_c").get(null);
        int[][] offsets={{0,0,0},{0,1,0},{0,-1,0},{-1,0,0},{1,0,0},{0,0,-1},{0,0,1},{-1,0,-1},{1,0,-1},{-1,0,1},{1,0,1},{0,15,0},{0,16,0}};
        for(int[] o:offsets){
            Object here=invoke(w,"func_147439_a",sig(int.class,int.class,int.class),a+o[0],y+o[1],z+o[2]);
            if(layout.length()>0)layout.append("|");
            layout.append(invoke(registry,"func_148750_c",sig(Object.class),here));
        }
        record("layout",a+","+meta+","+layout);
        return (Boolean)original("CanBeMudTentacles",sig(world,int.class,int.class,int.class,block,int.class),w,a,y,z,b,meta);
    }
    private void geometry() throws Exception {
        Object[] materials={mud,soft,jungle}; int[] bounds={40,20,10};
        for(int i=0;i<materials.length;i++) {
            Object chunk=invoke(w,"func_72938_d",sig(int.class,int.class),x,z);
            Random r=(Random)invoke(chunk,"func_76617_a",sig(long.class),987654321L);
            int cell=(i==0 ? x : i==1 ? x-4 : x+4);
            cross(cell,materials[i]);
            record("chunk-"+bounds[i],r.nextInt(bounds[i])+","+can(cell,materials[i],0));
        }
        cross(x,mud);
        record("cross-no-diagonals",can(x,mud,0));
        for(int dx:new int[]{-1,1}) for(int dz:new int[]{-1,1}) put(x+dx,y,z+dz,mud,3);
        record("cross-with-diagonals",can(x,mud,3));
        for(int[] offset:new int[][]{{-1,0,0},{1,0,0},{0,0,-1},{0,0,1},{0,-1,0}}) {
            int a=x+offset[0],b=y+offset[1],c=z+offset[2];
            put(a,b,c,air,0);record("missing-"+Arrays.toString(offset),can(x,mud,3));put(a,b,c,mud,3);
        }
        put(x,y+1,z,mud,0);record("covered-same",can(x,mud,3));put(x,y+1,z,air,0);
        put(x,y+15,z,stone,0);record("roof15",can(x,mud,3));put(x,y+15,z,air,0);
        put(x,y+16,z,stone,0);record("roof16",can(x,mud,3));put(x,y+16,z,air,0);
        put(x,y,z,air,0);record("center-air",can(x,mud,0));put(x,y,z,mud,3);
        cross(x+16,mud);
        Object chunk=invoke(w,"func_72938_d",sig(int.class,int.class),x+16,z);
        record("adjacent-chunk",((Random)invoke(chunk,"func_76617_a",sig(long.class),987654321L)).nextInt(40)+","+can(x+16,mud,3));
    }
    private Object food(String field) throws Exception {
        Object item=mc("init.Items").getField(field).get(null);
        Object stack=mc("item.ItemStack").getConstructor(mc("item.Item")).newInstance(item);
        return mc("entity.item.EntityItem").getConstructor(world,double.class,double.class,double.class,mc("item.ItemStack")).newInstance(w,x+.5,y+.6,z+.5,stack);
    }
    private int count(String simple) throws Exception {
        int n=0;
        for(Object e:(List<?>)get(w,"field_72996_f")) if(e.getClass().getSimpleName().equals(simple)) n++;
        return n;
    }
    private void bait(String label,String item,int attempts) throws Exception {
        int before=count("EntityLongStick"),dead=0;
        for(int i=0;i<attempts;i++){
            Object e=food(item);
            original("HandleMudTentacles",sig(world,entity,int.class,int.class,int.class,block,int.class),w,e,x,y,z,mud,3);
            if((Boolean)get(e,"field_70128_L")) dead++;
        }
        record(label,attempts+","+dead+","+(count("EntityLongStick")-before));
    }
    private void spawn(String label,Object target,int attempts) throws Exception {
        int before=count("EntityMudTentacles");
        for(int i=0;i<attempts;i++)
            original("SpawnMudTentacles",sig(world,entity,int.class,int.class,int.class,block,int.class,int.class,int.class),
                w,target,x,y,z,mud,3,128,10);
        record(label,attempts+","+(count("EntityMudTentacles")-before));
    }
    private Object makePig() throws Exception {
        Object p=mc("entity.passive.EntityPig").getConstructor(world).newInstance(w);
        invoke(p,"func_70107_b",sig(double.class,double.class,double.class),x+.5,y+.25,z+.5);
        return p;
    }
    private void effect(Object e,int id,int amp) throws Exception {
        Class<?> type=mc("potion.PotionEffect");
        invoke(e,"func_70690_d",sig(type),type.getConstructor(int.class,int.class,int.class).newInstance(id,100,amp));
    }
    private void particles() throws Exception {
        Class<?> access=mc("world.IWorldAccess");
        Object listener=Proxy.newProxyInstance(access.getClassLoader(),new Class<?>[]{access},(proxy,method,args)->{
            if(method.getName().equals("equals")) return proxy==args[0];
            if(method.getName().equals("hashCode")) return System.identityHashCode(proxy);
            if(method.getName().equals("func_72708_a") && args[0].equals("mobSpell"))
                record("blob-particle",args[0]+","+args[4]+","+args[5]+","+args[6]+","+Thread.currentThread().getStackTrace()[3].getMethodName());
            return null;
        });
        Object blob=Class.forName("MoreFunQuicksandMod.main.entity.EntitySandBlob").getConstructor(world).newInstance(w);
        invoke(blob,"func_70107_b",sig(double.class,double.class,double.class),x+.5,y+.6,z+.5);
        Method update=mc("entity.EntityLivingBase").getDeclaredMethod("func_70679_bo");update.setAccessible(true);
        Object regen=mc("potion.Potion").getField("field_76428_l").get(null);
        invoke(w,"func_72954_a",sig(access),listener);
        try {
            Object before=invoke(blob,"func_70660_b",sig(mc("potion.Potion")),regen);
            record("blob-before",before);
            cross(x,soft);
            for(int i=0;i<40;i++){
                invoke(soft,"func_149670_a",sig(world,int.class,int.class,int.class,entity),w,x,y,z,blob);
                Object active=invoke(blob,"func_70660_b",sig(mc("potion.Potion")),regen);
                if(i==0) record("blob-effect",invoke(active,"func_76456_a",sig())+","+invoke(active,"func_76459_b",sig())+","+invoke(active,"func_76458_c",sig())+","+invoke(regen,"func_76401_j",sig()));
                update.invoke(blob);
            }
        } finally {invoke(w,"func_72848_b",sig(access),listener);}
    }
    @Mod.EventHandler public void init(FMLInitializationEvent e) { FMLCommonHandler.instance().bus().register(this); }
    @SubscribeEvent public void tick(TickEvent.WorldTickEvent event) throws Exception {
        if(event.phase!=TickEvent.Phase.END) return;
        w=event.getClass().getField("world").get(event);
        if((Boolean)get(w,"field_72995_K") || ((Number)get(get(w,"field_73011_w"),"field_76574_g")).intValue()!=0) return;
        tick++; time=(Long)invoke(w,"func_82737_E",sig());
        if(tick==1) {
            api=Class.forName("MoreFunQuicksandMod.main.MFQM");world=mc("world.World");entity=mc("entity.Entity");block=mc("block.Block");
            enabled=api.getField("QSMudTentacles").getBoolean(null);
            mud=api.getField("MudBlock").get(null);jungle=api.getField("JungleQuicksandBlock").get(null);
            soft=api.getField("SoftQuicksandBlock").get(null);air=registered("minecraft:air");stone=registered("minecraft:stone");
            record("world",invoke(w,"func_72905_C",sig())+","+enabled+","+x+","+y+","+z);
            geometry();pig=makePig();
        }
        record("authoritative",invoke(w,"func_72805_g",sig(int.class,int.class,int.class),x,y,z)+","+count("EntityMudTentacles")+","+count("EntityLongStick"));
        if(time%128==63){cross(x,mud);bait("offtime-meat","field_151147_al",64);spawn("offtime-pig",pig,64);}
        if(time%128==64){cross(x,mud);bait("apple","field_151034_e",64);bait("stick","field_151055_y",64);bait("meat","field_151147_al",64);}
        if(time%128==0){
            cross(x,mud);spawn("eligible-pig",pig,128);
            Object blocked=makePig();effect(blocked,18,0);effect(blocked,4,3);spawn("weak-fatigue3",blocked,128);
            Object allowed=makePig();effect(allowed,18,0);effect(allowed,4,2);spawn("weak-fatigue2",allowed,128);
            Object vertical=makePig();vertical.getClass().getField("field_70124_G").setBoolean(vertical,true);spawn("vertical",vertical,64);
            Object wide=makePig();wide.getClass().getField("field_70130_N").setFloat(wide,1.75f);spawn("width-equal",wide,64);
            spawn("null-target",null,64);spawn("item-target",food("field_151147_al"),64);
            Object weakless=makePig();effect(weakless,4,3);spawn("fatigue3-alone",weakless,128);
            // Slot 5 (Can) is deliberately varied independently of the center cell's metadata.
            record("passed-meta-15",can(x,mud,15));
            particles();
            System.out.println("STAGE_A_COMPLETE "+enabled);
            Object server=mc("server.MinecraftServer").getMethod("func_71276_C").invoke(null);
            invoke(server,"func_71263_m",sig());
        }
    }
}
