package dev004;

import java.util.*;
import net.minecraft.client.*;
import net.minecraft.client.renderer.*;
import net.minecraft.core.*;
import net.minecraft.core.particles.*;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.*;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "mfqm", value = Dist.CLIENT)
public class Client {
  static boolean held;
  static net.minecraft.client.multiplayer.ClientLevel world;
  static final Random rng = new Random(42);
  static BlockPos pos;
  static BlockState source;
  static Bubble bubble;

  static long now() {
    return System.nanoTime() / 1000000;
  }

  static net.minecraft.client.renderer.texture.TextureAtlasSprite face(
      BlockPos p, BlockState state, Direction dir) {
    var mc = Minecraft.getInstance();
    var fluid = state.getFluidState();
    if (!fluid.isEmpty())
      return mc.getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
          .apply(IClientFluidTypeExtensions.of(fluid).getStillTexture(fluid, mc.level, p));
    var model = mc.getBlockRenderer().getBlockModel(state);
    for (var side : new Direction[] {dir, null})
      for (var q : model.getQuads(state, side, RandomSource.create(state.getSeed(p))))
        if (q.getDirection() == dir
            && !q.getSprite().contents().name().getPath().contains("tendril")) return q.getSprite();
    return null;
  }

  @SubscribeEvent
  public static void tick(TickEvent.ClientTickEvent ev) {
    var m = Minecraft.getInstance();
    var p = m.player;

    if (ev.phase != TickEvent.Phase.END) return;
    if (p == null || !Motion.local() || !Boolean.getBoolean("dev004.bubbles")) {
      bubble = null;
      world = null;
      return;
    }
    if (world != m.level) {
      world = m.level;
      bubble = null;
      held = false;
    }
    boolean key =
        m.screen == null
            && com.mojang.blaze3d.platform.InputConstants.isKeyDown(
                m.getWindow().getWindow(), org.lwjgl.glfw.GLFW.GLFW_KEY_B);
    if (key
        && !held
        && bubble == null
        && m.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit
        && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
      var at = hit.getBlockPos();
      var state = m.level.getBlockState(at);
      if (Motion.ids.stream()
              .anyMatch(id -> state.is(art.tiary.mfqm.registry.ModBlocks.LEGACY.get(id).get()))
          && m.level.getBlockState(at.above()).isAir()) {
        pos = at;
        source = state;
        bubble = Bubble.surface(rng, .401f, now());
      }
    }
    held = key;
    if (bubble != null) {
      if (!m.level.getBlockState(pos).equals(source)) {
        bubble = null;
      } else if (bubble.expired(now())) {
        double x = pos.getX() + .5, y = pos.getY() + 1, z = pos.getZ() + .5;
        float size = bubble.size();
        int i = 0;
        for (; i < 3 * size; i++)
          m.level.addParticle(
              new BlockParticleOption(ParticleTypes.BLOCK, source),
              x + rng.nextFloat() * .2 * size - .1 * size,
              y,
              z + rng.nextFloat() * .2 * size - .1 * size,
              0,
              0,
              0);
        m.level.playLocalSound(
            x,
            y,
            z,
            SoundEvents.LAVA_POP,
            SoundSource.BLOCKS,
            .5f + rng.nextFloat() * .25f,
            (.5f + rng.nextFloat() * .5f) / size,
            false);
        m.level.playLocalSound(
            x,
            y,
            z,
            SoundEvents.SLIME_ATTACK,
            SoundSource.BLOCKS,
            .15f,
            (1.25f + rng.nextFloat() * .5f) / size,
            false);
        bubble = null;
      }
    }
  }

  @SubscribeEvent
  public static void draw(RenderLevelStageEvent e) {
    if (bubble == null || e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
    var sprite = face(pos, source, Direction.UP);
    if (sprite == null) return;
    var m = Minecraft.getInstance();
    var stack = e.getPoseStack();
    var cam = e.getCamera();
    float g = bubble.growth(now()), a = .03125f * bubble.size() * g, b = .025f * bubble.size() * g;
    stack.pushPose();
    var v = cam.getPosition();
    stack.translate(
        pos.getX() + .5 - v.x, pos.getY() + 1 - v.y - 10 * b + 5 * b * g, pos.getZ() + .5 - v.z);

    var mat = stack.last().pose();
    var buffers = m.renderBuffers().bufferSource();
    var type = RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS);
    var vc = buffers.getBuffer(type);
    int color = m.getBlockColors().getColor(source, m.level, pos, 0);
    // ORA-F RenderBubble: four intersecting boxes, X/Y/Z half widths about local (0,5,0).
    for (int[] half : BOXES)
      for (int[] face : FACES)
        for (int i = 0; i < 4; i++) {
          int j = face[i];
          boolean left = i < 2, low = i == 0 || i == 3;
          vc.vertex(
                  mat,
                  ((j & 1) == 0 ? -1 : 1) * half[0] * a,
                  (5 + ((j & 2) == 0 ? -1 : 1) * half[1]) * b,
                  ((j & 4) == 0 ? -1 : 1) * half[2] * a)
              .color(
                  .75f * ((color >> 16) & 255) / 255,
                  .75f * ((color >> 8) & 255) / 255,
                  .75f * (color & 255) / 255,
                  .9f)
              .uv(left ? sprite.getU0() : sprite.getU1(), low ? sprite.getV1() : sprite.getV0())
              .overlayCoords(655360)
              .uv2(15728880)
              .normal(face[4], face[5], face[6])
              .endVertex();
        }
    buffers.endBatch(type);
    stack.popPose();
  }

  private static final int[][] BOXES = {{4, 4, 4}, {3, 3, 5}, {5, 3, 3}, {3, 5, 3}};
  private static final int[][] FACES = {
    {0, 2, 3, 1, 0, 0, -1},
    {5, 7, 6, 4, 0, 0, 1},
    {4, 6, 2, 0, -1, 0, 0},
    {1, 3, 7, 5, 1, 0, 0},
    {4, 0, 1, 5, 0, -1, 0},
    {2, 6, 7, 3, 0, 1, 0}
  };
}
