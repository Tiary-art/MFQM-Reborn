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
    static volatile int time, clicked=-1; static int waited;
    static BlockPos origin, probe; static long start;
    @SubscribeEvent public static void server(TickEvent.PlayerTickEvent e) {
        if (!Boolean.getBoolean("trial12") || e.phase!=TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)
            || !p.server.isSingleplayer() || !p.server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
               .normalize().endsWith("TrialFour") || p.tickCount<45) return;
        int t=time++;
        var l=p.serverLevel();
        var base=new BlockPos(14,219,32);
        if(Boolean.getBoolean("read12")){
            if(t==20) for(int i=0;i<6;i++) report(p,base.east(i),i,"reload");
            if(t==20) walls(p,base.south(6),true);
            if(t==40)time=330;
            return;
        }
        if(t==0){
            p.setGameMode(GameType.SURVIVAL);
            for(var q:BlockPos.betweenClosed(base.offset(-2,-1,-4),base.offset(7,4,2)))
                l.setBlock(q,(q.getY()>219?Blocks.AIR:Blocks.STONE).defaultBlockState(),18);
            for(int i=0;i<6;i++)
                l.setBlockAndUpdate(base.east(i),ModBlocks.LEGACY.get("morass").get().defaultBlockState());
        }
        int i=t/32;
        if(t%32==23 && clicked!=i && waited++<100) { time=t; return; }
        if(t%32==0)waited=0;
        if(i>=6){ interactions(p,base.south(6),t-192); return; }
        var pos=base.east(i);
        if(t%32==0) {
            var plant=new net.minecraft.world.level.block.Block[]{Blocks.DANDELION,Blocks.POPPY,Blocks.GRASS,Blocks.FERN,Blocks.SUNFLOWER,Blocks.TALL_GRASS}[i];
            if(i==5)p.setGameMode(GameType.CREATIVE);
            p.getInventory().selected=0;
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,new net.minecraft.world.item.ItemStack(plant,3));
            p.inventoryMenu.broadcastFullState();
            p.connection.teleport(pos.getX()+.5,220,31.5,0,58);
        }
        if(t%32==30)report(p,pos,i,"after");
    }
    static void report(ServerPlayer p,BlockPos q,int i,String tag){
        var l=p.serverLevel();
        System.out.println("DEV13 "+tag+" "+i+" "+l.getBlockState(q)+" "+l.getBlockState(q.above())+" "+l.getBlockState(q.above(2))+" "+p.getMainHandItem());
    }
    static String last="";
    static net.minecraft.world.level.block.state.BlockState state(String key,int m){
        var b=ModBlocks.LEGACY.get(key).get();
        var v=b.getStateDefinition().getProperty("variant");
        return v==null?b.defaultBlockState():b.defaultBlockState().setValue(
            (net.minecraft.world.level.block.state.properties.IntegerProperty)v,m);
    }
    static void walls(ServerPlayer p,BlockPos origin,boolean read){
        var l=p.serverLevel();
        for(int i=0;i<8;i++){
            var q=origin.east(i*3);
            var hole=q.relative(net.minecraft.core.Direction.valueOf("NORTH EAST SOUTH WEST NORTH SOUTH WEST EAST".split(" ")[i]));
            if(!read){
                l.setBlockAndUpdate(hole,Blocks.AIR.defaultBlockState());
                l.setBlockAndUpdate(q,state(i<4?"blossom":"meat_wall",6+i%4));
            }
            System.out.println("DEV13 reload="+read+" "+l.getBlockState(q)+" -> "+l.getBlockState(hole));
        }
    }
    static void interactions(ServerPlayer p,BlockPos origin,int tick){
        if(tick!=0)return;
        var l=p.serverLevel();
        walls(p,origin,false);
        var q=origin.south(3).above(2);
        for(int mode=0;mode<3;mode++){
            p.setGameMode(mode==2?GameType.CREATIVE:GameType.SURVIVAL);
            var tool=new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_AXE);
            if(mode==1)tool.enchant(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH,1);
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,tool);
            for(int i=0;i<3;i++){
                int hits=0, mined=0;
                for(int k=0;k<(i==0?32:1);k++){
                    l.setBlockAndUpdate(q,state("honeycomb",i));
                    if(p.gameMode.destroyBlock(q)) mined++;
                    for(var bee:l.getEntitiesOfClass(net.minecraft.world.entity.animal.Bee.class,new net.minecraft.world.phys.AABB(q))){
                        if(bee.isRemoved())continue;
                        hits++;
                        if(hits==1)System.out.println("DEV13 "+net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(bee.getType()));
                        bee.discard();
                    }
                }
                System.out.println("DEV13 mode="+mode+" variant="+i+" mined="+mined+" bees="+hits+" left="+l.getBlockState(q));
            }
        }
        l.setBlockAndUpdate(new BlockPos(15,220,32),state("moor_grass",0));
        p.connection.teleport(15.5,220,29.5,0,20);
    }
}
