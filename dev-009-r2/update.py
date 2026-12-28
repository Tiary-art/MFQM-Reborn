"""From root: PYTHONPATH=reconstruction/tooling python dev-009-r2/update.py"""
from common import Path, read, write, ident, sha

inventory=Path("reconstruction/manifest")
maps=Path("reconstruction/mapping")
base="forge-1.20.1/src/main/java/art/tiary/mfqm/"
ref="dev-009-r2/README.zh-CN.md"
methods=read(inventory/"ORIGINAL_METHODS.csv")
cases=read(maps/"BEHAVIOR_CASES.csv")
audits={}
targets={}
fixture="dev-009-r2/fixture/MireTests.java"
groups=[("content/MoorBlocks","BlockMire","func_149670_a",fixture),
        ("content/MoorSurface","BlockMire","Breaking func_149670_a",fixture)]
for file,owners,ops,fixture in groups:
    path=base+file+".java"
    ids=[r['member_id'] for r in methods if r['owner'].split('/')[-1] in owners.split() and r['name'] in ops.split()]
    assert ids
    for k in ids: targets[k]=path
    joined=';'.join(ids)
    name='DEV009R2-'+file.split('/')[-1]
    if not any(c['name']==name for c in cases):
        cases.append(dict(case_id=ident('case',name),name=name,original_method_ids=joined,evidence_ref=ref,
            oracle_status='STATIC_NOT_REPLAYED',modern_status='PARTIAL',vector_source=fixture,
            scope=owners,next_action='Compare original runtime, mod interactions and player visuals'))
    audits[path]=dict(original_refs=joined,difference_evidence=ref,decision="KEEP_GUARDS",
        replacement_plan="Mire contact with authorized writes and old queue guard",
        paired_test_refs=fixture,rollback_commit="c67cede",implementation_status="DEV009R2",
        proof_status="PARTIAL",pr="dev009-r2",save_network_risks="Restore backup for rollback")
write(maps/'BEHAVIOR_CASES.csv',cases)
for key in ['AI_APPROXIMATION_AUDIT','CODE_CLEANUP_DECISIONS']:
    path=maps/(key+'.csv')
    rows=read(path)
    for r in rows:
        if r['new_path'] in audits:
            change=audits[r['new_path']].copy()
            for field in ['original_refs','paired_test_refs']:
                change[field]=';'.join(dict.fromkeys((r[field]+';'+change[field]).split(';')))
            r.update(change)
    write(path,rows)
path=maps/'RESTORATION_MATRIX.csv'
rows=read(path)
for r in rows:
    k=r['original_id']
    if k in targets:
        parts=r['modern_paths'].split(';')
        if targets[k] not in parts: parts.append(targets[k])
        r.update(modern_paths=';'.join(parts),behavior_status='PARTIAL',last_verified='DEV009R2',
            behavior_summary='DEV009R2 '+r['original_symbol']+' static comparison, see '+ref,
            blocker='Original 1.7.10 dynamic parity not replayed')
write(path,rows)
path=inventory/'NEW_PROJECT_INVENTORY.csv'
rows=read(path)
for r in rows:
    r['sha256']=sha(Path(r['path']).read_bytes())
write(path,rows)
