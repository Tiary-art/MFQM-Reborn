package trial;

import java.nio.file.*;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Disposable singleplayer TrialFour only. Not part of either MFQM artifact. */
@Mod.EventBusSubscriber(modid="r2afixture")
public final class Migration009 {
    private static boolean done;
    @SubscribeEvent
    public static void measure(TickEvent.PlayerTickEvent event) throws Exception {
        if (done || event.phase!=TickEvent.Phase.END || !(event.player instanceof ServerPlayer p)
                || p.tickCount<60 || p.server.isDedicatedServer()
                || !p.server.getWorldPath(LevelResource.ROOT).normalize().endsWith("TrialFour")) return;
        String mode=System.getProperty("trial009","");
        if(mode.isEmpty()) return;
        done=true;
        var l=p.serverLevel();
        var a=new BlockPos(p.getBlockX(),250,p.getBlockZ());
        var id=new ResourceLocation("mfqm","custom_lily_pad");
        if(mode.equals("write")){
            var item=ForgeRegistries.ITEMS.getValue(id);
            l.setBlockAndUpdate(a.below(),Blocks.WATER.defaultBlockState());
            var fake=FakePlayerFactory.getMinecraft(l);
            fake.moveTo(a.getX()+.5,251,a.getZ()+.5,0,90);
            fake.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(item));
            fake.getMainHandItem().use(l,fake,InteractionHand.MAIN_HAND);
            l.setBlockAndUpdate(a.east(),Blocks.CHEST.defaultBlockState());
            ((net.minecraft.world.Container)l.getBlockEntity(a.east())).setItem(2,new ItemStack(item,11));
            p.getInventory().setItem(15,new ItemStack(item,7));
        }
        var chest=((net.minecraft.world.Container)l.getBlockEntity(a.east())).getItem(2);
        var bag=p.getInventory().getItem(15);
        System.out.println("MIG009|"+mode+"|"+a+"|"+l.getBlockState(a)+"|"+chest+"|"+bag);
        if(mode.equals("write"))return;
        int index=0;
        for(var b:ForgeRegistries.BLOCKS){
            var key=ForgeRegistries.BLOCKS.getKey(b);
            if(!key.getNamespace().equals("mfqm") || !(b instanceof LiquidBlock))continue;
            var q=a.offset(4*(index%5)-8,0,4*(index/5)+4);
            index++;
            if(mode.equals("place")){
                for(Direction d:Direction.values())if(d!=Direction.UP)
                    l.setBlock(q.relative(d),Blocks.STONE.defaultBlockState(),18);
                l.setBlock(q,b.defaultBlockState(),18);
                var fake=FakePlayerFactory.getMinecraft(l);
                fake.moveTo(q.getX()+.5,252,q.getZ()+.5,0,90);
                fake.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(Items.LILY_PAD));
                fake.getMainHandItem().use(l,fake,InteractionHand.MAIN_HAND);
            }
            System.out.println("PAD_LOAD|"+mode+"|"+key+"|"+l.getBlockState(q)+"|"+l.getBlockState(q.above()));
        }
        var mud=ForgeRegistries.BLOCKS.getValue(new ResourceLocation("mfqm","mud"));
        for(int i=0;i<4;i++)for(int j=0;j<5;j++){
            var q=a.offset(i*4-8,0,-4-j*4);
            if(mode.equals("place")){
                var s=mud.defaultBlockState();
                var prop=(net.minecraft.world.level.block.state.properties.IntegerProperty)mud.getStateDefinition().getProperty("depth");
                for(Direction d:Direction.values())if(d!=Direction.UP)
                    l.setBlock(q.relative(d),Blocks.STONE.defaultBlockState(),18);
                l.setBlock(q,s.setValue(prop,i),18);
                if(j==1)l.setBlock(q.east(),Blocks.AIR.defaultBlockState(),18);
                if(j==2)l.setBlock(q.east(),Blocks.WATER.defaultBlockState(),18);
                if(j==3)l.setBlock(q.above(),s,18);
                if(j==4)l.setBlock(q.above(),s.setValue(prop,3),18);
                for(Direction d:Direction.Plane.HORIZONTAL)l.setBlock(q.east().relative(d).below(),Blocks.STONE.defaultBlockState(),18);
                if(j==2)for(Direction d:Direction.Plane.HORIZONTAL)if(d!=Direction.WEST)
                    l.setBlock(q.east().relative(d),Blocks.STONE.defaultBlockState(),18);
            }
            var s=l.getBlockState(q);
            var shape=s.getCollisionShape(l,q);
            System.out.println("MUD_LOAD|"+mode+"|"+i+"|"+j+"|"+s+"|"+(shape.isEmpty()?0:shape.max(Direction.Axis.Y))+"|"+s.getShape(l,q).max(Direction.Axis.Y));
        }
    }
}
