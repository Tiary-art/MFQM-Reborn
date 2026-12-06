package art.tiary.r2afixture;

import art.tiary.mfqm.client.coating.*;
import art.tiary.mfqm.coating.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.core.Direction;

final class P1Film {
  record Step(String name, String command, int key, boolean awaitPaint) {}

  static String label = "boot";
  private static final List<Step> steps = new ArrayList<>();
  private static int cursor, age, stable;
  private static java.util.concurrent.CompletableFuture<Void> reload;

  private static void add(String name, String mode, int key, boolean paint) {
    steps.add(new Step(name, "pixel_station " + mode + " " + key, key, paint));
  }

  private static CoatingPalette.Spec spec(String id) {
    return CoatingPalette.entries().stream()
        .filter(s -> s.id().getPath().equals(id))
        .findFirst()
        .orElseThrow();
  }

  private static void build() {
    steps.add(new Step("initial", "pixel_scene clean", 0, false));
    if (Boolean.getBoolean("mfqm.pixel.migration")) {
      add("migrated_plus_quicksand", "left", spec("quicksand").slot() * 16, true);
      add("migrated_saved", "out", 0, false);
      return;
    }
    add("clear_start", "rinse", 0, false);
    if (Boolean.getBoolean("mfqm.pixel.bothHands")) {
      add("right_mud", "right", 0, true);
      add("both_hands", "left", spec("quicksand").slot() * 16, true);
      add("hands_held", "out", 0, false);
      return;
    }
    for (var spec : CoatingPalette.entries()) {
      if (Boolean.getBoolean("mfqm.pixel.short")
          && !List.of("mud", "soft_quicksand", "mire", "bog", "quicksand", "wax")
              .contains(spec.id().getPath())) continue;
      for (int state : spec.fluid() ? new int[] {0, 2} : new int[] {0}) {
        int key = spec.slot() * 16 + state;
        String name = spec.id().getPath() + "_" + state;
        add(name, "right", key, true);
        add("wash_" + name, "rinse", 0, false);
      }
    }
    add("single_leg", "leg", 0, true);
    add("leg_and_hand", "left", spec("quicksand").slot() * 16, true);
    add("held", "out", 0, false);
    add("washed_hand", "leftwash", 0, false);
    add("repaint_hand", "left", spec("soft_quicksand").slot() * 16, true);
    add("final", "out", 0, false);
    steps.add(new Step("reloaded", "reload", 0, false));
    if (Boolean.getBoolean("mfqm.pixel.networkLifecycle")) {
      steps.add(new Step("dimension", "pixel_scene dimension", 0, false));
      steps.add(new Step("back", "pixel_scene back", 0, false));
      steps.add(new Step("respawn", "pixel_scene death", 0, false));
    }
  }

  static void tick(Minecraft mc) {
    if (steps.isEmpty()) {
      build();
      mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
      mc.options.hideGui = true;
    }
    if (cursor >= steps.size()) {
      mc.stop();
      return;
    }
    var step = steps.get(cursor);
    if (++age == 1) {
      label = step.name;
      stable = 0;
      if (step.command.equals("reload")) {
        if (Boolean.getBoolean("mfqm.pixel.packTest")) {
          var packs = mc.getResourcePackRepository();
          packs.reload();
          var ids = new ArrayList<>(packs.getSelectedIds());
          ids.add("file/coating-face-test.zip");
          packs.setSelected(ids);
          com.mojang.logging.LogUtils.getLogger()
              .info("P1_RESOURCE_PACK {}", packs.getSelectedIds());
        }
        reload = mc.reloadResourcePacks();
      } else mc.player.connection.sendCommand(step.command);
      return;
    }
    if (reload != null && !reload.isDone()) return;
    // Leave more than 20 ticks between operator commands, including consecutive rinses.
    if (age < 25) return;
    var mask = PixelSkin.mask(mc.player);
    long dirty = Arrays.stream(mask).filter(x -> x != 0).count();
    boolean ready =
        step.command.contains(" rinse ")
            ? dirty == 0
            : !step.awaitPaint
                || Arrays.stream(mask).anyMatch(v -> v != 0 && (v >>> 11) == step.key);
    if (!ready) stable = 0;
    else stable++;
    if (stable < 5 && age < 60) return;
    if (!step.command.contains(" rinse ")) {
      PixelFilm.dump(mc, label);
      var keys = new TreeMap<Integer, Integer>();
      for (int v : mask) if (v != 0) keys.merge(v >>> 11, 1, Integer::sum);
      com.mojang.logging.LogUtils.getLogger()
          .info("P1_FRAME {} ready={} keys={} ticks={}", label, ready, keys, age);
    } else com.mojang.logging.LogUtils.getLogger().info("P1_RINSE {} dirty={}", label, dirty);
    if (cursor == 0
        || (step.name.equals("reloaded") && Boolean.getBoolean("mfqm.pixel.packTest"))) {
      for (var spec : CoatingPalette.entries())
        for (int n = 0; n < spec.states(); n++)
          for (var face : Direction.values()) {
            int key = spec.slot() * 16 + n;
            var brush = MaterialBrush.resolve(key << 11 | 1 + face.ordinal() * 256, mc.player);
            com.mojang.logging.LogUtils.getLogger()
                .info(
                    "P1_SPRITE stage={} key={} face={} sprite={} tint={} rgba={}",
                    label,
                    key,
                    face,
                    brush.sprite().contents().name(),
                    Integer.toHexString(brush.tint()),
                    Integer.toHexString(brush.color(8, 8)));
          }
    }
    cursor++;
    age = 0;
  }
}
