function initializeCoreMod() {
 var O=Java.type("org.objectweb.asm.Opcodes");
 var V=Java.type("org.objectweb.asm.tree.VarInsnNode");
 var L=Java.type("org.objectweb.asm.tree.InsnList");
 var M=Java.type("org.objectweb.asm.tree.MethodInsnNode");
 var name="dev004/Motion";
 var vec="Lnet/minecraft/world/phys/Vec3;";
 var entity="Lnet/minecraft/world/entity/Entity;";
 var living="net/minecraft/world/entity/LivingEntity";
 var fluid="(Lnet/minecraftforge/fluids/FluidType;)V";
 return {bogJump:{target:{type:"METHOD",class:"net.minecraft.world.entity.LivingEntity",methodName:"m_8107_",methodDesc:"()V"},transformer:function(m){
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
  for(var i=0;i<all.length;i++)if(all[i].getOpcode()==O.RETURN){
   var end=new L();end.add(new V(O.ALOAD,0));end.add(new M(O.INVOKESTATIC,name,"end","("+entity+")V",false));ins.insertBefore(all[i],end);
  }
  var a=new L();
  a.add(new V(O.ALOAD,0));a.add(new V(O.ALOAD,1));a.add(new V(O.ALOAD,2));
  a.add(new M(O.INVOKESTATIC,"dev004/Swim","move","("+entity+"Lnet/minecraft/world/entity/MoverType;"+vec+")"+vec,false));
  a.add(new V(O.ASTORE,2)); a.add(new V(O.ALOAD,0));a.add(new V(O.ALOAD,2));
  a.add(new M(O.INVOKESTATIC,name,"start","("+entity+vec+")"+vec,false));a.add(new V(O.ASTORE,2));ins.insert(a);
  return m;
 }}};
}
