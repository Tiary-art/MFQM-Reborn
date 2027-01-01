function initializeCoreMod() {
 var O=Java.type("org.objectweb.asm.Opcodes");
 var V=Java.type("org.objectweb.asm.tree.VarInsnNode");
 var L=Java.type("org.objectweb.asm.tree.InsnList");
 var M=Java.type("org.objectweb.asm.tree.MethodInsnNode");
 var name="dev004/Motion";
 var vec="Lnet/minecraft/world/phys/Vec3;";
 var entity="Lnet/minecraft/world/entity/Entity;";
 return {labMove:{target:{type:"METHOD",class:"net.minecraft.world.entity.Entity",methodName:"m_6478_",methodDesc:"(Lnet/minecraft/world/entity/MoverType;"+vec+")V"},transformer:function(m){
  var ins=m.instructions,all=ins.toArray();
  for(var i=0;i<all.length;i++)if(all[i].getOpcode()==O.RETURN){
   var end=new L();end.add(new V(O.ALOAD,0));end.add(new M(O.INVOKESTATIC,name,"end","("+entity+")V",false));ins.insertBefore(all[i],end);
  }
  var a=new L(); a.add(new V(O.ALOAD,0));a.add(new V(O.ALOAD,2));
  a.add(new M(O.INVOKESTATIC,name,"start","("+entity+vec+")"+vec,false));a.add(new V(O.ASTORE,2));ins.insert(a);
  return m;
 }}};
}
