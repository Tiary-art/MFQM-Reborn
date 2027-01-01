package art.tiary.r2afixture;

import art.tiary.mfqm.coating.CoatingPalette;
import com.mojang.brigadier.arguments.*;
import net.minecraft.commands.Commands;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Isolated test station. Uses ordinary server world blocks, never writes a player's UV mask. */
@Mod.EventBusSubscriber(modid = "r2afixture")
public class P1Station {
  static final BlockPos ARM = new BlockPos(19, 151, 20);
  static final BlockPos LEFT = new BlockPos(21, 151, 20);

  @SubscribeEvent
  public static void commands(RegisterCommandsEvent e) {
    if (!Boolean.getBoolean("mfqm.pixel.scene")) return;
    e.getDispatcher()
        .register(
            Commands.literal("pixel_station")
                .requires(
                    s ->
                        s.getPlayer() != null
                            && (s.hasPermission(2)
                                || s.getServer()
                                    .isSingleplayerOwner(s.getPlayer().getGameProfile())))
                .then(
                    Commands.argument("mode", StringArgumentType.word())
                        .then(
                            Commands.argument("stateKey", IntegerArgumentType.integer(0, 511))
                                .executes(
                                    ctx ->
                                        stage(
                                            ctx.getSource().getPlayerOrException(),
                                            StringArgumentType.getString(ctx, "mode"),
                                            IntegerArgumentType.getInteger(ctx, "stateKey"))))));
  }

  private static int stage(ServerPlayer player, String mode, int key) {
    var spec = CoatingPalette.spec(key);
    if (spec == null || (key & 15) >= spec.states()) return 0;
    var l = player.serverLevel();
    var state = spec.state(key);
    for (var pos : BlockPos.betweenClosed(new BlockPos(18, 149, 18), new BlockPos(22, 154, 22)))
      l.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16);
    player.setGameMode(GameType.CREATIVE);
    player.getAbilities().flying = true;
    player.onUpdateAbilities();
    boolean left = mode.equals("left") || mode.equals("leftwash");
    var at = left ? LEFT : mode.equals("leg") ? ARM.below() : ARM;
    if (mode.equals("rinse")) {
      for (var pos : BlockPos.betweenClosed(new BlockPos(18, 149, 18), new BlockPos(22, 154, 22))) {
        boolean inside =
            pos.getX() > 18
                && pos.getX() < 22
                && pos.getZ() > 18
                && pos.getZ() < 22
                && pos.getY() > 149;
        l.setBlock(
            pos,
            inside ? Blocks.WATER.defaultBlockState() : Blocks.STRUCTURE_VOID.defaultBlockState(),
            2 | 16);
      }
    } else if (!mode.equals("out")) {
      boolean water = mode.equals("leftwash");
      if (spec.fluid() || water)
        for (Direction dir : Direction.values())
          if (dir != Direction.UP)
            l.setBlock(at.relative(dir), Blocks.STRUCTURE_VOID.defaultBlockState(), 2 | 16);
      l.setBlock(
          spec.id().getPath().equals("tangle_root_moss") ? at.above() : at,
          water ? Blocks.WATER.defaultBlockState() : state,
          2 | 16);
    }
    double y = mode.equals("leg") ? 150.80 : 151.02;
    if (spec.fluid() && !mode.equals("rinse")) y = 150.15 + state.getFluidState().getHeight(l, at);
    if (spec.id().getPath().equals("soft_quicksand") || spec.id().getPath().equals("dense_webbing"))
      y -= .20;
    player.teleportTo(l, mode.equals("leg") ? 20.13 : left ? 20.74 : 20.26, y, 20.5, 0, 0);
    var observer = l.getServer().getPlayerList().getPlayerByName("MudObserver");
    if (observer != null) {
      observer.setGameMode(GameType.SPECTATOR);
      observer.teleportTo(l, 20.5, y + .24, 24.1, 180, 9);
    }
    com.mojang.logging.LogUtils.getLogger().info("P1_STATION {} {} {}", mode, key, state);
    return 1;
  }
}
