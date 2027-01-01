package dev007r2;

public class ScopeTest {
  public static void main(String[] args) {
    Object a = new Object(), b = new Object();
    Meter.start(false);
    Meter.returned(a);
    Meter.position(a);
    Meter.uv(a);
    Meter.end(b);
    Meter.end(a);
    Meter.full(b);
    Meter.bulk(a);
    Meter.stop();
    Meter.full(a);
    assert Meter.pos == 1
        && Meter.uv == 1
        && Meter.end == 1
        && Meter.full == 0
        && Meter.bulk == 1
        && Meter.consumer == null;
    Meter.start(true);
    Meter.returned(a);
    Meter.position(a);
    assert Meter.returned == 0 && Meter.pos == 0;
    Meter.stop();
    System.out.println("PASS returned identity, foreign receiver, stop and YSM request stack gate");
  }
}
