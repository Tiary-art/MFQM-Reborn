package dev007r21;

import java.util.*;

final class Watch {
  final Map<String, Long> total = new TreeMap<>(), delta = new TreeMap<>();

  void add(String k, long n) {
    if (n != 0) {
      total.merge(k, n, Long::sum);
      delta.merge(k, n, Long::sum);
    }
  }

  void inc(String k) {
    add(k, 1);
  }

  long get(String k) {
    return total.getOrDefault(k, 0L);
  }

  int age, next, since, lastDuration;
  String lastFailure = "NONE", cause = "WAIT", lastResult = "NO_WINDOW";
  boolean armed, entered, used;

  record Gate(
      String scene,
      Boolean player,
      Boolean world,
      Boolean client,
      Boolean server,
      Boolean unpublished,
      Boolean local,
      Boolean clear,
      Boolean third,
      Boolean camera,
      boolean version,
      boolean enabled) {
    String check(Watch w, String source) {
      StringJoiner failures = new StringJoiner("+");
      Boolean[] flags = {
        player, world, client, server, unpublished, local, clear, third, camera, version, enabled
      };
      String[] names = {
        "PLAYER", "LEVEL", "CLIENT", "SERVER", "PRIVATE", "LOCAL", "SCREEN", "THIRD", "CAMERA",
        "VERSION", "SWITCH"
      };
      String prefix = source + "." + scene + ".";
      w.inc(prefix + "checks");
      for (int i = 0; i < names.length; i++) {
        if (Boolean.TRUE.equals(flags[i])) continue;
        String why = names[i] + (flags[i] == null ? "?" : "");
        w.inc(prefix + why);
        failures.add(why);
      }
      if (failures.length() == 0) w.inc(prefix + "pass");
      return failures.toString();
    }
  }

  void heartbeat(Gate g) {
    age++;
    String s = g.check(this, "tick");
    if (!s.equals(cause)) {
      if (!cause.isEmpty() && !cause.equals("WAIT")) {
        lastFailure = cause;
        lastDuration = age - since;
        if (s.isEmpty()) inc("recovery");
      }
      cause = s;
      since = age;
    }
  }

  void frame() {
    close();
    used = false;
  }

  boolean open(boolean primary, boolean safe) {
    if (used || armed) {
      inc("duplicate");
      return false;
    }
    if (!safe) {
      inc("unsafe");
      return false;
    }
    if (age < next) {
      inc("interval");
      return false;
    }
    armed = used = true;
    next = age + 20;
    inc("windows");
    inc(primary ? "primary" : "fallback");
    return true;
  }

  void enter(String route) {
    entered = true;
    inc(route + ".enter");
  }

  void finish(String route, int requests, int writes) {
    inc(route + ".post");
    lastResult = requests == 0 ? "NO_BUFFER" : writes == 0 ? "NO_GEOMETRY" : "CALLS";
    inc(route + "." + lastResult);
    armed = entered = false;
  }

  void close() {
    if (armed) {
      lastResult = entered ? "UNPAIRED" : "NO_SCOPE";
      inc(lastResult);
    }
    armed = entered = false;
  }

  String interval() {
    String s = delta.toString();
    delta.clear();
    return s;
  }

  String status() {
    if (!cause.isEmpty()) return "GATE_" + cause;
    if (get("windows") == 0) return get("cutout") == 0 ? "NO_CUTOUT_OR_SAFE_FALLBACK" : "NO_WINDOW";
    return lastResult;
  }
}
