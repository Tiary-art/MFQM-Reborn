package art.tiary.mfqm.coating;

import net.minecraft.nbt.CompoundTag;

public final class CoatingSave {
  static final String KEY = "mfqmPixelCoatingV2";

  /**
   * V1 is a rollback snapshot. Presence of V2, including a clean array, wins on every later read.
   */
  public static CompoundTag migrate(CompoundTag root) {
    if (root.contains(KEY, 10)) return root.getCompound(KEY);
    var tag = new CompoundTag();
    var old = root.getCompound("mfqmPixelCoatingV1");
    for (boolean slim : new boolean[] {false, true}) {
      String domain = slim ? "slim" : "classic";
      var data = old.getIntArray(domain).clone();
      if (data.length != MudContact.SIZE) continue;
      for (int i = 0; i < data.length; i++)
        if (data[i] < 0 || data[i] > 1536 || !MudContact.validUV(i, slim)) data[i] = 0;
      tag.putIntArray(domain, data);
    }
    root.put(KEY, tag);
    return tag;
  }

  private CoatingSave() {}
}
