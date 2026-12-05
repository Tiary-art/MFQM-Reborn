package art.tiary.mfqm.client.coating;

import art.tiary.mfqm.coating.MudContact;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlayerSurfaceTest {
    @Test void allTwelveBakedPartsCoverPreciselyTheAllowedSkinNet() {
        for (boolean slim : new boolean[]{false, true}) {
            var root = LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, slim), 64, 64).bakeRoot();
            Set<Integer> seen = new HashSet<>();
            for (String name : List.of("head","hat","body","jacket","left_arm","left_sleeve",
                    "right_arm","right_sleeve","left_leg","left_pants","right_leg","right_pants")) {
                var samples = SurfaceMap.points(root.getChild(name));
                assertEquals(6, samples.stream().map(SurfaceMap.Point::face).distinct().count(), name);
                for (var point : samples) {
                    assertTrue(seen.add(point.uv()), name + " shares a skin address");
                    assertTrue(MudContact.validUV(point.uv(), slim), name);
                }
            }
            for (int i = 0; i < 4096; i++) assertEquals(MudContact.validUV(i, slim), seen.contains(i));
        }
    }

    @Test void aQuarterTurnUsesTheArmPivotAndKeepsItsTexelAddress() {
        var root = LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE, false), 64, 64).bakeRoot();
        var arm = root.getChild("right_arm");
        arm.xRot = (float)(Math.PI / 2.0);
        var poses = new PoseStack();
        arm.translateAndRotate(poses);
        for (var point : SurfaceMap.points(arm)) {
            var actual = poses.last().pose().transformPosition(new Vector3f(point.x(), point.y(), point.z()));
            assertEquals(arm.x/16 + point.x(), actual.x, 1e-5);
            assertEquals(arm.y/16 - point.z(), actual.y, 1e-5);
            assertEquals(arm.z/16 + point.y(), actual.z, 1e-5);
        }
    }
}
