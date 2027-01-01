"""Run after the isolated public build, in the repository checkout."""
from hashlib import sha256
from pathlib import Path
from zipfile import ZipFile
import json
import csv

root = Path(__file__).resolve().parents[1]
stage = root/'forge-1.20.1/build/dev005src'
jar = root/'dev-008/mfqm-dev008-public.jar'
for file, required in {
    'LegacyBlocks.java':['dev005.larvae','LegacySupport.Grass','LegacySupport.Lily'],
    'LegacySupport.java':['!level.isOutsideBuildHeight(pos)','temp_vore'],
    'LegacyVariants.java':['LoosePlacement.GRAVEL','LoosePlacement.RUG'],
    'MaterialView.java':['BreathingView.covering(mc)'],
    'ModBlocks.java':['ModTabs.concrete()'],
    'ModItems.java':['ModTabs.concrete()'],
    'PixelSkin.java':['new SurfaceMap.Sink()','dev004.Motion.coat(player)'],
    'Horizontal.java':['Transition.input('],
}.items():
    src=next(stage.rglob(file))
    for token in required:
        assert token in src.read_text(encoding='utf8'),(file,token)
    print('STAGED',file,sha256(src.read_bytes()).hexdigest())
with ZipFile(root/'dev-007-pair/mfqm-dev007-pair-public.jar') as base, ZipFile(jar) as new:
    assert new.testzip() is None
    files=set(new.namelist())
    assert not set(base.namelist())-files
    assert not any(f.endswith(('.ogg','.png','.jar')) or f.startswith(('trial/','r2afixture/'))
                   or 'PlacementTests' in f or 'mfqm-import-manifest' in f for f in files)
    assert json.loads(new.read('META-INF/coremods.json'))=={'lab004_move':'move.js','maid7':'pose7.js'}
    assert b'Public placeholder' in new.read('META-INF/mods.toml')
    for f in ('move.js','pose7.js','pair/Pair.class','dev007/MaidCoat.class','dev004/Horizontal.class',
              'dev004/Vertical.class','dev004/Effort.class','art/tiary/mfqm/registry/ModTabs.class',
              'art/tiary/mfqm/client/coating/PixelSkin.class','art/tiary/mfqm/content/LoosePlacement.class',
              'art/tiary/mfqm/content/LegacySupport$Attached.class','art/tiary/mfqm/content/LegacySupport$Lily.class',
              'art/tiary/mfqm/content/LegacySupport$Grass.class','data/mfqm/loot_tables/blocks/larvae.json'):
        print('PACKAGED',f,sha256(new.read(f)).hexdigest())
    with (root/'dev-008/inputs.csv').open(encoding='utf8') as f:
        _, *entries = csv.reader(f)
    for _,_,key,family,_ in entries:
        json.loads(new.read('assets/mfqm/models/item/'+key.split(':')[0]+'.json'))
        if family != '—':
            json.loads(new.read('assets/mfqm/blockstates/'+family+'.json'))
    print('item model + applicable blockstate JSON',len(entries))
    for family in ('blossom_slab','wax_wood'):
        variants=json.loads(new.read('assets/mfqm/blockstates/'+family+'.json'))['variants']
        for i in range(6 if family=='blossom_slab' else 8):
            key=f'variant={i}'
            if family=='blossom_slab':
                key+=',type=top' if i==0 else ',type=bottom'
            entry=variants[key]
            model=entry['model']
            for _ in range(8):
                if not model.startswith('mfqm:'):
                    break
                model=json.loads(new.read('assets/mfqm/models/'+model[5:]+'.json'))['parent']
            if family=='blossom_slab':
                assert model==('minecraft:block/slab_top' if i==0 else 'minecraft:block/slab')
            else:
                assert entry.get('y',0)==90*(i%4)
            print('MODEL',family,key,model,entry.get('y',0))
    diff=sorted(f for f in files if f not in base.namelist() or base.read(f)!=new.read(f))
    for f in diff:
        assert f.startswith(('art/tiary/mfqm/content/Legacy','art/tiary/mfqm/content/LoosePlacement',
                             'art/tiary/mfqm/physics/CoreSinkingBlock','data/mfqm/loot_tables/blocks/larvae.json')),f
        print('DELTA',f)
    print('entries',len(files),'changed or new',len(diff),'removed',0)
print('PUBLIC',sha256(jar.read_bytes()).hexdigest())
