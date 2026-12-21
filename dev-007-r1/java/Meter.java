package dev007r1;

// No Minecraft or third-party class links in the hot-path observer.
public final class Meter {
 static final String PKG="com.elfmcys.yesstevemodel.";
 static final String PLAYER=PKG+"o0ooO0o0ooo000OOO0o0oo0o";
 static final String DRAW=PKG+"ooOOo000OOO0ooO0oo0ooooO";
 static final String REQUEST=PKG+"oo0OOoOOOOO0Oo0O0oo0O0OO";
 static final boolean ENABLED=Boolean.getBoolean("dev007.ysm")&&Boolean.getBoolean("dev007.ysmTrace");
 static Thread owner;
 static boolean ysm;
 static int vertices,requests,finite,nativeHits,requestHits;
 static boolean seenVertex,seenBuffer;
 static void start(boolean custom){
 vertices=requests=finite=nativeHits=requestHits=0;
 ysm=custom;owner=Thread.currentThread();
 }
 static void stop(){owner=null;}
 static boolean inPath(String name){
 try{return StackWalker.getInstance().walk(s->s.limit(64).anyMatch(f->f.getClassName().equals(name)));}
 catch(RuntimeException ignored){return false;}
 }
 public static void buffer(){
 if(!ENABLED)return;
 seenBuffer=true;
 if(owner==Thread.currentThread() && ++requests<=16 && ysm&&inPath(REQUEST))requestHits++;
 }
 public static void vertex(float x,float y,float z,float u,float v){
 if(!ENABLED)return;
 seenVertex=true;
 if(owner!=Thread.currentThread())return;
 if(++vertices<=16 && ysm && inPath(DRAW))nativeHits++;
 if(Float.isFinite(x)&&Float.isFinite(y)&&Float.isFinite(z)&&Float.isFinite(u)&&Float.isFinite(v))finite++;
 }
}
