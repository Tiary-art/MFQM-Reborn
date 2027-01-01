"""Summarise real player trials without inventing unsampled ticks."""

import csv, gzip, math, pathlib, statistics
from collections import Counter

root = pathlib.Path(__file__).parent


def read(run):
    with gzip.open(root / "logs" / f"{run}.log.gz", "rt") as f:
        return [line.split() for line in f if line.strip()]


def trace(run):
    rows = read(run)
    moves = [r for r in rows if r[:2] == ["E5", "C"]]
    assert len(moves) == len(set(x[2] for x in moves))
    for r in moves:
        (
            _,
            _,
            tick,
            id,
            depth,
            entered,
            age,
            acc,
            w,
            step,
            x,
            z,
            xx,
            zz,
            y,
            retain,
            cells,
        ) = r
        assert id != "sinky_liquid"
        assert math.isclose(
            float(w),
            min(1, float(depth) / 0.05) ** 2 if entered == "true" else 1,
            abs_tol=1e-10,
        )
        if entered == "true" and float(w) == 0:
            assert float(x) == float(xx) and float(z) == float(zz)
    print(
        run,
        "client requests",
        len(moves),
        "transition",
        sum(r[5] == "true" for r in moves),
        "server records",
        sum(r[:2] == ["E5", "S"] for r in rows),
    )
    print(
        "bubble creations",
        Counter((r[13], r[3].split("#")[0]) for r in rows if r[:2] == ["R3", "CREATE"]),
    )
    return rows


def excluded(rows):
    assert not any(r[0] == "E5" and r[3] == "sinky_liquid" for r in rows)
    samples = [r for r in rows if r[:2] == ["W5", "C"] and r[4] == "sinky_liquid"]
    i = next(i for i, r in enumerate(samples) if float(r[5]) == 16.5)
    samples = samples[i:]
    i = next(i for i, r in enumerate(samples) if r[17] == "sinky_liquid")
    return samples[i:]


def compare(name):
    baseline = excluded(read("r6"))
    current = excluded(read(name))
    n = min(len(current), len(baseline))
    assert n > 20
    for j in [5, 6, 7, 8, 10, 13, 14]:
        err = [abs(float(x[j]) - float(y[j])) for x, y in zip(baseline, current)]
        print(
            "excluded",
            name,
            "column",
            j,
            "ticks",
            n,
            "maxAbs",
            max(err),
            "different",
            sum(v > 1e-8 for v in err),
        )


def point():
    rows = read("point")
    old = (root.parent / "dev-004-r6/logs/final-r6.point6.log").read_text().splitlines()
    table = []
    for i in range(22):

        def collect(log):
            return [
                float(r[8])
                for r in log
                if r[0] == "P6" and int(r[1]) == i and 10 <= int(r[3]) - 1 - 25 * i < 25
            ]

        a, b = collect([l.split() for l in old]), collect(rows)
        assert a and b
        table.append(
            [
                i,
                len(a),
                len(b),
                statistics.median(a),
                statistics.median(b),
                min(b),
                max(b),
            ]
        )
    with (root / "points.csv").open("w") as f:
        w = csv.writer(f, lineterminator="\n")
        w.writerow("index n6 n005 median6 median005 min005 max005".split())
        w.writerows(table)
    print(
        "point mismatches",
        [(x[0], x[3], x[4]) for x in table if abs(x[3] - x[4]) > 1e-8],
    )


for run in [
    "A4",
    "fixed3",
    "B",
    "C",
    "all",
    "final",
    "mix",
    "point",
    "lane",
    "wall",
    "eye",
]:
    if not (root / "logs" / f"{run}.log.gz").is_file():
        continue
    data = trace(run)
    if run in ("A4", "all", "final"):
        compare(run)
    if run == "point":
        point()
    if run == "eye":
        frames = [r for r in data if r[:2] == ["E4", "F"]]
        print(
            "frames" if frames else "FAIL_NO_FRAMES",
            Counter(r[16] for r in frames),
            "mismatch",
            sum(
                (r[19] != r[20]) != (r[10] == "true" and r[16] == "FIRST_PERSON")
                for r in frames
            ),
        )
    if run == "wall":
        for side in ["C", "S"]:
            seq = [r for r in data if r[:2] == ["W6", side] and r[3] == "escape"]
            print("escape", side, seq[-1][6:8])
    if run == "lane":
        for n in range(4):
            seq = [
                r
                for r in data
                if r[:2] == ["R5", "C"]
                and int(r[2]) // 300 == n
                and int(r[2]) % 300 >= 60
            ]
            print(
                "lane",
                n,
                seq[0][6:8],
                next(
                    (int(r[3]) - int(seq[0][3]) for r in seq if float(r[7]) >= 18.75),
                    "TIMEOUT",
                ),
            )


