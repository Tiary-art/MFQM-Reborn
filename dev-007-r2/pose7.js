// Tap the vanilla main body pass before accessory layers can change model transforms.
function initializeCoreMod() {
 var A=Java.type("net.minecraftforge.coremod.api.ASMAPI"),O=Java.type("org.objectweb.asm.Opcodes"),M=Java.type("org.objectweb.asm.tree.MethodInsnNode");
 var desc="(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;IIFFFF)V";
 return {body7:{target:{type:"METHOD",class:"net.minecraft.client.renderer.entity.LivingEntityRenderer",methodName:"m_7392_",methodDesc:"(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V"},transformer:function(m){
 var ins=m.instructions.toArray();
 for(var i=0;i<ins.length;i++)if(ins[i].getOpcode()==O.INVOKEVIRTUAL&&ins[i].desc==desc&&ins[i].owner=="net/minecraft/client/model/EntityModel"){
 m.instructions.set(ins[i],new M(O.INVOKESTATIC,"dev007/MaidCoat","body","(Lnet/minecraft/client/model/EntityModel;"+desc.substring(1),false));break;}
 return m;
 }}};
}
