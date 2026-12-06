package art.tiary.mfqm.physics;

import static org.junit.jupiter.api.Assertions.*;

import art.tiary.mfqm.coating.*;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

class PaletteV2Test {
  @Test
  void migrationCopiesBothDomainsOnceAndPreservesBackup() {
    var root = new CompoundTag();
    var v1 = new CompoundTag();
    int[] old = new int[4096];
    old[8] = 1536;
    old[9] = 1580;
    old[0] = 1;
    v1.putIntArray("classic", old);
    v1.putIntArray("slim", old.clone());
    root.put("mfqmPixelCoatingV1", v1);
    var v2 = CoatingSave.migrate(root);
    assertEquals(1536, v2.getIntArray("slim")[8]);
    assertEquals(0, v2.getIntArray("classic")[0]);
    assertEquals(0, v2.getIntArray("classic")[9]);
    v2.getIntArray("classic")[8] = 0;
    assertEquals(0, CoatingSave.migrate(root).getIntArray("classic")[8]);
    assertEquals(1536, v1.getIntArray("classic")[8]);
  }

  @Test
  void legacyDepthEligibilityDoesNotChangeMudOrWater() {
    int qs =
        CoatingPalette.entries().stream()
                .filter(s -> s.id().getPath().equals("quicksand"))
                .findFirst()
                .orElseThrow()
                .slot()
            * 16;
    var pos = net.minecraft.core.BlockPos.ZERO;
    assertTrue(new MudContact.Cell(MudContact.MUD, 1, qs).permits(2.39, pos));
    assertFalse(new MudContact.Cell(MudContact.MUD, 1, qs).permits(2.4, pos));
    assertTrue(new MudContact.Cell(MudContact.MUD, 1, 0).permits(2.4, pos));
  }

  @Test
  void allSurfacesRemainDistinctInSignedWireWords() {
    for (var s : CoatingPalette.entries())
      for (int v = 0; v < s.states(); v++)
        for (int sample = 1; sample <= 1536; sample++) {
          int value = ((s.slot() * 16 + v) << 11) | sample;
          assertTrue(CoatingPalette.valid(value));
          int word = 4095 << 20 | value;
          assertEquals(4095, word >>> 20);
          assertEquals(value, word & 0xfffff);
        }
    assertFalse(CoatingPalette.valid(1537));
    assertFalse(CoatingPalette.valid(-1));
    assertEquals("mfqm:mud", CoatingPalette.spec(0).id().toString());
  }
}
