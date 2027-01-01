package dev007r1;

import java.nio.file.*;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.model.PlayerModel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid="mfqm",value=Dist.CLIENT)
public final class PlayerProbe {
 static final String[] stages={"START","CLEAN","EDGE","DEEP","MOVE","WATER","VANILLA","RETURN","MAID"};
 static int stage,age,lastKey=-20,windows;
 static boolean ready,blocked,world,armed,used;
 static String version="UNKNOWN";
 static Path file;
 static int playerPre,cancel,playerPost,customPre,customPost,vanillaPre,vanillaPost,other,geometry,buffers,finite,drawStack,requestStack,texture,changes,unclosed;
 static Object lastTexture,renderer;
 static boolean custom;
 static void line(String msg){
 if(blocked)return;
 try{
 if(!ready){
 file=Minecraft.getInstance().gameDirectory.toPath().resolve("logs/mfqm-ysm-r1.log");
 Files.createDirectories(file.getParent());
 Files.writeString(file,"DEV-007-R1 DIAGNOSTIC_ONLY\n");
 com.mojang.logging.LogUtils.getLogger().info("DEV-007-R1 diagnostic: logs/mfqm-ysm-r1.log");
 ready=true;
 }
 Files.writeString(file,msg+"\n",StandardOpenOption.APPEND);
 }catch(IOException|RuntimeException ex){blocked=true;com.mojang.logging.LogUtils.getLogger().warn("DEV-007-R1 diagnostic unavailable: {}",ex.getClass().getSimpleName());}
 }
 @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e){
 if(!Boolean.getBoolean("dev007.ysmTrace")||e.phase!=TickEvent.Phase.END||blocked)return;
 if(!ready){
 version=ModList.get().getModContainerById("yes_steve_model").map(c->c.getModInfo().getVersion().toString().equals("2.6.5-forge+mc1.20.1")?"2.6.5":"UNSUPPORTED").orElse("ABSENT");
 line("START ysm="+version+" enabled="+Meter.ENABLED+" coat="+Boolean.getBoolean("dev004.coat"));
 }
 age++;
 if(age%100==0)summary("PERIODIC");
 }
 static boolean valid(){
 var mc=Minecraft.getInstance();
 return ready&&!blocked&&Meter.ENABLED&&!version.equals("UNSUPPORTED")&&mc.player!=null&&dev004.Motion.local()&&mc.screen==null&&!mc.options.getCameraType().isFirstPerson()&&mc.getCameraEntity()==mc.player;
 }
 @SubscribeEvent public static void key(InputEvent.Key e){
 if(!ready||e.getKey()!=GLFW.GLFW_KEY_F8||e.getAction()!=GLFW.GLFW_PRESS||age-lastKey<10||Minecraft.getInstance().screen!=null||Minecraft.getInstance().player==null)return;
 lastKey=age;summary("END");reset();stage=stage%8+1;
 line("BEGIN "+stages[stage]); Minecraft.getInstance().player.displayClientMessage(net.minecraft.network.chat.Component.literal("MFQM R1 / "+stages[stage]),true);
 }
 static void reset(){
 playerPre=cancel=playerPost=customPre=customPost=vanillaPre=vanillaPost=other=geometry=buffers=finite=drawStack=requestStack=texture=changes=unclosed=windows=0;
 close();
 }
 static void close(){
 if(renderer!=null)unclosed++;
 renderer=null;Meter.stop();world=false;armed=false;
 }
 @SubscribeEvent public static void level(RenderLevelStageEvent e){
 if(!ready)return;
 if(e.getStage()==RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS){
 close();world=valid();
 if(world&&age>=next){armed=true;used=false;windows++;next=age+20;}
 }
 if(e.getStage()==RenderLevelStageEvent.Stage.AFTER_ENTITIES)close();
 }
 static int next;
 static boolean mine(Object p){return world&&armed&&p==Minecraft.getInstance().player;}
 @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true)
 public static void player(RenderPlayerEvent.Pre e){if(mine(e.getEntity())){playerPre++;if(e.isCanceled())cancel++;}}
 @SubscribeEvent public static void post(RenderPlayerEvent.Post e){if(mine(e.getEntity()))playerPost++;}
 @SubscribeEvent(priority=EventPriority.LOWEST)
 public static void begin(RenderLivingEvent.Pre<?,?> e){
 if(!mine(e.getEntity())||used)return;
 var r=e.getRenderer();
 custom=version.equals("2.6.5")&&r.getClass().getName().equals(Meter.PLAYER);
 if(!custom&&!(r instanceof PlayerRenderer)){other++;return;}
 if(custom){
 customPre++;
 try{
 var id=((net.minecraft.client.renderer.entity.EntityRenderer)r).getTextureLocation(e.getEntity());
 if(id!=null){texture++;if(lastTexture!=null&&!lastTexture.equals(id))changes++;lastTexture=id;}
 }catch(RuntimeException ignored){}
 }else vanillaPre++;
 renderer=r;used=true;Meter.start(custom);
 }
 @SubscribeEvent(priority=EventPriority.HIGHEST)
 public static void end(RenderLivingEvent.Post<?,?> e){
 if(!mine(e.getEntity())||e.getRenderer()!=renderer)return;
 Meter.stop();renderer=null;
 if(custom)customPost++;else vanillaPost++;
 geometry+=Meter.vertices;buffers+=Meter.requests;finite+=Meter.finite;drawStack+=Meter.nativeHits;requestStack+=Meter.requestHits;
 }
 static void summary(String reason){
 String route=customPost>0&&vanillaPost>0?"MIXED":customPost>0?"YSM_RENDERER":vanillaPost>0?"VANILLA_RENDERER":"UNKNOWN";
 line(reason+" stage="+stages[stage]+" tick="+age+" ysm="+version+" eligible="+valid()+" windows="+windows+" route="+route+" playerPre/cancel/post="+playerPre+"/"+cancel+"/"+playerPost+" ysmPre/post="+customPre+"/"+customPost+" vanillaPre/post="+vanillaPre+"/"+vanillaPost+" other="+other+" unclosed="+unclosed+" textureRead/change="+texture+"/"+changes+" hooksBuffer/vertex="+Meter.seenBuffer+"/"+Meter.seenVertex+" bufferCalls="+buffers+" fullVertexCalls="+geometry+" finiteXYZUV="+finite+" ysmRequestStack="+requestStack+" ysmDrawStack="+drawStack+" model=UNKNOWN surfaceSamples=UNKNOWN contacts=UNKNOWN overlayDrawn=0 reason=DIAGNOSTIC_ONLY");
 }
 @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e){
 if(ready){summary("EXIT");reset();lastTexture=null;stage=0;}
 }
}
