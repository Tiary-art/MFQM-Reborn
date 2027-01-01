package art.tiary.r2afixture;

import art.tiary.mfqm.coating.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.*;
import net.minecraftforge.registries.ForgeRegistries;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public class P1VolumeTests {
  @GameTest(template = "pool_test")
  public static void everyRegisteredState(GameTestHelper h) {
    var l = h.getLevel();
    var pos = h.absolutePos(new BlockPos(2, 4, 2));
    for (var entry : ForgeRegistries.BLOCKS.getEntries()) {
      var id = entry.getKey().location();
      if (!id.getNamespace().equals("mfqm")) continue;
      for (var state : entry.getValue().getStateDefinition().getPossibleStates()) {
        if (id.getPath().equals("solid_honey")) l.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 18);
        l.setBlock(pos, state, 2 | 16);
        // Exercise even the transient wet peat 0, after onPlace has initialized it.
        if (id.getPath().equals("wet_peat")) l.setBlock(pos, state, 18);
        var spec = CoatingPalette.forState(state);
        // Nonzero solid honey is a one-shot spread command, not a persistent surface.
        if (id.getPath().equals("solid_honey") && state != state.getBlock().defaultBlockState()) {
          h.assertTrue(spec == null && l.getBlockState(pos).is(art.tiary.mfqm.registry.ModBlocks.LEGACY.get("honey").get())
              && l.getFluidState(pos).isSource(), "transient honey converted " + state);
          continue;
        }
        var query = pos;
        if (id.getPath().equals("tangle_root_moss")) {
          l.setBlock(
              pos.below(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 18);
          query = pos.below();
          h.assertTrue(MudContact.cell(l, pos) == null, "moss anchor air");
          h.assertTrue(
              MudContact.cell(l, query).at(Vec3.atLowerCornerOf(query).add(.5, .1, .5), query) < 0,
              "moss lower bound");
        }
        var cell = MudContact.cell(l, query);
        h.assertTrue(state == l.getBlockState(pos), "world did not retain " + state);
        h.assertTrue((spec == null) == (cell == null), "eligibility " + state);
        if (cell != null) {
          int key = spec.key(state);
          // Moisture and peat age are not texture variants. Keep the original wire slots.
          var visual = state;
          if (id.getPath().equals("mire") || id.getPath().equals("wet_peat")) {
            var field = state.getBlock().getStateDefinition().getProperty(id.getPath().equals("mire") ? "moisture" : "stage");
            visual = state.setValue((net.minecraft.world.level.block.state.properties.IntegerProperty)field,0);
          }
          h.assertTrue(spec.state(key) == visual && spec.key(visual)==key, "state roundtrip " + state);
          var center = Vec3.atLowerCornerOf(query).add(.5, cell.height() / 2, .5);
          int code = cell.at(center, query);
          h.assertTrue(CoatingPalette.valid(code) && code >>> 11 == key, "sample " + state);
          h.assertTrue(
              cell.at(Vec3.atLowerCornerOf(query).add(.5, cell.height() + 1e-6, .5), query) == -1,
              "top boundary " + state);
          if (spec.fluid())
            h.assertTrue(
                cell.height() == state.getFluidState().getHeight(l, pos), "liquid height " + state);
        }
        com.mojang.logging.LogUtils.getLogger()
            .info(
                "P1_VOLUME {} key={} height={}",
                state,
                cell == null ? -1 : cell.stateKey(),
                cell == null ? 0 : cell.height());
      }
    }
    var remote = new BlockPos(24000000, 160, 24000000);
    h.assertTrue(
        !l.hasChunkAt(remote) && MudContact.cell(l, remote) == null && !l.hasChunkAt(remote),
        "unloaded chunk");
    h.succeed();
  }
}
