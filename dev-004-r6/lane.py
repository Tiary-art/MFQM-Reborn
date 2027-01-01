from pathlib import Path
import sys

import csv, statistics

root = Path(__file__).parent
prefix = "final-" if "--final" in sys.argv else ""

prev = list(csv.DictReader((root.parent / "dev-004-r5/crossings.csv").open()))
for short in (False,) if prefix else (False, True):
    length, startAt, goal = (300, 60, 18.75) if short else (180, 30, 19.5)
    rows = [
        l.split()
        for l in (root / ("logs/short6.log" if short else f"logs/{prefix}r5.lane6.log"))
        .read_text()
        .splitlines()
    ]
    inputs = [r for r in rows if r[:2] == ["R5", "INPUT"]]
    assert len(inputs) == len(set(r[2] for r in inputs))
    assert all(
        r[3] == "quicksand" and abs(float(r[5]) * 0.2 - float(r[7])) < 1e-6
        for r in inputs
    )
    print("inputs", len(inputs), "forward", sum(float(r[5]) > 0 for r in inputs))
    clients = [r for r in rows if r[:2] == ["R5", "C"]]
    assert len([r for r in rows if r[:2] == ["R5", "S"]]) >= (1200 if short else 2160)
    with (root / ("short.csv" if short else prefix + "lane.csv")).open("w") as f:
        w = csv.writer(f, lineterminator="\n")
        w.writerow(
            "run material layers R5_status R5_ticks R5_dz R6_status R6_ticks R6_dz R6_feet R6_endY R6_seconds".split()
        )
        for i, r in enumerate(
            a for a in prev if a["version"] == ("short5" if short else "modern5")
        ):
            a = [
                q
                for q in clients
                if int(q[2]) // length == i and int(q[2]) % length >= startAt
            ]
            start = a[0]
            hit = next((q for q in a if float(q[7]) >= goal), None)
            end = hit or a[-1]
            status = "CROSS" if hit else "TIMEOUT"
            if (
                int(start[2]) % length > startAt + 4
                or abs(float(start[7]) - 18.5) > 0.01
            ):
                status = "START"
            if any(
                "mfqm:" + r["material"] not in q[19]
                for q in a
                if int(q[3]) <= int(end[3])
            ):
                status = "MATERIAL"
            if short and abs(float(start[6]) - 150) > 0.01:
                status = "HEIGHT"
            w.writerow(
                [r[k] for k in "run material layers status ticks dz".split()]
                + [
                    status,
                    int(end[3]) - int(start[3]),
                    round(float(end[7]) - float(start[7]), 6),
                    start[6],
                    end[6],
                    round((int(end[4]) - int(start[4])) / 1e9, 4),
                ]
            )
