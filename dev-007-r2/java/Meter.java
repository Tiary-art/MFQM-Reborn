package dev007r2;

// No Minecraft or third-party class links in the hot-path observer.
public final class Meter {
  static final String PKG = "com.elfmcys.yesstevemodel.";
  static final String PLAYER = PKG + "o0ooO0o0ooo000OOO0o0oo0o";
  static final String DRAW = PKG + "ooOOo000OOO0ooO0oo0ooooO";
  static final String REQUEST = PKG + "oo0OOoOOOOO0Oo0O0oo0O0OO";
  static final boolean ENABLED =
      Boolean.getBoolean("dev007.ysm") && Boolean.getBoolean("dev007.ysmTrace");
  static Thread owner;
  static Object consumer;
  static boolean custom;
  static int returned, builder, pos, uv, end, full, bulk, draw, checked;

  static void start(boolean ysm) {
    stop();
    custom = ysm;
    returned = builder = pos = uv = end = full = bulk = draw = checked = 0;
    owner = Thread.currentThread();
  }

  static void stop() {
    owner = null;
    consumer = null;
  }

  static boolean path(String name) {
    try {
      return StackWalker.getInstance()
          .walk(s -> s.limit(64).anyMatch(f -> f.getClassName().equals(name)));
    } catch (RuntimeException ignored) {
      return false;
    }
  }

  public static void returned(Object o) {
    if (owner != Thread.currentThread() || o == null || (custom && !path(REQUEST))) return;
    returned++;
    consumer = o;
    if (o.getClass().getName().equals("com.mojang.blaze3d.vertex.BufferBuilder")) builder++;
  }

  static boolean hit(Object o) {
    if (o != consumer || owner != Thread.currentThread()) return false;
    if (custom && checked < 8) {
      checked++;
      if (path(DRAW)) draw++;
    }
    return true;
  }

  public static void position(Object o) {
    if (hit(o)) pos++;
  }

  public static void uv(Object o) {
    if (hit(o)) uv++;
  }

  public static void end(Object o) {
    if (hit(o)) end++;
  }

  public static void full(Object o) {
    if (hit(o)) full++;
  }

  public static void bulk(Object o) {
    if (hit(o)) bulk++;
  }
}
