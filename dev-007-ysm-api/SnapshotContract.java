import com.elfmcys.ysm.api.model.ModelKind;
import com.elfmcys.ysm.api.model.event.RegisterModelLocatorEvent;
import com.elfmcys.ysm.api.rendering.event.RenderLayerEvent;
import com.elfmcys.ysm.event.api.SpecialPlayerRenderEvent;
import com.elfmcys.ysm.geckolib3.geo.render.built.GeoLocator;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

// Compile-only check. No registration, model readback, texture mutation or draw.
final class SnapshotContract {
    static GeoLocator registerAnchor(RegisterModelLocatorEvent event) {
        return event.kind() == ModelKind.HUMANOID_FULL ? event.register("mfqm_left_ankle") : null;
    }

    static String selection(SpecialPlayerRenderEvent event, Player local) {
        return local != null && event.getPlayer() == local ? event.getModelId() : null;
    }

    static boolean visit(RenderLayerEvent event, Player local, GeoLocator anchor,
                         ResourceLocation expected, Consumer<PoseStack> synchronous) {
        if (local == null || event.target() != local || expected == null || anchor == null) return false;
        var data = event.renderData();
        if (data == null || data.ctx == null || !data.ctx.isWorldBody()
                || !expected.equals(data.texture) || !data.modelState.isValid()) return false;
        var state = data.modelState;
        if (state.getModel().locatorType() != anchor.type() || state.locatorGroupSize(anchor) != 1)
            return false;
        state.visitLocatorGroup(anchor, event.poseStack(), synchronous);
        return true;
    }
}
