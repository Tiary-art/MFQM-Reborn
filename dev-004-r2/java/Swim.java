package dev004;

import art.tiary.mfqm.physics.ContactSampler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = "mfqm")
public final class Swim {
  public static void fluidJump(LivingEntity e, net.minecraftforge.fluids.FluidType fluid) {
    var c = contact(e);
    if (c != null
        && c.depthBlocks() >= .5
        && c.definition().id().equals("bog")
        && fluid == art.tiary.mfqm.content.LegacyFluids.ALL.get("bog").type().get()) return;
    Motion.fluidJump(e, fluid);
  }

  @net.minecraftforge.eventbus.api.SubscribeEvent
  public static void end(net.minecraftforge.event.TickEvent.PlayerTickEvent event) {
    if (event.phase == net.minecraftforge.event.TickEvent.Phase.END
        && enabled
        && (event.player.isSprinting() || event.player.isSwimming())
        && contact(event.player) != null) {
      event.player.setSprinting(false);
      event.player.setSwimming(false);
    }
  }

  static final boolean enabled = Boolean.getBoolean("dev004.swim") && Motion.mode.equals("legacy");
  static final Limit limit = read();

  static Limit read() {
    try {
      return new Limit(
          Double.parseDouble(System.getProperty("dev004.v", "0.025")),
          Double.parseDouble(System.getProperty("dev004.p", "2")));
    } catch (IllegalArgumentException bad) {
      System.out.println("R2 invalid swim parameters, using defaults");
      return new Limit(.025, 2);
    }
  }

  private static int spent = -1;

  static ContactSampler.Contact contact(Entity e) {
    if (!enabled
        || !(e instanceof Player p)
        || !Motion.owner(p)
        || p.isSpectator()
        || p.isCreative()
        || p.getAbilities().flying
        || p.isPassenger()
        || p.isFallFlying()
        || p.isSleeping()) return null;
    var c = ContactSampler.sample(e.level(), p);
    if (c.definition() == null
        || c.depthBlocks() <= 0
        || !Motion.ids.contains(c.definition().id())
        || !Motion.allowed.contains(c.definition().id())) return null;
    return c;
  }

  public static void before(LivingEntity e) {
    var c = contact(e);
    if (c == null) return;
    if (e.isSprinting()) e.setSprinting(false);
    if (e.isSwimming()) e.setSwimming(false);
    if (c.depthBlocks() >= .5) {
      e.setJumping(false);
      if (e.level().isClientSide && e == Minecraft.getInstance().player)
        Minecraft.getInstance().player.input.jumping = false;
    }
  }

  public static Vec3 move(Entity e, MoverType type, Vec3 d) {
    if (!enabled
        || type != MoverType.SELF
        || !e.level().isClientSide
        || !(e instanceof Player p)
        || spent == e.tickCount) return d;
    var c = contact(e);
    if (c == null || c.depthBlocks() < .5 || !Minecraft.getInstance().options.keyJump.isDown())
      return d;
    spent = e.tickCount;
    double y = limit.step(d.y, c.depthBlocks());
    Motion.trace(e, "R2_SWIM " + c.definition().id() + " " + c.depthBlocks() + " " + d.y + " " + y);
    return new Vec3(d.x, y, d.z);
  }
}
