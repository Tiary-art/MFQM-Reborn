"""From root: PYTHONPATH=reconstruction/tooling python dev-014/update.py"""
from common import Path, read, write, ident, sha

inventory=Path("reconstruction/manifest")
maps=Path("reconstruction/mapping")
base="forge-1.20.1/src/main/java/art/tiary/mfqm/"
ref="dev-014/README.zh-CN.md"
methods=read(inventory/"ORIGINAL_METHODS.csv")
cases=read(maps/"BEHAVIOR_CASES.csv")
audits={}
targets={}
flow="dev-014/fixture/PitTests.java"
groups=[
    ("content/LegacyVariants","BlockSoftGravel","func_149668_a",flow),
    ("worldgen/GravelPit","CustomWorldGen","generateSurface generateGravelPit generateEmptyColumn generateGravelColumn genIsFlatSolid validCaveMaterial isAboveFreeSpace",flow)]
keys={"BlockSoftGravel":"soft_gravel","CustomWorldGen":"soft_gravel"}
owner={r["member_id"]:r["owner"].split("/")[-1] for r in methods}
for file,owners,ops,fixture in groups:
    path=base+file+".java"
    ids=[r['member_id'] for r in methods if r['owner'].split('/')[-1] in owners.split() and r['name'] in ops.split()]
    assert ids
    for k in ids: targets[k]=path
    joined=';'.join(ids)
    name='DEV014-'+file.split('/')[-1]
    if not any(c['name']==name for c in cases):
        cases.append(dict(case_id=ident('case',name),name=name,original_method_ids=joined,evidence_ref=ref,
            oracle_status='STATIC_NOT_REPLAYED',modern_status='PARTIAL',vector_source=fixture,
            scope=owners,next_action='Compare original runtime, mod interactions and player visuals'))
    audits[path]=dict(original_refs=joined,difference_evidence=ref,decision="KEEP_GUARDS",
        replacement_plan="Retain guarded writes, compare pit generation and harvest on Windows",
        paired_test_refs=fixture,rollback_commit="9ba78b4",implementation_status="DEV014",
        proof_status="PARTIAL",pr="dev014",save_network_risks="Restore backup for rollback")
write(maps/'BEHAVIOR_CASES.csv',cases)
for key in ['AI_APPROXIMATION_AUDIT','CODE_CLEANUP_DECISIONS']:
    path=maps/(key+'.csv')
    rows=read(path)
    model=base+"worldgen/GravelPit.java"
    if not any(r['new_path']==model for r in rows):
        rows.append(dict(candidate_id=ident('audit',model),new_path=model,new_symbol='GravelPit',
            modern_role='MODERN_BRIDGE',original_refs='UNKNOWN',paired_test_refs='UNKNOWN',
            why_suspected_approximation='Cross-version generation constraints',dependencies='Minecraft Forge',
            side_effects='Optional new chunks',owner='DEV014'))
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
    kind,key="BLOCK","mfqm:"+keys[owner[k]]
    ids_by_method[k]=key
    edge=dict(original_id=k,modern_id=registry[kind,key],modern_path=file,mapping_kind='DEV014_OUTPUT_OR_BEHAVIOR',status='PARTIAL',evidence_ref=ref)
    if edge not in edges: edges.append(edge)
write(links,edges)
path=maps/'RESTORATION_MATRIX.csv'
rows=read(path)
for r in rows:
    k=r['original_id']
    if k in targets:
        parts=list(filter(None,r['modern_paths'].split(';')))
        if targets[k] not in parts: parts.append(targets[k])
        r.update(modern_ids=ids_by_method[k],semantic_mapping='PARTIAL',registration_status=r['registration_status'],
            next_action='Verify generation and harvest on Windows',
            modern_paths=';'.join(parts),behavior_status='PARTIAL',last_verified='DEV014',
            behavior_summary='DEV014 '+r['original_symbol']+' scoped evidence, see '+ref,
            blocker='Manual play and external interactions pending')
write(path,rows)
path=inventory/'NEW_PROJECT_INVENTORY.csv'
rows=read(path)
for model in [Path(base+"worldgen/GravelPit.java")]:
    if not any(r['path']==str(model) for r in rows):
        rows.append(dict(modern_id=ident('modern-file',str(model)),path=str(model),kind='JAVA',
            role='UNKNOWN',original_refs='UNKNOWN',status='INVENTORIED_NOT_PARITY_VERIFIED'))
for r in rows:
    r['sha256']=sha(Path(r['path']).read_bytes())
write(path,rows)
