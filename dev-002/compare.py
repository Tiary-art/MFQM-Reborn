"""Reconcile recorded GameTest velocity and displacement against untouched D measurements."""

import csv, re
from pathlib import Path

root = Path(__file__).resolve().parent
lines = (root / "logs/forge.log").read_text().splitlines()
assert any("DEV002 complete" in l for l in lines)


def read(material, path, seq, label):
    key = f" {seq} {material}/{path} {label} "
    (row,) = [l for l in lines if key in l]
    return [
        float(x)
        for x in re.findall(r"\(([-.0-9E]+), ([-.0-9E]+), ([-.0-9E]+)\)", row)[-2:][0]
    ], [float(x) for x in row.rsplit("(", 1)[1][:-1].split(", ")]


with (root / "difference.csv").open("w") as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow(
        "id path expectedX expectedY actualX actualY errorX errorY correctionX displacementX displacementY".split()
    )
    seen = set()
    for row in csv.DictReader(
        (root / "../research/ora-master-001-d/ledger/depth.csv").open()
    ):
        m = row["key"][5:].replace("SoftQ", "soft_q").lower()
        if m not in ["quicksand", "soft_quicksand", "mud", "bog", "morass"] or [
            float(row[k]) for k in ("actualMeta", "inset", "inputX", "inputY")
        ] != [0, 0.12, 0.09, -0.32]:
            continue
        assert m not in seen
        seen.add(m)
        for mode in ("production", "reference"):
            start, v = read(m, mode, 0, "input")
            assert v == [0.09, -0.32, 0.0]
            pos, out = read(m, mode, 0, "output")
            end, _ = read(m, mode, 1, "end")
            read(m, mode, 2, "end")
            x, y = float(row["vx"]), float(row["vy"])
            dx, dy = out[0] - x, out[1] - y
            correction = pos[0] - start[0]
            if mode == "reference":
                assert max(abs(dx), abs(dy), abs(correction - float(row["dx"]))) < 1e-12
            w.writerow(
                [
                    m,
                    mode,
                    x,
                    y,
                    *out[:2],
                    dx,
                    dy,
                    correction,
                    end[0] - start[0],
                    end[1] - start[1],
                ]
            )
    assert len(seen) == 5
print("PASS 5 paired GameTest probes, two moves each")
