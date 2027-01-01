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
  static final KeyMapping status =
      new KeyMapping("MFQM · R2 status", org.lwjgl.glfw.GLFW.GLFW_KEY_N, "MFQM");
  static final Random rng = new Random();
  static final List<Live> active = new ArrayList<>();
  static int serial;

  static final class Live {
    final int id = ++serial;
    final BlockPos pos;
    final BlockState source;
    final Bubble bubble;
    final double u = rng.nextDouble(), v = rng.nextDouble();
    final float angle = 360 * rng.nextFloat();
    double top;
    int frames;

    Live(BlockPos p, BlockState s, long time) {
      pos = p.immutable();
      source = s;
      bubble = Bubble.surface(rng, .401f, time);
      top = Surface.height(world, pos, s, u, v);
    }
  }

  static void show(Minecraft m) {
    for (String line :
        List.of(
            "MFQM DEV-004-R2   physics=" + Motion.mode,
            "materials=" + Motion.allowed,
            "bubbles="
                + Boolean.getBoolean("dev004.bubbles")
                + "  coat="
                + Boolean.getBoolean("dev004.coat"),
            "swim="
                + Swim.enabled
                + " (legacy only) V="
                + Swim.limit.speed()
                + " p="
                + Swim.limit.exponent(),
            "trace="
                + Boolean.getBoolean("dev004.trace")
                + " local="
                + Motion.local()
                + " | Restart for JVM changes"))
      m.gui.getChat().addMessage(net.minecraft.network.chat.Component.literal(line));
  }

  static final KeyMapping trigger =
      new KeyMapping(
          "MFQM · Debug bubble",
          net.minecraftforge.client.settings.KeyConflictContext.IN_GAME,
          com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM,
          org.lwjgl.glfw.GLFW.GLFW_KEY_B,
          "MFQM");

  @Mod.EventBusSubscriber(modid = "mfqm", bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
  public static class Keys {
    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent e) {
      e.register(trigger);
      e.register(status);
    }
  }

  static void report(String message) {
    System.out.println("R1 B " + message);
    var p = Minecraft.getInstance().player;
    if (p != null)
      p.displayClientMessage(
          net.minecraft.network.chat.Component.literal("[MFQM] " + message), true);
  }

  static boolean material(BlockState s) {
    return Motion.ids.stream()
        .anyMatch(id -> s.is(art.tiary.mfqm.registry.ModBlocks.LEGACY.get(id).get()));
  }

  static void request(Minecraft m) {
    if (!Boolean.getBoolean("dev004.bubbles")) {
      report("Disabled: -Ddev004.bubbles=true");
      return;
    }
    if (!Motion.local()) {
      report("Local singleplayer only");
      return;
    }
    if (active.size() >= 64) {
      report("64 bubbles active");
      return;
    }
    var p = m.player;
    var at =
        m.hitResult instanceof net.minecraft.world.phys.BlockHitResult hit
                && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
            ? hit.getBlockPos()
            : p.blockPosition();
    if (!material(m.level.getBlockState(at))) at = p.blockPosition();
    var state = m.level.getBlockState(at);
    if (!material(state)) {
      report("Aim at Mud / Bog / Morass / Quicksand / Soft Quicksand");
      return;
    }
    for (int i = 0; i < 16 && m.level.getBlockState(at.above()).is(state.getBlock()); i++)
      at = at.above();
    if (!m.level.getBlockState(at.above()).isAir()) {
      report("Surface blocked");
      return;
    }
    state = m.level.getBlockState(at);
    var sprite = face(at, state, Direction.UP);
    if (sprite == null) {
      report("Missing top texture");
      return;
    }
    var live = new Live(at, state, now());
    if (!Double.isFinite(live.top)) {
      report("Invalid surface");
      return;
    }
    active.add(live);
    if (Boolean.getBoolean("dev004.trace"))
      System.out.println(
          "R2 CREATE "
              + live.id
              + " "
              + at.getX()
              + " "
              + at.getY()
              + " "
              + at.getZ()
              + " "
              + live.u
              + " "
              + live.v
              + " "
              + live.top
              + " "
              + live.angle
              + " "
              + live.bubble.size()
              + " "
              + live.bubble.lifetime()
              + " "
              + active.size()
              + " "
              + state
              + " "
              + sprite.contents().name());
  }

  static net.minecraft.client.multiplayer.ClientLevel world;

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

    if (world != m.level) {
      world = m.level;
      active.clear();
    }
    while (status.consumeClick()) if (p != null) show(m);
    while (trigger.consumeClick()) if (p != null && m.screen == null) request(m);
    if (p == null || !Motion.local()) {
      active.clear();
      return;
    }
    for (var it = active.iterator(); it.hasNext(); ) {
      Live live = it.next();
      var pos = live.pos;
      var source = live.source;
      var bubble = live.bubble;
      live.top = Surface.height(world, pos, source, live.u, live.v);
      if (!Double.isFinite(live.top)) {
        System.out.println("R2 CANCEL " + live.id);
        it.remove();
      } else if (bubble.expired(now())) {
        double x = pos.getX() + live.u, y = live.top, z = pos.getZ() + live.v;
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
        System.out.println(
            "R2 POP "
                + live.id
                + " frames="
                + live.frames
                + " debris="
                + i
                + " lava_pop + slime_attack");
        it.remove();
      }
    }
  }

  @SubscribeEvent
  public static void draw(RenderLevelStageEvent e) {
    if (active.isEmpty()
        || world != Minecraft.getInstance().level
        || e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
    for (var live : active) render(e, live);
    Minecraft.getInstance()
        .renderBuffers()
        .bufferSource()
        .endBatch(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS));
  }

  static void render(RenderLevelStageEvent e, Live live) {
    var pos = live.pos;
    var source = live.source;
    var bubble = live.bubble;
    if (now() < bubble.birth() || bubble.expired(now())) return;
    double top = Surface.height(world, pos, source, live.u, live.v);
    if (!Double.isFinite(top)) return;
    var sprite = face(pos, source, Direction.UP);
    if (sprite == null) return;
    var m = Minecraft.getInstance();
    var stack = e.getPoseStack();
    var cam = e.getCamera();
    float g = bubble.growth(now()),
        scale = .65f * bubble.size() * g,
        a = .03125f * scale,
        b = .025f * scale;
    stack.pushPose();
    var v = cam.getPosition();
    stack.translate(pos.getX() + live.u - v.x, top - v.y, pos.getZ() + live.v - v.z);
    stack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(live.angle));

    var mat = stack.last().pose();
    var buffers = m.renderBuffers().bufferSource();
    var type = RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS);
    var vc = buffers.getBuffer(type);
    int color = m.getBlockColors().getColor(source, m.level, pos, 0);
    // ORA-F RenderBubble: four intersecting boxes, X/Y/Z half widths recentered on local (0,0,0).
    for (int[] half : BOXES)
      for (int[] face : FACES)
        for (int i = 0; i < 4; i++) {
          int j = face[i];
          boolean left = i < 2, low = i == 0 || i == 3;
          vc.vertex(
                  mat,
                  ((j & 1) == 0 ? -1 : 1) * half[0] * a,
                  ((j & 2) == 0 ? -1 : 1) * half[1] * b,
                  ((j & 4) == 0 ? -1 : 1) * half[2] * a)
              .color(
                  .75f * ((color >> 16) & 255) / 255,
                  .75f * ((color >> 8) & 255) / 255,
                  .75f * (color & 255) / 255,
                  .9f)
              .uv(left ? sprite.getU0() : sprite.getU1(), low ? sprite.getV1() : sprite.getV0())
              .overlayCoords(655360)
              .uv2(15728880)
              .normal(stack.last().normal(), face[4], face[5], face[6])
              .endVertex();
        }

    stack.popPose();
    if (++live.frames == 1 && Boolean.getBoolean("dev004.trace"))
      System.out.println(
          "R2 DRAW "
              + live.id
              + " "
              + top
              + " "
              + (new org.joml.Matrix4f(stack.last().pose()).invert().mul(mat).m31() + v.y)
              + " "
              + (10 * a));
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
