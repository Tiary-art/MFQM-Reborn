"""Check measured local player movements. Retain input misses as excluded records."""
import csv
import math
from pathlib import Path

root = Path(__file__).parent
rows = list(csv.DictReader((root / "final-points.csv").open()))
assert [int(x["case"]) for x in rows] == list(range(22))
for i, row in enumerate(rows):
    actual = float(row["median6"])
    n = int(row["n6"])
    jumps = int(row["jump6"])
    active = int(row["active6"])
    assert n > 0
    if i in [0, 1, 19]:
        if jumps != n:
            print("Incomplete jump input", i, jumps, n)
            continue
        assert actual > 0 and abs(float(row["rawRatio"]) - .25) < 1e-7
    elif 2 <= i <= 7:
        assert actual < 0 and abs(float(row["rawRatio"]) - .5) < 1e-7
    elif 9 <= i <= 15:
        r = min(1, (.75 - float(row["immersion"])) / .50)
        assert active == n and math.isclose(actual, .00625 * r**2, abs_tol=1e-10)
    elif i in (8, 16, 17, 20, 21):
        assert not active and actual <= 0
    elif i == 18:
        assert active and 0 < actual <= .00625
    print(i, row["scene"], n, actual, active, jumps)