def baseline(key):
    return [
        row.split()
        for row in (root.parent / "dev-004-r6/logs" / f"final-{key}6.log")
        .read_text()
        .splitlines()
        if row
    ]


if (root / "logs/wall.log.gz").exists():

    def wall(rows):
        groups = {}
        for r in rows:
            if r[:2] != ["W6", "C"]:
                continue
            groups.setdefault(r[3], []).append(r)
        for name, g in groups.items():
            # Use R6 windows after the scripted reset. Keep corrections and outliers.
            steps = [
                float(b[6]) - float(a[6])
                for a, b in zip(g, g[1:])
                if int(b[4]) == 1 + int(a[4])
                and (int(a[2]) % 36 >= 20 or int(a[2]) >= 972)
            ]
            yield name, [
                len(steps),
                statistics.median(steps) if steps else "",
                min(steps, default=""),
                max(steps, default=""),
                g[-1][6],
                g[-1][7],
            ]

    old = dict(wall(baseline("r6.wall")))
    with (root / "wall.csv").open("w") as f:
        writer = csv.writer(f, lineterminator="\n")
        writer.writerow(
            "case n6 dy6 min6 max6 endY6 endZ6 n005 dy005 min005 max005 endY005 endZ005".split()
        )
        for case, values in wall(read("wall")):
            writer.writerow([case, *old[case], *values])
if (root / "logs/lane.log.gz").exists():
    for label, rows in [
        (
            "r6",
            [
                line.split()
                for line in (root.parent / "dev-004-r6/logs/short6.log")
                .read_text()
                .splitlines()
                if line
            ],
        ),
        ("dev005", read("lane")),
    ]:
        for i in range(4):
            seq = [
                r
                for r in rows
                if r[:2] == ["R5", "C"]
                and int(r[2]) // 300 == i
                and int(r[2]) % 300 >= 60
            ]
            print(
                label,
                "lane from scene tick >=60",
                i,
                next(
                    (int(r[3]) - int(seq[0][3]) for r in seq if float(r[7]) >= 18.75),
                    "TIMEOUT",
                ),
            )
if (root / "logs/mix.log.gz").exists():
    for target in ["quicksand", "bog"]:
        seq = [
            r
            for r in read("mix")
            if r[:2] == ["W5", "C"] and r[4] == target and float(r[13]) > 0
        ]
        print("mix", target, "contacts", Counter((r[17], r[21]) for r in seq))
        for a, b in zip(seq, seq[1:]):
            if a[17] != b[17]:
                print("boundary", a[3], a[17], b[17], b[5], b[11])

if (root / "logs/final.log.gz").exists():
    lines = read("final")
    by_clock = {int(r[3]): r for r in lines if r[:2] == ["W5", "C"]}
    actions = {int(r[2]): r for r in lines if r[:2] == ["E5", "C"]}
    with (root / "handoff.csv").open("w") as f:
        out = csv.writer(f, lineterminator="\n")
        out.writerow(
            "material offset entityTick depth dz dy active weight accel".split()
        )
        for r in csv.DictReader((root / "walk.csv").open()):
            if (
                r["run"] != "final"
                or not r["at5Tick"]
                or r["material"] == "sinky_liquid"
            ):
                continue
            for offset in range(-2, 4):
                tick = int(r["at5Tick"]) + offset
                a, b = by_clock.get(tick - 1), by_clock.get(tick)
                if not a or not b or a[17] != r["material"] or b[17] != a[17]:
                    continue
                state = actions.get(tick)
                out.writerow(
                    [
                        r["material"],
                        offset,
                        tick,
                        b[11],
                        float(b[5]) - float(a[5]),
                        float(b[6]) - float(a[6]),
                        *[state[i] if state else "" for i in [5, 8, 7]],
                    ]
                )
