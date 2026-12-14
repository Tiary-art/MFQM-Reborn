package dev004;

import art.tiary.mfqm.physics.ContactSampler;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLEnvironment;

public final class Motion {
  static final String mode = System.getProperty("dev004.physics", "legacy");

  static boolean experiment() {
    return mode.equals("reference") || mode.equals("modernized");
  }

  public static void fluidJump(
      net.minecraft.world.entity.LivingEntity entity, net.minecraftforge.fluids.FluidType fluid) {
    if (experiment()
        && eligible(entity)
        && allowed.contains("bog")
        && fluid == art.tiary.mfqm.content.LegacyFluids.ALL.get("bog").type().get()) {
      trace(entity, "BOG_SWIM_SUPPRESSED");
      return;
    }
    entity.jumpInFluid(fluid);
  }

  public static boolean prepare(Entity e, boolean jumping) {
    return mode.equals("reference") && eligible(e) && Descent.prepare((Player) e, jumping);
  }

  static final Set<String> ids = Set.of("quicksand", "soft_quicksand", "mud", "bog", "morass");
  static final List<String> allowed =
      Arrays.asList(System.getProperty("dev004.materials", String.join(",", ids)).split(","));
  static final ThreadLocal<Long> seq = ThreadLocal.withInitial(() -> 0L);

  public static boolean local() {
    if (FMLEnvironment.dist != Dist.CLIENT) return false;
    var server = Minecraft.getInstance().getSingleplayerServer();
    return server != null && !server.isPublished();
  }

  static boolean owner(Entity e) {
    return e instanceof Player p
        && local()
        && Minecraft.getInstance().getSingleplayerServer().isSingleplayerOwner(p.getGameProfile());
  }

  public static boolean coat(Entity e) {
    return Boolean.getBoolean("dev004.coat") && owner(e);
  }

  static boolean eligible(Entity e) {
    return experiment()
        && owner(e)
        && !e.isPassenger()
        && !e.isSpectator()
        && !((Player) e).isCreative()
        && !((Player) e).getAbilities().flying
        && !((Player) e).isFallFlying();
  }

  static ContactSampler.Contact contact(Player p, double dy) {
    var c = ContactSampler.sample(p.level(), p);
    if (c.definition() == null)
      c = ContactSampler.entry(p.level(), p, p.getY(), p.getY() + Math.min(0, dy));
    if (c == null || c.definition() == null) return null;
    String id = c.definition().id();
    return ids.contains(id) && allowed.contains(id) ? c : null;
  }

  public static boolean owns(Entity e) {
    if (mode.equals("reference") && !e.level().isClientSide && eligible(e))
      return Descent.serverOwns((Player) e);
    return mode.equals("modernized")
        && eligible(e)
        && contact((Player) e, e.getDeltaMovement().y) != null;
  }

  static void trace(Entity e, String s) {
    if (Boolean.getBoolean("dev004.trace"))
      System.out.println(
          "D4 MOVE "
              + (e.level().isClientSide ? "C" : "S")
              + " "
              + e.tickCount
              + " "
              + seq.get()
              + " "
              + s
              + " "
              + e.position()
              + " "
              + e.fallDistance);
  }

  public static Vec3 start(Entity e, Vec3 d) {
    if (!eligible(e)) return d;
    seq.set(seq.get() + 1);
    if (!Double.isFinite(d.lengthSqr())) return Vec3.ZERO;
    if (d.lengthSqr() > 100) return d;
    var c = contact((Player) e, d.y);
    var out = mode.equals("reference") && e.level().isClientSide ? Descent.start((Player) e, d) : d;
    // A hard floor inside the medium can trigger fall damage before the move exit.
    // Only a downward, centered crossing of an exposed medium can consume the old fall.
    if (mode.equals("reference") && c != null && e.fallDistance > 0
        && out.y <= 0 && out.y >= -1.25 && out.horizontalDistanceSqr() < 1e-12
        && e.getY() + out.y <= c.surface()) {
      var at = net.minecraft.core.BlockPos.containing(e.getX(), c.surface() - .001, e.getZ());
      var box = e.getBoundingBox();
      if (box.minX >= at.getX() && box.maxX <= at.getX() + 1
          && box.minZ >= at.getZ() && box.maxZ <= at.getZ() + 1
          && e.getY() >= at.getY() && e.level().hasChunkAt(at)
          && e.level().getBlockState(at.above()).isAir()
          && e.level().getBlockState(at).is(
              art.tiary.mfqm.registry.ModBlocks.LEGACY.get(c.definition().id()).get())) {
        trace(e, "MEDIUM_FALL " + c.definition().id());
        e.fallDistance = 0;
      }
    }
    if (mode.equals("modernized") && c != null) {
      double gap = Math.max(0, e.getY() - c.surface());
      if (gap == 0 && d.y >= -.181) e.fallDistance = 0;
      // Server moves already contain the integrated client's damped position delta.
      if (e.level().isClientSide) {
        double f = Prototype.drag(c.definition().id(), c.depthBlocks());
        out =
            new Vec3(
                d.x * f, d.y < -gap ? -gap + Math.max(-.18, (d.y + gap) * f) : d.y * f, d.z * f);
        e.setDeltaMovement(out);
      }
    }
    trace(e, d + " -> " + out + " " + (c == null ? "air" : c.definition().id()));
    return out;
  }

  public static void end(Entity e) {
    if (!eligible(e)) return;
    var c = contact((Player) e, 0);
    if (mode.equals("modernized") && c != null && e.getY() <= c.surface() && !e.onGround())
      e.fallDistance = 0;
    if (mode.equals("reference") && e.level().isClientSide) Descent.finish((Player) e);
    trace(e, "END");
  }
}
