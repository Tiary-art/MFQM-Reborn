"""Partial original callback operations, blocks per tick. No RNG synthesized."""

from math import floor, sin


def gate(v, threshold, divisor):
    return 0.0 if v > threshold else v / divisor


def clay(v, meta):
    return gate(v, -0.1, 1.5 if meta > 4 else 10.0)


def morass(meta):
    return (0, 0.05, 0.05, 0.05, 0.1, 0.1, 0.1)[meta] if 0 <= meta <= 6 else 0.15


def solid_honey(pos, y, living_nonplayer, ground):
    k = pos - y + 0.5
    rise = living_nonplayer and k < 1.485
    v = 0.08 + min((0.9 - k) / 100, 0.005) if rise else 0.0
    return v, ground or rise, not (ground or rise) and v <= 0


def soft_shallow(k, v, travel):
    # nonplayer, .9<=K<1.2, open top, no turn, no suction
    if not 0.9 <= k < 1.2:
        raise ValueError(k)
    m = int(min(5 + floor(max(0, (12.5 * (1.5 - k)) ** 1.75)), 175))
    delta = travel / (1 + m // 10) - travel
    drag = 1 + 2 * travel if travel > 0.001 else 1.0
    lift = (
        0.0735
        / max((drag * 2 - 1) * max(k - 0.5, 0.75) * 1.6, 1)
        / max(k / 1.25, 1) ** 2
    )
    return delta, gate(v, -0.1, 2) + lift


def wave(
    k, previous_k, v, drag, time, acid, u, w, in_water=False, jump=False, extra=False
):
    # Exposed top, living, no immunity. Supply the two nextFloat draws and the
    # resolved extra impulse predicate. Does not model the random stream.
    splash = v < -0.05 and previous_k > 1.25
    out = min(v / 1.25, -0.05) if splash else 0.0
    a = sin(time / (4 - u * 0.05)) * (0.75 if acid else 1.0)
    h = max(1.3 * sin(time / (5 - w * 0.01)), 0) + (0.25 if acid else 0.5)
    if not splash:
        if in_water:
            out += 0.025 / (1 + (drag - 1) * 50)
        if in_water and jump:
            out -= 0.05 * h + 0.0065
        else:
            if k >= 1.3:
                out -= 0.025
            elif time % max(floor(8 * (k - 0.35) / 0.65), 1):
                out -= 0.0065
            out -= 0.0075 * a
    if v + (drag - 1) * 5 > 0.075 and extra:
        out -= 0.035
    return out


def morass_entry(meta, vx, vy, floating=False):
    scale = 1 + meta // 3
    x = vx * 0.5 / (1 if floating else scale)
    y = 0 if vy > -0.1 else (vy / 1.25 if vy < -0.1 else vy) / 1.01
    return x, y


def morass_nonliving(meta, k, x, v):
    if meta > 6:
        return x, v, k < 1.25
    return x * 0.5880000114440918, 0.1 if k < 1.4 else 0.03999999910593033, False
