package dev007r1;

import java.util.*;

// Test-only surface oracle. It never processes a model or a real player's data.
public final class SurfaceTrial {
 record Pixel(int player,int model,int skin,int face,int u,int v){}
 record Point(double x,double y,double z){
  Point turnAndMove(double elevation){return new Point(-z,y+elevation,x);}
 }
 static class Mask{
  final Set<Pixel> dirty=new HashSet<>();
  int last=-1;
  void wash(int tick){
   if(tick==last)return;
   last=tick;
   var it=dirty.iterator();
   for(int n=0;n<48&&it.hasNext();n++){it.next();it.remove();}
  }
 }
 public static void main(String[] args){
  Meter.start(true);
  Meter.buffer();
  Meter.vertex(0,1,2,.5f,1);
  Meter.vertex(0,1,2,Float.NaN,1);
  Meter.stop();
  Meter.vertex(0,1,2,.5f,1);
  assert Meter.finite==1 && Meter.vertices==2 && Meter.requests==1;
  assert Meter.nativeHits==0 && Meter.requestHits==0;
  var mask=new Mask();
  Point q=new Point(1,.25,2);
  Point touch=q.turnAndMove(-.5);
  assert touch.equals(new Point(-2,-.25,1));
  for(int i=0;i<97;i++)if(touch.y()<0)mask.dirty.add(new Pixel(1,1,1,2,i,12));
  assert q.turnAndMove(3).y()>0&&mask.dirty.contains(new Pixel(1,1,1,2,96,12));
  assert !mask.dirty.contains(new Pixel(1,1,1,3,96,12));
  assert !mask.dirty.contains(new Pixel(1,1,2,2,96,12));
  assert !mask.dirty.contains(new Pixel(1,2,1,2,96,12));
  assert !mask.dirty.contains(new Pixel(2,1,1,2,96,12));
  mask.wash(1);mask.wash(1);assert mask.dirty.size()==49;
  mask.wash(2);assert mask.dirty.size()==1;
  mask.wash(3);assert mask.dirty.isEmpty();
  System.out.println("PASS synthetic transform, retention, identity separation, tick wash 97/49/1/0; actual Meter scope, finite checks and no false attribution");
 }
}
