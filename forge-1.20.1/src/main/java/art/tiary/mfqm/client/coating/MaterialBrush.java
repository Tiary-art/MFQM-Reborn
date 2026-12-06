package art.tiary.mfqm.client.coating;

import art.tiary.mfqm.coating.CoatingPalette;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;

/** The same baked model or Forge fluid extension used by this client's active resource pack. */
public record MaterialBrush(TextureAtlasSprite sprite, int tint) {
  public static MaterialBrush resolve(int value, AbstractClientPlayer player) {
    var mc = Minecraft.getInstance();
    int key = value >>> 11;
    var spec = CoatingPalette.spec(key);
    var state = spec.state(key);
    var face = Direction.values()[((value & 2047) - 1) >>> 8];
    if (spec.fluid()) {
      var fluid = state.getFluidState();
      var ext = IClientFluidTypeExtensions.of(fluid);
      boolean still = face == Direction.DOWN || (face == Direction.UP && fluid.isSource());
      var id =
          still
              ? ext.getStillTexture(fluid, player.level(), player.blockPosition())
              : ext.getFlowingTexture(fluid, player.level(), player.blockPosition());
      return new MaterialBrush(
          mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(id),
          ext.getTintColor(fluid, player.level(), player.blockPosition()));
    }
    var model = mc.getBlockRenderer().getBlockModel(state);
    var quads = model.getQuads(state, face, RandomSource.create(0));
    var quad =
        quads.isEmpty()
            ? model.getQuads(state, null, RandomSource.create(0)).stream()
                .filter(q -> q.getDirection() == face)
                .findFirst()
                .orElse(null)
            : quads.get(0);
    return new MaterialBrush(
        quad == null ? model.getParticleIcon() : quad.getSprite(),
        quad != null && quad.isTinted()
            ? mc.getBlockColors()
                .getColor(state, player.level(), player.blockPosition(), quad.getTintIndex())
            : 0xffffff);
  }

  public int color(int u, int v) {
    int c =
        sprite.getPixelRGBA(
            0, u * sprite.contents().width() / 16, v * sprite.contents().height() / 16);
    int r = (c & 255) * (tint >>> 16 & 255) / 255,
        g = (c >>> 8 & 255) * (tint >>> 8 & 255) / 255,
        b = (c >>> 16 & 255) * (tint & 255) / 255;
    return 0xff000000 | b << 16 | g << 8 | r;
  }
}
