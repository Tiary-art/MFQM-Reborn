"""Render measured sections (not screenshots) from archived Scout output."""
from pathlib import Path
import re,gzip
root=Path(__file__).parent
colors={'G':'#99908e','0':'#b88a54','1':'#eac16f','#':'#55616a','.':'#657f62',' ':'#eef6fa'}
for name,seed,origin in [('c',42,'−27616, 78, 16248'),('d',2027,'−22839, 78, −16316')]:
    log=gzip.open(root/f'logs/{name}.log.gz','rt').read()
    stages=log.split('SCAN14 stage=')[1:]
    assert len(stages)==2
    rows=[re.findall(r'^SCAN14 section(\d) (-?\d+) \|(.{49})\|',s,re.M) for s in stages]
    assert len(rows[1])==94
    print(seed,'changed',sum(a!=b for a,b in zip(*rows)))
    if name=='d':
        reload=gzip.open(root/'logs/reload.log.gz','rt').read().split('SCAN14 stage=')[-1]
        measured=re.findall(r'^SCAN14 section(\d) (-?\d+) \|(.{49})\|',reload,re.M)
        assert measured==rows[0]
        rows[1]=measured
    with open(root/f'{seed}.svg','w') as f:
        print('<svg xmlns="http://www.w3.org/2000/svg" width="1100" height="630" viewBox="0 0 1100 630"><rect width="100%" height="100%" fill="#fff"/><g font-family="sans-serif" fill="#29313a">',file=f)
        print(f'<text x="30" y="35" font-size="21">Seed {seed} · {origin} · t+140</text>',file=f)
        for i,t in enumerate(['Gravel','Soft 0','Silt 1','Stone','Other','Air']):
            print(f'<rect x="{30+160*i}" y="54" width="16" height="16" fill="{list(colors.values())[i]}"/><text x="{54+160*i}" y="68">{t}</text>',file=f)
        for axis,y,row in rows[1]:
            left=47+int(axis)*540
            top=122+(6-int(y))*10
            if y=='6':print(f'<text x="{left}" y="110">−{"XZ"[int(axis)]} 24 … +24</text>',file=f)
            if int(y)%5==0:print(f'<text x="{left-28}" y="{top+9}" font-size="12">{78+int(y)}</text>',file=f)
            for run in re.finditer(r'(.)\1*',row):
                i,v=run.start(),run[1]
                print(f'<rect x="{left+10*i}" y="{top}" width="{10*len(run[0])-.2}" height="9.8" fill="{colors[v]}"/>',file=f)
        print('</g></svg>',file=f)
