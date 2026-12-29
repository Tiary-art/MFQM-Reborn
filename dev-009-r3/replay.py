"""Conditional terrain replay only. Synthetic player callbacks, no motion solver."""
import csv, random, statistics
from pathlib import Path
from collections import defaultdict
out=Path(__file__).parent
ring=[(-1,-1),(0,-1),(1,-1),(1,0),(0,0),(-1,0),(-1,1),(0,1),(1,1)]
def run(mode,stage,action,n,seed):
    rng=random.Random(seed)
    start=rng.randrange(128)
    cells={(x,z):7 for x in range(-1,3) for z in range(-1,3)}
    cells[0,0]=stage
    jobs={}
    cracks={}
    pools={}
    wet=defaultdict(lambda:10)
    counts=[]
    def write(p,v):
        if v==9: cracks.setdefault(p,t)
        if v==10: pools.setdefault(p,t)
        cells[p]=v
        written.add(p)
    def schedule(p):
        if p in jobs:return False
        if cells[p]==9:
            jobs[p]=(t+20,10)
            return False
        roll=rng.randrange(100)
        jobs[p]=(t+20,9) if 30<=roll<80 else (t+40,10 if roll>=80 else None)
        return roll>=30
    for t in range(101):
        clock=start+t
        written=set()
        for p,(due,target) in list(jobs.items()):
            if due==t:
                del jobs[p]
                if target:
                    write(p,target)
                    if target==9:jobs[p]=(t+20,10)
        for x,z in [(0,0),(1,0),(0,1),(1,1)][:n]:
            p=x,z
            v=cells[p]
            mire=v==10
            if mode=='P6':
                if mire or not v or not schedule(p):continue
            else:
                if not v or p in jobs:continue
                dy=0.25 if action=='jump' and t%8==0 else 0
                vy=-.4 if action=='fall' and t==0 else -.03 if action=='sink' else 0
                walk=action=='walk'
                factor=1+min(2*wet[p],12) if mire else 1+v//3
                splash=vy<-.1/max(1,factor/2)
                if not (clock%128==0 or walk and clock%(16 if mire else 8)==0 or dy and clock%8==0 or splash):continue
                if mire:
                    m=wet[p]
                    if clock%32==0:
                        if m==15:wet[p]=13
                        elif rng.randrange(1+m//2)==0 or m<2 or not(dy or walk or splash):wet[p]+=1
                else:
                    # feet offset .6 for all callbacks, so K_t=1.1
                    if v<=6 and (v<=4 or rng.randrange(20-v)):continue
                    if mode=='R3':
                        if not schedule(p):continue
                    else:
                        if p in written:continue
                        if v==9:
                            write(p,10)
                            continue
                        write(p,9)
            for dx,dz in ring:
                q=x+dx,z+dz
                if mode=='P6' and (p==q or cells[q]>=9):continue
                if rng.randrange((4 if dx*dz else 2) if mire else (6 if dx*dz else 4)):continue
                if cells[q]==10:continue
                if mode in ('P6','R3'):
                    if q!=p:schedule(q)
                elif p==q and not mire:
                    cracks.pop(p,None)
                    write(p,10)
                elif q not in written:write(q,9 if cells[q]<9 else 10)
        if t in (20,40,100):
            counts.extend((int((0,0) in cracks),len(cracks)-int((0,0) in cracks),
                           int((0,0) in pools),len(pools)-int((0,0) in pools)))
    a=cracks.get((0,0))
    b=pools.get((0,0))
    return [a,b,b-a if a!=None and b!=None else None,int(stage<9 and b!=None and a==None),*counts]
def summary(xs):
    values=[x for x in xs if x!=None]
    return [len(xs)-len(values),*( [min(values),statistics.median(values),max(values)] if values else [None]*3)]
with (out/'replay.csv').open('w',newline='') as f:
    w=csv.writer(f,lineterminator='\n')
    w.writerow(['mode','stage10=Mire','input','sources','runs',*[k+'_'+m for k in ('crack','pool','hold') for m in ('missing','min','median','max')],'direct_count',*[k+str(t) for t in (20,40,100) for k in ('center9','near9','centerM','nearM')]])
    for mode in ('P6','R2','R3'):
        for stage in (0,1,5,7,9,10):
            for action in ('still','walk','jump','fall','sink'):
                for n in (1,2,4):
                    cols=list(zip(*(run(mode,stage,action,n,i) for i in range(30))))
                    w.writerow([mode,stage,action,n,30,*sum([summary(c) for c in cols[:3]],[]),sum(cols[3]),*[round(statistics.mean(c),3) for c in cols[4:]]])
