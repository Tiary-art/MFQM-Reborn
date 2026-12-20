"""Client tick displacements. Do not pair samples by asynchronous scene time."""

import csv, gzip, math, pathlib

root = pathlib.Path(__file__).parent


def rows(log):
    with gzip.open(log, "rt") as f:
        for line in f:
            r = line.split()
            if r:
                yield r


def report(log, w):
    name = log.name.split(".")[0]
    data = list(rows(log))
    samples = [r for r in data if r[:2] == ["W5", "C"]]
    controls = [r for r in data if r[:2] == ["E5", "C"]]
    assert not any(r[3] == "sinky_liquid" for r in data if r[0] == "E5")
    duplicates = len(controls) - len({r[2] for r in controls})
    if duplicates:
        print(name, "duplicate client rows", duplicates)
        assert name in ("A", "fixed")
    by_tick = {int(r[2]): r for r in controls}
    if not samples:
        return
    for material in dict.fromkeys(r[4] for r in samples):
        seq = [r for r in samples if r[4] == material]
        reset = next(
            (
                i
                for i, r in enumerate(seq)
                if abs(float(r[5]) - 16.5) < 0.01 and float(r[6]) == 151
            ),
            None,
        )
        seq = seq[reset:] if reset is not None else []
        moves = [
            (a, b)
            for a, b in zip(seq, seq[1:])
            if int(b[3]) == int(a[3]) + 1
            and a[17] == material
            and b[17] == material
            and float(a[13]) > 0
            and float(a[5]) >= 19.69
            and float(a[5]) < 45
        ]
        if not moves:
            w.writerow([name, material, "NO_PAIR"])
            continue

        def dist(a, b):
            return math.hypot(float(b[5]) - float(a[5]), float(b[18]) - float(a[18]))

        start, end = moves[0]
        active = [
            by_tick[int(b[3])]
            for a, b in moves
            if int(b[3]) in by_tick and by_tick[int(b[3])][5] == "true"
        ]
        cut = next(
            ((a, b) for a, b in moves if float(a[11]) < 0.05 <= float(b[11])), None
        )
        w.writerow(
            [
                name,
                material,
                len(moves),
                start[3],
                start[9],
                dist(start, end),
                float(end[6]) - float(start[6]),
                len(active),
                max([int(r[6]) for r in active], default=0),
                max([float(r[8]) for r in active], default=0),
                cut[1][3] if cut else "",
                float(cut[1][5]) - 20 if cut else "",
                float(cut[1][6]) - float(cut[0][6]) if cut else "",
                max(float(a[11]) for a, b in moves),
            ]
        )


with (root / "walk.csv").open("w") as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow(
        "run material pairs contactTick surface firstXZ firstY active maxAge maxWeight at5Tick zFromEdge5 dy5 maxDepth".split()
    )
    for log in sorted((root / "logs").glob("*.log.gz")):
        report(log, w)
