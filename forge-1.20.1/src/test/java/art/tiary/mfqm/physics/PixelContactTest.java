package art.tiary.mfqm.physics;

import static org.junit.jupiter.api.Assertions.*;

import art.tiary.mfqm.coating.MudContact;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

class PixelContactTest {
  @Test
  void vanillaSurfaceNetsHaveNoPadding() {
    for (boolean slim : new boolean[] {false, true}) {
      int count = 0;
      for (int i = 0; i < 4096; i++) if (MudContact.validUV(i, slim)) count++;
      assertEquals(slim ? 3136 : 3264, count);
    }
    assertFalse(MudContact.validUV(-1, false));
    assertFalse(MudContact.validUV(4096, false));
    assertFalse(MudContact.validUV(0, false));
  }

  @Test
  void localHeightAndProjectionUseFlooredWorldCell() {
    var pos = new BlockPos(-2, -6, 1);
    var mud = new MudContact.Cell(MudContact.MUD, .75);
    assertEquals(1 + 256 + 8 * 16 + 8, mud.at(new Vec3(-1.5, -5.26, 1.5), pos));
    assertEquals(-1, mud.at(new Vec3(-1.5, -5.25, 1.5), pos));
    assertEquals(-1, mud.at(new Vec3(-1, -5.5, 1.5), pos));
    assertEquals(0, new MudContact.Cell(MudContact.WATER, .75).at(new Vec3(-1.5, -5.26, 1.5), pos));
  }
}
