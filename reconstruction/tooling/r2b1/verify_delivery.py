"""Compare the deployable jars, registry IDs and actual prior-save block states."""
import argparse
import hashlib
import json
import re
from pathlib import Path
from zipfile import ZipFile

root = Path(__file__).resolve().parents[3]
dest = root/'deliverables/r2b1'
logs = dest/'logs'
parser = argparse.ArgumentParser()
parser.add_argument('--source', required=True)
parser.add_argument('--private', type=Path, required=True)
args = parser.parse_args()
public = dest/'mfqm-reborn-r2b1-public.jar'
digest = lambda b: hashlib.sha256(b).hexdigest()
with ZipFile(public) as a, ZipFile(args.private) as b:
    classes = {p:digest(a.read(p)) for p in a.namelist() if p.endswith('.class')}
    assert classes == {p:digest(b.read(p)) for p in b.namelist() if p.endswith('.class')}
    assert not any(p.endswith(('.png','.ogg')) or 'r2afixture' in p for p in a.namelist())
    assert all(any(p.endswith('/'+name+'.class') for p in classes) for name in ('MaterialView','MaterialCameraShape','EnclosedMining'))
    assert '0.2.2-r2b1' in a.read('META-INF/MANIFEST.MF').decode()
baseline = json.loads((root/'deliverables/r2a/logs/water-spread/r1-runtime.json').read_text())
current = json.loads((logs/'runtime.json').read_text())
assert baseline['registries']==current['registries']
assert [(r['id'],r['nbt']) for r in baseline['creative']] == [(r['id'],r['nbt']) for r in current['creative']]
def saved_states(log):
    return dict(re.findall(r'R2A_STORED action=read item=(\w+) .*? state=(\S+)',log))
migration = (logs/'migrated-save-read.log').read_text()
stored = saved_states(migration)
assert len(stored)==55 and stored == saved_states((root/'deliverables/r2a/logs/disk-read.log').read_text())
assert len(set(re.findall(r'R2A_STORED action=refill item=(\w+)',migration))) == 13
assert 'All 50 required tests passed' in (logs/'final-build-games.log').read_text()
assert 'P0_ORIGINAL_SURVIVAL selectedOffset=0 nearRemoved=true farGrassPreserved=true' in (logs/'original-client.log').read_text()
packets = (logs/'dedicated-network.log').read_text()
for action in ('START','STOP'):
    assert f'action={action} canceled=true' in packets
assert 'P0_SERVER stage=mined near=Block{minecraft:air} far=Block{minecraft:grass_block}' in packets
for client in ('online.log','private-online.log','bottom-face-online.log'):
    trace = (logs/client).read_text()
    assert 'P0_CLIENT_COMPLETE' in trace
    assert 'scene=FIRST_PERSON hiddenHud=false' in trace and 'scene=FIRST_PERSON hiddenHud=true' in trace
sha = digest(public.read_bytes())
(dest/'SHA256SUMS').write_text(f'{sha}  {public.name}\n')
record = dict(source_commit=args.source,minecraft='1.20.1',forge='47.2.0',version='0.2.2-r2b1',
              public_jar=public.name,sha256=sha,private_sha256=digest(args.private.read_bytes()),
              matching_classes=len(classes),registry_counts={k:len(v) for k,v in current['registries'].items()},
              saved_states_compared=len(stored),refills_after_restart=13,original_png_ogg_in_public=0)
(dest/'ARTIFACTS.json').write_text(json.dumps(record,indent=2)+'\n')
print(json.dumps(record,indent=2))
