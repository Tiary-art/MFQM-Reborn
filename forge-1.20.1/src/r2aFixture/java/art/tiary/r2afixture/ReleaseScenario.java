package art.tiary.r2afixture;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Deliberately requires a named test player and an explicit JVM flag in a disposable save. */
@Mod.EventBusSubscriber(modid="r2afixture")
public final class ReleaseScenario {
    static final BlockPos FLOW=new BlockPos(8,94,8);
    static final BlockPos SAMPLE=FLOW.offset(2,0,1);
    private static int ticks;
    private static boolean ready, placed, poured;
    @SubscribeEvent public static void commands(net.minecraftforge.event.RegisterCommandsEvent event) {
        if(!Boolean.getBoolean("r2afixture.releaseScenario")) return;
        var root=net.minecraft.commands.Commands.literal("r2a_fixture")
                .requires(source->source.getEntity() instanceof ServerPlayer p && p.getGameProfile().getName().equals("R2Audit"));
        for(String ack:java.util.List.of("ready","placed","poured")) {
            root.then(net.minecraft.commands.Commands.literal(ack).executes(ctx->{
                if(ack.equals("ready")) ready=true;
                if(ack.equals("placed")) placed=true;
                if(ack.equals("poured")) poured=true;
                return 1;
            }));
        }
        event.getDispatcher().register(root);
    }
    static ItemStack item(String path) {
        return new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("mfqm",path)));
    }
    @SubscribeEvent public static void server(TickEvent.ServerTickEvent event) {
        if(event.phase!=TickEvent.Phase.END || !Boolean.getBoolean("r2afixture.releaseScenario")) return;
        ServerPlayer player=event.getServer().getPlayerList().getPlayerByName("R2Audit");
        if(player==null || player.serverLevel()!=event.getServer().overworld()) return;
        var level=player.serverLevel();
        if(!ready || (ticks==59 && !placed) || (ticks==109 && !poured)) return;
        ++ticks;
        if(ticks==16) {
            for(var p:BlockPos.betweenClosed(FLOW.offset(-1,-2,-2),FLOW.offset(3,4,4))) level.setBlock(p,Blocks.AIR.defaultBlockState(),2);
            for(var p:BlockPos.betweenClosed(FLOW.offset(-1,-1,-2),FLOW.offset(1,-1,0))) level.setBlock(p,Blocks.GLASS.defaultBlockState(),2);
            for(var p:BlockPos.betweenClosed(FLOW.offset(-1,0,-2),FLOW.offset(1,0,0)))
                if(p.getX()!=8 || p.getZ()==6) level.setBlock(p,Blocks.GLASS.defaultBlockState(),2);
            level.setBlock(FLOW.south(),Blocks.GLASS.defaultBlockState(),2);
            level.setBlock(SAMPLE.below(),Blocks.GLASS.defaultBlockState(),2);
            level.setBlock(FLOW.north(),ForgeRegistries.BLOCKS.getValue(new ResourceLocation("mfqm","bog")).defaultBlockState(),3);
            player.setGameMode(GameType.CREATIVE);
            player.getAbilities().flying=true;
            player.onUpdateAbilities();
            player.teleportTo(level,8.5,92.74,11.2,180,0);
            player.getInventory().selected=0;
            player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket(0));
            player.getInventory().setItem(0,item("blossom_7"));
            player.getMainHandItem().getOrCreateTag().putBoolean("r2aProbe",true);
            player.containerMenu.broadcastChanges();
        }
        if(ticks==60) {
            // Remove the front glass only after flow has formed. The horizontal ray now crosses it.
            level.setBlock(FLOW.south(),Fixture.WIRE.get().defaultBlockState(),2);
            player.getInventory().setItem(0,item("bog_bucket"));
            player.containerMenu.broadcastChanges();
            com.mojang.logging.LogUtils.getLogger().info("R2A_RELEASE BEFORE tick={} pos={} block={} fluid={} source={} occupiedByBE={} sample={}",ticks,FLOW,level.getBlockState(FLOW),level.getFluidState(FLOW),level.getFluidState(FLOW).isSource(),level.getBlockEntity(FLOW)!=null,level.getBlockState(SAMPLE));
        }
        if(ticks==110) {
            com.mojang.logging.LogUtils.getLogger().info("R2A_RELEASE AFTER tick={} pos={} block={} source={} front={} sample={} held={}",ticks,FLOW,level.getBlockState(FLOW),level.getFluidState(FLOW).isSource(),level.getBlockState(FLOW.south()),level.getBlockState(SAMPLE),player.getMainHandItem());
        }
    }
}
