package art.tiary.r2afixture;

import net.minecraft.client.*;
import net.minecraft.core.*;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.io.File;

@Mod.EventBusSubscriber(modid="r2afixture",value=Dist.CLIENT)
public final class PickClient {
    private static int ticks;
    private static final BlockPos E=PickScene.EYE;
    private static void require(boolean value,String message) { if(!value) throw new IllegalStateException(message); }
    private static void pick(Minecraft mc,BlockPos expected) {
        mc.gameRenderer.pick(1);
        com.mojang.logging.LogUtils.getLogger().info("P0_RAY expected={} eye={} target={} eyeCell={}",expected,mc.player.getEyePosition(),mc.hitResult instanceof BlockHitResult hit?hit.getBlockPos():mc.hitResult,mc.level.getBlockState(BlockPos.containing(mc.player.getEyePosition())));
        require(mc.hitResult instanceof BlockHitResult b && b.getType()==HitResult.Type.BLOCK && b.getBlockPos().equals(expected),"pick "+mc.hitResult+" expected "+expected);
        com.mojang.logging.LogUtils.getLogger().info("P0_PICK t={} eye={} hit={} inside={}",ticks,mc.player.getEyePosition(),expected,((BlockHitResult)mc.hitResult).isInside());
    }
    private static void zoom(Minecraft mc,boolean inside) {
        var cam=mc.gameRenderer.getMainCamera();
        var eye=mc.player.getEyePosition();
        double distance=eye.distanceTo(cam.getPosition());
        com.mojang.logging.LogUtils.getLogger().info("P0_ZOOM t={} view={} eye={} camera={} distance={}",ticks,mc.options.getCameraType(),eye,cam.getPosition(),distance);
        require(mc.options.getCameraType()!=CameraType.FIRST_PERSON && (inside? distance>.49 && distance<.56:distance>1.48 && distance<1.55),"unexpected zoom "+distance);
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent e) {
        if(!Boolean.getBoolean("r2afixture.pickScene") || e.phase!=TickEvent.Phase.END)return;
        var mc=Minecraft.getInstance();
        if(mc.player==null || mc.level==null)return;
        ticks++;
        switch(ticks) {
            case 10 -> mc.player.connection.sendCommand("r2b1_probe outside");
            case 50 -> {pick(mc,E.south(2));mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);}
            case 70 -> {zoom(mc,false);mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);}
            case 90 -> {zoom(mc,false);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.player.connection.sendCommand("r2b1_probe shallow");}
            case 120 -> {pick(mc,E.south(3));mc.player.connection.sendCommand("r2b1_probe deep");}
            case 145 -> {pick(mc,E);mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);}
            case 165 -> {zoom(mc,true);mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);}
            case 185 -> {zoom(mc,true);mc.options.setCameraType(CameraType.FIRST_PERSON);}
            case 204 -> mc.options.hideGui=true;
            case 214 -> { mc.options.hideGui=false; require(sampled && hiddenSample,"render probe with and without HUD");
                pick(mc,E);
                for(var a:java.util.List.of(ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK,ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK))
                    mc.player.connection.send(new ServerboundPlayerActionPacket(a,E.south(3),Direction.NORTH,0));
                mc.player.connection.sendCommand("r2b1_probe stale");
            }
            case 240 -> {pick(mc,E);mc.gameMode.startDestroyBlock(E,((BlockHitResult)mc.hitResult).getDirection());}
            case 300 -> {
                require(mc.level.getBlockState(E).isAir() && mc.level.getBlockState(E.south(3)).is(Blocks.GRASS_BLOCK),"actual survival destruction");
                mc.player.connection.sendCommand("r2b1_probe mined");
            }
            case 320 -> {com.mojang.logging.LogUtils.getLogger().info("P0_CLIENT_COMPLETE");mc.stop();}
        }
        if(ticks>240 && ticks<300 && !mc.level.getBlockState(E).isAir()) mc.gameMode.continueDestroyBlock(E,Direction.NORTH);
    }

    private static boolean sampled, hiddenSample;
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.LOWEST) public static void frame(TickEvent.RenderTickEvent e) throws Exception {
        if(!Boolean.getBoolean("r2afixture.pickScene") || ticks<198 || ticks>=214 || e.phase!=TickEvent.Phase.END) return;
        var mc=Minecraft.getInstance();
        boolean hidden=mc.options.hideGui;
        if(hidden ? hiddenSample : sampled) return;
        try(var image=Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
            int max=0, min=255;
            for(int x=image.getWidth()/4;x<image.getWidth()/3;x++) for(int y=image.getHeight()/4;y<image.getHeight()/3;y++){
                int color=image.getPixelRGBA(x,y);
                for(int offset=0;offset<24;offset+=8){int value=color>>offset&255;max=Math.max(max,value);min=Math.min(min,value);}
            }
            com.mojang.logging.LogUtils.getLogger().info("P0_FRAME firstperson material=mud region_channel_range={}..{} scene={} hiddenHud={}",min,max,mc.options.getCameraType(),hidden);
            require(max<=26 && max>min,"dark textured first person frame "+min+".."+max);
            String dest=System.getProperty("r2afixture.pickImage");
            if(dest!=null && !hidden) image.writeToFile(new File(dest));
            if(hidden) hiddenSample=true; else sampled=true;
        }
    }
}
