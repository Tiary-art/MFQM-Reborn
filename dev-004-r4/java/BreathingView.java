package art.tiary.mfqm.client;

import art.tiary.mfqm.physics.ContactSampler;
import art.tiary.mfqm.physics.SinkingMedium;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

/** Local visual decision only. Use the same pose and tick as LivingBreatheEvent. */
final class BreathingView {
    private BreathingView() {}

    static BlockPos covering(Minecraft mc) {
        var player = mc.player;
        var level = mc.level;
        var eye = player.getEyePosition();
        var cell = BlockPos.containing(eye);
        if (!level.hasChunkAt(cell)) return null;
        // Only sample body contact when the eye cell can actually affect breathing.
        // The sampler checks the eye column independently of the dominant foot material.
        if (level.getBlockState(cell).getBlock() instanceof SinkingMedium) {
            return ContactSampler.sample(level, player).eyes() ? cell : null;
        }
        // Preserve special visual-only probes, but never let the old offset select
        // a breathing medium one cell below the current eye position.
        var special = MaterialView.covering(mc, eye);
        return special != null && !(level.getBlockState(special).getBlock() instanceof SinkingMedium)
                ? special : null;
    }
}
