"""Separate end-to-end movement from the current native request. Do not remove outliers."""

from pathlib import Path
import csv, sys
prefix = "final-" if "--final" in sys.argv else ""

root = Path(__file__).parent
rows = [r.split() for r in (root / f"logs/{prefix}r6.wall6.log").read_text().splitlines()]
moves = {int(r[2]): r for r in rows if r[:2] == ["R6", "MOVE"]}
frames = [r for r in rows if r[:2] == ["W6", "C"]]
with (root / f"{prefix}boundary.csv").open("w") as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow(
        "case tick previousY nativeStartY nativeRequestY finalY wholeDY nativeDY climb".split()
    )
    for a, b in zip(frames, frames[1:]):
        tick = int(b[4])
        if (
            tick != int(a[4]) + 1
            or b[3] != a[3]
            or (int(b[2]) < 972 and int(b[2]) % 36 < 16)
        ):
            continue
        r = moves.get(tick)
        if not r or r[3] != "quicksand":
            continue
        start = 151 - float(r[4])
        end = float(b[6])
        before = float(a[6])
        if (
            abs(start - before) > 1e-6
            or abs(end - start - float(r[14])) > 1e-6
            or b[3] == "escape"
        ):
            w.writerow(
                [
                    a[3],
                    tick,
                    before,
                    start,
                    r[14],
                    end,
                    end - before,
                    end - start,
                    r[13],
                ]
            )
