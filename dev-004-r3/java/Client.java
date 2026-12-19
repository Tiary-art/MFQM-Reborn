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
  @SubscribeEvent
  public static void onBlock(
      net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) {
    if (e.getLevel().isClientSide) Natural.stick(e);
  }

  @SubscribeEvent
  public static void onItem(
      net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem e) {
    if (e.getLevel().isClientSide) Natural.stick(e);
  }

  static final KeyMapping status =
      new KeyMapping("MFQM · R3 status", org.lwjgl.glfw.GLFW.GLFW_KEY_N, "MFQM");
  static final Random rng = new Random();
  static final List<Live> active = new ArrayList<>();
  static int serial;

  static final class Live {
    final int id = ++serial;
    final BlockPos pos;
    final BlockState source;
    final String origin;
    final BlockPos base;
    final long planned;
    Bubble bubble;
    final double u, v;
    final float angle = 360 * rng.nextFloat();
    double top;
    int frames;

    Live(String tag, BlockPos from, BlockPos at, BlockState state, double x, double z, Bubble b) {
      origin = tag;
      base = from.immutable();
      pos = at.immutable();
      source = state;
      u = x - from.getX();
      v = z - from.getZ();
      planned = b.birth() + 400L * (at.getY() - from.getY());
      bubble = new Bubble(b.size(), (int) (b.lifetime() * .7), planned);
      top = height();
    }

    double height() {
      if (!world.hasChunkAt(pos)) return Double.NaN;
      for (int y = base.getY(); y < pos.getY(); y++)
        if (!world.getBlockState(base.atY(y)).is(source.getBlock())) return Double.NaN;
      return Surface.height(world, pos, source, u, v);
    }
  }

  static void trace(String line) {
    if (Boolean.getBoolean("dev004.trace")) System.out.println("R3 " + line);
  }

  static boolean enqueue(String tag, BlockPos base, double x, double z, Bubble b, long time) {
    if (active.size() >= 64 || !world.hasChunkAt(base)) return false;
    var at = base;
    var block = world.getBlockState(base).getBlock();
    for (int i = 0; i < 5 && world.getBlockState(at.above()).is(block); i++) at = at.above();
    var state = world.getBlockState(at);
    if (!material(state)
        || !world.getBlockState(at.above()).isAir()
        || (!tag.equals("manual")
            && !state.getFluidState().isEmpty()
            && !state.getFluidState().isSource())) return false;
    int near = 0;
    for (var other : active) if (other.pos.closerThan(at, 8) && ++near >= 24) return false;
    var live = new Live(tag, base, at, state, x, z, b);
    if (!Double.isFinite(live.top) || face(at, state, Direction.UP) == null) return false;
    active.add(live);
    trace(
        "CREATE "
            + live.id
            + " "
            + tag
            + " "
            + time
            + " "
            + live.planned
            + " "
            + x
            + " "
            + live.top
            + " "
            + z
            + " "
            + live.angle
            + " "
            + b.size()
            + " "
            + live.bubble.lifetime()
            + " "
            + active.size()
            + " "
            + state);
    return true;
  }

  static void show(Minecraft m) {
    for (String line :
        List.of(
            "MFQM DEV-004-R3   physics=" + Motion.mode,
            "materials=" + Motion.allowed,
            "bubbles="
                + Boolean.getBoolean("dev004.bubbles")
                + "  coat="
                + Boolean.getBoolean("dev004.coat"),
            "natural/stick="
                + Natural.enabled()
                + "  swim="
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
    long time = now();
    if (!enqueue(
        "manual",
        at,
        at.getX() + rng.nextDouble(),
        at.getZ() + rng.nextDouble(),
        Bubble.surface(rng, .401f, time + rng.nextInt(10) * 100),
        time)) report("Surface unavailable or area full");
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
      Natural.reset();
      world = m.level;
      active.clear();
    }
    while (status.consumeClick()) if (p != null) show(m);
    while (trigger.consumeClick()) if (p != null && m.screen == null) request(m);
    if (p == null || !Motion.local()) {
      active.clear();
      return;
    }
    if (!m.isPaused()) Natural.tick(m);
    for (var it = active.iterator(); it.hasNext(); ) {
      Live live = it.next();
      var pos = live.pos;
      var source = live.source;
      var bubble = live.bubble;
      live.top = live.height();
      if (!Double.isFinite(live.top) || live.frames == 0 && now() > live.planned + 5000) {
        trace("CANCEL " + live.id + " " + now() + " " + live.origin);
        it.remove();
      } else if (live.frames > 0 && bubble.expired(now())) {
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
            "R3 POP "
                + live.id
                + " "
                + now()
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
    if (now() < live.planned || live.frames > 0 && bubble.expired(now())) return;
    double top = live.height();
    if (!Double.isFinite(top)) return;
    var sprite = face(pos, source, Direction.UP);
    if (sprite == null) return;
    var m = Minecraft.getInstance();
    if (live.frames == 0) {
      live.bubble = bubble = new Bubble(bubble.size(), bubble.lifetime(), now());
      trace("VISIBLE " + live.id + " " + bubble.birth() + " " + live.origin);
    }
    var stack = e.getPoseStack();
    var cam = e.getCamera();
    float g = bubble.growth(now()),
        scale = .65f * .7f * bubble.size() * g,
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
          "R3 DRAW "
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
