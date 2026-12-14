package dev003;

import art.tiary.mfqm.client.coating.PixelSkin;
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
  static int last = -1, frames;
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
    if (ev.phase != TickEvent.Phase.END || p == null || !Lab.tracked(p)) return;
    int n = Lab.n, s = n % 125;
    boolean pool = n < Lab.duration();
    var o = m.options;
    o.keyUp.setDown(
        pool
            ? (s >= 29 && s < 48 || s >= 75 && s < 90)
            : (n - Lab.duration() > 265 && n - Lab.duration() < 300));
    o.keyJump.setDown(pool && (s >= 42 && s < 52 || s >= 75 && s < 90));
    o.keyShift.setDown(pool && s >= 52 && s < 60);
    o.keyLeft.setDown(!pool && n - Lab.duration() > 280 && n - Lab.duration() < 295);
    o.setCameraType(
        pool && s >= 60 && s < 72
            ? CameraType.THIRD_PERSON_FRONT
            : pool && s >= 73 && s < 96 ? CameraType.FIRST_PERSON : CameraType.THIRD_PERSON_BACK);
    if (pool
        && ((s >= 32 && s < 37 && last % 125 < 32)
            || (s >= 80 && s < 85 && last % 125 < 80)
            || (s >= 94 && s < 99 && last % 125 < 94))
        && n != last
        && Boolean.getBoolean("dev003.pull")) {
      var force =
          s < 37
              ? new net.minecraft.world.phys.Vec3(3, 0, 0)
              : s < 85
                  ? new net.minecraft.world.phys.Vec3(0, 2, 0)
                  : new net.minecraft.world.phys.Vec3(0, -5, 0);
      p.setDeltaMovement(force);
      Lab.log(p, "REQUEST " + s);
    }
    Lab.log(
        p,
        "INPUT "
            + p.tickCount
            + " "
            + o.keyUp.isDown()
            + " "
            + o.keyJump.isDown()
            + " "
            + o.keyShift.isDown()
            + " "
            + o.getCameraType()
            + " "
            + p.getAirSupply()
            + " "
            + p.getFieldOfViewModifier());
    if (n != last && n % 10 == 0) {
      var mask = PixelSkin.mask(p);
      int count = 0, opaque = 0;
      var img = Boolean.getBoolean("mfqm.pixel.trace") ? PixelSkin.diagnosticImage(p, false) : null;
      for (int i = 0; i < mask.length; i++)
        if (mask[i] != 0) {
          count++;
          if (img != null && img.getPixelRGBA(i % 64, i / 64) >>> 24 == 255) opaque++;
        }
      Lab.log(
          p, "PIXELS " + p.getModelName() + " " + count + " " + opaque + " " + PixelSkin.metrics());
      var eye = BlockPos.containing(p.getEyePosition());
      var st = m.level.getBlockState(eye);
      var f = face(eye, st, Direction.DOWN);
      Lab.log(
          p,
          "EYE "
              + st
              + " "
              + (f == null ? "UNKNOWN" : f.contents().name())
              + " camera="
              + m.gameRenderer.getMainCamera().getPosition()
              + " pick="
              + (m.hitResult == null ? "none" : m.hitResult.getLocation()));
    }
    if (Boolean.getBoolean("dev003.bubbles")
        && n != last
        && pool
        && s >= 15
        && s <= 19
        && last % 125 < 15) {
      pos = Lab.center;
      source = m.level.getBlockState(pos);
      if (!source.isAir()) {
        bubble = Bubble.surface(rng, .401f, now());
        frames = 0;
        Lab.log(p, "SPAWN " + source + " " + bubble);
      }
    }
    if (bubble != null) {
      if (!m.level.getBlockState(pos).equals(source)) {
        Lab.log(p, "INVALID " + frames);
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
        Lab.log(p, "POP " + frames + " " + i);
        bubble = null;
      }
    }
    last = n;
    if (n > Lab.duration() + 325) {
      Lab.log(p, "COMPLETE");
      m.stop();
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
    stack.mulPose(cam.rotation());
    var mat = stack.last().pose();
    var buffers = m.renderBuffers().bufferSource();
    var type = RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS);
    var vc = buffers.getBuffer(type);
    int color = m.getBlockColors().getColor(source, m.level, pos, 0);
    for (int i = 0; i < 4; i++) {
      boolean left = i < 2, low = i == 0 || i == 3;
      vc.vertex(mat, left ? -4 * a : 4 * a, low ? b : 9 * b, 0)
          .color(
              .75f * ((color >> 16) & 255) / 255,
              .75f * ((color >> 8) & 255) / 255,
              .75f * (color & 255) / 255,
              .9f)
          .uv(left ? sprite.getU0() : sprite.getU1(), low ? sprite.getV1() : sprite.getV0())
          .overlayCoords(655360)
          .uv2(15728880)
          .normal(0, 1, 0)
          .endVertex();
    }
    buffers.endBatch(type);
    stack.popPose();
    frames++;
  }

  @SubscribeEvent
  public static void audio(net.minecraftforge.client.event.sound.PlaySoundEvent e) {
    var p = Minecraft.getInstance().player;
    if (p != null && Lab.tracked(p) && e.getSound() != null)
      Lab.log(p, "SOUND " + Lab.seq.get() + " " + e.getSound().getLocation());
  }
}
