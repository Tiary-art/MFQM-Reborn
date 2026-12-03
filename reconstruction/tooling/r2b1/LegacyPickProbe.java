package mfqm.audit;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.nio.file.*;
import java.nio.FloatBuffer;
import java.util.*;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;


/** Run as a separate 1.7.10 fixture in a disposable client world. All sampled blocks are original instances. */
@Mod(modid="mfqmpickprobe",name="MFQM original picking probe",version="1")
public final class LegacyPickProbe {
    private static Class<?> mc(String name)throws Exception { return Class.forName("net.minecraft."+name); }
    private static Object call(Object o,String method,Class<?>[] types,Object... args)throws Exception {
        return o.getClass().getMethod(method,types).invoke(o,args);
    }
    private int ticks;
    private boolean done;
    private volatile boolean requestDig, digVerified;
    private static final Class<?>[] NONE={};
    @Mod.EventHandler public void init(FMLInitializationEvent event) { FMLCommonHandler.instance().bus().register(this); }
    private static Object field(Object o,String name)throws Exception {return o.getClass().getField(name).get(o);}
    private Object world,registry,player;
    private int x,y,z;
    private Object at(String id)throws Exception{return call(registry,"func_82594_a",new Class[]{String.class},id);}
    private void put(int dx,int dy,int dz,Object block)throws Exception{
        call(world,"func_147465_d",new Class[]{int.class,int.class,int.class,mc("block.Block"),int.class,int.class},x+dx,y+dy,z+dz,block,0,2);
    }
    private Object vec(double xx,double yy,double zz)throws Exception {
        return mc("util.Vec3").getMethod("func_72443_a",double.class,double.class,double.class).invoke(null,x+xx,y+yy,z+zz);
    }
    private String ray(double zz,double height)throws Exception {
        Object hit=call(world,"func_72933_a",new Class[]{mc("util.Vec3"),mc("util.Vec3")},vec(.5,height,zz),vec(.5,height,3.5));
        return hit==null?"miss":String.valueOf((Integer)field(hit,"field_72309_d")-z);
    }
    private float camera(Object client,int mode)throws Exception {
        Object settings=field(client,"field_71474_y"),renderer=field(client,"field_71460_t");
        settings.getClass().getField("field_74320_O").setInt(settings,mode);
        java.lang.reflect.Method setup=renderer.getClass().getDeclaredMethod("func_78467_g",float.class);
        setup.setAccessible(true);
        GL11.glMatrixMode(GL11.GL_MODELVIEW); GL11.glPushMatrix(); GL11.glLoadIdentity();
        try {
            setup.invoke(renderer,1f);
            FloatBuffer matrix=BufferUtils.createFloatBuffer(16);GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX,matrix);
            return Math.abs(matrix.get(14));
        } finally { GL11.glPopMatrix(); }
    }
    @SubscribeEvent public void client(TickEvent.ClientTickEvent e)throws Exception {
        if(e.phase!=TickEvent.Phase.END) return;
        Object client=mc("client.Minecraft").getMethod("func_71410_x").invoke(null);
        if(done) {
            if(digVerified) {
                System.out.println("P0_ORACLE_COMPLETE");
                call(client,"func_71400_g",NONE);
            }
            return;
        }
        if(++ticks==40){
            Class settings=mc("world.WorldSettings"),mode=mc("world.WorldSettings$GameType"),type=mc("world.WorldType");
            Object config=settings.getConstructor(long.class,mode,boolean.class,boolean.class,type).newInstance(42L,Enum.valueOf(mode,"CREATIVE"),false,false,type.getField("field_77138_c").get(null));
            call(client,"func_71371_a",new Class[]{String.class,String.class,settings},"R11LegacyGallery","R11LegacyGallery",config);
        }
        player=field(client,"field_71439_g");
        if(player==null || (Integer)field(player,"field_70173_aa")<70)return;
        done=true;
        world=field(client,"field_71441_e"); registry=mc("block.Block").getField("field_149771_c").get(null);
        x=(int)Math.floor((Double)field(player,"field_70165_t")); z=(int)Math.floor((Double)field(player,"field_70161_v")); y=150;
        Object air=at("minecraft:air"),dirt=at("minecraft:dirt");
        put(0,0,2,dirt); put(0,0,-1,air);
        for(String id:Files.readAllLines(Paths.get("ids.txt"))){
            Object b=at("MFQM:"+id);put(0,0,0,b);
            String outside=ray(-.5,.5),inside=ray(.5,.5),above=ray(.5,.95);
            player.getClass().getField("field_70122_E").setBoolean(player,false);
            Class[] args={mc("entity.player.EntityPlayer"),mc("world.World"),int.class,int.class,int.class};
            Object floating=call(b,"func_149737_a",args,player,world,x,y,z);
            player.getClass().getField("field_70122_E").setBoolean(player,true);
            Object grounded=call(b,"func_149737_a",args,player,world,x,y,z);
            call(world,"func_72921_c",new Class[]{int.class,int.class,int.class,int.class,int.class},x,y,z,1,2);
            String metaOne=ray(.5,.5);
            Object icon=call(b,"func_149691_a",new Class[]{int.class,int.class},0,0);
            Object side=call(b,"func_149691_a",new Class[]{int.class,int.class},id.equals("TangleRootMoss")?1:2,0);
            System.out.println("P0_ORACLE "+id+" outside="+outside+" inside="+inside+" high="+above+" airProgress="+floating+" groundProgress="+grounded+" metaOne="+metaOne+" bottom="+(icon==null?"none":call(icon,"func_94215_i",NONE))+" overlayFace="+(side==null?"none":call(side,"func_94215_i",NONE)));
        }
        call(player,"func_70080_a",new Class[]{double.class,double.class,double.class,float.class,float.class},x+.5,y+.5,z+.5,0f,0f);
        put(0,0,0,air);
        for(int mode=1;mode<=2;mode++){
            for(int dy=-2;dy<=2;dy++)for(int dz=-4;dz<=4;dz++)put(0,dy,dz,air);
            float open=camera(client,mode);
            for(int dy=-2;dy<=2;dy++)put(0,dy,mode==1?-2:2,at("MFQM:Mud"));
            float blocked=camera(client,mode);
            for(int dy=-2;dy<=2;dy++)put(0,dy,0,at("MFQM:Mud"));
            float inside=camera(client,mode);
            System.out.println("P0_CAMERA mode="+mode+" open="+open+" blocked="+blocked+" inside="+inside);
        }
        Object settings=field(client,"field_71474_y");
        Object overlay=Class.forName("MoreFunQuicksandMod.main.client.CustomRenderOverlayEvent").newInstance();
        for(int mode=0;mode<=2;mode++){
            settings.getClass().getField("field_74320_O").setInt(settings,mode);
            GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
            GL11.glDisable(GL11.GL_DEPTH_TEST);
            GL11.glClearColor(1,0,1,1); GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
            call(overlay,"RenderOverlay",new Class[]{Class.forName("net.minecraftforge.client.event.RenderWorldLastEvent")},(Object)null);
            java.nio.ByteBuffer pixel=BufferUtils.createByteBuffer(4);
            GL11.glReadPixels(250,150,1,1,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixel);
            System.out.println("P0_OVERLAY mode="+mode+" rgba="+(pixel.get(0)&255)+","+(pixel.get(1)&255)+","+(pixel.get(2)&255)+","+(pixel.get(3)&255));
            GL11.glPopAttrib();
        }
        requestDig=true;
    }

    @SubscribeEvent public void dig(TickEvent.WorldTickEvent event)throws Exception {
        if(!requestDig || digVerified || !event.side.isServer() || event.phase!=TickEvent.Phase.END)return;
        Object level=event.getClass().getField("world").get(event);
        List players=(List)field(level,"field_73010_i");
        if(players.isEmpty())return;
        Object p=players.get(0), manager=field(p,"field_71134_c");
        Object mud=at("MFQM:Mud"), grass=at("minecraft:grass");
        Class[] set={int.class,int.class,int.class,mc("block.Block"),int.class,int.class};
        Class[] xyz={int.class,int.class,int.class};
        call(level,"func_147465_d",set,x,y,z,mud,1,2);
        call(level,"func_147465_d",set,x,y,z+2,grass,0,2);
        Class mode=mc("world.WorldSettings$GameType");
        call(manager,"func_73076_a",new Class[]{mode},Enum.valueOf(mode,"SURVIVAL"));
        call(p,"func_70080_a",new Class[]{double.class,double.class,double.class,float.class,float.class},x+.5,y+.5-(Float)call(p,"func_70047_e",NONE),z+.5,0f,0f);
        p.getClass().getField("field_70122_E").setBoolean(p,true);
        Object hit=call(level,"func_72933_a",new Class[]{mc("util.Vec3"),mc("util.Vec3")},vec(.5,.5,.5),vec(.5,.5,3.5));
        int hz=(Integer)field(hit,"field_72309_d");
        call(manager,"func_73074_a",new Class[]{int.class,int.class,int.class,int.class},x,y,hz,2);
        for(int i=0;i<80;i++)call(manager,"func_73075_a",NONE);
        call(manager,"func_73082_a",xyz,x,y,hz);
        boolean removed=call(level,"func_147439_a",xyz,x,y,z)==at("minecraft:air");
        boolean far=call(level,"func_147439_a",xyz,x,y,z+2)==grass;
        System.out.println("P0_ORIGINAL_SURVIVAL selectedOffset="+(hz-z)+" nearRemoved="+removed+" farGrassPreserved="+far);
        if(!removed || !far || hz!=z)throw new IllegalStateException("original survival target");
        digVerified=true;
    }
}
