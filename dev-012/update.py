"""From root: PYTHONPATH=reconstruction/tooling python dev-012/update.py"""
from common import Path, read, write, ident, sha

inventory=Path("reconstruction/manifest")
maps=Path("reconstruction/mapping")
base="forge-1.20.1/src/main/java/art/tiary/mfqm/"
ref="dev-012/README.zh-CN.md"
methods=read(inventory/"ORIGINAL_METHODS.csv")
cases=read(maps/"BEHAVIOR_CASES.csv")
audits={}
targets={}
flow="dev-012/fixture/HarvestTests.java"
groups=[
    ("content/MoorBlocks","BlockMorass","canSustainPlant","dev-012/fixture/PlantTests.java"),
    ("content/LegacyBlocks","BlockWax","getTemp func_149674_a func_149668_a func_149737_a func_149670_a func_149636_a func_149691_a isSideSolid",flow),
    ("content/LegacyVariants","BlockHoneycomb BlockWaxWood BlockChocolate BlockSolidHoney",
        "func_149636_a func_149674_a func_149726_b func_149695_a quantityDropped func_149692_a func_149650_a hyperHoney validForSpread func_149670_a",flow)]
keys={"BlockMorass":"morass","BlockWax":"wax","BlockHoneycomb":"honeycomb","BlockChocolate":"chocolate",
      "BlockSolidHoney":"solid_honey","BlockWaxWood":"wax_wood"}
owner={r["member_id"]:r["owner"].split("/")[-1] for r in methods}
for file,owners,ops,fixture in groups:
    path=base+file+".java"
    ids=[r['member_id'] for r in methods if r['owner'].split('/')[-1] in owners.split() and r['name'] in ops.split()]
    assert ids
    for k in ids: targets[k]=path
    joined=';'.join(ids)
    name='DEV012-'+file.split('/')[-1]
    if not any(c['name']==name for c in cases):
        cases.append(dict(case_id=ident('case',name),name=name,original_method_ids=joined,evidence_ref=ref,
            oracle_status='STATIC_NOT_REPLAYED',modern_status='PARTIAL',vector_source=fixture,
            scope=owners,next_action='Compare original runtime, mod interactions and player visuals'))
    audits[path]=dict(original_refs=joined,difference_evidence=ref,decision="KEEP_GUARDS",
        replacement_plan="Retain guarded writes, compare thermal states and harvest on Windows",
        paired_test_refs=fixture,rollback_commit="7e6fc4f",implementation_status="DEV012",
        proof_status="PARTIAL",pr="dev012",save_network_risks="Restore backup for rollback")
write(maps/'BEHAVIOR_CASES.csv',cases)
for key in ['AI_APPROXIMATION_AUDIT','CODE_CLEANUP_DECISIONS']:
    path=maps/(key+'.csv')
    rows=read(path)
    template=next(r for r in rows if r['new_path'].endswith('/models/block/wax.json'))
    for i in range(1,5):
        model=template['new_path'].replace('wax.json',f'wax{i}.json')
        if not any(r['new_path']==model for r in rows):
            rows.append(dict(template,new_path=model,new_symbol=f'wax{i}',candidate_id=ident('audit',model),
                difference_evidence=ref,implementation_status='DEV012',pr='dev012',
                replacement_plan="Public placeholders only, optional local material overlay"))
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
    edge=dict(original_id=k,modern_id=registry[kind,key],modern_path=file,mapping_kind='DEV012_BEHAVIOR',status='PARTIAL',evidence_ref=ref)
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
            next_action='Verify planting and harvest on Windows',
            modern_paths=';'.join(parts),behavior_status='PARTIAL',last_verified='DEV012',
            behavior_summary='DEV012 '+r['original_symbol']+' scoped evidence, see '+ref,
            blocker='Manual play and external interactions pending')
write(path,rows)
path=inventory/'NEW_PROJECT_INVENTORY.csv'
rows=read(path)
for model in sorted(Path('forge-1.20.1/src/main/resources/assets/mfqm/models/block').glob('wax[1-4].json')):
    if not any(r['path']==str(model) for r in rows):
        rows.append(dict(modern_id=ident('modern-file',str(model)),path=str(model),kind='RESOURCE_CONFIG',
            role='UNKNOWN',original_refs='UNKNOWN',status='INVENTORIED_NOT_PARITY_VERIFIED'))
for r in rows:
    r['sha256']=sha(Path(r['path']).read_bytes())
write(path,rows)
