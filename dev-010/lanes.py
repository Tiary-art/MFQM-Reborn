"""Run from repo root after extracting DEV10 LANE lines from the two probes."""
import csv, gzip
from pathlib import Path
logs=Path("dev-010/logs")
names="dry_quicksand jungle_quicksand bog liquid_mire stable_liquid_mire".split()
with (logs/"results.csv").open("w",newline="") as out:
    w=csv.writer(out,lineterminator="\n")
    w.writerow("edition material step firstSpread furthest beforeRemoval emptyAfterRemoval".split())
    for game in ["original","public","private"]:
        rows=[{} for _ in range(10)]
        with gzip.open(logs/(game+"-lanes.txt.gz"),"rt") as f:
            for line in f:
                _,k,t,*cells=line.split()
                rows[int(k)][int(t)]=cells
        for i,row in enumerate(rows):
            assert set(range(441))<=row.keys()
            w.writerow([game,names[i%5],i//5,next((t for t in range(160) if len(row[t])>1),"-"),
                        max(int(c.split(",")[0]) for t in range(160) for c in row[t]),
                        " ".join(row[159]),next((t-160 for t in range(160,441) if not row[t]),"-")])
