package art.tiary.r2afixture;

import art.tiary.mfqm.physics.CoreSinkingBlock;
import art.tiary.mfqm.physics.MudBlock;
import art.tiary.mfqm.registry.ModBlocks;
import com.mojang.logging.LogUtils;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.GameType;
import net.minecraft.util.RandomSource;

/** Opt-in, integrated-server-only room in the same throwaway world used by PixelFilm. */
final class BoundaryFilm {
    private static final BlockPos C = new BlockPos(31, 190, 50);
    private record Stage(String name, BlockState state, long time, int layers, boolean outside) {}
    private static final List<Stage> stages = new ArrayList<>();
    private static int index, ticks;
    private static CompletableFuture<Void> reload;

    private static void init() {
        var mud = ModBlocks.MUD.get().defaultBlockState().setValue(MudBlock.DEPTH,3);
        if (Boolean.getBoolean("mfqm.arch.surfaces")) {
            for (String id : List.of("morass", "mire")) {
                var block = ModBlocks.LEGACY.get(id).get();
                for (var state : block.getStateDefinition().getPossibleStates()) {
                    var property = state.getProperties().iterator().next();
                    stages.add(new Stage(id + "_" + state.getValue(property), state, 6000, 1, true));
                }
            }
            return;
        }
        if (Boolean.getBoolean("mfqm.boundary.reopen")) {
            stages.add(new Stage("reopen",mud,6000,1,false));
            return;
        }
        for (var block : List.of(Blocks.AIR,Blocks.STONE,Blocks.SAND,ModBlocks.MUD.get(),
                ModBlocks.QUICKSAND.get(),ModBlocks.SOFT_QUICKSAND.get(),ModBlocks.LEGACY.get("wax").get())) {
            var state=block.defaultBlockState();
            String id=net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(block).getPath();
            stages.add(new Stage(id+"_day",state,6000,1,false));
            stages.add(new Stage(id+"_night",state,18000,2,false));
            if (Boolean.getBoolean("mfqm.boundary.cross")) {
                stages.add(new Stage(id+"_night_single",state,18000,1,false));
                stages.add(new Stage(id+"_day_double",state,6000,2,false));
            }
        }
        var soft=ModBlocks.SOFT_QUICKSAND.get().defaultBlockState().setValue(CoreSinkingBlock.FILLED,true);
        stages.add(new Stage("soft_filled",soft,6000,2,true));
        stages.add(new Stage("outside",mud,6000,1,true));
        stages.add(new Stage("reload",mud,6000,1,true));
        if (Boolean.getBoolean("mfqm.boundary.cross")) {
            stages.add(new Stage("packed_wax",ModBlocks.LEGACY.get("wax").get().defaultBlockState(),6000,1,true));
            stages.add(new Stage("saved_mud",mud,6000,1,true));
        }
    }

    static void tick(Minecraft mc) {
        if (mc.getSingleplayerServer()==null) return;
        if (stages.isEmpty()) init();
        if (index>=stages.size()) { mc.stop();return; }
        var stage=stages.get(index);
        if (++ticks==1) {
            mc.options.hideGui=true;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            var server=mc.getSingleplayerServer();
            var uuid=mc.player.getUUID();
            server.execute(()->{
                var player=server.getPlayerList().getPlayer(uuid);
                if (player==null) return;
                var level=player.serverLevel();
                if (!stage.name.equals("reopen")) {
                    build(level, stage);
                    player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTimePacket(
                            level.getGameTime(), stage.time, false));
                }
                player.setGameMode(GameType.SPECTATOR);
                player.teleportTo(level,C.getX()+.5,C.getY()+(stage.outside?4:-1.35),
                        C.getZ()+(stage.outside?6.5:.55),180,stage.outside?35:0);
            });
            if(stage.name.equals("reload")) {
                if(Boolean.getBoolean("mfqm.boundary.pack")) {
                    var packs=mc.getResourcePackRepository();
                    packs.reload();
                    var ids=new ArrayList<>(packs.getSelectedIds());
                    ids.add("file/coating-face-test.zip");
                    packs.setSelected(ids);
                }
                reload=mc.reloadResourcePacks();
            }
        }
        if(ticks<55 || reload!=null && !reload.isDone()) return;
        var pos=C.above(2);
        var state=mc.level.getBlockState(pos);
        var model=mc.getBlockRenderer().getBlockModel(state);
        var faces=new ArrayList<String>();
        for(var d:Direction.values()){
            var quads=model.getQuads(state,d,RandomSource.create(0));
            faces.add(d+"="+quads.stream().map(q->q.getSprite().contents().name().toString()).toList());
        }
        LogUtils.getLogger().info("P11_CLIENT {} roof={} sky={} block={} darken={} clientTime={} packs={} faces={}",stage.name,state,
                mc.level.getBrightness(LightLayer.SKY,C),mc.level.getBrightness(LightLayer.BLOCK,C),mc.level.getSkyDarken(),mc.level.getDayTime()%24000,
                mc.getResourcePackRepository().getSelectedIds(),faces);
        try {
            var dir=Path.of(System.getProperty("mfqm.pixel.output"));Files.createDirectories(dir);
            try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())) {image.writeToFile(dir.resolve(stage.name+".png"));}
        } catch(java.io.IOException e){throw new java.io.UncheckedIOException(e);}
        index++;ticks=0;
    }

    private static void build(ServerLevel level,Stage stage) {
        level.setDayTime(stage.time);
        for(var p:BlockPos.betweenClosed(C.offset(-2,-2,-2),C.offset(2,3,2))){
            boolean shell=Math.abs(p.getX()-C.getX())==2 || Math.abs(p.getZ()-C.getZ())==2 || p.getY()==C.getY()-2;
            var value=shell?Blocks.STONE.defaultBlockState():Blocks.AIR.defaultBlockState();
            if(p.getY()>=C.getY()+2) value=p.getY()<C.getY()+2+stage.layers?stage.state:Blocks.AIR.defaultBlockState();
            if(p.getY()==C.getY()+1 && Math.abs(p.getX()-C.getX())<2 && Math.abs(p.getZ()-C.getZ())<2)
                value=Blocks.GLASS.defaultBlockState();
            level.setBlock(p,value,18);
        }
        for(int n=1;n<=2;n++)
            level.setBlock(C.west(1+n),n<=stage.layers?stage.state:Blocks.SEA_LANTERN.defaultBlockState(),18);
        level.setBlock(C.west(2+stage.layers),Blocks.SEA_LANTERN.defaultBlockState(),18);
        LogUtils.getLogger().info("P11_SERVER {} roof={} time={}",stage.name,level.getBlockState(C.above(2)),level.getDayTime());
    }
}
