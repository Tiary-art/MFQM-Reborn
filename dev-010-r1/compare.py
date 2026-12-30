"""Classify observable reactions separately from the parent flow recalculation."""
from pathlib import Path
import gzip,csv
logs=Path('dev-010-r1/logs')
def cases(file,prefix):
    rows={}
    with gzip.open(logs/file,'rt',errors='replace') as f:
        for line in f:
            if line.startswith(prefix):
                _,i,m,q,*fields=line.split()
                key=(int(i),int(m),int(q))
                assert key not in rows
                mid=fields.index('->')
                rows[key]=[' '.join(fields[:mid]),*fields[mid+1:]]
    return rows
def outcome(key,row):
    i,m,q=key
    _,a,b,down,up=row
    if i in (3,4,5):
        return 'obsidian' if 'Obsidian' in b or ':obsidian}' in b else 'stone' if q==9 and ('BlockStone' in b or ':stone}' in b) else 'none'
    if i==7 and q in (12,13,14):
        for name in ('Mire','Dirt','Quicksand'):
            if 'Block'+name in down or ':'+name.lower()+'}' in down:return name
        return down
    for name,modern in [('SolidHoney','solid_honey'),('Chocolate','chocolate'),('Mud','mud'),('Dirt','dirt')]:
        if 'Block'+name in a or ':'+modern+'}' in a:return modern
    if i==7 and ('BlockAir' in a or ':air}' in a):return 'spent'
    return 'none'
old=cases('original-cases.txt.gz','CASE ')
new=cases('gt101.log.gz','CASE101 ')
assert len(old)==len(new)==272
with (logs/'matrix.csv').open('w',newline='') as out:
    w=csv.writer(out,lineterminator='\n')
    w.writerow('family flow scenario oldBefore old oldNeighbor oldDown oldUp newBefore new newNeighbor newDown newUp oldOutcome newOutcome'.split())
    for k,r in sorted(old.items()):
        pair=[outcome(k,x) for x in (r,new[k])]
        if pair[0]!=pair[1]:print(k,pair)
        w.writerow([*k,*r,*new[k],*pair])
