package art.tiary.mfqm.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.registries.ForgeRegistries;

/** Only used in a disposable singleplayer copy with the explicit gallery JVM flag. */
final class R11WorldProbe {
    private record Sample(BlockState expected, BlockPos position) {}
    private static CompletableFuture<List<Sample>> gallery;

    static void prepare(Minecraft mc) {
        if (!Boolean.getBoolean("mfqm.r11Gallery") || gallery != null || mc.getSingleplayerServer() == null) return;
        var server = mc.getSingleplayerServer();
        var dimension = mc.level.dimension();
        var origin = mc.player.blockPosition().offset(-24, 1, 4);
        mc.player.setYRot(0);
        gallery = server.submit(() -> {
            var level = server.getLevel(dimension);
            // This opt-in copy is a still-life fixture. Random ticks can remove isolated flowing levels.
            level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_RANDOMTICKING).set(0, server);
            var samples = new ArrayList<Sample>();
            int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
            for (var entry : ForgeRegistries.BLOCKS.getEntries()) {
                if (!entry.getKey().location().getNamespace().equals("mfqm")) continue;
                for (var state : entry.getValue().getStateDefinition().getPossibleStates()) {
                    int i = samples.size();
                    var pos = origin.offset(3 * (i % 17), 0, 3 * (i / 17));
                    var support = entry.getKey().location().getPath().equals("custom_lily_pad") ? Blocks.WATER : Blocks.DIRT;
                    level.setBlock(pos.below(), support.defaultBlockState(), flags);
                    if (!state.getFluidState().isEmpty()) {
                        for (Direction d : Direction.Plane.HORIZONTAL)
                            level.setBlock(pos.relative(d), Blocks.BARRIER.defaultBlockState(), flags);
                    }
                    level.setBlock(pos, state, flags);
                    samples.add(new Sample(state, pos));
                }
            }
            // Freeze only scheduled ticks in the gallery so adjacent fluid examples remain independent.
            var box = BoundingBox.fromCorners(origin.offset(-1,-1,-1), origin.offset(50,1,3*(samples.size()/17)+1));
            level.getFluidTicks().clearArea(box);
            level.getBlockTicks().clearArea(box);
            return samples;
        });
    }

    static JsonArray inspect(Minecraft mc) {
        var report = new JsonArray();
        if (gallery == null || !gallery.isDone()) return report;
        for (var sample : gallery.join()) {
            var row = new JsonObject();
            var state = mc.level.getBlockState(sample.position());
            row.addProperty("expected", sample.expected().toString());
            row.addProperty("observed", state.toString());
            row.addProperty("position", sample.position().toShortString());
            row.addProperty("render_shape", state.getRenderShape().toString());
            if (!state.getFluidState().isEmpty()) {
                var visual = IClientFluidTypeExtensions.of(state.getFluidState().getType());
                row.addProperty("fluid_still", String.valueOf(visual.getStillTexture()));
                row.addProperty("fluid_flow", String.valueOf(visual.getFlowingTexture()));
            }
            var faces = new JsonArray();
            var model = mc.getBlockRenderer().getBlockModel(state);
            for (int i=-1; i<6; i++) {
                var side = i<0 ? null : Direction.from3DDataValue(i);
                for (var quad : model.getQuads(state,side,RandomSource.create(42)))
                    faces.add(quad.getDirection().getName()+"="+quad.getSprite().contents().name()+"@"+quad.getTintIndex());
            }
            row.add("quads", faces);
            report.add(row);
        }
        return report;
    }
}
