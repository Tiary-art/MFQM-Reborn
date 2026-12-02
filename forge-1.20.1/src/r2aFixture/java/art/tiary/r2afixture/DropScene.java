package art.tiary.r2afixture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Explicit public-placeholder comparison in the disposable release test world. */
@Mod.EventBusSubscriber(modid="r2afixture")
public final class DropScene {
    static final BlockPos POS=new BlockPos(8,94,8);
    private static boolean built;
    @SubscribeEvent public static void server(TickEvent.ServerTickEvent event) {
        if(built || event.phase!=TickEvent.Phase.END || !Boolean.getBoolean("r2afixture.dropScene")) return;
        var server=event.getServer();
        var player=server.getPlayerList().getPlayerByName("R2Audit");
        if(player==null || player.tickCount<60) return;
        var level=server.overworld();
        for(var p:BlockPos.betweenClosed(POS.offset(-2,-1,-2),POS.offset(2,3,4)))
            level.setBlock(p,p.getY()==93 ? Blocks.SMOOTH_STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(),2);
        level.getEntitiesOfClass(ItemEntity.class,new AABB(POS).inflate(4)).forEach(ItemEntity::discard);
        var block=((net.minecraft.world.item.BlockItem)ReleaseScenario.item("soft_quicksand").getItem()).getBlock();
        level.setBlock(POS,block.defaultBlockState(),2);
        level.destroyBlock(POS,true);
        var drops=level.getEntitiesOfClass(ItemEntity.class,new AABB(POS).inflate(.6));
        if(drops.size()!=1 || !drops.get(0).getItem().is(block.asItem())) throw new IllegalStateException("wrong real drop "+drops);
        var drop=drops.get(0);
        drop.setNoGravity(true);drop.setDeltaMovement(0,0,0);drop.setPos(8.5,94.1,8.5);drop.setNeverPickUp();
        level.setBlock(POS.west(),Blocks.SANDSTONE.defaultBlockState(),2);
        player.teleportTo(level,8.5,94,11.5,180,18);
        com.mojang.logging.LogUtils.getLogger().info("R2A_DROP actual={} count={} entityWidth={} entityHeight={} pos={}",
                drop.getItem(),drop.getItem().getCount(),drop.getBbWidth(),drop.getBbHeight(),drop.position());
        built=true;
    }
}
