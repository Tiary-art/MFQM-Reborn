// Identity only. Preserve receiver, arguments and return value.
function initializeCoreMod(){
 var O=Java.type("org.objectweb.asm.Opcodes"), M=Java.type("org.objectweb.asm.tree.MethodInsnNode"), V=Java.type("org.objectweb.asm.tree.VarInsnNode"),I=Java.type("org.objectweb.asm.tree.InsnNode"), L=Java.type("org.objectweb.asm.tree.InsnList");
 var consumer="Lcom/mojang/blaze3d/vertex/VertexConsumer;";
 function call(name){return new M(O.INVOKESTATIC,"dev007r2/Meter",name,"(Ljava/lang/Object;)V",false);}
 function hook(owner,source){
 return {target:{type:"CLASS",name:owner},transformer:function(c){
 for(var i=0;i<c.methods.size();i++){
 var m=c.methods.get(i);
 if((m.access&(O.ACC_STATIC|O.ACC_ABSTRACT|O.ACC_NATIVE))!=0)continue;
 if(source){
 if(m.desc!="(Lnet/minecraft/client/renderer/RenderType;)"+consumer)continue;
 var ins=m.instructions.toArray();
 for(var k=0;k<ins.length;k++)if(ins[k].getOpcode()==O.ARETURN){
 var ret=new L();ret.add(new I(O.DUP));ret.add(call("returned"));m.instructions.insertBefore(ins[k],ret);
 }
 continue;
 }
 var name=null;
 if(m.desc=="(DDD)"+consumer)name="position";
 if(m.desc=="(FF)"+consumer)name="uv";
 if(m.desc=="(FFFFFFFFFIIFFF)V")name="full";
 if(m.desc=="(Ljava/nio/ByteBuffer;)V" && m.name=="putBulkData")name="bulk";
 if(m.desc=="()V" && (m.name=="m_5752_"||m.name=="endVertex"))name="end";
 if(name!=null){
 var code=new L();code.add(new V(O.ALOAD,0));code.add(call(name));m.instructions.insert(code);
 }
 }
 return c;
 }};
 }
 return {consumer72:hook("net.minecraft.client.renderer.MultiBufferSource$BufferSource",true),
 builder72:hook("com.mojang.blaze3d.vertex.BufferBuilder",false),
 split72:hook("com.mojang.blaze3d.vertex.BufferVertexConsumer",false)};
}
