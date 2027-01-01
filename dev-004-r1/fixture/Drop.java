package trial;

import art.tiary.mfqm.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "r2afixture")
public class Drop {
  static volatile int t;
  static BlockPos start;
  static final String[] ids = {"stone", "mud", "morass", "quicksand", "soft_quicksand", "bog"};

  static void layer(ServerPlayer p, int offset, Block block) {
    for (int x = -2; x <= 2; x++)
      for (int z = -2; z <= 2; z++)
        p.level().setBlock(start.offset(x, offset, z), block.defaultBlockState(), 2);
  }

  @SubscribeEvent
  public static void tick(TickEvent.PlayerTickEvent event) {
    if (!Boolean.getBoolean("dev004.fixture")
        || event.phase != TickEvent.Phase.END
        || !(event.player instanceof ServerPlayer p)
        || p.server.isDedicatedServer()
        || !p.server.isSingleplayerOwner(p.getGameProfile())
        || !p.server
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialFour")) return;
    if (p.tickCount < 95) return;
    t++;
    if (t == 1) {
      start = p.blockPosition().below();
      p.level().getGameRules().getRule(GameRules.RULE_NATURAL_REGENERATION).set(false, p.server);
      p.setGameMode(GameType.SURVIVAL);
      p.removeAllEffects();
      p.setAbsorptionAmount(0);
      p.getInventory().clearContent();
      p.level().getGameRules().getRule(GameRules.RULE_FALL_DAMAGE).set(true, p.server);
      for (int i = -56; i <= 2; i++) layer(p, i, Blocks.AIR);
      layer(p, 0, Blocks.STONE);
    }
    int k = (t - 30) / 90;
    if (t >= 30 && k < 6 && (t - 30) % 90 == 0) {
      p.setHealth(20);
      int y = -8 * (k + 1);
      layer(p, y - 1, Blocks.STONE);
      layer(p, y, k == 0 ? Blocks.STONE : ModBlocks.LEGACY.get(ids[k]).get());
      for (int i = 7; i <= 9; i++) layer(p, y + i, Blocks.AIR);
    }
    if (t == 570) {
      p.setHealth(20);
      p.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, 60));
      for (int i = -48; i <= -45; i++) layer(p, i, ModBlocks.LEGACY.get("quicksand").get());
    }
    if (t == 980) for (int i = -45; i >= -48; i--) layer(p, i, Blocks.AIR);
    if (t == 1060) {
      p.setGameMode(GameType.CREATIVE);
      for (int i = -48; i <= -45; i++) layer(p, i, ModBlocks.LEGACY.get("quicksand").get());
    }
    if (t == 1100) {
      p.setGameMode(GameType.SURVIVAL);
      for (int i = -48; i <= -45; i++) layer(p, i, Blocks.WATER);
    }
    System.out.println(
        "D4 S "
            + t
            + " "
            + p.getY()
            + " "
            + p.fallDistance
            + " "
            + p.getHealth()
            + " "
            + p.getAirSupply()
            + " "
            + p.onGround()
            + " "
            + p.level().getBlockState(p.blockPosition())
            + " "
            + p.hasEffect(MobEffects.WATER_BREATHING)
            + " "
            + p.isCreative());
  }

  @Mod.EventBusSubscriber(modid = "r2afixture", value = Dist.CLIENT)
  public static class Camera {
    @SubscribeEvent
    public static void client(TickEvent.ClientTickEvent event) {
      if (t < 1 || event.phase != TickEvent.Phase.END) return;
      var m = net.minecraft.client.Minecraft.getInstance();
      var p = m.player;
      if (p == null) return;
      if (t % 30 == 0)
        m.options.setCameraType(net.minecraft.client.CameraType.values()[t / 30 % 3]);
      if (t % 5 == 0) {
        var mask = art.tiary.mfqm.client.coating.PixelSkin.mask(p);
        System.out.println(
            "D4 C "
                + t
                + " "
                + p.getY()
                + " "
                + p.getAirSupply()
                + " "
                + m.options.getCameraType()
                + " "
                + m.gameRenderer.getMainCamera().getPosition()
                + " "
                + (m.hitResult == null ? "none" : m.hitResult.getLocation())
                + " "
                + java.util.Arrays.stream(mask).filter(i -> i != 0).count());
      }
      if (t >= 1200) m.stop();
    }

    @SubscribeEvent
    public static void audio(net.minecraftforge.client.event.sound.PlaySoundEvent e) {
      if (t > 0 && e.getSound() != null)
        System.out.println("D4 SOUND " + t + " " + e.getSound().getLocation());
    }
  }
}
