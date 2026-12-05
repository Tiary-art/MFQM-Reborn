package art.tiary.r2afixture;

import art.tiary.mfqm.physics.MudBlock;
import art.tiary.mfqm.registry.ModBlocks;
import net.minecraft.commands.Commands;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "r2afixture")
public final class PixelScene {
  private static final BlockPos ARM = new BlockPos(19, 151, 20);

  @SubscribeEvent
  public static void commands(RegisterCommandsEvent e) {
    if (!Boolean.getBoolean("mfqm.pixel.scene")) return;
    var root =
        Commands.literal("pixel_scene")
            .requires(
                s ->
                    s.getPlayer() != null
                        && (s.hasPermission(2)
                            || s.getServer().isSingleplayerOwner(s.getPlayer().getGameProfile())));
    for (String stage :
        new String[] {
          "clean",
          "right",
          "pose",
          "lift",
          "ankle",
          "knee",
          "waist",
          "wash",
          "out",
          "record",
          "dimension",
          "back",
          "death"
        }) {
      root.then(
          Commands.literal(stage)
              .executes(
                  ctx -> {
                    var p = ctx.getSource().getPlayerOrException();
                    var l = p.serverLevel();
                    if (stage.equals("death")) {
                      p.kill();
                      return 1;
                    }
                    if (stage.equals("dimension") || stage.equals("back")) {
                      var target =
                          l.getServer()
                              .getLevel(
                                  stage.equals("back")
                                      ? net.minecraft.world.level.Level.OVERWORLD
                                      : net.minecraft.world.level.Level.NETHER);
                      p.teleportTo(target, 20.26, 151.02, 20.5, 0, 0);
                      return 1;
                    }
                    if (stage.equals("record")) {
                      var tag = p.getPersistentData().getCompound("mfqmPixelCoatingV1");
                      for (var domain : tag.getAllKeys())
                        com.mojang.logging.LogUtils.getLogger()
                            .info(
                                "PIXEL_SERVER domain={} count={} hash={}",
                                domain,
                                java.util.Arrays.stream(tag.getIntArray(domain))
                                    .filter(v -> v != 0)
                                    .count(),
                                java.util.Arrays.hashCode(tag.getIntArray(domain)));
                      return 1;
                    }
                    p.getInventory().selected = 0;
                    p.getInventory().setItem(0, net.minecraft.world.item.ItemStack.EMPTY);
                    p.setGameMode(GameType.CREATIVE);
                    p.getAbilities().flying = true;
                    p.onUpdateAbilities();
                    if (stage.equals("clean")) {
                      for (var pos :
                          BlockPos.betweenClosed(
                              new BlockPos(13, 148, 13), new BlockPos(27, 155, 29)))
                        l.setBlock(
                            pos,
                            pos.getY() == 148
                                ? Blocks.SMOOTH_STONE.defaultBlockState()
                                : Blocks.AIR.defaultBlockState(),
                            2);
                      l.setDayTime(1000);
                      l.setWeatherParameters(10000, 0, false, false);
                    }
                    // Structure void is invisible, has no entity collision and excludes water
                    // spread.
                    for (Direction d : Direction.values())
                      if (d != Direction.UP)
                        l.setBlock(
                            ARM.relative(d),
                            stage.equals("wash")
                                ? Blocks.STRUCTURE_VOID.defaultBlockState()
                                : Blocks.AIR.defaultBlockState(),
                            2);
                    l.setBlock(
                        ARM,
                        (stage.equals("right") || stage.equals("pose"))
                            ? ModBlocks.MUD.get().defaultBlockState()
                            : stage.equals("wash")
                                ? Blocks.WATER.defaultBlockState()
                                : Blocks.AIR.defaultBlockState(),
                        2);
                    boolean pool =
                        stage.equals("ankle") || stage.equals("knee") || stage.equals("waist");
                    for (var pos :
                        BlockPos.betweenClosed(
                            new BlockPos(19, 150, 19), new BlockPos(21, 150, 21)))
                      l.setBlock(
                          pos,
                          pool
                              ? ModBlocks.MUD.get().defaultBlockState().setValue(MudBlock.DEPTH, 3)
                              : Blocks.AIR.defaultBlockState(),
                          2);
                    if (stage.equals("wash"))
                      l.setBlock(ARM.below(), Blocks.STRUCTURE_VOID.defaultBlockState(), 2);
                    double y =
                        switch (stage) {
                          case "ankle" -> 150.87;
                          case "knee" -> 150.55;
                          case "waist" -> 150.1;
                          default -> 151.02;
                        };
                    p.teleportTo(
                        l,
                        stage.equals("pose") ? 20.03 : 20.26,
                        y,
                        20.5,
                        stage.equals("lift") ? 35 : stage.equals("pose") ? 60 : 0,
                        0);
                    if (stage.equals("pose")) {
                      p.setItemInHand(
                          net.minecraft.world.InteractionHand.OFF_HAND,
                          new net.minecraft.world.item.ItemStack(
                              net.minecraft.world.item.Items.SHIELD));
                      p.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);
                    }
                    var observer = l.getServer().getPlayerList().getPlayerByName("MudObserver");
                    if (observer != null) {
                      observer.setGameMode(GameType.SPECTATOR);
                      observer.teleportTo(l, 20.31, 150.25, 24.15, 180, 9);
                    }
                    com.mojang.logging.LogUtils.getLogger().info("PIXEL_SCENE {}", stage);
                    return 1;
                  }));
    }
    e.getDispatcher().register(root);
  }
}
