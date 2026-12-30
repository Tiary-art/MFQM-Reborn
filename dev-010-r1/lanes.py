"""Run from repo root after extracting DEV10 LANE lines from the two probes."""
import csv, gzip
from pathlib import Path
logs=Path("dev-010-r1/logs")
names="honey liquid_chocolate slurry tar mucus sinking_slime acid sinky_liquid".split()
with (logs/"results.csv").open("w",newline="") as out:
    w=csv.writer(out,lineterminator="\n")
    w.writerow("edition material step firstSpread furthest beforeRemoval firstEmpty emptyAfterRemoval".split())
    for game in ["original","public","private"]:
        rows=[{} for _ in range(16)]
        with gzip.open(logs/(game+"-lanes.txt.gz"),"rt") as f:
            for line in f:
                _,k,t,*cells=line.split()
                rows[int(k)][int(t)]=cells
        for i,row in enumerate(rows):
            assert set(range(881))<=row.keys()
            w.writerow([game,names[i%8],i//8,next((t for t in range(400) if len(row[t])>1),"-"),
                        max(int(c.split(",")[0]) for t in range(400) for c in row[t]),
                        " ".join(row[399]),next((t for t in range(881) if not row[t]),"-"),next((t-400 for t in range(400,881) if not row[t]),"-")])
