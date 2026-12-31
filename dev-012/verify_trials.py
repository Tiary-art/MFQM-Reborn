"""Validate retained client trials, including the negative control. Does not launch Minecraft."""
import gzip
import re
from pathlib import Path

def lines(key):
    with gzip.open(Path(__file__).with_name('logs')/(key+'.log.gz'),'rt',errors='replace') as f:
        return [s.strip()[6:] for s in f if s.startswith('DEV12 ')]

plants='dandelion poppy grass fern sunflower tall_grass'.split()
for key in ('baseline','public','private','reload','final-public'):
    rows=lines(key)
    for i,plant in enumerate(plants):
        if key!='reload':
            assert f"click {i} up 3 {plant} "+("FAIL" if key=='baseline' else "SUCCESS") in rows,(key,i)
        label='reload' if key=='reload' else 'after'
        soil=f'{label} {i} Block{{mfqm:morass}}[variant=0] '
        lower='Block{minecraft:air}' if key=='baseline' else 'Block{minecraft:'+plant+'}'
        pair=i>3 and key!='baseline'
        expected=soil+lower+('[half=lower] '+lower+'[half=upper]' if pair else ' Block{minecraft:air}')
        if key!='reload':
            expected+=(' 3 ' if i==5 or key=='baseline' else ' 2 ')+plant
        assert any(r.startswith(expected) for r in rows),(key,expected)
    print(key,'6/6')
    if key in ('baseline','reload'):
        continue
    seq=[r for r in rows if r.startswith('t=')]
    stages=[s.split()[2] for s in seq]
    assert stages[0].startswith('Block{mfqm:chocolate}') and stages[-1]=='Block{minecraft:dirt}'
    assert 'Block{mfqm:liquid_chocolate}[level=0]' in stages
    assert seq[-1].split()[4]=='Block{mfqm:solid_honey}[variant=0]'
    hits=[s for s in rows if s.startswith('harvest ')]
    assert len(hits)==24
    for line in hits:
        _,family,m,silk,status,left,*loot=line.split()
        assert status=='ok=true'
        n=int(m[2:])
        precise=silk=='silk=1'
        items=dict(zip(loot[1::2],map(int,loot[::2])))
        full=family=='honeycomb' and n==2 and not precise
        assert left==('left=Block{mfqm:honey}[level=0]' if full else 'left=Block{minecraft:air}')
        if precise:
            assert items=={('wax_wood_4' if family=='wax_wood' and n>=4 else family):1}
        elif family=='wax':
            assert items=={'wax_piece':9}
        elif family=='wax_wood':
            assert items.pop('jungle_log')==1
            assert items.pop('wax_piece') in (range(2,6) if n<4 else range(1,3)) and not items
        elif full:
            assert items in ({},{'honeycomb_item':1})
        else:
            assert items.pop('emptycomb') in range(1,4) and not items
    print(key,'24 harvest checks plus thermal and water transitions')
