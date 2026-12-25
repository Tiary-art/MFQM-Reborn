package dev002;

import art.tiary.mfqm.physics.MotionRuntime;
import art.tiary.mfqm.registry.ModBlocks;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.*;

@GameTestHolder("mfqm")
@PrefixGameTestTemplate(false)
public class Trial {
  static class Probe extends Pig {
    int seq, order;
    String path;

    Probe(ServerLevel l, BlockPos p, String name) {
      super(EntityType.PIG, l);
      setPos(p.getX() + .5, p.getY() + .88, p.getZ() + .5);
      setDeltaMovement(.09, -.32, 0);
      path = name;
    }

    void log(String s) {
      System.out.println(
          "DEV002 server "
              + level().getGameTime()
              + " "
              + getUUID()
              + " "
              + seq
              + " "
              + path
              + " "
              + s
              + " "
              + position()
              + " "
              + getBoundingBox()
              + " "
              + getDeltaMovement());
    }

    public void setDeltaMovement(Vec3 v) {
      super.setDeltaMovement(v);
      if (path != null) log("write " + Thread.currentThread().getStackTrace()[2]);
    }

    protected void onInsideBlock(BlockState s) {
      super.onInsideBlock(s);
      log("inside " + order++ + " " + s);
    }

    public void move(MoverType t, Vec3 d) {
      seq++;
      order = 0;
      log("start " + d);
      super.move(t, d);
      log("end");
      var b = getBoundingBox().deflate(.001);
      BlockPos.betweenClosedStream(b)
          .filter(p -> !level().isEmptyBlock(p))
          .forEach(p -> log("cell " + p + " " + level().getBlockState(p)));
    }
  }

  @GameTest(template = "empty3x3")
  public static void isolated(GameTestHelper h) {
    var l = h.getLevel();
    var p = h.absolutePos(new BlockPos(1, 1, 1)).above(10);
    var ids = Arrays.asList(System.getenv().getOrDefault("DEV002_MATERIALS", "").split(","));
    if (!"reference".equals(System.getenv("DEV002_STRATEGY"))) {
      h.succeed();
      return;
    }
    if (!Reference.IDS.containsAll(ids)) throw new IllegalArgumentException("materials");
    var cells = List.of(p, p.east(), p.above(), p.south());
    if (!cells.stream().allMatch(l::isEmptyBlock)) throw new IllegalStateException("occupied");
    try {
      for (String id : ids) {
        var state = ModBlocks.LEGACY.get(id).get().defaultBlockState();
        l.setBlock(p, state, 2);
        if (!l.getBlockState(p).equals(state)) throw new IllegalStateException(id);
        for (String path : List.of("production", "reference")) {
          var a = new Probe(l, p, id + "/" + path);
          a.log("input " + state);
          if (path.equals("production")) MotionRuntime.prepare(a, false);
          else {
            var r = Reference.pig(id, 0, .12, .09, -.32).orElseThrow();
            a.setDeltaMovement(r.x(), r.y(), 0);
            if (r.correction() != 0) a.setPos(a.getX() + r.correction(), a.getY(), a.getZ());
          }
          a.log("output");
          a.move(MoverType.SELF, a.getDeltaMovement());
          a.move(MoverType.SELF, new Vec3(.01, 0, 0));
        }
      }
      if (ids.size() == 5) {
        for (int i = 0; i < 4; i++)
          l.setBlock(cells.get(i), ModBlocks.LEGACY.get(ids.get(i)).get().defaultBlockState(), 2);
        var b = new Probe(l, p, "boundary");
        b.move(MoverType.SELF, new Vec3(.5, 0, .5));
        b.move(MoverType.SELF, new Vec3(-3, 0, 0));
        b.move(MoverType.SELF, new Vec3(6, 0, 0));
      }
    } finally {
      for (var c : cells) l.removeBlock(c, false);
    }
    System.out.println("DEV002 complete " + ids);
    h.succeed();
  }
}
