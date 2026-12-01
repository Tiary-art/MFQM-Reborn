"""Merge per-stack observations into existing R0 registration identities without changing their keys."""
import csv
from collections import defaultdict
from pathlib import Path

def rows(p):
    with p.open(encoding='utf-8',newline='') as f:return list(csv.DictReader(f))
def save(p,data):
    with p.open('w',encoding='utf-8',newline='') as f:
        w=csv.DictWriter(f,fieldnames=list(data[0]),lineterminator='\n');w.writeheader();w.writerows(data)

def run(root,out):
    m=out/'mapping'
    grouped=defaultdict(list)
    ledger=rows(m/'VISIBLE_CONTENT_PARITY_R1_1.csv')
    for s in ledger:
        if s['original_object_id']:grouped[s['original_object_id']].append(s)
    by_call=defaultdict(list)
    for r in rows(out/'manifest/ORIGINAL_REGISTRY_OBJECTS.csv'):
        for call in r['r0_call_ids'].split(';'):
            by_call[call].extend(grouped[r['original_object_id']])
    matrix=rows(m/'RESTORATION_MATRIX.csv');delta=[]
    assert len(set(r['original_id'] for r in matrix))==len(matrix)==3510
    for r in matrix:
        samples=by_call[r['original_id']]
        if not samples:continue
        fields=dict(oracle_status='1.7.10_DEFAULT_STACK_OBSERVED',name_status='SEE_R1_1_NAME_PROVENANCE',
                    visual_test_status='PARTIAL_SEE_R1_1_STACKS',blocker='Alternate configs, paired world appearance and per-stack behavior remain open',
                    evidence_ref='reconstruction/mapping/VISIBLE_CONTENT_PARITY_R1_1.csv')
        for k,v in fields.items():
            if r[k]!=v:delta.append(dict(original_id=r['original_id'],field=k,before=r[k],after=v))
        r.update(fields)
    save(m/'RESTORATION_MATRIX.csv',matrix)
    if delta:save(m/'R1_1_MATRIX_DIFF.csv',delta)
    issues=[
        ('01','正式名称含工程说明','PASS_DEFAULT_LOCALES','mfqm:wax, mfqm:slurry, mfqm:soft_snow','153 栈双语客户端核验'),
        ('02','物品和方块外观差异','PARTIAL','全目录','六面和图标实测；世界场景缺少成对原版画面'),
        ('03','蜡呈现蜂巢贴图','FIXED_DEFAULT_PRIVATE','mfqm:wax','上下面 Wax0，四侧 Wax0S'),
        ('04','收藏物品与使用功能','PARTIAL','R1 收藏物品','名称独立，保留收藏提示及现有使用行为'),
        ('05','黏浆流动贴图紫黑','PASS_ATLAS_RELOAD','mfqm:mucus','原 PNG，32×16 帧，重载前后 atlas 实测')]
    added=[dict(gap_id='USER-R1-'+i,title=t,status=s,reported_by='R1.1 brief',jar_id='R1.1 private',jar_sha256=ledger[0]['private_sha256'],
                steps='deliverables/r1_1/USER_TEST_GUIDE.zh-CN.md',location_id=id,expected='原版默认名称和显示',observed=result,
                evidence_ref='deliverables/r1_1/logs/private-en-atlas-100.json',screenshot_log='原用户截图未随仓库提供；本轮独立采样',owner='R1.1',
                next_action='按状态、物品栈和构建哈希复核') for i,t,s,id,result in issues]
    save(m/'R1_1_USER_ISSUE_STATUS.csv',added)
    save(m/'USER_OBSERVED_GAPS.csv',[s for s in rows(m/'USER_OBSERVED_GAPS.csv') if not s['gap_id'].startswith('USER-R1-')]+added)
if __name__=='__main__':
    root=Path(__file__).resolve().parents[3]
    run(root,root/'reconstruction')
