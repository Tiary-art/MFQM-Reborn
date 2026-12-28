"""From root: PYTHONPATH=reconstruction/tooling python dev-009-r1/update.py"""
from common import Path, read, write, ident, sha

inventory=Path("reconstruction/manifest")
maps=Path("reconstruction/mapping")
base="forge-1.20.1/src/main/java/art/tiary/mfqm/"
ref="dev-009-r1/README.zh-CN.md"
methods=read(inventory/"ORIGINAL_METHODS.csv")
cases=read(maps/"BEHAVIOR_CASES.csv")
audits={}
targets={}
groups=[
    ("physics/MudBlock", "BlockMud", "getMudSafe getMudDepth func_149668_a func_149643_k", "dev-009/fixture/SurfaceTests.java"),
    ("content/MoorSurface","BlockMorass BlockMire BlockWetPeat BlockMoor","Breaking func_149674_a PlantingThis SetBlockThere","dev-009-r1/fixture/EcologyTests.java"),
    ("content/MoorBlocks","BlockMorass BlockMire BlockWetPeat","func_149636_a func_149726_b func_149668_a func_149670_a","dev-009-r1/fixture/EcologyTests.java"),
    ("content/LegacySupport","BlockMoorGrass","func_149674_a","dev-009-r1/fixture/EcologyTests.java")]
for file,owners,ops,fixture in groups:
    path=base+file+".java"
    ids=[r['member_id'] for r in methods if r['owner'].split('/')[-1] in owners.split() and r['name'] in ops.split()]
    assert ids
    for k in ids: targets[k]=path
    joined=';'.join(ids)
    name='DEV009R1-'+file.split('/')[-1]
    if not any(c['name']==name for c in cases):
        cases.append(dict(case_id=ident('case',name),name=name,original_method_ids=joined,evidence_ref=ref,
            oracle_status='STATIC_NOT_REPLAYED',modern_status='PARTIAL',vector_source=fixture,
            scope=owners,next_action='Compare original runtime, mod interactions and player visuals'))
    audits[path]=dict(original_refs=joined,difference_evidence=ref,decision="KEEP_GUARDS",
        replacement_plan="Original surface default, retain old queue drain, constrained substrate writes",
        paired_test_refs=fixture,rollback_commit="bc77804",implementation_status="DEV009R1",
        proof_status="PARTIAL",pr="dev009-r1",save_network_risks="Restore backup for rollback")
write(maps/'BEHAVIOR_CASES.csv',cases)
for key in ['AI_APPROXIMATION_AUDIT','CODE_CLEANUP_DECISIONS']:
    path=maps/(key+'.csv')
    rows=read(path)
    for r in rows:
        if r['new_path'] in audits: r.update(audits[r['new_path']])
    write(path,rows)
path=maps/'RESTORATION_MATRIX.csv'
rows=read(path)
for r in rows:
    k=r['original_id']
    if k in targets:
        parts=r['modern_paths'].split(';')
        if targets[k] not in parts: parts.append(targets[k])
        r.update(modern_paths=';'.join(parts),behavior_status='PARTIAL',last_verified='DEV009R1',
            behavior_summary='DEV009R1 '+r['original_symbol']+' static comparison, see '+ref,
            blocker='Original 1.7.10 dynamic parity not replayed')
write(path,rows)
path=inventory/'NEW_PROJECT_INVENTORY.csv'
rows=read(path)
for r in rows:
    r['sha256']=sha(Path(r['path']).read_bytes())
write(path,rows)
