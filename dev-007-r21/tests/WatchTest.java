package dev007r21;

public class WatchTest {
  static Watch.Gate good =
      new Watch.Gate("WORLD", true, true, true, true, true, true, true, true, true, true, true);

  public static void main(String[] args) {
    Watch w = new Watch();
    var bad =
        new Watch.Gate(
            "WORLD", true, true, true, true, true, true, false, false, false, false, false);
    w.heartbeat(bad);
    w.heartbeat(bad);
    assert w.cause.equals("SCREEN+THIRD+CAMERA+VERSION+SWITCH");
    w.heartbeat(good);
    assert w.lastDuration == 2 && w.get("recovery") == 1 && w.get("tick.WORLD.CAMERA") == 2;
    assert w.status().equals("NO_CUTOUT_OR_SAFE_FALLBACK");
    assert !w.open(false, false);
    assert w.open(false, true);
    assert !w.open(true, true);
    w.enter("YSM");
    w.frame();
    assert w.get("UNPAIRED") == 1;
    assert !w.open(true, true) && w.get("interval") == 1;
    w.age += 20;
    assert w.open(true, true);
    w.frame();
    assert w.get("NO_SCOPE") == 1;
    w.age += 20;
    assert w.open(true, true);
    w.enter("YSM");
    w.finish("YSM", 0, 0);
    assert w.status().equals("NO_BUFFER");
    w.frame();
    w.age += 20;
    assert w.open(true, true);
    w.enter("YSM");
    w.finish("YSM", 1, 0);
    assert w.status().equals("NO_GEOMETRY");
    assert w.interval().contains("windows=4") && w.interval().equals("{}") && w.get("windows") == 4;
    assert w.get("YSM.post") == 2 && w.get("fallback") == 1 && w.get("duplicate") == 1;
    assert new Watch.Gate(
            "LOAD", false, false, true, false, null, false, false, true, null, true, true)
        .check(w, "tick")
        .contains("CAMERA?");
    System.out.println(
        "PASS gates, UNKNOWN, recovery, fallback, duplicate, interval, NO_SCOPE, unpaired,"
            + " NO_BUFFER, NO_GEOMETRY, cumulative after empty interval");
    var a = new Object();
    var b = new Object();
    Meter.start(false);
    Meter.returned(a);
    Meter.position(a, 1, 2, 3);
    Meter.uv(a, Float.NaN, 1);
    Meter.end(b);
    Meter.bulk(a);
    Meter.full(a, 0, 1, Float.POSITIVE_INFINITY, 0, 1);
    Meter.stop();
    Meter.end(a);
    assert Meter.finiteXYZ == 1
        && Meter.finiteUV == 1
        && Meter.bulk == 1
        && Meter.end == 0
        && Meter.full == 1;
    Meter.start(true);
    Meter.returned(a);
    assert Meter.returned == 0;
    Meter.stop();
    System.out.println(
        "PASS same consumer, YSM stack rejection, finite XYZ/UV, bulk and scope close");
  }
}
