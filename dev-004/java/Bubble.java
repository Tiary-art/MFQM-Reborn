package dev004;

import java.util.random.RandomGenerator;

public record Bubble(float size, int lifetime, long birth) {
  public static Bubble surface(RandomGenerator r, float vol, long now) {
    return vol > .4f ? create(r, 2.5f - r.nextFloat() * 1.75f, now) : null;
  }

  public static Bubble body(RandomGenerator r, boolean random, long now) {
    var b = create(r, 1.25f - r.nextFloat() * .5f, now);
    return random ? new Bubble(b.size, b.lifetime, now + r.nextInt(20) * 100) : b;
  }

  public static Bubble delayed(RandomGenerator r, boolean stick, int index, long now) {
    var b = create(r, 1.25f - r.nextFloat(), now);
    return new Bubble(
        b.size, b.lifetime, now + index * (stick ? 200 : 100) + r.nextInt(stick ? 10 : 40) * 100);
  }

  private static Bubble create(RandomGenerator r, float size, long now) {
    return new Bubble(size, (int) Math.floor((1000 + r.nextInt(500)) * size), now);
  }

  public float growth(long now) {
    float t = Math.min(1f, Math.max(0f, (float) (now - birth) / lifetime));
    return 1f - (float) Math.pow(2, -4f * t);
  }

  public boolean expired(long now) {
    return now - birth > lifetime;
  }
}
