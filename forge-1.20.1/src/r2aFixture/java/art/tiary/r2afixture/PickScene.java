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
    private static boolean deniedStart, deniedStop, minedNear;
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST,receiveCanceled=true)
    public static void click(net.minecraftforge.event.entity.player.PlayerInteractEvent.LeftClickBlock e) {
        if (!Boolean.getBoolean("r2afixture.pickScene") || e.getLevel().isClientSide() || !e.getPos().equals(EYE.south(3))) return;
        if (e.isCanceled()) switch(e.getAction()) {
            case START -> deniedStart=true;
            case STOP -> deniedStop=true;
        }
        com.mojang.logging.LogUtils.getLogger().info("P0_SERVER_PACKET target={} action={} canceled={}",e.getPos(),e.getAction(),e.isCanceled());
    }
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST,receiveCanceled=true)
    public static void broken(net.minecraftforge.event.level.BlockEvent.BreakEvent e) {
        if (Boolean.getBoolean("r2afixture.pickScene") && e.getPos().equals(EYE) && !e.isCanceled()) minedNear=true;
    }
    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        if(!Boolean.getBoolean("r2afixture.pickScene")) return;
        var root=Commands.literal("r2b1_probe").requires(s->s.getPlayer()!=null && s.getPlayer().getGameProfile().getName().equals("R2Audit"));
        for(String stage:java.util.List.of("outside","shallow","deep","stale","mined")) {
            root.then(Commands.literal(stage).executes(ctx->{
                var p=ctx.getSource().getPlayerOrException();var level=p.serverLevel();
                if(stage.equals("mined") && !(deniedStart && deniedStop && minedNear && level.getBlockState(EYE).isAir()
                        && level.getBlockState(EYE.south(3)).is(Blocks.GRASS_BLOCK))) throw new IllegalStateException("server target or stale packet validation failed");
                if(stage.equals("outside")) {
                    deniedStart=false; deniedStop=false; minedNear=false;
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
