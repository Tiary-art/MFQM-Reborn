"""Offline R2 viewer for filtered logs. Never infer unsampled transitions."""

from pathlib import Path
from collections import Counter, defaultdict
import csv, statistics, sys, math

D = Path(__file__).resolve().parent
L = D / "logs"


def write(name, header, rows):
    with (D / (name + ".csv")).open("w", newline="") as f:
        out = csv.writer(f, lineterminator="\n")
        out.writerow(header.split())
        out.writerows(rows)


def capture(root):
    for lab, path in [
        ("matrix", "lanes"),
        ("same-pool", "matrix2"),
        ("public", "free-pubfinal"),
        ("private", "free-prifinal"),
    ]:
        with (L / (lab + ".log")).open("w") as f:
            for line in (root / (path + ".log")).read_text().splitlines():
                if (
                    line.startswith("R2 ")
                    or " R2_SWIM " in line
                    or line.startswith("R1 B ")
                ):
                    print(line.rstrip(), file=f)
                elif "[CHAT] " in line and any(
                    k in line
                    for k in ["bubbles=", "materials=[", "MFQM DEV", "swim=", "trace="]
                ):
                    print(line.split("[CHAT] ")[1], file=f)


def bubbles():
    rows = []
    for label in ["public", "private", "matrix"]:
        data = [
            l.split()
            for l in (L / (label + ".log")).read_text().splitlines()
            if l.startswith("R2 ")
        ]
        drawn = {r[2]: r for r in data if r[1] == "DRAW"}
        pops = {r[2]: r for r in data if r[1] == "POP"}
        cancelled = {r[2] for r in data if r[1] == "CANCEL"}
        created = [r for r in data if r[1] == "CREATE"]
        errors = []
        for r in created:
            i = r[2]
            u, v, top, angle, size = map(float, r[6:11])
            assert (
                0 <= u < 1 and 0 <= v < 1 and 0 <= angle < 360 and 0.75 <= size <= 2.5
            )
            assert 0 < int(r[12]) <= 64
            d = drawn.get(i)
            if d:
                errors.append(abs(float(d[4]) - float(d[3])))
            if i in pops:
                assert (
                    abs(int(pops[i][4].split("=")[1]) - 3 * size) < 1.00001
                    and "lava_pop" in pops[i]
                    and "slime_attack" in pops[i]
                )
            rows.append(
                [
                    label,
                    *r[2:],
                    10 * 0.03125 * 0.65 * 0.9375 * size,
                    *((d[3], d[4]) if d else ("", "")),
                    "pop" if i in pops else "cancel" if i in cancelled else "unknown",
                ]
            )
        print(
            label,
            len(created),
            "drawn",
            len(drawn),
            "popped",
            len(pops),
            "cancelled",
            len(cancelled),
            "peak",
            max([int(r[12]) for r in created], default=0),
            "max Y error",
            max(errors, default=None),
        )
        if created:
            print(
                "ranges",
                [
                    (
                        min(float(r[j]) for r in created),
                        max(float(r[j]) for r in created),
                    )
                    for j in range(6, 11)
                ],
                Counter(r[13] for r in created),
            )
    write(
        "bubbles",
        "run id x y z u v top angle size lifetime active state sprite limitDiameter drawSurface drawCenter result",
        rows,
    )


def steps():
    prev = {}
    rows = []
    groups = defaultdict(list)
    for line in (L / "matrix.log").read_text().splitlines():
        if not line.startswith("R2 T "):
            continue
        (
            _,
            _,
            side,
            t,
            tick,
            key,
            x,
            y,
            z,
            vy,
            depth,
            mat,
            sprint,
            swim,
            pose,
            collision,
            water,
        ) = line.split()
        t, tick = int(t), int(tick)
        if not 320 <= t < 2410:
            continue
        n, u = divmod(t - 320, 55)
        x, y, z, depth = map(float, (x, y, z, depth))
        last = prev.get(side)
        prev[side] = (tick, n, x, y, z, depth, key, mat)
        if last is None or last[0] + 1 != tick or last[1] != n:
            continue
        dy = y - last[3]
        h = math.hypot(x - last[2], z - last[4])
        rows.append(
            [
                side,
                n,
                t,
                u,
                tick,
                last[6],
                x,
                y,
                z,
                h,
                dy,
                vy,
                last[5],
                depth,
                mat,
                sprint,
                swim,
                pose,
                collision,
                water,
            ]
        )
        if side == "C" and 5 <= u <= 19 and last[6] == "jump" and last[7] == mat:
            groups[n].append((last[5], dy))
    write(
        "steps",
        "side case serverClock phase tick priorInput x y z horizontal dy vy priorDepth depth actual sprint swim pose clipped water",
        rows,
    )
    summary = []
    for n in range(38):
        g = groups[n]
        entry = [
            n,
            ("quicksand", "soft_quicksand", "mud", "bog", "morass", "water", "air")[
                n // 6
            ],
            (0.5, 0.75, 1, 1.25, 1.5, 2)[n % 6],
            len(g),
        ]
        if g:
            entry += [g[0][0], statistics.mean(d for _, d in g), max(d for _, d in g)]
        else:
            entry += ["", "", ""]
        summary.append(entry)
    write(
        "matrix",
        "case requested requestedDepth n firstSampleDepth meanDY maxDY",
        summary,
    )
    print("steps", len(rows))
    for side in ("C", "S"):
        for zone in ("medium", "water", "exit"):
            g = [
                r
                for r in rows
                if r[0] == side
                and 31 <= r[3] < 40
                and (
                    r[14] != "none"
                    if zone == "medium"
                    else r[19] == "true" if zone == "water" else r[1] >= 36
                )
            ]
            print(side, zone, len(g), Counter((r[15], r[16], r[17]) for r in g))


if __name__ == "__main__":
    if len(sys.argv) > 1:
        capture(Path(sys.argv[1]))
    bubbles()
    steps()
