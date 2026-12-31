package trial;
import art.tiary.mfqm.registry.ModBlocks;
import art.tiary.mfqm.physics.MudBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="r2afixture")
public final class TrialMud {
    static volatile int time;
    static BlockPos origin, probe; static long start;
    @SubscribeEvent public static void server(TickEvent.PlayerTickEvent e) {
        if (!Boolean.getBoolean("trial11") || e.phase!=TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)
            || !p.server.isSingleplayer() || !p.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
               .normalize().endsWith("TrialFour") || p.tickCount<45) return;
        int t=time++;
        var l=p.serverLevel();
        var head=net.minecraft.world.entity.EquipmentSlot.HEAD;
        if(t==0) {
            origin=p.blockPosition().atY(220).north(12);
            l.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_NATURAL_REGENERATION).set(false,p.server);
            p.setGameMode(GameType.SURVIVAL);
            for(var q:BlockPos.betweenClosed(origin.offset(-2,-2,-2),origin.offset(2,3,2)))
                l.setBlock(q,q.getY()<=219?Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState(),18);
            l.setBlockAndUpdate(origin.below().east(),Blocks.LAVA.defaultBlockState());
            l.setBlockAndUpdate(origin.below(),block("slurry"));
        }
        if(t==45) {
            l.setBlockAndUpdate(origin.below().east(),Blocks.STONE.defaultBlockState());
            System.out.println("DEV11 reaction "+l.getBlockState(origin.below())+" "+l.getBlockState(origin));
            l.setBlockAndUpdate(origin.below(),Blocks.STONE.defaultBlockState());
            p.teleportTo(origin.getX()+.5,220,origin.getZ()+.5);
        }
        if(t>=245 && t<=845 && (t-245)%200==0) {
            int i=(t-245)/200;
            p.removeAllEffects();
            var mask=new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("mfqm","gas_mask")));
            var iron=new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_HELMET);
            if(i==2)iron.enchant(net.minecraft.world.item.enchantment.Enchantments.RESPIRATION,1);
            if(i==3)p.getInventory().add(mask.copy());
            p.setItemSlot(head,i==1?mask:i==3?net.minecraft.world.item.ItemStack.EMPTY:iron);
            l.setBlockAndUpdate(origin,Blocks.AIR.defaultBlockState());
            l.setBlockAndUpdate(origin.above(),Blocks.AIR.defaultBlockState());
            var gas=block("gas");
            var property=(net.minecraft.world.level.block.state.properties.IntegerProperty)gas.getBlock().getStateDefinition().getProperty("strength");
            l.setBlockAndUpdate(origin.above(),gas.setValue(property,5));
            p.setHealth(20);
        }
        if(t==1045 || t==1165) {
            p.removeAllEffects();
            p.setHealth(20);
            for(var q:BlockPos.betweenClosed(origin.offset(-1,-1,-1),origin.offset(1,2,1)))
                l.setBlock(q,q.getX()!=origin.getX()||q.getZ()!=origin.getZ()?Blocks.GLASS.defaultBlockState():Blocks.AIR.defaultBlockState(),18);
            l.setBlockAndUpdate(origin.below(),(t==1045?Blocks.STONE:Blocks.STONE_SLAB).defaultBlockState());
            l.setBlockAndUpdate(origin,block("acid"));
            if(t==1165) {
                p.setItemSlot(head,new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("mfqm","gas_mask"))));
                l.setBlockAndUpdate(origin.above(),block("acid"));
            }
            p.teleportTo(origin.getX()+.5,t==1045?220:219.5,origin.getZ()+.5);
        }
        System.out.println("DEV11 player "+t+" "+l.getGameTime()+" "+l.getBlockState(origin)+" "+l.getBlockState(origin.above())+" "+p.getY()+" "+p.getHealth()+" "+p.getAirSupply()+" "+p.getItemBySlot(head)+" "+p.getActiveEffects());
    }
    private static net.minecraft.world.level.block.state.BlockState block(String id){
        return ModBlocks.LEGACY.get(id).get().defaultBlockState();
    }
}
