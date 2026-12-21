// Only count calls. No argument or returned consumer is replaced.
function initializeCoreMod(){
 var O=Java.type("org.objectweb.asm.Opcodes"), M=Java.type("org.objectweb.asm.tree.MethodInsnNode"), V=Java.type("org.objectweb.asm.tree.VarInsnNode"), L=Java.type("org.objectweb.asm.tree.InsnList");
 function probe(owner,desc,name){
 return {target:{type:"CLASS",name:owner},transformer:function(c){
 for(var i=0;i<c.methods.size();i++){
 var m=c.methods.get(i);
 if(m.desc!=desc || (m.access&O.ACC_STATIC)!=0)continue;
 var code=new L();
 if(name=="vertex")for(var j=1;j<=9;j++)if(j<=3||j>=8)code.add(new V(O.FLOAD,j));
 code.add(new M(O.INVOKESTATIC,"dev007r1/Meter",name,name=="vertex"?"(FFFFF)V":"()V",false));
 m.instructions.insert(code);
 }
 return c;
 }};
 }
 return {submission7:probe("com.mojang.blaze3d.vertex.BufferBuilder","(FFFFFFFFFIIFFF)V","vertex"),
 buffer7:probe("net.minecraft.client.renderer.MultiBufferSource$BufferSource","(Lnet/minecraft/client/renderer/RenderType;)Lcom/mojang/blaze3d/vertex/VertexConsumer;","buffer")};
}
