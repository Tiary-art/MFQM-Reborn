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
        System.out.println("DEV12 "+tag+" "+i+" "+l.getBlockState(q)+" "+l.getBlockState(q.above())+" "+l.getBlockState(q.above(2))+" "+p.getMainHandItem());
    }
    static String last="";
    static net.minecraft.world.level.block.state.BlockState state(String key,int m){
        var b=ModBlocks.LEGACY.get(key).get();
        var v=b.getStateDefinition().getProperty("variant");
        return v==null?b.defaultBlockState():b.defaultBlockState().setValue(
            (net.minecraft.world.level.block.state.properties.IntegerProperty)v,m);
    }
    static void interactions(ServerPlayer p,BlockPos origin,int tick){
        var l=p.serverLevel();
        if(tick==0){
            p.setGameMode(GameType.SURVIVAL);
            for(int i=0;i<6;i++){
                var q=origin.east(4*i);
                for(var cell:BlockPos.betweenClosed(q.offset(-1,-1,-1),q.offset(2,0,1)))
                    l.setBlock(cell,Blocks.STONE.defaultBlockState(),18);
                l.setBlock(q.east(),new net.minecraft.world.level.block.Block[]{Blocks.LAVA,Blocks.LAVA,Blocks.WATER,
                        Blocks.ICE,Blocks.LAVA,Blocks.STONE}[i].defaultBlockState(),2);
                l.setBlockAndUpdate(q,state(new String[]{"chocolate","solid_honey","honey","liquid_chocolate","wax","honeycomb"}[i],i==5?3:0));
            }
            l.setBlockAndUpdate(origin.above(4),state("honeycomb",3));
            l.setBlockAndUpdate(origin.above(4).east(2),state("solid_honey",2));
        }
        String s=l.getBlockState(origin.above(4))+"/"+l.getBlockState(origin.above(4).east(2));
        for(int i=0;i<6;i++)s+=" "+l.getBlockState(origin.east(4*i));
        if(!last.equals(s)) System.out.println("DEV12 t="+tick+" "+s);
        last=s;
        if(tick==120){
            var q=origin.south(6);
            for(int silk=0;silk<=1;silk++){
                var tool=new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_AXE);
                if(silk==1)tool.enchant(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH,1);
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,tool);
                for(String key:new String[]{"honeycomb","wax_wood","wax"})for(int i=0;i<(key.equals("wax")?1:key.equals("honeycomb")?3:8);i++){
                    l.setBlock(q,Blocks.AIR.defaultBlockState(),2);
                    l.setBlockAndUpdate(q,state(key,i));
                    boolean ok=p.gameMode.destroyBlock(q);
                    String result="";
                    for(var e:l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(q).inflate(1))){
                        result+=" "+e.getItem();
                        e.discard();
                    }
                    System.out.println("DEV12 harvest "+key+" m="+i+" silk="+silk+" ok="+ok+" left="+l.getBlockState(q)+result);
                }
            }
        }
    }
}
