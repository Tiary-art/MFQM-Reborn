"""Pair actual adjacent client positions at the same depth after fixture release."""

from pathlib import Path
import csv

root = Path(__file__).parent


def samples(ver):
    rows = [
        l.split() for l in (root / f"logs/r6.wall{ver}.log").read_text().splitlines()
    ]
    client = [r for r in rows if r[:2] == ["W6", "C"]]
    moves = {int(r[2]): r for r in rows if r[:2] == ["R6", "MOVE"]}
    if ver == 6:
        assert len(moves) == sum(r[:2] == ["R6", "MOVE"] for r in rows)
    jumping = {
        int(r[3]) for r in rows if r[:3] == ["D4", "MOVE", "C"] and r[5] == "R2_SWIM"
    }
    data = {}
    for a, b in zip(client, client[1:]):
        if a[3] != b[3] or int(a[4]) + 1 != int(b[4]) or int(b[2]) % 36 < 16:
            continue
        k = b[3]
        if not k.startswith(("sink", "swim", "deep")):
            continue
        key = (k, round(float(a[8]), 6))
        y = float(b[6]) - float(a[6])
        if abs(y) < 1e-8:
            continue
        if ver == 6:
            r = moves.get(int(b[4]))
            if (
                not r
                or r[10:12] != ["true", "true"]
                or abs(float(r[4]) - float(a[8])) > 1e-7
                or abs(float(r[14]) - y) > 1e-7
            ):
                continue
        if k.startswith("swim") and y <= 0:
            continue
        data.setdefault(
            key, (a[4], y, r[12] == "true" if ver == 6 else int(b[4]) in jumping)
        )
    return data


a, b = samples(5), samples(6)
with open(root / "matched.csv", "w") as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow(
        "scene depth R5start R6start R5dy R6dy rawRatio R5jump R6jump inputMatch".split()
    )
    for k in a:
        if k not in b:
            continue
        x, y = a[k], b[k]
        result = [*k, x[0], y[0], x[1], y[1], y[1] / x[1], x[2], y[2], x[2] == y[2]]
        print(*result)
        w.writerow(result)
