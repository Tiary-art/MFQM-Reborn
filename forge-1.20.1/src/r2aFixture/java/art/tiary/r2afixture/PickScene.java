package art.tiary.r2afixture;

import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import art.tiary.mfqm.registry.ModBlocks;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="r2afixture")
public final class PickScene {
    static final BlockPos EYE=new BlockPos(20,151,20);
    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        if(!Boolean.getBoolean("r2afixture.pickScene")) return;
        var root=Commands.literal("r2b1_probe").requires(s->s.getPlayer()!=null && s.getPlayer().getGameProfile().getName().equals("R2Audit"));
        for(String stage:java.util.List.of("outside","shallow","deep","stale","mined")) {
            root.then(Commands.literal(stage).executes(ctx->{
                var p=ctx.getSource().getPlayerOrException();var level=p.serverLevel();
                if(stage.equals("outside")) {
                    for(var pos:BlockPos.betweenClosed(EYE.offset(-2,-2,-5),EYE.offset(2,2,5)))
                        level.setBlock(pos,(pos.getY()==EYE.getY()-2?Blocks.STONE:Blocks.AIR).defaultBlockState(),3);
                    level.setBlockAndUpdate(EYE.north(2),ModBlocks.MUD.get().defaultBlockState());
                    level.setBlockAndUpdate(EYE.south(2),ModBlocks.MUD.get().defaultBlockState());
                    level.setBlockAndUpdate(EYE.south(3),Blocks.GRASS_BLOCK.defaultBlockState());
                    p.setGameMode(GameType.SURVIVAL);
                    p.teleportTo(level,EYE.getX()+.5,EYE.getY()-1,EYE.getZ()+.5,0,0);
                }
                if(stage.equals("shallow")) {
                    level.removeBlock(EYE.south(2),false);
                    level.setBlockAndUpdate(EYE.below(),ModBlocks.QUICKSAND.get().defaultBlockState());
                }
                if(stage.equals("deep")) {
                    level.removeBlock(EYE.below(),false);
                    // Isolated mud has a physical ledge; use the deep pool geometry for this station.
                    for (var pos:BlockPos.betweenClosed(EYE.offset(-1,0,-1),EYE.offset(1,0,1)))
                        level.setBlockAndUpdate(pos,ModBlocks.MUD.get().defaultBlockState().setValue(art.tiary.mfqm.physics.MudBlock.DEPTH,3));
                }
                com.mojang.logging.LogUtils.getLogger().info("P0_SERVER stage={} near={} far={} onGround={} eye={}",
                    stage,level.getBlockState(EYE),level.getBlockState(EYE.south(3)),p.onGround(),p.getEyePosition());
                return 1;
            }));
        }
        event.getDispatcher().register(root);
    }
}
