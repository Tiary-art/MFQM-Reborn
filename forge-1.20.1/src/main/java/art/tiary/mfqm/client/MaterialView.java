package art.tiary.mfqm.client;

import art.tiary.mfqm.MfqmReborn;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.event.TickEvent;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid=MfqmReborn.MOD_ID,value=Dist.CLIENT)
public final class MaterialView {
    // Original CustomRenderOverlayEvent array order, including the raised moss probe.
    private static final List<String> ORDER = List.of("bog","soft_snow","dry_quicksand","morass","quicksand",
            "jungle_quicksand","sinking_slime","mire","liquid_mire","stable_liquid_mire","moor","sinking_clay",
            "tar","corrupted_sand","sinking_rug","soft_quicksand","dense_webbing","swallowing_flesh","mucus",
            "tangle_root_moss","brown_clay","wet_peat","wax","larvae","liquid_chocolate","slurry","mud",
            "soft_gravel","honey","sinky_liquid");
    private static final Set<String> RAISED_LIQUIDS = Set.of("jungle_quicksand","liquid_mire","stable_liquid_mire",
            "tar","mucus","slurry","honey","sinky_liquid");

    static BlockPos covering(Minecraft mc,Vec3 eye) {
        double sampleY = eye.y - .2;
        var base = BlockPos.containing(eye.x,sampleY,eye.z);
        BlockPos match = null;
        int first = ORDER.size();
        for (int dy=0; dy<=1; dy++) {
            var pos=base.above(dy);
            var state=mc.level.getBlockState(pos);
            var key=ForgeRegistries.BLOCKS.getKey(state.getBlock());
            if(key==null || !key.getNamespace().equals(MfqmReborn.MOD_ID)) continue;
            String id=key.getPath();
            int priority=ORDER.indexOf(id);
            if(priority<0 || priority>=first) continue;
            if(id.equals("tangle_root_moss")) {
                if(dy!=1) continue;
            } else {
                double height=sampleY+(RAISED_LIQUIDS.contains(id)?.15:0);
                if(height<pos.getY() || height>=pos.getY()+1) continue;
                if(state.getFluidState().isEmpty() && !mc.level.getBlockState(pos.above()).blocksMotion()) {
                    var outline=state.getShape(mc.level,pos,CollisionContext.empty());
                    if(outline.isEmpty() || height>=pos.getY()+outline.max(Direction.Axis.Y)) continue;
                }
            }
            match=pos; first=priority;
        }
        return match;
    }

    private static TextureAtlasSprite bottom(Minecraft mc,BlockPos pos,BlockState state) {
        var model=mc.getBlockRenderer().getBlockModel(state);
        var random=RandomSource.create(state.getSeed(pos));
        for(var face:model.getQuads(state,Direction.DOWN,random))
            if(face.getDirection()==Direction.DOWN) return face.getSprite();
        random.setSeed(state.getSeed(pos));
        for(var face:model.getQuads(state,null,random))
            if(face.getDirection()==Direction.DOWN) return face.getSprite();
        return model.getParticleIcon();
    }

    @SubscribeEvent public static void render(RenderGuiEvent.Pre event) {
        draw(Minecraft.getInstance(),event.getGuiGraphics(),event.getPartialTick());
    }

    // GameRenderer skips Gui.render with F1. The world overlay must still cover the view.
    @SubscribeEvent public static void hiddenHud(TickEvent.RenderTickEvent event) {
        var mc=Minecraft.getInstance();
        if(event.phase!=TickEvent.Phase.END || !mc.options.hideGui || mc.screen!=null || mc.getOverlay()!=null
                || mc.level==null || mc.player==null || !mc.options.getCameraType().isFirstPerson()) return;
        var pose=RenderSystem.getModelViewStack();
        pose.pushPose();
        try {
            pose.setIdentity();
            pose.translate(0,0,1000-net.minecraftforge.client.ForgeHooksClient.getGuiFarPlane());
            RenderSystem.applyModelViewMatrix();
            var gui=new GuiGraphics(mc,mc.renderBuffers().bufferSource());
            draw(mc,gui,event.renderTickTime);
            gui.flush();
        } finally {
            pose.popPose();
            RenderSystem.applyModelViewMatrix();
        }
    }

    private static void draw(Minecraft mc,GuiGraphics gui,float partialTick) {
        if(mc.level==null || mc.player==null || mc.getCameraEntity()!=mc.player || mc.player.isSleeping()
                || !mc.options.getCameraType().isFirstPerson()) return;
        var pos=covering(mc,mc.player.getEyePosition(partialTick));
        if(pos==null) return;
        var state=mc.level.getBlockState(pos);
        TextureAtlasSprite sprite;
        int tint=0xffffff;
        if(state.getFluidState().isEmpty()) sprite=bottom(mc,pos,state);
        else {
            var fluid=state.getFluidState();
            var ext=IClientFluidTypeExtensions.of(fluid);
            sprite=mc.getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS).apply(ext.getStillTexture(fluid,mc.level,pos));
            tint=ext.getTintColor(fluid,mc.level,pos);
        }
        int w=gui.guiWidth(), h=gui.guiHeight();
        gui.fill(0,0,w,h,0xff000000);
        gui.blit(0,0,0,w,h,sprite,((tint>>16)&255)/2550f,((tint>>8)&255)/2550f,(tint&255)/2550f,1);
    }
}
