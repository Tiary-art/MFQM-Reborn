"""Pair actual calls by thread and sequence. Do not treat fixture counter as a network timestamp."""

import ast, csv, re, collections, statistics
from pathlib import Path

base = Path(__file__).resolve().parent
logs = base / "logs"


def vectors(line):
    return [ast.literal_eval(v) for v in re.findall(r"\([-+0-9.eE, ]+\)", line)]


def delta(end, start):
    return tuple(b - a for b, a in zip(end, start))


def write(name, columns, data):
    with (base / (name + ".csv")).open("w") as f:
        out = csv.writer(f, lineterminator="\n")
        out.writerow(columns.split())
        out.writerows(data)


calls = {}
ticks = []
moves = []
before = {}
events = collections.Counter()
air = []
boat = []
pixels = []
hits = set()
mixed = 0
for s in (logs / "player.log").read_text().splitlines():
    if not s.startswith("D3 "):
        continue
    _, side, n, t, who, tag, *args = s.split()
    n = int(n)
    events[tag] += 1
    vs = vectors(s)
    if tag == "MOVE":
        calls[side, who, args[0]] = (
            n,
            t,
            *vs[:3],
            s.split("] ")[-1].split(" (")[0].strip(),
        )
    if tag == "END":
        k = side, who, args[0]
        if k not in calls:
            continue
        start, gt, raw, requested, pos, contacts = calls.pop(k)
        actual = delta(vs[0], pos)
        mats = set(re.findall(r"(\w+)@", contacts))
        if side == "C" and start < 625:
            hits.update(mats)
            if len(mats) > 1:
                mixed += 1
        moves.append(
            [
                side,
                who,
                args[0],
                start,
                gt,
                raw,
                requested,
                actual,
                delta(requested, actual),
                "|".join(sorted(mats)),
            ]
        )
    if tag in ("TICK", "INPUT"):
        air.append(int(args[0] if tag == "TICK" else args[5]))
        key = side, who
        if key in before:
            old, oldpos = before[key]
            ticks.append(
                [side, n, t, old, vs[0], delta(vs[0], oldpos), air[-1], args[-1]]
            )
        before[key] = n, vs[0]
    if tag == "BOAT":
        boat.append((n, float(args[0]), int(args[1]), vs[0][1]))
    if tag == "PIXELS":
        pixels.append(
            (
                n,
                int(args[1]),
                int(args[2]),
                *map(int, re.findall(r"(?:surface|nanos)=(\d+)", s)),
            )
        )
write(
    "moves",
    "side uuid seq scene world raw applied displacement residual materials",
    moves,
)
write(
    "ticks", "side scene world previousScene pos displacement air fallDistance", ticks
)
print(events)
print("unpaired", len(calls), "minAir", min(air), "multi client moves", mixed)
for j in range(5):
    cl = [r for r in moves if r[0] == "C" and r[3] // 125 == j and r[-1]]
    print(
        j,
        "contacts",
        len(cl),
        "min applied y",
        min(r[6][1] for r in cl),
        "clip count",
        sum(max(map(abs, r[8])) > 1e-6 for r in cl),
    )
    assert min(r[6][1] for r in cl) >= -0.18
print(
    "pixel counters",
    pixels[-1],
    "peak mask",
    max(x[1] for x in pixels),
    "water window",
    [(x[0], x[1]) for x in pixels if 610 <= x[0] <= 705],
)
print(
    "boat",
    len(boat),
    "ridden",
    sum(x[2] for x in boat),
    "yaw range",
    min(x[1] for x in boat),
    max(x[1] for x in boat),
)
print(
    "last 50 unoccupied pre-mount height range",
    min(x[3] for x in boat if 837 <= x[0] < 887),
    max(x[3] for x in boat if 837 <= x[0] < 887),
)
assert (
    len(hits) == 5
    and events["COMPLETE"]
    and events["POP"] == 5
    and any(x[2] for x in boat)
)
control = (logs / "control.log").read_text().splitlines()


def count(tag):
    return sum(line.startswith("D3 ") and line.split()[5] == tag for line in control)


assert count("RESET_ACK") == count("RESET") == 17
assert count("MOVE") == count("END") and count("COMPLETE")
assert not any("player.big_fall" in line for line in control)
print("Control pairs", count("MOVE"), "reset acknowledgments", count("RESET_ACK"))
for line in control:
    if "player.small_fall" in line:
        print("remaining landing", line)
assert not calls
