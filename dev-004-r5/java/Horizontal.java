package dev004;

import art.tiary.mfqm.physics.ContactSampler;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "mfqm", value = Dist.CLIENT)
public final class Horizontal {
  static final String mode = System.getProperty("dev004.horizontal", "r4");
  static final double ratio = Drag.read(System.getProperty("dev004.drag", "0.20"));

  static String material(Player p) {
    if (p == null
        || p != Minecraft.getInstance().player
        || !Motion.owner(p)
        || !Motion.mode.equals("legacy")
        || p.isCreative()
        || p.isSpectator()
        || p.isSleeping()
        || p.isPassenger()
        || p.isFallFlying()
        || p.getAbilities().flying) return "-";
    var c = ContactSampler.sample(p.level(), p);
    return c.definition() != null && c.depthBlocks() > 0 ? c.definition().id() : "-";
  }

  static double factor(String id) {
    return Motion.allowed.contains(id) ? Drag.factor(mode, id, ratio) : 1;
  }

  static String status(Player p) {
    var id = material(p);
    return "XZ="
        + mode
        + " target=quicksand config="
        + ratio
        + " here="
        + id
        + " applied="
        + factor(id)
        + (mode.equals("reference") ? " (shadow only)" : "");
  }

  @SubscribeEvent(priority = EventPriority.LOWEST)
  public static void input(MovementInputUpdateEvent event) {
    if (!mode.equals("temporary") && !mode.equals("reference")) return;
    var p = event.getEntity();
    String id = material(p);
    if (mode.equals("reference")) {
      if (Boolean.getBoolean("dev004.trace") && Motion.ids.contains(id)) {
        var v = p.getDeltaMovement();
        var gate = Reference.entry(id, p.getBlockY(), p.getY() + 1.62f, 0, v.x, v.y, v.z);
        System.out.println("R5 SHADOW meta0 hypothetical " + id + " " + gate);
      }
      return;
    }
    double k = factor(id);
    if (k == 1) return;
    var in = event.getInput();
    float x = in.leftImpulse, z = in.forwardImpulse;
    // Vanilla otherwise normalizes full diagonal input after the 0.98 living tick factor.
    double scale = Drag.scale(x, z, k);
    in.leftImpulse = (float) (x * scale);
    in.forwardImpulse = (float) (z * scale);
    if (Boolean.getBoolean("dev004.trace"))
      System.out.println(
          "R5 INPUT "
              + p.tickCount
              + " "
              + id
              + " "
              + x
              + " "
              + z
              + " "
              + in.leftImpulse
              + " "
              + in.forwardImpulse);
  }
}
