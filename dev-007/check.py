"""Validate recorded integrated-client trials. Inspect pictures separately."""

from pathlib import Path
from statistics import median
import csv

d = Path("logs")
lines = (d / "final7.log").read_text().splitlines()
ids = [l.split()[-1] for l in lines if l.startswith("T7 spawn")]
assert len(set(ids)) == len(ids) == 2
for i, uid in enumerate(ids):
    r = [l.split() for l in lines if l.startswith("M7 " + uid + " ")]
    assert len(r) > 50
    ticks = [int(a[2]) for a in r]
    assert len(set(ticks)) == len(ticks)
    count = [int(a[5]) for a in r]
    washed = [int(a[6]) for a in r]
    assert max(washed) <= 48
    times = sorted(int(a[8]) / 1e6 for a in r)
    print(
        uid,
        len(r),
        "samples, max",
        max(count),
        "wash",
        sum(washed),
        "ms median/p95",
        median(times),
        times[int(len(times) * 0.95)],
    )
    if i == 1:
        assert max(count) == 0
        continue
    assert count[0] == count[-1] == 0 and max(count) > 0
    assert any(0 < int(a[5]) < max(count) and int(a[6]) > 0 for a in r)
    assert any(float(a[3]) >= 181 and int(a[5]) > 0 and not int(a[6]) for a in r)
    assert any(int(a[5]) > 0 and float(a[11]) > 0 for a in r)
    print(
        "max limb amount", max(float(a[11]) for a in r), "max washed/tick", max(washed)
    )
    print("drawn mismatches", sum(a[5] != a[7] for a in r))
with open("coverage.csv", "w") as out:
    w = csv.writer(out, lineterminator="\n")
    w.writerow(
        [
            "serverSceneTick",
            "targetClientTick",
            "stains",
            "washed",
            "drawn",
            "swing",
            "amount",
            "x",
        ]
    )
    last = None
    for line in lines:
        if line.startswith("M7 " + ids[0] + " "):
            last = line.split()
        if line.startswith("T7 shot") and last:
            w.writerow([line.split()[3]] + [last[j] for j in [2, 5, 6, 7, 10, 11, 12]])
