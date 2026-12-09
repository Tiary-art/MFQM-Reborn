package art.tiary.r2afixture;

import art.tiary.mfqm.registry.ModBlocks;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="r2afixture")
public final class P6MiningStation {
    static final BlockPos TARGET=new BlockPos(20,152,20);
    static final String[] FAMILIES={"bog","bog","bog","bog","tar","honey","acid","sinky_liquid"};
    private static int active=-1, breaks;

    @SubscribeEvent public static void broken(BlockEvent.BreakEvent e) {
        if (Boolean.getBoolean("mfqm.p6.mine") && active>=0 && e.getPlayer().getScoreboardName().equals("R2Audit")
                && e.getPos().equals(TARGET) && e.getState().is(ModBlocks.LEGACY.get(FAMILIES[active]).get()) && !e.isCanceled()) {
            breaks++;
            com.mojang.logging.LogUtils.getLogger().info("P6_BREAK case={} state={} hand={} underwater={} ground={}",
                    active,e.getState(),e.getPlayer().getMainHandItem(),e.getPlayer().isUnderWater(),e.getPlayer().onGround());
        }
    }

    @SubscribeEvent public static void commands(RegisterCommandsEvent event) {
        if (Boolean.getBoolean("mfqm.p6.disk")) {
            event.getDispatcher().register(Commands.literal("p6diskseed").requires(src -> src.hasPermission(4)).executes(ctx -> {
                var level = ctx.getSource().getLevel();
                var grass = ModBlocks.LEGACY.get("morass").get().defaultBlockState();
                var variant = grass.getProperties().stream().filter(k -> k.getName().equals("variant")).findFirst().orElseThrow();
                var seven = grass.setValue((net.minecraft.world.level.block.state.properties.IntegerProperty)variant, 7);
                var pig = net.minecraft.world.entity.EntityType.PIG.create(level);
                for (int i=0; i<25; i++) {
                    var pos = new BlockPos(80+5*(i%5),210,80+4*(i/5));
                    level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                    level.setBlockAndUpdate(pos, seven);
                    pig.setPos(pos.getX()+.5,pos.getY()+.6,pos.getZ()+.5);
                    seven.entityInside(level,pos,pig);
                }
                com.mojang.logging.LogUtils.getLogger().info("P6_DISK_SEEDED");
                return 25;
            }));
        }
        if(!Boolean.getBoolean("mfqm.p6.mine"))return;
        var root=Commands.literal("p6mine").requires(s->s.getPlayer()!=null && s.getPlayer().getScoreboardName().equals("R2Audit"));
        root.then(Commands.literal("setup").then(Commands.argument("i",IntegerArgumentType.integer(0,FAMILIES.length-1)).executes(ctx->{
            setup(ctx.getSource().getPlayerOrException(),IntegerArgumentType.getInteger(ctx,"i"));return 1;
        })));
        root.then(Commands.literal("check").executes(ctx->{
            var player=ctx.getSource().getPlayerOrException();
            if(breaks!=1) throw new IllegalStateException("expected exactly one successful break: "+active+" events="+breaks);
            com.mojang.logging.LogUtils.getLogger().info("P6_VERIFIED case={} events={} later={}",active,breaks,player.level().getBlockState(TARGET));
            return 1;
        }));
        event.getDispatcher().register(root);
    }

    private static void setup(ServerPlayer p,int i) {
        active=i;breaks=0;
        var l=p.serverLevel();var t=TARGET;
        // West source keeps horizontal flow stable. The observer looks from the north.
        for (var q:BlockPos.betweenClosed(t.offset(-2,-2,-4),t.offset(2,2,2)))
            l.setBlock(q,(q.getY()<=t.getY()-2?Blocks.STONE:Blocks.AIR).defaultBlockState(),18);
        l.setBlockAndUpdate(t.below(),Blocks.STONE.defaultBlockState());
        l.setBlockAndUpdate(t.west().below(),Blocks.STONE.defaultBlockState());
        var state=ModBlocks.LEGACY.get(FAMILIES[i]).get().defaultBlockState();
        for(var q:java.util.List.of(t.west().west(),t.west().north(),t.west().south(),t.east(),t.south()))
            l.setBlockAndUpdate(q,Blocks.STONE.defaultBlockState());
        if(i%2==1)l.setBlockAndUpdate(t.west(),state);
        l.setBlockAndUpdate(t,i%2==0?state:state.setValue(LiquidBlock.LEVEL,FAMILIES[i].equals("bog")?4:2));
        var feet=t.north(2).above();
        l.setBlockAndUpdate(feet.below(),Blocks.STONE.defaultBlockState());
        if(i==4||i==5) {
            // A level water column holds the observer still above the sloping ray.
            for(var side:new BlockPos[]{feet.north(),feet.east(),feet.west()}) {
                l.setBlockAndUpdate(side,Blocks.GLASS.defaultBlockState());
                l.setBlockAndUpdate(side.above(),Blocks.GLASS.defaultBlockState());
            }
            // Vanilla signs hold the water; their wall-mounted outline leaves the ray clear.
            for (var front : java.util.List.of(feet.south(), feet.south().above())) {
                l.setBlockAndUpdate(front.west(), Blocks.GLASS.defaultBlockState());
                l.setBlockAndUpdate(front, Blocks.OAK_WALL_SIGN.defaultBlockState()
                        .setValue(WallSignBlock.FACING, net.minecraft.core.Direction.EAST));
            }
        }
        if(i==4||i==5) {
            for(var q:java.util.List.of(feet,feet.above()))l.setBlockAndUpdate(q,Blocks.WATER.defaultBlockState());
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WATER_BREATHING,800));
        }
        if(i==6) l.setBlockAndUpdate(feet,ModBlocks.MUD.get().defaultBlockState());
        p.setGameMode(i==7?GameType.CREATIVE:GameType.SURVIVAL);
        p.setItemInHand(InteractionHand.MAIN_HAND,(i==2||i==3||i==5)?new ItemStack(Items.IRON_SHOVEL):ItemStack.EMPTY);
        p.teleportTo(l,feet.getX()+.5,feet.getY()+(i==6?.7:0),feet.getZ()+.5,0,0);
    }
}
