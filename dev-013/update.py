"""From root: PYTHONPATH=reconstruction/tooling python dev-013/update.py"""
from common import Path, read, write, ident, sha

inventory=Path("reconstruction/manifest")
maps=Path("reconstruction/mapping")
base="forge-1.20.1/src/main/java/art/tiary/mfqm/"
ref="dev-013/README.zh-CN.md"
methods=read(inventory/"ORIGINAL_METHODS.csv")
cases=read(maps/"BEHAVIOR_CASES.csv")
audits={}
targets={}
flow="dev-013/fixture/WallTests.java"
groups=[
    ("content/LegacyVariants","BlockHoneycomb","func_149636_a","dev-013/fixture/BeeTests.java"),
    ("client/ClientLifecycle","BlockMoorGrass","func_149691_a func_149651_a","dev-013/check.py"),
    ("content/FleshWalls","BlockBlossom BlockMeat BlockTent BlockSwallowingFlesh BlockVoreHole BlockMeatHole",
        "func_149674_a func_149726_b func_149695_a func_149718_j checkVoreHole checkMeatHole validForSpread CanExt DropRandomThing checkBlossomNear checkMeatNear func_149670_a func_149645_b",flow)]
keys={"BlockBlossom":"blossom","BlockMeat":"meat_wall","BlockHoneycomb":"honeycomb","BlockTent":"tendrils",
      "BlockVoreHole":"temp_vore","BlockMeatHole":"temp_meat","BlockSwallowingFlesh":"swallowing_flesh","BlockMoorGrass":"moor_grass"}
owner={r["member_id"]:r["owner"].split("/")[-1] for r in methods}
for file,owners,ops,fixture in groups:
    path=base+file+".java"
    ids=[r['member_id'] for r in methods if r['owner'].split('/')[-1] in owners.split() and r['name'] in ops.split()]
    assert ids
    for k in ids: targets[k]=path
    joined=';'.join(ids)
    name='DEV013-'+file.split('/')[-1]
    if not any(c['name']==name for c in cases):
        cases.append(dict(case_id=ident('case',name),name=name,original_method_ids=joined,evidence_ref=ref,
            oracle_status='STATIC_NOT_REPLAYED',modern_status='PARTIAL',vector_source=fixture,
            scope=owners,next_action='Compare original runtime, mod interactions and player visuals'))
    audits[path]=dict(original_refs=joined,difference_evidence=ref,decision="KEEP_GUARDS",
        replacement_plan="Retain guarded writes, compare walls and harvest on Windows",
        paired_test_refs=fixture,rollback_commit="ce8daa1",implementation_status="DEV013",
        proof_status="PARTIAL",pr="dev013",save_network_risks="Restore backup for rollback")
write(maps/'BEHAVIOR_CASES.csv',cases)
for key in ['AI_APPROXIMATION_AUDIT','CODE_CLEANUP_DECISIONS']:
    path=maps/(key+'.csv')
    rows=read(path)
    model=base+"content/FleshWalls.java"
    if not any(r['new_path']==model for r in rows):
        rows.append(dict(candidate_id=ident('audit',model),new_path=model,new_symbol='FleshWalls',
            modern_role='MODERN_BRIDGE',original_refs='UNKNOWN',paired_test_refs='UNKNOWN',
            why_suspected_approximation='Partial contact and visual paths',dependencies='Minecraft Forge',
            side_effects='Temporary blocks',owner='DEV013'))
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
    edge=dict(original_id=k,modern_id=registry[kind,key],modern_path=file,mapping_kind='DEV013_BEHAVIOR',status='PARTIAL',evidence_ref=ref)
    if edge not in edges: edges.append(edge)
write(links,edges)
path=maps/'RESTORATION_MATRIX.csv'
rows=read(path)
for r in rows:
    k=r['original_id']
    if k=="original-registration:4be3db0982d9cf7436732a18":
        r.update(behavior_summary="DEV013 user replacement minecraft:bee on normal comb harvest",next_action="Do not port legacy EntityBee, AI, egg or renderer",last_verified="DEV013")
    if k in targets:
        parts=list(filter(None,r['modern_paths'].split(';')))
        if targets[k] not in parts: parts.append(targets[k])
        r.update(modern_ids=ids_by_method[k],semantic_mapping='PARTIAL',registration_status='FORGE_REGISTRY_ENUMERATED',
            next_action='Verify planting and harvest on Windows',
            modern_paths=';'.join(parts),behavior_status='PARTIAL',last_verified='DEV013',
            behavior_summary='DEV013 '+r['original_symbol']+' scoped evidence, see '+ref,
            blocker='Manual play and external interactions pending')
write(path,rows)
path=inventory/'NEW_PROJECT_INVENTORY.csv'
rows=read(path)
for model in [Path(base+"content/FleshWalls.java")]:
    if not any(r['path']==str(model) for r in rows):
        rows.append(dict(modern_id=ident('modern-file',str(model)),path=str(model),kind='JAVA',
            role='UNKNOWN',original_refs='UNKNOWN',status='INVENTORIED_NOT_PARITY_VERIFIED'))
for r in rows:
    r['sha256']=sha(Path(r['path']).read_bytes())
write(path,rows)
