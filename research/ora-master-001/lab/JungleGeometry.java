package ora.master;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Random;

/** Each layout is built once on fresh air. Never remove a Jungle source to make a control. */
@Mod(modid="orajunglegeometry",name="ORA Stage A Jungle geometry observer",version="1")
public final class JungleGeometry {
    private boolean done;
    private static final int Y=160;
    // Center, below, west, east, north, south, NW, NE, SW, SE, above, roof15, roof16.
    private static final int[][] OFFSETS={
        {0,0,0},{0,-1,0},{-1,0,0},{1,0,0},{0,0,-1},{0,0,1},
        {-1,0,-1},{1,0,-1},{-1,0,1},{1,0,1},{0,1,0},{0,15,0},{0,16,0}
    };
    private static final String[] CASES={
        "full","no-diagonals","missing-below","missing-west","missing-east","missing-north",
        "missing-south","missing-nw","missing-ne","missing-sw","missing-se",
        "same-above","stone-above","roof15","roof16"
    };

    @Mod.EventHandler public void init(FMLInitializationEvent event){
        FMLCommonHandler.instance().bus().register(this);
    }

    @SubscribeEvent public void tick(TickEvent.WorldTickEvent event) throws Exception {
        if(done || event.phase!=TickEvent.Phase.END) return;
        Object world=event.getClass().getField("world").get(event);
        Class<?> w=Class.forName("net.minecraft.world.World");
        if(w.getField("field_72995_K").getBoolean(world)) return;
        Object provider=w.getField("field_73011_w").get(world);
        if(provider.getClass().getField("field_76574_g").getInt(provider)!=0) return;
        done=true;
        Class<?> mfqm=Class.forName("MoreFunQuicksandMod.main.MFQM");
        Class<?> block=Class.forName("net.minecraft.block.Block");
        Object jungle=mfqm.getField("JungleQuicksandBlock").get(null);
        Object registry=block.getField("field_149771_c").get(null);
        Method lookup=registry.getClass().getMethod("func_82594_a",String.class);
        Object air=lookup.invoke(registry,"minecraft:air");
        Object stone=lookup.invoke(registry,"minecraft:stone");
        Method read=w.getMethod("func_147439_a",int.class,int.class,int.class);
        Method put=w.getMethod("func_147465_d",int.class,int.class,int.class,block,int.class,int.class);
        Method meta=w.getMethod("func_72805_g",int.class,int.class,int.class);
        Method can=mfqm.getMethod("CanBeMudTentacles",w,int.class,int.class,int.class,block,int.class);
        long seed=(Long)w.getMethod("func_72905_C").invoke(world);
        long time=(Long)w.getMethod("func_82737_E").invoke(world);
        boolean enabled=mfqm.getField("QSMudTentacles").getBoolean(null);
        Object chunk=w.getMethod("func_72938_d",int.class,int.class).invoke(world,1064,808);
        Random reference=(Random)chunk.getClass().getMethod("func_76617_a",long.class).invoke(chunk,987654321L);
        int chunkDraw=reference.nextInt(10);
        if(seed!=42L || chunkDraw!=0) throw new AssertionError("Unexpected world or chunk eligibility");
        System.out.println("JUNGLE_WORLD "+seed+" "+time+" 66 50 "+chunkDraw+" "+enabled);
        for(int i=0;i<CASES.length;i++){
            int x=1058+(i%4)*4, z=802+(i/4)*4;
            Object[] layout=new Object[OFFSETS.length];
            Arrays.fill(layout,air);
            Arrays.fill(layout,0,10,jungle);
            if(i==1) Arrays.fill(layout,6,10,air);
            if(i>=2 && i<=10) layout[i-1]=air;
            if(i==11) layout[10]=jungle;
            if(i>=12) layout[i-2]=stone;
            for(int j=0;j<layout.length;j++){
                int[] d=OFFSETS[j];
                if(read.invoke(world,x+d[0],Y+d[1],z+d[2])!=air) throw new AssertionError("Site was not fresh: "+CASES[i]);
                if(layout[j]!=air) put.invoke(world,x+d[0],Y+d[1],z+d[2],layout[j],0,2);
            }
            StringBuilder snapshot=new StringBuilder();
            for(int j=0;j<layout.length;j++){
                int[] d=OFFSETS[j];
                Object actual=read.invoke(world,x+d[0],Y+d[1],z+d[2]);
                if(actual!=layout[j]) throw new AssertionError("Layout changed: "+CASES[i]+" "+j);
                snapshot.append(actual==jungle?'J':actual==stone?'S':'A');
            }
            int actualMeta=(Integer)meta.invoke(world,x,Y,z);
            boolean result=(Boolean)can.invoke(null,world,x,Y,z,jungle,actualMeta);
            System.out.println("JUNGLE_CASE "+CASES[i]+" "+x+" "+Y+" "+z+" "+actualMeta+" "+snapshot+" "+result);
            boolean expected=enabled && (i<=1 || (i>=7 && i<=10) || i==14);
            if(actualMeta!=0 || result!=expected) throw new AssertionError(CASES[i]);
        }
        System.out.println("STAGE_A_COMPLETE "+enabled);
        Class<?> server=Class.forName("net.minecraft.server.MinecraftServer");
        server.getMethod("func_71263_m").invoke(server.getMethod("func_71276_C").invoke(null));
    }
}
