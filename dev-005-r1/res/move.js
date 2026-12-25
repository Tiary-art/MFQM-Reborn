function initializeCoreMod() {
 var ASMAPI=Java.type("net.minecraftforge.coremod.api.ASMAPI");
 var O=Java.type("org.objectweb.asm.Opcodes");
 var V=Java.type("org.objectweb.asm.tree.VarInsnNode");
 var L=Java.type("org.objectweb.asm.tree.InsnList");
 var M=Java.type("org.objectweb.asm.tree.MethodInsnNode");
 var name="dev004/Motion";
 var vec="Lnet/minecraft/world/phys/Vec3;";
 var entity="Lnet/minecraft/world/entity/Entity;";
 var living="net/minecraft/world/entity/LivingEntity";
 var fluid="(Lnet/minecraftforge/fluids/FluidType;)V";
 return {effortInput:{target:{type:"METHOD",class:"net.minecraft.world.entity.Entity",methodName:"m_19920_",methodDesc:"(F"+vec+")V"},transformer:function(m){
    var ops=m.instructions.toArray();
    var a=new L();a.add(new V(O.ALOAD,0));a.add(new V(O.ALOAD,2));
    a.add(new M(O.INVOKESTATIC,"dev004/Effort","before","("+entity+vec+")"+vec,false));a.add(new V(O.ASTORE,2));m.instructions.insert(a);
    for(var i=0;i<ops.length;i++)if(ops[i].getOpcode()==O.RETURN){
      var b=new L();b.add(new V(O.ALOAD,0));b.add(new M(O.INVOKESTATIC,"dev004/Effort","after","("+entity+")V",false));m.instructions.insertBefore(ops[i],b);
    }
    return m;
 }},effortStats:{target:{type:"METHOD",class:"net.minecraft.world.entity.player.Player",methodName:"m_36378_",methodDesc:"(DDD)V"},transformer:function(m){
    var ops=m.instructions.toArray();
    for(var i=0;i<ops.length;i++)if(ops[i].getOpcode()==O.INVOKEVIRTUAL && ops[i].desc=="(F)V" && (ops[i].name==ASMAPI.mapMethod("m_36399_") || ops[i].name=="m_36399_")){
      m.instructions.set(ops[i],new M(O.INVOKESTATIC,"dev004/Effort","nativeCost","(Lnet/minecraft/world/entity/player/Player;F)V",false));
    }
    return m;
 }},localStep:{target:{type:"METHOD",class:"net.minecraft.world.entity.Entity",methodName:"m_20272_",methodDesc:"("+vec+")"+vec},transformer:function(m){
   var ops=m.instructions.toArray();
   for(var i=0;i<ops.length;i++)if(ops[i].getOpcode()==O.INVOKEVIRTUAL && ops[i].name=="getStepHeight" && ops[i].desc=="()F"){
    var a=new L();a.add(new V(O.ALOAD,0));
    a.add(new M(O.INVOKESTATIC,"dev004/Vertical","stepHeight","(F"+entity+")F",false));
    m.instructions.insert(ops[i],a);
   }
   return m;
 }},bogJump:{target:{type:"METHOD",class:"net.minecraft.world.entity.LivingEntity",methodName:"m_8107_",methodDesc:"()V"},transformer:function(m){
 var list=m.instructions.toArray();
 var pre=new L();pre.add(new V(O.ALOAD,0));
 pre.add(new M(O.INVOKESTATIC,"dev004/Swim","before","(L"+living+";)V",false));m.instructions.insert(pre);
 for(var i=0;i<list.length;i++){
 var op=list[i];
 if(op.getOpcode()==O.INVOKEVIRTUAL && op.name=="jumpInFluid" && op.desc==fluid){
 m.instructions.set(op,new M(O.INVOKESTATIC,"dev004/Swim","fluidJump","(L"+living+";"+fluid.substring(1),false));
 }
 }
 return m;
 }},labMove:{target:{type:"METHOD",class:"net.minecraft.world.entity.Entity",methodName:"m_6478_",methodDesc:"(Lnet/minecraft/world/entity/MoverType;"+vec+")V"},transformer:function(m){
  var ins=m.instructions,all=ins.toArray();
  // Forge 47.2.0 Entity.move, PC 144. Do not change the earlier stuck-speed test.
  var matches=0;
  for(var j=1;j+1<all.length;j++){
   var k=all[j], prev=all[j-1];
   if(k.getOpcode()!=O.LDC || Number(k.cst)!=1e-7 ||
      prev.getOpcode()!=O.DLOAD || prev["var"]!=4 || all[j+1].getOpcode()!=O.DCMPL) continue;
   var fix=new L();
   fix.add(new V(O.ALOAD,2));fix.add(new V(O.ALOAD,3));
   fix.add(new M(O.INVOKESTATIC,"dev004/Vertical","threshold","(D"+vec+vec+")D",false));
   ins.insert(k,fix);
   matches++;
  }
  if(matches!=1) throw new Error("R6 unexpected Entity.move threshold count "+matches);
  for(var i=0;i<all.length;i++)if(all[i].getOpcode()==O.RETURN){
   var end=new L();end.add(new V(O.ALOAD,0));end.add(new V(O.ALOAD,1));end.add(new M(O.INVOKESTATIC,"dev004/Effort","finish","("+entity+"Lnet/minecraft/world/entity/MoverType;)V",false));end.add(new V(O.ALOAD,0));end.add(new M(O.INVOKESTATIC,name,"end","("+entity+")V",false));ins.insertBefore(all[i],end);
  }
  var a=new L();
  a.add(new V(O.ALOAD,0));a.add(new V(O.ALOAD,1));a.add(new V(O.ALOAD,2));
  a.add(new M(O.INVOKESTATIC,"dev004/Vertical","move","("+entity+"Lnet/minecraft/world/entity/MoverType;"+vec+")"+vec,false));
  a.add(new V(O.ASTORE,2)); a.add(new V(O.ALOAD,0));a.add(new V(O.ALOAD,2));
  a.add(new M(O.INVOKESTATIC,name,"start","("+entity+vec+")"+vec,false));a.add(new V(O.ASTORE,2));ins.insert(a);
  return m;
 }}};
}
