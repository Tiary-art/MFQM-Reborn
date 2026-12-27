"""Run from repository root, after collecting redacted logs."""
from pathlib import Path
import csv,gzip,json,zipfile
root=Path('dev-009')
def rows(name,tag):
    with gzip.open(root/'logs'/(name+'.log.gz'),'rt') as f:
        return [line.rstrip().split('|') for line in f if line.startswith(tag+'|')]
def table(name,headers,data):
    with (root/name).open('w',newline='') as f:
        out=csv.writer(f,lineterminator='\n')
        out.writerow(headers.split())
        out.writerows(data)
with zipfile.ZipFile(root/'mfqm-dev009-public.jar') as z:
    names=set(z.namelist())
    assert len(names)==len(z.namelist()) and z.testzip() is None
    assert not any(n.endswith(('.png','.ogg','.jar','.java')) or 'custom_lily_pad' in n or 'SurfaceTests' in n or n.startswith(('trial/','r2afixture/')) for n in names)
    assert len(json.loads(z.read('data/mfqm/legacy_block_catalog.json')))==48
    assert len(json.loads(z.read('data/mfqm/creative_order.json')))==152
    tabs=z.read('data/mfqm/tabs006.csv')
    assert len(tabs.splitlines())==169 and b'custom_lily_pad' not in tabs
    with zipfile.ZipFile('dev-008/mfqm-dev008-public.jar') as old:
        keys=['move.js','pose7.js','META-INF/coremods.json']
        assert all(z.read(k)==old.read(k) for k in keys)
        print('coremods unchanged',z.read(keys[-1]))
        print('changed/added',sorted(n for n in names if n not in old.namelist() or z.read(n)!=old.read(n)))
        print('removed',sorted(set(old.namelist())-names))
    print(len(names),'public entries')
for phase in ('write','read1','read2','place','verify'):
    [row]=rows(phase,'MIG009')
    item='custom_lily_pad' if phase=='write' else 'lily_pad'
    assert row[-2:]==['11 '+item,'7 '+item] and row[3]==('Block{mfqm:custom_lily_pad}' if phase=='write' else 'Block{minecraft:lily_pad}')
    print(row)
for tag,n in [('MUD_LOAD',20),('PAD_LOAD',13)]:
    a,b=([r[2:] for r in rows(phase,tag)] for phase in ('place','verify'))
    assert a==b and len(a)==n,(a,b)
    if tag=='PAD_LOAD':
        pad=rows('gametest','PAD009')
        result=[]
        for key,state,lily in a:
            trials=[r for r in pad if r[1]=='Block{'+key+'}']
            assert len(trials)==6 and lily=='Block{minecraft:lily_pad}'
            result.append([key,*[r[4]+'/'+r[-1] for r in trials],state,lily,'PASS'])
        table('lilies.csv','fluid survivalSource survivalFlow survivalChest creativeSource creativeFlow creativeChest savedSource savedPad supportRemovedOneDrop',result)
    else:table('mud-load.csv','depth scene state support outline',a)
mud=rows('gametest','MUD009')
assert len(mud)==108
table('mud.csv','tag depth scene phase state support outline',mud)
grass=rows('gametest','GRASS009')
assert len(grass)==9
table('grass.csv','tag variant shallowHit shallowMiss tick deepFirstState',grass)
print('PASS legacy remap, 13 families, 20 reloads, 108 mud samples, 9 surface variants')
