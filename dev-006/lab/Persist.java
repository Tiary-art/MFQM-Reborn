package field;

import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = "batlab")
public class Persist {
  static volatile boolean done;
  static Pig[] pigs = new Pig[5];

  @SubscribeEvent
  public static void test(TickEvent.PlayerTickEvent e) {
    String mode = System.getProperty("save006", "");
    if (mode.isEmpty()
        || e.phase != TickEvent.Phase.END
        || !(e.player instanceof ServerPlayer p)
        || p.tickCount < 90
        || p.server.isDedicatedServer()
        || !p.server
            .getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
            .normalize()
            .endsWith("TrialFour")) return;
    int t = p.tickCount - 90;
    var w = p.serverLevel();
    if (t == 0) {
      p.setGameMode(GameType.SURVIVAL);
      p.connection.teleport(20.5, 151, 15.5, 0, 0);
    }
    if (t == 5) w.setBlockAndUpdate(new BlockPos(20, 150, 15), Blocks.STONE.defaultBlockState());
    if (t == 18 && mode.equals("write")) {
      for (String id :
          new String[] {
            "minecraft:air",
            "mfqm:quicksand",
            "mfqm:sinking_rug",
            "mfqm:white_sinking_concrete",
            "mfqm:mud"
          }) {
        var pos = new BlockPos(20, 45, 19);
        w.setBlock(
            pos, ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id)).defaultBlockState(), 2);
        for (var type : new EntityType<?>[] {EntityType.BAT, EntityType.PIG}) {
          var mob = (net.minecraft.world.entity.Mob) type.create(w);
          mob.moveTo(20.5, 45, 19.5, 0, 0);
          for (var reason :
              new net.minecraft.world.entity.MobSpawnType[] {
                net.minecraft.world.entity.MobSpawnType.NATURAL,
                net.minecraft.world.entity.MobSpawnType.SPAWNER
              }) {
            var event =
                new net.minecraftforge.event.entity.living.MobSpawnEvent.PositionCheck(
                    mob, w, reason, null);
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event);
            System.out.println(
                "SAVE6 rule "
                    + id
                    + " "
                    + type.getDescriptionId()
                    + " "
                    + reason
                    + " "
                    + event.getResult());
          }
        }
      }
    }
    if (t == 20) {
      int n = 0;
      for (DyeColor c : DyeColor.values()) {
        var id = new ResourceLocation("mfqm", c.getName() + "_sinking_concrete");
        var pos = new BlockPos(18 + n % 4, 150, 17 + n / 4);
        n++;
        var item = ForgeRegistries.ITEMS.getValue(id);
        if (mode.equals("write")) {
          w.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
          w.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
          p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
          var hit =
              new BlockHitResult(Vec3.atBottomCenterOf(pos), Direction.UP, pos.below(), false);
          var result =
              ((BlockItem) item)
                  .place(
                      new BlockPlaceContext(
                          p, InteractionHand.MAIN_HAND, p.getMainHandItem(), hit));
          System.out.println("SAVE6 place " + id + " " + result);
        }
        System.out.println(
            "SAVE6 "
                + mode
                + " "
                + id
                + " "
                + (w.getBlockState(pos).getBlock().asItem() == item)
                + " "
                + w.getBlockState(pos));
      }
    }
    if (mode.equals("write") && t >= 25 && t < 125) {
      for (int i = 0; i < 5; i++) {
        String id =
            new String[] {
                  "mfqm:quicksand",
                  "mfqm:white_sinking_concrete",
                  "mfqm:red_sinking_concrete",
                  "mfqm:black_sinking_concrete",
                  "minecraft:white_concrete"
                }
                [i];
        var b = ForgeRegistries.BLOCKS.getValue(new ResourceLocation(id));
        int x = 12 + i * 4;
        if (t == 25) {
          for (int j = -1; j <= 1; j++)
            for (int k = -1; k <= 1; k++)
              for (int y = 148; y <= 153; y++)
                w.setBlock(
                    new BlockPos(x + j, y, 26 + k),
                    (y == 148 ? Blocks.STONE : y <= 150 ? b : Blocks.AIR).defaultBlockState(),
                    2);
          var mob = EntityType.PIG.create(w);
          mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)
              .setBaseValue(0);
          mob.moveTo(x + .5, 151.2, 26.5, 0, 0);
          w.addFreshEntity(mob);
          pigs[i] = mob;
        }
        var pig = pigs[i];
        System.out.println(
            "SAVE6 pig " + id + " " + t + " " + pig.getY() + " " + pig.getDeltaMovement().y);
      }
      if (t == 40) {
        p.connection.teleport(20.5, 150.3, 26.5, 0, 0);
      }
      if (t == 70) {
        p.push(.2, .28, 0);
        p.hurtMarked = true;
      }
      System.out.println(
          "SAVE6 player "
              + t
              + " "
              + p.getX()
              + " "
              + p.getY()
              + " "
              + p.getFoodData().getExhaustionLevel());
    }
    if (t >= 130) done = true;
  }

  @Mod.EventBusSubscriber(modid = "batlab", value = net.minecraftforge.api.distmarker.Dist.CLIENT)
  public static class Exit {
    @SubscribeEvent
    public static void stop(TickEvent.ClientTickEvent e) {
      if (done) net.minecraft.client.Minecraft.getInstance().stop();
    }
  }
}
