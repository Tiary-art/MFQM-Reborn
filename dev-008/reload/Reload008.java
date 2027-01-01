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
public final class Reload008 {
    private static boolean done;
    @SubscribeEvent
    public static void measure(TickEvent.PlayerTickEvent event) throws Exception {
        if (done || event.phase!=TickEvent.Phase.END || !(event.player instanceof ServerPlayer p)
                || p.tickCount<60 || p.server.isDedicatedServer()
                || !p.server.getWorldPath(LevelResource.ROOT).normalize().endsWith("TrialFour")) return;
        String mode=System.getProperty("trial008","");
        if (!mode.equals("write") && !mode.equals("read")) return;
        done=true;
        var l=p.serverLevel();
        var fake=FakePlayerFactory.getMinecraft(l);
        int index=0;
        for (String key : Files.readAllLines(Path.of("keys008.txt"))) {
            var pos=new BlockPos(p.getBlockX()+3*(index%12)-18,250,p.getBlockZ()+3*(index/12)-18);
            index++;
            var hand=InteractionHand.MAIN_HAND;
            fake.moveTo(pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,0,90);
            if(mode.equals("write")) {
                for (int dy=-1;dy<=0;dy++) for(Direction d:Direction.Plane.HORIZONTAL)
                    l.setBlock(pos.relative(d).offset(0,dy,0),Blocks.STONE.defaultBlockState(),2);
                l.setBlock(pos.below(2),Blocks.STONE.defaultBlockState(),2);
                var support=switch(key){
                    case "tendrils" -> ForgeRegistries.BLOCKS.getValue(new ResourceLocation("mfqm","meat_wall"));
                    case "custom_lily_pad" -> Blocks.WATER;
                    default -> Blocks.STONE;
                };
                l.setBlock(pos.below(),support.defaultBlockState(),2);
                var parts=key.split(":");
                var stack=new ItemStack(ForgeRegistries.ITEMS.getValue(new ResourceLocation("mfqm",parts[0])));
                if(parts.length==2) stack.getOrCreateTagElement("BlockStateTag").putString("depth",parts[1]);
                fake.setItemInHand(hand,stack);
                if (key.contains("bucket") || key.equals("custom_lily_pad")) stack.use(l,fake,hand);
                else fake.gameMode.useItemOn(fake,l,stack,hand,new BlockHitResult(Vec3.atBottomCenterOf(pos),Direction.UP,pos.below(),false));
            }
            var state=l.getBlockState(pos);
            var pick=new ItemStack(Items.DIAMOND_PICKAXE);
            pick.enchant(Enchantments.SILK_TOUCH,1);
            var silk=Block.getDrops(state,l,pos,l.getBlockEntity(pos),fake,pick);
            var removed=false;
            if(mode.equals("read") && !state.isAir()) {
                fake.setItemInHand(hand,ItemStack.EMPTY);
                removed=fake.gameMode.destroyBlock(pos);
            }
            System.out.println("RELOAD008|"+mode+"|"+key+"|"+pos.asLong()+"|"+state+"|"+silk+"|"+removed);
        }
    }
}
