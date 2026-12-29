"""Audit server events captured by measure.py without making new random calls."""
import gzip,re,collections
from pathlib import Path
root=Path(__file__).parent/'logs'
for version in ['R2','R3']:
    by_source=collections.Counter()
    actual=collections.Counter()
    scheduled={}
    delays=collections.Counter()
    writes=collections.Counter()
    with gzip.open(root/(version+'.txt.gz'),'rt') as logs:
        for line in logs:
            if not line.startswith(('Rupture','MireContact')):continue
            tick=int(re.search('tick=(\\d+)',line)[1])
            coords=re.findall(r'Pos\{([^}]+)\}',line)
            if line.startswith('MireContact'):
                key=tick,line.split('entity=')[1].split()[0],coords[0]
                by_source[key]+=1
                if 'active=true' in line and 'process=false' not in line:actual[key]+=1
            elif line.startswith('RupturePlan'):
                src,target=coords
                delay=int(line.split('delay=')[1])
                step=line.split('step=')[1].split()[0]
                draw=int(line.split('draw=')[1].split()[0])
                assert step==('FINISH' if draw==-1 else 'COOLDOWN' if draw<30 else 'BREAK' if draw<80 else 'FINISH')
                assert delay==(20 if draw==-1 or step=='BREAK' else 40)
                if target in scheduled:assert scheduled[target][0]<=tick
                scheduled[target]=tick+delay,src,step
                delays[step]+=1
            elif 'changed=true' in line:
                src,target=coords
                due,origin,step=scheduled.pop(target)
                assert src==origin and due<=tick and step!='COOLDOWN'
                writes[tick-due]+=1
                if step=='BREAK':
                    assert 'after=Block{mfqm:morass}[variant=9]' in line
                    scheduled[target]=tick+20,origin,'FINISH'
                else:assert 'after=Block{mfqm:mire}' in line
    print(version,'max callbacks and processed rolls per tick/entity/cell',max(by_source.values()),max(actual.values()))
    print('outcomes',dict(delays),'successful writes by ticks past due',dict(writes))
    if version=='R3':assert max(actual.values())==1 and delays and writes
