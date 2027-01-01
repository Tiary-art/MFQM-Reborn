"""Client crossings measured from the last tick before first commanded input."""

import csv, json, statistics
from pathlib import Path
from collections import Counter

base = Path(__file__).parent
logs = base / "logs"
ids = ["quicksand", "bog", "dry_quicksand"]
out = []
for v in ["old", "reset", "modern4", "modern5", "shortold", "short4", "short5"]:
    short = v.startswith("short")
    length, delay, goal, cycle = (300, 60, 0.25, 2) if short else (180, 30, 1, 6)
    old = v in ("old", "reset", "shortold")
    if old:
        raw = json.loads((logs / (v + ".json")).read_text())
        origin = statistics.median(
            r[6] for r in raw if r[0] == "server" and 15 <= r[1] <= 25
        )
        print("origin Z", origin)
        rows = [
            (r[1] - 1, r[2], r[15], r[6] - origin, r[13], r[14])
            for r in raw
            if r[0] == "client"
        ]
        server = [(r[1] - 1, r[15], r[6] - origin) for r in raw if r[0] == "server"]
    else:
        lines = [l.split() for l in (logs / (v + ".log")).read_text().splitlines()]
        rows = [
            (int(r[2]), int(r[3]), int(r[4]), float(r[7]) - 18.5, float(r[6]), r[19])
            for r in lines
            if r[:2] == ["R5", "C"]
        ]
        server = [
            (int(r[2]), int(r[4]), float(r[7]) - 18.5)
            for r in lines
            if r[:2] == ["R5", "S"]
        ]
        print(v, Counter(r[1] for r in lines if r[0] in ("R3", "R5")))
        inputs = [r[2] for r in lines if r[:2] == ["R5", "INPUT"]]
        print("duplicate inputs", len(inputs) - len(set(inputs)))
    print(v, len(rows), len(server))
    assert len(server) >= length * cycle * 2 - 1
    for i in range(cycle * 2):
        n = i % cycle
        a = [r for r in rows if r[0] // length == i and r[0] % length >= delay]
        s = [r for r in server if r[0] // length == i and r[0] % length >= delay]
        target = (
            ["BlockQuicksand", "BlockBog", "BlockSand"][n // 2]
            if old
            else "mfqm:" + ids[n // 2]
        )
        start = a[0]
        hits = [r for r in a if r[3] >= goal]
        end = hits[0] if hits else a[-1]
        seen = set(r[5] for r in a if r[1] <= end[1])
        status = "CROSS" if hits else "TIMEOUT"
        if any(target not in block for block in seen):
            status = "MATERIAL"
        if abs(start[3]) > 0.01 or start[0] % length > delay + 4:
            status = "START"
        if short and abs(start[4] - 150) > 0.01:
            status = "HEIGHT"
        dt = end[1] - start[1]
        serverhit = next((r[0] - s[0][0] for r in s if r[2] >= goal), "")
        if abs(s[0][2]) > 0.01:
            serverhit = "OFFSET"
        out.append(
            [
                v,
                i // cycle + 1,
                ids[n // 2],
                1 + n % 2,
                status,
                dt,
                round((end[2] - start[2]) / 1e9, 3),
                round(end[3] - start[3], 6),
                round(start[4], 5),
                round(end[4] - start[4], 5),
                round((s[-1][0] - s[0][0]) * 1e9 / (s[-1][1] - s[0][1]), 2),
                serverhit,
                next((r[1] - start[1] for r in a if r[3] >= 0.1), ""),
                "|".join(sorted(seen)),
            ]
        )
        print(*out[-1])
with open(base / "crossings.csv", "w") as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow(
        "version run material layers status ticks seconds dz initialFeet dy serverTPS serverCrossTicks tenthTicks sampledBlock".split()
    )
    w.writerows(out)
for v in sorted(set(r[0] for r in out)):
    for id in ids:
        for h in [1, 2]:
            times = [
                r[5]
                for r in out
                if r[0] == v and r[2] == id and r[3] == h and r[4] == "CROSS"
            ]
            if times:
                print(
                    v, id, h, len(times), statistics.mean(times), min(times), max(times)
                )
