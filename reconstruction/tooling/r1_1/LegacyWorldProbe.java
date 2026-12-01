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
        names.addAll(Files.readAllLines(Paths.get("world-blocks.txt"),StandardCharsets.UTF_8));
        FMLCommonHandler.instance().bus().register(this);
    }
    @SubscribeEvent public void client(TickEvent.ClientTickEvent e)throws Exception{
        if(e.phase!=TickEvent.Phase.END)return;
        Object client=mc("client.Minecraft").getMethod("func_71410_x").invoke(null);
        if(++ticks==40){
            Class<?> settings=mc("world.WorldSettings"),mode=mc("world.WorldSettings$GameType"),type=mc("world.WorldType");
            Object config=settings.getConstructor(long.class,mode,boolean.class,boolean.class,type)
                .newInstance(42L,Enum.valueOf(mode.asSubclass(Enum.class),"CREATIVE"),false,false,type.getField("field_77138_c").get(null));
            call(client,"func_71371_a",new Class<?>[]{String.class,String.class,settings},"R11LegacyGallery","R11LegacyGallery",config);
        }
        Object player=client.getClass().getField("field_71439_g").get(client);
        if(player==null || player.getClass().getField("field_70173_aa").getInt(player)<100)return;
        if(!ready && !place){
            x=(int)Math.floor(player.getClass().getField("field_70165_t").getDouble(player))-9;
            y=(int)Math.floor(player.getClass().getField("field_70163_u").getDouble(player))+2;
            z=(int)Math.floor(player.getClass().getField("field_70161_v").getDouble(player))+4;
            player.getClass().getField("field_70177_z").setFloat(player,0);place=true;
        }
        if(!ready || ++wait<100)return;
        Object world=client.getClass().getField("field_71441_e").get(client);
        Class<?> access=mc("world.IBlockAccess"),block=mc("block.Block");
        Object registry=block.getField("field_149771_c").get(null);
        List<Object> output=new ArrayList<>();
        for(int i=0;i<names.size();i++){
            int xx=x+3*(i%7),zz=z+3*(i/7);
            Object b=call(world,"func_147439_a",new Class<?>[]{int.class,int.class,int.class},xx,y,zz);
            Map<String,Object> row=new LinkedHashMap<>();
            row.put("expected","MFQM:"+names.get(i));row.put("observed",call(registry,"func_148750_c",new Class<?>[]{Object.class},b));
            row.put("metadata",call(world,"func_72805_g",new Class<?>[]{int.class,int.class,int.class},xx,y,zz));
            row.put("position",Arrays.asList(xx,y,zz));
            List<String> faces=new ArrayList<>();
            for(int side=0;side<6;side++){
                Object icon=call(b,"func_149673_e",new Class<?>[]{access,int.class,int.class,int.class,int.class},world,xx,y,zz,side);
                faces.add(icon==null?"UNRESOLVED":String.valueOf(call(icon,"func_94215_i",NONE)));
            }
            row.put("faces",faces);row.put("color",call(b,"func_149720_d",new Class<?>[]{access,int.class,int.class,int.class},world,xx,y,zz));output.add(row);
        }
        Files.write(Paths.get("legacy-world.json"),new Gson().toJson(output).getBytes(StandardCharsets.UTF_8));
        System.out.println("MFQM placed world samples: "+output.size());
        call(client,"func_71400_g",NONE);
    }
    @SubscribeEvent public void server(TickEvent.WorldTickEvent e)throws Exception{
        if(e.phase!=TickEvent.Phase.END || !e.side.isServer() || !place || ready)return;
        Object world=e.getClass().getField("world").get(e);
        Object provider=world.getClass().getField("field_73011_w").get(world);
        if(provider.getClass().getField("field_76574_g").getInt(provider)!=0)return;
        Class<?> block=mc("block.Block");Object registry=block.getField("field_149771_c").get(null);
        Class<?>[] signature={int.class,int.class,int.class,block,int.class,int.class};
        for(int i=0;i<names.size();i++){
            int xx=x+3*(i%7),zz=z+3*(i/7);
            Object b=call(registry,"func_82594_a",new Class<?>[]{String.class},"MFQM:"+names.get(i));
            Object floor=call(registry,"func_82594_a",new Class<?>[]{String.class},names.get(i).equals("CustomLilyPad")?"minecraft:water":"minecraft:dirt");
            call(world,"func_147465_d",signature,xx,y-1,zz,floor,0,2);
            if(b==null || !("MFQM:"+names.get(i)).equals(call(registry,"func_148750_c",new Class<?>[]{Object.class},b)))
                throw new IllegalStateException("Original block lookup failed: "+names.get(i));
            call(world,"func_147465_d",signature,xx,y,zz,b,0,2);
            Object placed=call(world,"func_147439_a",new Class<?>[]{int.class,int.class,int.class},xx,y,zz);
            System.out.println("MFQM fixture server sample "+names.get(i)+" observed "+call(registry,"func_148750_c",new Class<?>[]{Object.class},placed));
        }
        ready=true;
    }
}
