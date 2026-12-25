package dev004;
final class Cost {
 static final float E=.1f*28*.01f;
 static int units(int food,boolean horizontal,boolean up){
 return food<=6?0:(horizontal?2:0)+(up?2:0);
 }
 static float extra(int units,float paid){return Math.max(0,units*E-paid);}
 static boolean progressed(double input,double displacement){return input*displacement>1e-12;}
}
