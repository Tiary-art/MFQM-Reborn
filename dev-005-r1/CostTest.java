package dev004;
class CostTest {
 public static void main(String[] args){
 for(int bits=0;bits<4;bits++){
 double sum=0;
 for(int i=0;i<100;i++){
 int u=Cost.units(7,(bits&1)!=0,(bits&2)!=0);
 sum+=Cost.extra(u,0);
 if(u>0)assert Math.abs(Cost.extra(u,.01f)+.01f-u*Cost.E)<1e-7;
 assert Cost.extra(u,1)==0;
 }
 System.out.println(bits+" "+sum);
 assert Math.abs(sum-200*Integer.bitCount(bits)*Cost.E)<1e-5;
 }
 for(int f:new int[]{7,6,5,6,7})assert Cost.units(f,true,true)==(f==7?4:0);
 assert !Cost.progressed(0,1)&&!Cost.progressed(1,0)&&!Cost.progressed(1,-1)&&Cost.progressed(-1,-1);
 }
}
