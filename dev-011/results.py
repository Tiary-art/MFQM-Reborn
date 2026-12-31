"""Rebuild player transitions and verify all individual gas rolls from archived runs."""
from pathlib import Path
import csv, gzip, re
root=Path(__file__).parent/'logs'
def read(name):
    with gzip.open(root/(name+'.log.gz'),'rt',errors='replace') as f:
        yield from f

def effects(line):
    return {key:(int(level or 1)-1,int(duration)) for key,level,duration in
            re.findall(r'effect.minecraft\.(\w+)(?: x (\d+))?, Duration: (\d+)',line)}

weak={'slowness','mining_fatigue','weakness'}
branches=[
    {'hunger':(0,200)}, {'nausea':(0,200)}, dict.fromkeys(weak,(0,200)),
    {'nausea':(0,200),'hunger':(1,600)}, {'poison':(0,200)},
    dict(dict.fromkeys(weak,(1,200)),hunger=(2,1200),nausea=(0,600)),
    {'poison':(0,200)},
    dict(dict.fromkeys(weak,(2,200)),poison=(0,600),hunger=(3,2400),blindness=(100,100),nausea=(0,1200)),
    {'wither':(0,200)}]
seen=set()
for line in read('gt11'):
    if not line.startswith('DEV11 rolls '):continue
    n,i=map(int,line.split()[2:4])
    seen.add((n,i))
    if i!=0:assert effects(line)==({} if i<0 else branches[i-1]),line
assert seen=={(n,i) for n in range(16) for i in range(-1,4+2*(n>=3)+2*(n>=4)+2*(n>=5))}
print(len(seen),'gas vectors; isolated effects and misses checked')
with (root/'player.csv').open('w',newline='') as out:
    w=csv.writer(out,lineterminator='\n')
    w.writerow('edition elapsed gameTime lower upper feetY hp air head effects'.split())
    for name in ['client11v','client11p']:
        last=None
        ticks=[]
        for line in read(name):
            if not line.startswith('DEV11 player '): continue
            t,clock,a,b,y,hp,air,head=line.strip().split(maxsplit=9)[2:]
            ticks.append(int(t))
            head=head.split(' [')[0]
            active=effects(line)
            state=(a,b,y,hp,head,tuple(sorted(active)))
            if state!=last or int(t) in (45,245,445,645,845,1045,1165,1205):
                w.writerow([name,t,clock,a,b,y,hp,air,head,active])
            last=state
        assert ticks[:1206]==list(range(1206)),name
