"""Robust per-case central values after 10 server ticks for input and block sync."""

import csv, statistics as st
from pathlib import Path
import sys


base = Path(__file__).parent
prefix = "final-" if "--final" in sys.argv else ""


def collect(ver):
    rows = [
        s.split()
        for s in (base / f"logs/{prefix if ver==6 else ''}r6.point{ver}.log")
        .read_text()
        .splitlines()
    ]
    moves = {int(r[2]): r for r in rows if r[:2] == ["R6", "MOVE"]}
    out = {}
    for index in range(22):
        batch = [
            r
            for r in rows
            if r[0] == "P6"
            and int(r[1]) == index
            and 10 <= (int(r[3]) - 1) - 25 * index < 25
        ]
        if not batch:
            print("missing", index, ver)
            continue
        ys = [float(r[8]) for r in batch]
        out[index] = [
            batch[0][2],
            st.median(float(r[6]) for r in batch),
            st.median(float(r[7]) for r in batch),
            len(batch),
            st.median(ys),
            min(ys),
            max(ys),
            sum(moves.get(int(r[4]), [""] * 14)[13] == "true" for r in batch),
            sum(moves.get(int(r[4]), [""] * 14)[12] == "true" for r in batch),
        ]
    return out


a, b = collect(5), collect(6)
with (base / (prefix + "points.csv")).open("w") as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow(
        "case scene depth immersion n5 median5 min5 max5 n6 median6 min6 max6 active6 jump6 rawRatio".split()
    )
    for i in sorted(a.keys() & b.keys()):
        x, y = a[i], b[i]
        ratio = (
            y[4] / x[4]
            if x[4] and abs(x[1] - y[1]) < 1e-6 and (i < 8 or i == 19)
            else ""
        )
        w.writerow([i, *y[:3], *x[3:7], *y[3:], ratio])
        print(
            i,
            y[0],
            len(y),
            *[round(z, 7) for z in [x[4], y[4], y[5], y[6]]],
            y[-1],
            ratio,
        )
