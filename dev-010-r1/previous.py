"""Compare only fusion outcomes, not the random substrate roll or exact fluid levels."""
from pathlib import Path
import gzip,csv
logs=Path('dev-010-r1/logs')
def cases(file,prefix):
    with gzip.open((Path("dev-010/logs") if file.startswith("original") else logs)/file,'rt',errors='replace') as f:
        for line in f:
            if line.startswith(prefix):
                _,i,m,q,after,below=line.split()
                yield (int(i),int(m),int(q)),after,below
old=list(cases('original-cases.txt.gz','CASE '))
new=list(cases('gt101.log.gz','CASE10 '))
assert len(old)==len(new)==360
with (logs/'previous.csv').open('w',newline='') as out:
    w=csv.writer(out,lineterminator='\n')
    w.writerow('family flow scenario old oldDown new newDown fusion'.split())
    for (key,a,b),(k,c,d) in zip(old,new):
        assert key==k
        i,m,q=k
        status='see cells'
        if q<9:
            old_hit=a==('BlockQuicksand:0' if i==0 else 'BlockDirt:0')
            new_hit=c.startswith('Block{mfqm:quicksand}' if i==0 else 'Block{minecraft:dirt}')
            assert old_hit==new_hit,(key,a,c)
            status='matched hit' if old_hit else 'matched miss'
        w.writerow([*key,a,b,c,d,status])
