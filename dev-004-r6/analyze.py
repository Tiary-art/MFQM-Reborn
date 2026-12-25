"""Client END to END displacement during released windows. Server tag can repeat or skip."""

from pathlib import Path
import sys

from collections import Counter
import csv, statistics as st

root = Path(__file__).parent
prefix = "final-" if "--final" in sys.argv else ""

with (root / (prefix + "movement.csv")).open("w") as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow(
        "build scene ticks y0 y1 z0 z1 meanDY minDY maxDY climbed serverY serverZ".split()
    )
    for ver in [5, 6]:
        lines = [
            r.split()
            for r in (root / f"logs/{prefix if ver==6 else ''}r6.wall{ver}.log")
            .read_text()
            .splitlines()
        ]
        moves = {int(r[2]): r for r in lines if r[:2] == ["R6", "MOVE"]}
        print(
            "R",
            ver,
            "moves",
            len(moves),
            "owned",
            Counter(r[10] for r in moves.values()),
        )
        c = [r for r in lines if r[:2] == ["W6", "C"]]
        server = [r for r in lines if r[:2] == ["W6", "S"]]
        print("client", len(c), "server", len(server))
        for scene in dict.fromkeys(r[3] for r in server):
            frames = [
                r
                for r in c
                if r[3] == scene and (int(r[2]) % 36 >= 20 or int(r[2]) >= 972)
            ]
            end = [r for r in server if r[3] == scene][-1]
            if len(frames) < 2:
                print("MISSING", scene)
                continue
            dy = [
                float(b[6]) - float(a[6])
                for a, b in zip(frames, frames[1:])
                if int(b[4]) == int(a[4]) + 1
            ]
            climbs = sum(
                moves[int(r[4])][13] == "true" for r in frames if int(r[4]) in moves
            )
            line = [
                ver,
                scene,
                len(dy),
                *[
                    round(float(r[j]), 7)
                    for j in [6, 7]
                    for r in [frames[0], frames[-1]]
                ],
                *[round(t, 8) for t in (st.mean(dy), min(dy), max(dy))],
                climbs,
                round(float(end[6]), 6),
                round(float(end[7]), 6),
            ]
            print(*line)
            w.writerow(line)
