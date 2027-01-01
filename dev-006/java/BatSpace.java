package dev006;

import java.util.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.level.LightLayer;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.eventbus.api.*;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "mfqm")
public final class BatSpace {
  @SubscribeEvent
  public static void check(MobSpawnEvent.PositionCheck e) {
    if (!(e.getEntity() instanceof Bat bat) || e.getSpawnType() != net.minecraft.world.entity.MobSpawnType.NATURAL) return;
    var pos = bat.blockPosition();
    var state = e.getLevel().getBlockState(pos);
    var id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(state.getBlock());
    if (id != null && id.getNamespace().equals("mfqm") && (state.getBlock() instanceof art.tiary.mfqm.physics.SinkingBlock || id.getPath().equals("sinking_rug"))) {
      e.setResult(Event.Result.DENY);
      if (BatWatch.enabled) System.out.println("DENY6 " + pos + " " + id);
    }
  }

}
