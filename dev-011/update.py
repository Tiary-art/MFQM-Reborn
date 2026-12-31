"""From root: PYTHONPATH=reconstruction/tooling python dev-011/update.py"""
from common import Path, read, write, ident, sha

inventory=Path("reconstruction/manifest")
maps=Path("reconstruction/mapping")
base="forge-1.20.1/src/main/java/art/tiary/mfqm/"
ref="dev-011/README.zh-CN.md"
methods=read(inventory/"ORIGINAL_METHODS.csv")
cases=read(maps/"BEHAVIOR_CASES.csv")
audits={}
targets={}
flow="dev-011/fixture/HazardTests.java"
groups=[("content/LegacyBlocks","BlockGas","func_149670_a CheckBreathProtect",flow),("registry/RestoredItems","ItemGasMask","<init>",flow),("content/LegacyFluids","BlockAcid","func_149670_a",flow)]
for file,owners,ops,fixture in groups:
    path=base+file+".java"
    ids=[r['member_id'] for r in methods if r['owner'].split('/')[-1] in owners.split() and r['name'] in ops.split()]
    assert ids
    for k in ids: targets[k]=path
    joined=';'.join(ids)
    name='DEV011-'+file.split('/')[-1]
    if not any(c['name']==name for c in cases):
        cases.append(dict(case_id=ident('case',name),name=name,original_method_ids=joined,evidence_ref=ref,
            oracle_status='STATIC_NOT_REPLAYED',modern_status='PARTIAL',vector_source=fixture,
            scope=owners,next_action='Compare original runtime, mod interactions and player visuals'))
    audits[path]=dict(original_refs=joined,difference_evidence=ref,decision="KEEP_GUARDS",
        replacement_plan="Verify ordinary-world gas and acid, preserve equipment identity",
        paired_test_refs=fixture,rollback_commit="6bf58b7",implementation_status="DEV011",
        proof_status="PARTIAL",pr="dev011",save_network_risks="Restore backup for rollback")
write(maps/'BEHAVIOR_CASES.csv',cases)
for key in ['AI_APPROXIMATION_AUDIT','CODE_CLEANUP_DECISIONS']:
    path=maps/(key+'.csv')
    rows=read(path)
    for r in rows:
        if r['new_path'] in audits:
            change=audits[r['new_path']].copy()
            for field in ['original_refs','paired_test_refs']:
                change[field]=';'.join(dict.fromkeys((r[field].replace('UNKNOWN','').strip(';')+';'+change[field]).strip(';').split(';')))
            r.update(change)
    write(path,rows)
links=maps/'ORIGINAL_TO_MODERN.csv'
edges=read(links)
registry={(r['kind'],r['registry_id']):r['modern_id'] for r in read(inventory/'MODERN_REGISTRY.csv')}
ids_by_method={}
for k,file in targets.items():
    kind,key={'RestoredItems.java':('ITEM','mfqm:gas_mask'),'LegacyBlocks.java':('BLOCK','mfqm:gas'),'LegacyFluids.java':('BLOCK','mfqm:acid')}[Path(file).name]
    ids_by_method[k]=key
    edge=dict(original_id=k,modern_id=registry[kind,key],modern_path=file,mapping_kind='DEV011_BEHAVIOR',status='PARTIAL',evidence_ref=ref)
    if edge not in edges: edges.append(edge)
write(links,edges)
path=maps/'RESTORATION_MATRIX.csv'
rows=read(path)
for r in rows:
    k=r['original_id']
    if k in targets:
        parts=list(filter(None,r['modern_paths'].split(';')))
        if targets[k] not in parts: parts.append(targets[k])
        r.update(modern_ids=ids_by_method[k],semantic_mapping='PARTIAL',registration_status='FORGE_REGISTRY_ENUMERATED',
            next_action='Verify third-party headgear and timing on Windows',
            modern_paths=';'.join(parts),behavior_status='PARTIAL',last_verified='DEV011',
            behavior_summary='DEV011 '+r['original_symbol']+' scoped evidence, see '+ref,
            blocker='Third-party dimension, gear naming and callback cadence differ')
write(path,rows)
path=inventory/'NEW_PROJECT_INVENTORY.csv'
rows=read(path)
for r in rows:
    r['sha256']=sha(Path(r['path']).read_bytes())
write(path,rows)
