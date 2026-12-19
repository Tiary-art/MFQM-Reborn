"""Compare equal experiment schedules. Do not assume a seed fixes mob AI or every RNG stream."""
import argparse
import csv
import json
from pathlib import Path

def sample(run):
    with (run/"ticks.csv").open(encoding="utf-8") as f:
        rows=list(csv.DictReader(f))
    result={(r["material"],int(r["tick"])):r for r in rows}
    if len(result)!=320 or len(result)!=len(rows):raise ValueError("Incomplete schedule in "+str(run))
    return result

def compare(left,right):
    a,b=sample(left),sample(right)
    if set(a)!=set(b):raise ValueError("Schedules differ")
    with (left/"shapes.csv").open() as f, (right/"shapes.csv").open() as g:
        def shapes(r):
            return {(v["material"],v["method"]):(v["declaring_class"],v["aabb"]) for v in csv.DictReader(r)}
        la,lb=shapes(f),shapes(g)
    output={}
    for material in sorted({k[0] for k in a}):
        states=positions=0; first=None
        for tick in range(1,65):
            l=a[material,tick];r=b[material,tick]
            if (l["block"],l["meta"])!=(r["block"],r["meta"]):states+=1
            if any(abs(float(l[k])-float(r[k]))>1e-9 for k in ("x","y","z","vx","vy","vz")):
                positions+=1;first=first or tick
        output[material]={"different_block_ticks":states,"different_motion_ticks":positions,"first_motion_difference":first}
    return {"left":left.name,"right":right.name,"same_initial_shapes":la==lb,"samples_per_material":64,"materials":output}
if __name__=="__main__":
    p=argparse.ArgumentParser();p.add_argument("left",type=Path);p.add_argument("right",type=Path);a=p.parse_args()
    print(json.dumps(compare(a.left,a.right),indent=2))
