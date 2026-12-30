"""Extract natural-time observations. Do not count repeated positive ticks as new rolls."""
from pathlib import Path
import gzip,csv
root=Path('dev-010-r1/logs')
with (root/'transitions.csv').open('w',newline='') as out:
    w=csv.writer(out,lineterminator='\n')
    w.writerow(['edition','sample','tick','origin','below','twoBelow'])
    for name,path in [('original','original-samples.txt.gz'),('public','client101v.log.gz'),('private','client101p.log.gz')]:
        rows=[{} for _ in range(16)]
        with gzip.open(root/path,'rt',errors='replace') as f:
            for line in f:
                line=line.removeprefix('DEV10 ')
                if not line.startswith('SAMPLE '):continue
                _,i,t,*states=line.split()
                rows[int(i)][int(t)]=states
        for i,row in enumerate(rows):
            assert set(range(881))<=row.keys()
            for t in range(881):
                if row.get(t-1)!=row[t]:w.writerow([name,i,t,*row[t]])
