"""Read only bounded trial records from client logs. No identity or launch arguments."""
from pathlib import Path
import csv,re,sys,gzip
dest=Path(__file__).parent/'logs'
header=['build','scenario','first9','firstM','hold9','tps','zTravel','mireCallbacks','splash','active','processed','peakPerSourceTick','maxSources','maxConsecutiveSplash','plans','writes']
for tick in [20,40,100]:
    header.extend([key+str(tick) for key in ('center9','near9','centerM','nearM')])
with (dest/'results.csv').open('w') as output:
    file=csv.writer(output,lineterminator='\n')
    file.writerow(header)
    for path in map(Path,sys.argv[1:]):
        build='original' if 'old' in path.stem else dict(o='original',a='R2',r='R3',p='P6')[path.stem[-1]]
        lines=[]
        phases=[[] for _ in range(6)]
        for raw in path.read_text(errors='replace').splitlines():
            m=re.search(r'(SERVER93\||CLIENT93\||MireContact tick=|GrassContact tick=|RupturePlan tick=|RuptureWrite tick=).*',raw)
            if not m:continue
            line=m[0]
            lines.append(line)
            if line.startswith('SERVER93|'):
                v=line.split('|')
                phases[int(v[1])].append((int(v[2]),int(v[3]),int(v[4]),float(v[6]),v[8][:9]))
        (dest/(build+'.txt.gz')).write_bytes(gzip.compress(('\n'.join(lines)+'\n').encode(),mtime=0))
        for name,rows in zip(('idle','walk','jumpKey','fall','mireWalk','pre9'),phases):
            if len(rows)!=106:continue
            base=rows[0][1]
            events=[s for s in lines if 'tick=' in s and base<=int(s.split('tick=')[1].split()[0])<=rows[-1][1]]
            mire=[s for s in events if s.startswith('MireContact')]
            splash={int(s.split('tick=')[1].split()[0]) for s in mire if 'splash=true' in s}
            sources={}
            for s in mire:
                tick=s.split('tick=')[1].split()[0]
                key=s.split('source=')[1].split('}')[0]
                a=sources.setdefault(tick,{})
                a[key]=a.get(key,0)+1
            streak=best=0
            for t in range(base,rows[-1][1]+1):
                streak=streak+1 if t in splash else 0
                best=max(best,streak)
            first=lambda sym:next((clock-base for t,clock,_,_,row in rows if row[4]==sym),None)
            a,b=first('9'),first('M')
            values=[build,name,a,b,b-a if a!=None and b!=None and a<b else None,round((rows[-1][1]-base)*1e9/(rows[-1][2]-rows[0][2]),2),round(rows[-1][3]-rows[0][3],4)]
            values+=[len(mire),sum('splash=true' in s for s in mire),sum('active=true' in s for s in mire),
              sum('process=true' in s or 'active=true' in s and 'process=' not in s for s in mire),
              max([max(d.values()) for d in sources.values()] or [0]),max(map(len,sources.values()),default=0),best] if build in ('R2','R3') else [None]*7
            values+=[sum('RupturePlan' in s for s in events),sum('changed=true' in s for s in events)] if build=='R3' else [None]*2
            for t in (20,40,100):
                for symbol in '9M':
                    seen={k for r in rows[1:] if r[1]-base<=t for k,x in enumerate(r[4]) if x==symbol and rows[0][4][k]!=symbol}
                    values.extend([int(4 in seen),len(seen-{4})] if rows[-1][1]-base>=t else [None,None])
            file.writerow(values)
