"""Run from root. Only public binary and sanitized logs are required."""
from pathlib import Path
import gzip, hashlib, zipfile
root=Path('dev-009-r1')
jar=root/'mfqm-dev009r1-public.jar'
with zipfile.ZipFile(jar) as z:
    names=z.namelist()
    assert z.testzip() is None and len(set(names))==len(names)
    assert not any(n.endswith(('.png','.ogg','.java','.jar')) or n.startswith(('trial/','r2afixture/'))
                   or 'custom_lily_pad' in n or 'EcologyTests' in n or 'SurfaceTests.class' in n
                   for n in names)
    classes={n:z.read(n) for n in names if n.endswith('.class')}
    assert not any(b'dev009.originalSurface' in code for code in classes.values())
    for suffix in ['PixelPackets','PixelSkin']:
        assert any(n.endswith('/'+suffix+'.class') and b'sameCoating' in v for n,v in classes.items())
    assert b'MudBlock' in classes['dev004/Vertical.class']
    print(jar.name,hashlib.sha256(jar.read_bytes()).hexdigest(),len(classes),'classes')
    private=Path('local-original-assets/dev009r1/mfqm-dev009r1-private-local.jar')
    if private.exists():
        with zipfile.ZipFile(private) as local:
            assert classes=={k:local.read(k) for k in local.namelist() if k.endswith('.class')}
            print('private classes identical')
def rows(name):
    with gzip.open(root/'logs'/(name+'.log.gz'),'rt') as f:
        return f.read().splitlines()
def results(mode):
    lines=rows(mode)
    assert any('All 67 required tests passed' in s for s in lines)
    if mode!='absent':
        assert any('Picked up JAVA_TOOL_OPTIONS: -Ddev009.originalSurface='+mode in s for s in lines)
    # Wet peat starts at a random stage. Verify preservation rather than assuming the same roll.
    eco=[s for s in lines if s.startswith('ECO91|')]
    assert len(eco)==11
    row=next(s for s in eco if s.startswith('ECO91|7|')).split('|')
    assert row[2]==row[4] and 'stage=0' not in row[2]
    groups=[]
    for tag,count in [('GRASS009',9),('MUD009',108),('HARVEST91',20)]:
        group=[s.split('|') for s in lines if s.startswith(tag+'|')]
        assert len(group)==count,(mode,tag,len(group))
        if tag=='GRASS009':
            for a in group: del a[4] # Test server tick when fixture ran.
        groups+=group
    print(mode, '67 GameTests',len(groups),'controlled rows')
    return sorted(groups)
baseline=results('absent')
for mode in ['true','false']:
    assert baseline==results(mode)
for name in ['public-client','private-client','private-wall']:
    lines=rows(name)
    data=[list(map(float,line.split('|')[1:])) for line in lines if line.startswith('CLIENT91|')]
    for key in ['SERVER91','WEATHER91']:
        table=[line for line in lines if line.startswith(key+'|')]
        if key=='WEATHER91': print(table)
    print(name,'client samples',len(data),'maximum mud0',max(v[3] for v in data))
    moves=[s.split() for s in lines if s.startswith('R6 MOVE ') and ' mud ' in s]
    active=[v for v in moves if v[13]=='true' and v[12]=='false']
    print(name,'active climb without jump',len(active))
    if name=='public-client':
        assert active and any(t<235 and y>=220.7 and z>20.5 for t,y,z,_,_ in data)
    if name=='private-client':
        assert any(t<160 and mud>0 for t,y,z,mud,total in data)
        water=[v[4] for v in data if v[0]>=425]
        assert water[0]>0 and water[-1]==0 and all(0<=a-b<=48 for a,b in zip(water,water[1:]))
        print('isolated depth=0 maximum',max((row[3] for row in data if row[0]<160),default=0))
        print('water series',list(dict.fromkeys(int(row[4]) for row in data if row[0]>=425)))
    if name=='private-wall':
        assert active and any(380<=t<425 and y>=220.7 and z>20 for t,y,z,_,_ in data)
        assert any('WEATHER91|20|true|' in line and 'moisture=8' in line for line in lines)
        assert any('WEATHER91|315|false|' in line and 'moisture=6' in line for line in lines)
        assert data[-1][-1]==0
