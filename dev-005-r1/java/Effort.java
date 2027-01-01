package dev004;
import art.tiary.mfqm.physics.ContactSampler;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.*;import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod.EventBusSubscriber(modid="mfqm",value=Dist.CLIENT)
public final class Effort {
 private record Sample(Player owner,int tick,String id,boolean horizontal,boolean up){}
 private record Bill(Player owner,int tick,int units,float paid,float added){}
 private static volatile Sample sample;
 private static volatile Bill bill;
 private static Player actor;
 private static Vec3 position,velocity,push;
 private static boolean rise;
 private static int tick;
 private static String id;
 private static ServerPlayer payer;
 private static int paidTick;
 private static float paid;
 static String medium(Player p){
 if(!Transition.local(p)||p.isAutoSpinAttack())return null;
 var c=ContactSampler.sample(p.level(),p);
 return c.definition()!=null && c.depthBlocks()>0 && Transition.accepts(c.definition().id())?c.definition().id():null;
 }
 static boolean locked(Player p){return p.getFoodData().getFoodLevel()<=6 && medium(p)!=null;}
 @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST)
 public static void input(net.minecraftforge.client.event.MovementInputUpdateEvent e){
 if(locked(e.getEntity())){var i=e.getInput();i.forwardImpulse=i.leftImpulse=0;i.jumping=false;}
 }
 public static Vec3 before(Entity e,Vec3 v){
 if(!e.level().isClientSide||!(e instanceof Player p)||p!=Minecraft.getInstance().player)return v;
 actor=null;
 id=medium(p);if(id==null)return v;
 actor=p;tick=p.tickCount;velocity=p.getDeltaMovement();position=p.position();push=Vec3.ZERO;rise=false;
 return p.getFoodData().getFoodLevel()<=6?new Vec3(0,v.y,0):v;
 }
 public static void after(Entity e){
 if(e.level().isClientSide&&actor==e)push=e.getDeltaMovement().subtract(velocity);
 }
 static void rise(Player p,boolean allowed){if(actor==p&&tick==p.tickCount)rise=allowed;}
 public static void finish(Entity e,MoverType type){
 if(!e.level().isClientSide||actor!=e||type!=MoverType.SELF||tick!=e.tickCount)return;
 var p=actor;actor=null;
 var d=p.position().subtract(position);
 boolean h=Cost.progressed(push.x,d.x)||Cost.progressed(push.z,d.z);
 var next=new Sample(p,tick,id,h,rise&&d.y>1e-8);
 sample=next;
 if(Transition.trace)System.out.println("H1 C "+tick+" "+id+" "+p.getFoodData().getFoodLevel()+" "+h+" "+next.up+" "+push.x+" "+push.z+" "+d.x+" "+d.y+" "+d.z);
 }
 public static void nativeCost(Player p,float amount){
 p.causeFoodExhaustion(amount);
 if(FMLEnvironment.dist!=Dist.CLIENT||!(p instanceof ServerPlayer s)||!Motion.owner(s))return;
 if(Transition.trace&&amount>0)System.out.println("H1 N "+s.tickCount+" "+amount);
 if(medium(s)==null)return;
 if(payer!=s||paidTick!=s.tickCount){payer=s;paidTick=s.tickCount;paid=0;}
 paid+=amount;
 }
 private static Sample used;
 @SubscribeEvent
 public static void settle(TickEvent.PlayerTickEvent event){
 if(event.phase!=TickEvent.Phase.END||!(event.player instanceof ServerPlayer p)||!Swim.enabled)return;
 var s=sample;
 var key=medium(p);
 if(key==null){used=s;bill=null;return;}
 if(bill!=null&&bill.owner==p&&bill.tick==p.tickCount)return;
 var mc=Minecraft.getInstance();
 boolean valid=s!=null&&s!=used&&s.owner==mc.player&&s.owner.level().dimension()==p.level().dimension()&&s.id.equals(key)&&s.owner.tickCount-s.tick<=2;
 used=s;
 int food=p.getFoodData().getFoodLevel();
 int units=Cost.units(food,valid&&s.horizontal,valid&&s.up);
 float credit=payer==p&&paidTick==p.tickCount?paid:0;
 float before=p.getFoodData().getExhaustionLevel(),extra=Cost.extra(units,credit);
 if(extra>0)p.causeFoodExhaustion(extra);
 float added=p.getFoodData().getExhaustionLevel()-before;
 bill=new Bill(p,p.tickCount,units,credit,added);
 if(Transition.trace)System.out.println("H1 S "+p.tickCount+" "+key+" "+food+" "+(valid?s.tick:-1)+" "+units+" "+credit+" "+added);
 }
 static String status(Player p){
 var key=medium(p);var s=sample;var b=bill;
 var t=key==null?null:Transition.state(p,key);
 boolean ok=key!=null&&s!=null&&s.owner==p&&s.tick==p.tickCount&&key.equals(s.id)&&!locked(p);
 return "food="+p.getFoodData().getFoodLevel()+" "+(key==null?"outside":locked(p)?"blocked <=6":"allowed")+" H="+(ok&&s.horizontal?2:0)+" V="+(ok&&s.up?2:0)+" server "+(key==null||b==null?"-":b.tick+" x"+b.units+" target="+b.units*Cost.E+" paid="+b.paid+" added="+b.added)+" vEff="+(t!=null&&t.accel>0?2/t.accel:0)+" a="+(t==null?0:t.accel);
 }
}
