"""Legacy window vs revised window. Keep real runs separate from projections."""
from pathlib import Path
from collections import Counter
import gzip, re, csv
root=Path(__file__).parent
with open(root/'runs.csv','w') as out:
    w=csv.writer(out,lineterminator='\n')
    w.writerow('seed,build,ownerX,ownerZ,D,drawX,drawZ,dx,dz,R,axisX,window0,placedX,placedZ,result'.split(','))
    for seed,owner,d in [(42,(-1726,1015),11),(2027,(-1428,-1020),12)]:
        cx,cz=owner
        name='c' if seed==42 else 'd'
        old=gzip.open(root.parent/'dev-014/logs'/f'{name}.log.gz','rt').read()
        for status,x,z,r,other in re.findall(r'PIT14 (placed|skip) (-?\d+) 78 (-?\d+) r=(\d+) (.*)',old):
            x,z=int(x),int(z)
            if abs(x-cx*16)>12:continue
            ok=status=='placed'
            w.writerow([seed,'59',cx,cz,d,x,z,x-cx*16,z-cz*16,r,'UNKNOWN',ok,x if ok else '',z if ok else '',status if ok else other])
        new=gzip.open(root/'logs'/f'{name}.log.gz','rt').read()
        group=new.split(f'PIT14 group owner={cx} {cz} D={d} shift=')[1].split('PIT14 placed')[0]
        dx,dz=map(int,group.splitlines()[0].split())
        for part in group.split('PIT14 draw ')[1:]:
            x,z,r,a,f0,f1=part.splitlines()[0].split()
            x,z=int(x),int(z)
            ok='PIT14 planned' in part
            w.writerow([seed,'R1',cx,cz,d,x,z,x-cx*16,z-cz*16,r[2:],a[3:],f0[5:],x+dx if ok else '',z+dz if ok else '',
                        'placed' if ok else 'bounds' if f1=='fit=false' else part.split('PIT14 skip ')[1].splitlines()[0].split()[-1]])
        print(seed, re.findall(r'PIT14 (?:connected|placed|raw BlockPos).*|SCAN14 count=.*',new))
        for stage in new.split('SCAN14 stage=')[1:]:
            for axis in '01':
                rows=re.findall('SCAN14 section'+axis+r' (-?\d+) \|(.{49})\|',stage)
                print(seed,stage.splitlines()[0],axis,Counter(''.join(v for y,v in rows)))
