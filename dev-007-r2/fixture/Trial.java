package trial;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = "r2afixture")
public class Trial {
  static volatile int t;
  static int held;
  static Mob[] maids = new Mob[2];

  @SubscribeEvent
  public static void step(TickEvent.PlayerTickEvent e) {
    if (Boolean.getBoolean("trial7")
        && e.player instanceof ServerPlayer owner
        && owner.tickCount < 10
        && !owner.server.isDedicatedServer()
        && owner
            .server
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialFour")) owner.getInventory().clearContent();
    if (!Boolean.getBoolean("trial7")
        || !(e.player instanceof ServerPlayer p)
        || e.phase != TickEvent.Phase.END
        || p.tickCount < 100
        || p.server.isDedicatedServer()
        || !p.server
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialFour")) return;
    var l = p.serverLevel();
    if (Boolean.getBoolean("longBath") && t % 260 == 180 && held++ < 260) return;
    held = 0;
    ++t;
    int i = t;
    String[] skins = System.getProperty("skins", "touhou_little_maid:hakurei_reimu").split(",");
    if (t > 260 * skins.length) i = t - 260 * (skins.length - 1);
    else i = (t - 1) % 260 + 1;
    if (i == 1 && t > 1) i = 2;

    if (i == 1) {
      l.getGameRules()
          .getRule(net.minecraft.world.level.GameRules.RULE_DAYLIGHT)
          .set(false, p.server);
      l.setDayTime(6000);
      l.setWeatherParameters(1000, 0, false, false);
      p.connection.teleport(20, 181, 14, 0, 10);
      for (int x = 14; x <= 26; x++)
        for (int z = 10; z < 24; z++)
          for (int y = 178; y <= 185; y++)
            l.setBlock(
                new BlockPos(x, y, z),
                (y <= 180 ? Blocks.STONE : Blocks.AIR).defaultBlockState(),
                2);
      var type =
          ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("touhou_little_maid:maid"));
      if (type != null && !type.equals(net.minecraft.world.entity.EntityType.PIG))
        for (int a = 0; a < 2; a++) {
          var m = (Mob) type.create(l);
          m.setNoAi(true);
          m.setNoGravity(true);
          m.moveTo(19 + a * 2.5, 181, 18.5, 180, 0);
          m.setYBodyRot(180);
          m.setYHeadRot(180);
          l.addFreshEntity(m);
          maids[a] = m;
          System.out.println("T7 spawn " + m.getUUID());
        }
    }
    if (Boolean.getBoolean("catalog")) {
      if (t == 35)
        l.setBlockAndUpdate(
            new BlockPos(19, 180, 18),
            ForgeRegistries.BLOCKS
                .getValue(new ResourceLocation("mfqm:quicksand"))
                .defaultBlockState());
      if (t >= 35 && maids[0] != null) {
        maids[0].teleportTo(19.5, 180.32, 18.5);
        int index = (t - 35) / 10;
        if (index < skins.length && (t - 35) % 10 == 0) {
          System.out.println("R2 skin " + skins[index] + " " + t);
          try {
            maids[0]
                .getClass()
                .getMethod("setModelId", String.class)
                .invoke(maids[0], skins[index]);
          } catch (Exception ex) {
            throw new IllegalStateException(ex);
          }
        }
      }
      return;
    }
    if (maids[0] != null
        && t <= 260 * skins.length
        && ((t - 1) % 260 == 0 || i == 137 && Boolean.getBoolean("swap"))) {
      String skin = i == 137 ? "touhou_little_maid:hakurei_reimu_2" : skins[(t - 1) / 260];
      try {
        for (var m : maids) m.getClass().getMethod("setModelId", String.class).invoke(m, skin);
      } catch (Exception ex) {
        throw new IllegalStateException(ex);
      }
      System.out.println("R2 skin " + skin + " " + t);
    }
    if (i == 145 || i == 226) {
      for (int x = 17; x <= 20; x++)
        for (int z = 17; z <= 20; z++)
          if (x == 17 || z == 17 || x == 20 || z == 20)
            for (int y = 181; y <= 182; y++)
              l.setBlockAndUpdate(
                  new BlockPos(x, y, z),
                  (i == 145 ? Blocks.BARRIER : Blocks.AIR).defaultBlockState());
    }
    if (i == 35 || i == 70 || i == 100 || i == 145 || i == 226 || i == 260) {
      var b =
          i == 35 || i == 70 || i == 260
              ? ForgeRegistries.BLOCKS.getValue(new ResourceLocation("mfqm:quicksand"))
              : i == 145 ? Blocks.WATER : Blocks.AIR;
      for (int x = 18; x <= 19; x++)
        for (int z = 18; z <= 19; z++)
          for (int y = 180; y <= 182; y++)
            l.setBlock(
                new BlockPos(x, y, z),
                (y == 180
                        ? (i == 35 ? (x == 18 ? b : Blocks.AIR) : i == 70 ? b : Blocks.STONE)
                        : i == 145 ? b : Blocks.AIR)
                    .defaultBlockState(),
                2);
      if (i == 260) {
        l.setBlockAndUpdate(new BlockPos(20, 180, 14), b.defaultBlockState());
        p.connection.teleport(20.5, 180.3, 14.5, 0, 10);
      }
    }
    if (maids[1] != null && (i == 160 || i == 202)) {
      try {
        maids[1]
            .getClass()
            .getMethod("setModelId", String.class)
            .invoke(maids[1], "touhou_little_maid:hakurei_reimu" + (i == 160 ? "_2" : ""));
      } catch (Exception ex) {
        throw new IllegalStateException(ex);
      }
    }
    if (maids[0] != null && i < 260) {
      var m = maids[0];
      m.teleportTo(
          19 + (i >= 100 && i < 145 ? .35 * Math.sin(.27 * i) : 0),
          i < 35 ? 181 : i < 55 ? 180.74 : i < 70 ? 181 : i < 100 ? 180.14 : 181,
          18.5);
    }
  }

  @Mod.EventBusSubscriber(modid = "r2afixture", value = Dist.CLIENT)
  public static class View {
    static int last;

    @SubscribeEvent
    public static void frame(TickEvent.RenderTickEvent e) throws Exception {
      var mc = Minecraft.getInstance();
      if (t < 1 || e.phase != TickEvent.Phase.END || mc.level == null || last == t) return;
      last = t;
      int offset = 260 * (System.getProperty("skins", "x").split(",").length - 1);
      if (Boolean.getBoolean("catalog")) {
        if (t > 55 + 10 * System.getProperty("skins").split(",").length) mc.stop();
        return;
      }
      if (t >= 265 + offset)
        mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
      if (t > 340 + offset) {
        mc.stop();
        return;
      }
      for (int s : new int[] {29, 48, 64, 94, 108, 120, 136, 150, 160, 185, 205, 248, 297})
        if ((t - 1) % 260 + 1 >= s && (t - 1) % 260 + 1 < s + 6) {
          var file =
              new java.io.File(System.getProperty("shots"), ((t - 1) / 260) + "-" + s + ".png");
          if (file.exists()) continue;
          try (var img = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            img.writeToFile(file);
          }
          System.out.println("T7 shot " + s + " " + t);
        }
    }

    @SubscribeEvent
    public static void render(net.minecraftforge.client.event.RenderLivingEvent.Pre<?, ?> e) {
      if (t > 0 && t % 10 == 0 && e.getEntity().getClass().getName().endsWith("EntityMaid"))
        System.out.println(
            "T7 pre "
                + t
                + " "
                + e.getRenderer().getClass()
                + " "
                + e.getRenderer().getModel().getClass()
                + " "
                + Minecraft.getInstance()
                    .getEntityRenderDispatcher()
                    .getRenderer(e.getEntity())
                    .getTextureLocation(e.getEntity()));
    }
  }
}
