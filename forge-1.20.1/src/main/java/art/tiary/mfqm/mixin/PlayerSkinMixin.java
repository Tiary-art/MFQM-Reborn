package art.tiary.mfqm.mixin;

import art.tiary.mfqm.client.coating.PixelSkin;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
abstract class PlayerSkinMixin {
  // Official development and Forge 47 production names, same zero-argument descriptor.
  @Inject(
      method = {
        "getSkinTextureLocation()Lnet/minecraft/resources/ResourceLocation;",
        "m_108560_()Lnet/minecraft/resources/ResourceLocation;"
      },
      at = @At("RETURN"),
      cancellable = true,
      remap = false)
  private void mfqmPixelSkin(CallbackInfoReturnable<ResourceLocation> result) {
    var original = result.getReturnValue();
    var selected = PixelSkin.select((AbstractClientPlayer) (Object) this, original);
    if (selected != original) result.setReturnValue(selected);
  }
}
