import pair.SkinSource;

public class Sources {
  public static void main(String[] args) {
    String alex = "misc/1_alex", steve = "misc/2_steve";
    String a = "minecraft:textures/entity/player/slim/alex.png";
    String s = "minecraft:textures/entity/player/wide/steve.png";
    String live = "minecraft:skins/test";
    if (!SkinSource.accepts(alex, a, s)
        || !SkinSource.accepts(steve, s, a)
        || !SkinSource.accepts(alex, live, live)
        || !SkinSource.accepts(steve, live, live)
        || SkinSource.accepts(alex, s, s)
        || SkinSource.accepts(steve, a, a)
        || SkinSource.accepts(alex, live, s)
        || SkinSource.accepts("default", live, live)
        || SkinSource.accepts("custom/misc/1_alex", a, a)
        || SkinSource.accepts(alex, "other:skin", "other:skin")) throw new AssertionError();
    System.out.println("PASS 4 recognized player skins, 6 unrecognized overrides rejected");
  }
}
