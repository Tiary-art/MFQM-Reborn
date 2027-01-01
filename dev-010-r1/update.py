"""From root: PYTHONPATH=reconstruction/tooling python dev-010-r1/update.py"""
from common import Path, read, write, ident, sha

inventory=Path("reconstruction/manifest")
maps=Path("reconstruction/mapping")
base="forge-1.20.1/src/main/java/art/tiary/mfqm/"
ref="dev-010-r1/README.zh-CN.md"
methods=read(inventory/"ORIGINAL_METHODS.csv")
cases=read(maps/"BEHAVIOR_CASES.csv")
audits={}
targets={}
liquids="BlockHoney BlockLiquidChocolate BlockSlurry BlockTar BlockMucus BlockSlime BlockAcid BlockSinkyLiquid"
flow="dev-010-r1/fixture/SecondTests.java"
groups=[("content/LegacyBlocks","BlockGas","func_149674_a RandomSpread",flow),("content/SafeMaterialFluid",liquids,"checkFusion func_149674_a Fusion IsNear IsReplaceable IsSolidM SetBlockThere",flow),("content/LegacyFluids",liquids,"<init>",flow)]
for file,owners,ops,fixture in groups:
    path=base+file+".java"
    ids=[r['member_id'] for r in methods if r['owner'].split('/')[-1] in owners.split() and r['name'] in ops.split()]
    assert ids
    for k in ids: targets[k]=path
    joined=';'.join(ids)
    name='DEV010R1-'+file.split('/')[-1]
    if not any(c['name']==name for c in cases):
        cases.append(dict(case_id=ident('case',name),name=name,original_method_ids=joined,evidence_ref=ref,
            oracle_status='STATIC_NOT_REPLAYED',modern_status='PARTIAL',vector_source=fixture,
            scope=owners,next_action='Compare original runtime, mod interactions and player visuals'))
    audits[path]=dict(original_refs=joined,difference_evidence=ref,decision="KEEP_GUARDS",
        replacement_plan="Guard fusion writes and compare transport and gas lifetime",
        paired_test_refs=fixture,rollback_commit="bde2407",implementation_status="DEV010R1",
        proof_status="PARTIAL",pr="dev010-r1",save_network_risks="Restore backup for rollback")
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
path=maps/'RESTORATION_MATRIX.csv'
rows=read(path)
for r in rows:
    k=r['original_id']
    if k in targets:
        parts=r['modern_paths'].split(';')
        if targets[k] not in parts: parts.append(targets[k])
        r.update(modern_paths=';'.join(parts),behavior_status='PARTIAL',last_verified='DEV010R1',
            behavior_summary='DEV010R1 '+r['original_symbol']+' scoped evidence, see '+ref,
            blocker='Modern scheduling and guarded transport differ')
write(path,rows)
path=inventory/'NEW_PROJECT_INVENTORY.csv'
rows=read(path)
for r in rows:
    r['sha256']=sha(Path(r['path']).read_bytes())
write(path,rows)
