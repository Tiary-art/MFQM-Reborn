package mfqm.audit;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import com.google.gson.Gson;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.Display;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.lang.reflect.Method;

/** Isolated, read-only 1.7.10 client probe. Uses SRG names supplied by the production loader. */
@Mod(modid="mfqmvisibleaudit",name="Visible inventory evidence",version="1")
public final class LegacyVisibleProbe {
    private static final Class<?>[] NONE={};
    private final List<Object> rendered=new ArrayList<>();
    private int ticks;
    private boolean capture;
    @Mod.EventHandler public void init(FMLInitializationEvent event){
        FMLCommonHandler.instance().bus().register(this);
    }
    static Class<?> mc(String name) throws Exception {return Class.forName("net.minecraft."+name);}
    static Object call(Object object,String method,Class<?>[] signature,Object... args) throws Exception {
        return object.getClass().getMethod(method,signature).invoke(object,args);
    }
    static void record(String filename,Object data) throws Exception {
        Files.write(Paths.get(filename),new Gson().toJson(data).getBytes(StandardCharsets.UTF_8));
    }
    @SubscribeEvent public void inventory(TickEvent.ClientTickEvent event) throws Exception {
        if(event.phase!=TickEvent.Phase.END || ++ticks!=40)return;
        Class<?> tabs=mc("creativetab.CreativeTabs"),item=mc("item.Item"),stack=mc("item.ItemStack"),block=mc("block.Block");
        Object registry=item.getField("field_150901_e").get(null);
        List<Object> visible=new ArrayList<>();
        for(Object tab:(Object[])tabs.getField("field_78032_a").get(null)){
            if(tab==null)continue;
            List<Object> items=new ArrayList<>();
            call(tab,"func_78018_a",new Class<?>[]{List.class},items);
            for(int i=0;i<items.size();i++){
                Object s=items.get(i);
                String id=String.valueOf(call(registry,"func_148750_c",new Class<?>[]{Object.class},call(s,"func_77973_b",NONE)));
                if(!id.toLowerCase(Locale.ROOT).startsWith("mfqm:"))continue;
                Map<String,Object> row=new LinkedHashMap<>();
                row.put("registry",id);row.put("damage",call(s,"func_77960_j",NONE));
                row.put("tab",call(tab,"func_78013_b",NONE));row.put("position",i+1);
                row.put("name",call(s,"func_82833_r",NONE));visible.add(row);
            }
        }
        Map<String,Object> candidates=new LinkedHashMap<>();
        for(String line:Files.readAllLines(Paths.get("candidate-stacks.tsv"),StandardCharsets.UTF_8)){
            String[] cols=line.split("\t");String id="MFQM:"+cols[0];int damage=Integer.parseInt(cols[1]);
            Object it=call(registry,"func_82594_a",new Class<?>[]{String.class},id);
            Object s=stack.getConstructor(item,int.class,int.class).newInstance(it,1,damage);
            Map<String,Object> row=new LinkedHashMap<>();
            row.put("key",call(s,"func_77977_a",NONE));row.put("name",call(s,"func_82833_r",NONE));
            if(mc("item.ItemBlock").isInstance(it)){
                Object b=block.getMethod("func_149634_a",item).invoke(null,it);
                List<String> faces=new ArrayList<>();
                for(int side=0;side<6;side++){
                    Object sprite=call(b,"func_149691_a",new Class<?>[]{int.class,int.class},side,damage);
                    faces.add(sprite==null?"UNRESOLVED":String.valueOf(call(sprite,"func_94215_i",NONE)));
                }
                row.put("faces",faces);
                int renderType=(Integer)call(b,"func_149645_b",NONE);
                row.put("render_type",renderType);
                row.put("inventory_3d",mc("client.renderer.RenderBlocks").getMethod("func_147739_a",int.class).invoke(null,renderType));
                row.put("block_inventory_tint",call(b,"func_149741_i",new Class<?>[]{int.class},damage));
            }
            Object icon=call(it,"func_77617_a",new Class<?>[]{int.class},damage);
            if(icon!=null)row.put("icon",call(icon,"func_94215_i",NONE));
            row.put("item_tint",call(it,"func_82790_a",new Class<?>[]{stack,int.class},s,0));
            row.put("capture_index",rendered.size());rendered.add(s);
            candidates.put(id+"#"+damage,row);
        }
        record("legacy-visible.json",visible);record("legacy-candidates.json",candidates);
        System.out.println("MFQM audit recorded "+candidates.size()+" candidate stacks and "+visible.size()+" tab appearances");
        capture=true;
    }
    @SubscribeEvent public void screenshot(TickEvent.RenderTickEvent event) throws Exception {
        if(event.phase!=TickEvent.Phase.END || !capture)return;
        capture=false;
        Object client=mc("client.Minecraft").getMethod("func_71410_x").invoke(null);
        Object font=client.getClass().getField("field_71466_p").get(client),textures=call(client,"func_110434_K",NONE);
        Object renderer=mc("client.renderer.entity.RenderItem").newInstance();
        Method draw=renderer.getClass().getMethod("func_82406_b",mc("client.gui.FontRenderer"),mc("client.renderer.texture.TextureManager"),mc("item.ItemStack"),int.class,int.class);
        int w=Display.getWidth(),h=Display.getHeight();
        GL11.glMatrixMode(GL11.GL_PROJECTION);GL11.glLoadIdentity();GL11.glOrtho(0,w/2.,h/2.,0,-1000,1000);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);GL11.glLoadIdentity();GL11.glClearColor(.35f,.35f,.35f,1);
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT|GL11.GL_DEPTH_BUFFER_BIT);
        mc("client.renderer.RenderHelper").getMethod("func_74520_c").invoke(null);
        for(int i=0;i<rendered.size();i++)draw.invoke(renderer,font,textures,rendered.get(i),4+18*(i%20),4+18*(i/20));
        java.nio.ByteBuffer pixels=org.lwjgl.BufferUtils.createByteBuffer(w*h*4);
        GL11.glReadPixels(0,0,w,h,GL11.GL_RGBA,GL11.GL_UNSIGNED_BYTE,pixels);
        java.awt.image.BufferedImage image=new java.awt.image.BufferedImage(w,h,java.awt.image.BufferedImage.TYPE_INT_RGB);
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){int n=4*(y*w+x);image.setRGB(x,h-1-y,(pixels.get(n)&255)<<16 | (pixels.get(n+1)&255)<<8 | pixels.get(n+2)&255);}
        javax.imageio.ImageIO.write(image,"png",new java.io.File("legacy-inventory.png"));call(client,"func_71400_g",NONE);
    }
}
