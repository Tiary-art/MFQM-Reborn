package art.tiary.r2afixture;

import art.tiary.mfqm.content.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.*;
import net.minecraft.core.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Commands exist only in the opt-in external test fixture, limited to the known lab volume. */
@Mod.EventBusSubscriber(modid="r2afixture")
public final class DiskProbe {
    @SubscribeEvent public static void register(RegisterCommandsEvent e) {
        if(!Boolean.getBoolean("r2afixture.diskProbe")) return;
        for(String action:java.util.List.of("plant","read","refill")) {
            e.getDispatcher().register(Commands.literal("r2a_disk_"+action).requires(src->src.hasPermission(3))
                    .then(Commands.argument("item",StringArgumentType.word()).executes(ctx->run(
                            ctx.getSource(),action,StringArgumentType.getString(ctx,"item")))));
        }
    }
    private static int run(CommandSourceStack command,String action,String id) {
        var level=command.getLevel();
        var pos=BlockPos.containing(command.getPosition());
        if(!level.dimension().location().equals(new ResourceLocation("r2a","lab")) || pos.getY()!=101 ||
                pos.getX()<4 || pos.getX()>52 || pos.getZ()<4 || pos.getZ()>70 || !level.hasChunkAt(pos)) return 0;
        var stack=ReleaseScenario.item(id);
        if(action.equals("refill")) {
            var family=LegacyFluids.ALL.get(id);
            if(family==null || !level.getFluidState(pos).isSource() || !family.source().get().isSame(level.getFluidState(pos).getType())) return 0;
            var flow=pos.east();
            var before=level.getFluidState(flow);
            if(!family.source().get().isSame(before.getType()) || before.isSource()) return 0;
            var result=BehaviorTests.pour(level,flow,new ItemStack(family.bucket().get()),false);
            if(!result.getObject().is(Items.BUCKET) || !level.getFluidState(flow).isSource()) return 0;
        } else {
            if(!(stack.getItem() instanceof LegacyVariants.Sample)) return 0;
            // Remap the vanilla method against its declaring class in an independently reobfuscated mod.
            BlockItem item=(BlockItem)stack.getItem();
            if(!level.getBlockState(pos).is(item.getBlock())) return 0;
            var player=FakePlayerFactory.getMinecraft(level);
            player.moveTo(pos.getX()+3,pos.getY()+1,pos.getZ()+3,0,0);
            if(action.equals("plant")) {
                level.removeBlock(pos,false);
                player.setItemInHand(InteractionHand.MAIN_HAND,stack);
                var hit=new BlockHitResult(Vec3.atBottomCenterOf(pos),Direction.UP,pos.below(),false);
                if(!stack.useOn(new UseOnContext(player,InteractionHand.MAIN_HAND,hit)).consumesAction() ||
                        !level.getBlockState(pos).is(item.getBlock())) return 0;
            }
        }
        com.mojang.logging.LogUtils.getLogger().info("R2A_STORED action={} item={} pos={} state={}",action,id,pos,level.getBlockState(pos));
        return 1;
    }
}
