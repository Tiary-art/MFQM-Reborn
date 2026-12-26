"""Rebuild placement matrix from saved server and client console records."""
import csv
import gzip
import re
from pathlib import Path

root = Path(__file__).resolve().parent
mapping = root.parent / 'reconstruction/mapping'
with (root/'inputs.csv').open(encoding='utf-8') as f:
    _, *inputs = csv.reader(f)
with (mapping/'CONTENT_PARITY_MATRIX.csv').open(encoding='utf-8') as f:
    legacy = list(csv.DictReader(f))


def records(file, prefix):
    with gzip.open(root/'logs'/(file+'.log.gz'), 'rt', encoding='utf-8') as f:
        for line in f:
            if line.startswith(prefix+'|'):
                yield line.rstrip().split('|')[1:]


def primary(file):
    rows = {}
    for key, support, creative, chest, yaw, *values in records(file, 'DEV008'):
        rows.setdefault((key, creative, chest, yaw), values)
    return rows


def state(value):
    return value.replace('Block{','').replace('}', '')


cases = primary('gametest')
before = primary('baseline')
placed = {r[1]:r[2:] for r in records('write','RELOAD008')}
loaded = {r[1]:r[2:] for r in records('read','RELOAD008')}
assert len(inputs) == len(placed) == len(loaded) == 137
assert len(list(records('gametest','ENV008'))) == 36*7*2
assert len(list(records("gametest","SUPPORT008"))) == 45
assert len(list(records("gametest","GRASS008"))) == 6
for entry in records("gametest","DEV008"):
    key, support, creative, blocked, yaw, placed_state, held, ordinary, shears, detached = entry
    if key != "custom_lily_pad" or blocked=="true":
        continue
    allowed = support in {"Block{minecraft:water}[level=0]", "Block{mfqm:bog}[level=0]", "Block{mfqm:stable_liquid_mire}[level=0]"}
    assert (placed_state == "Block{mfqm:custom_lily_pad}") == allowed and detached=="Block{minecraft:air}"
    assert held == ("1 custom_lily_pad" if creative=="true" or not allowed else "0 air")
expect = {
    'mud':'0–3；MudBallID 非零改掉泥球，此联动未测',
    'morass':'0–8；精准采集按 1–8 裁剪，草面演化独立',
    'brown_clay':'旧 0/4 对应现代 0/1，基础掉 4 黏土球',
    'soft_snow':'0 雪、1 灰，灰的普通物品返回 null',
    'honeycomb':'0/1 空巢物品、2 蜂巢物品，BoP 分流未测',
    'blossom':'0–11，普通无掉落，精准排除 11',
    'meat_wall':'0–10，普通掉落含 BoP 条件',
    'wet_peat':'基础掉 3 PeatItem，另查采集路径',
    'h_peat':'基础 PeatItem 数量有随机项',
    'wax':'基础掉 9 WaxItem',
    'mire':'基础物品 null，另有采集入口',
    'sinking_clay':'基础掉 4 黏土球',
    'tangle_root_moss':'掉落指向 Blocks.field_150395_bd，数量有随机项',
    'dense_webbing':'基础掉 4 Items.field_151007_F',
    'corrupted_sand':'基础掉落按条件分支',
    'swallowing_flesh':'基础 MeatBlock 或联动物品',
    'gas':'基础物品 null',
    'custom_lily_pad':'水/Bog/稳定液态泥潭 meta 0，普通无掉落',
    'tendrils':'肉壁/吞噬血肉，BoP 条件宿主未映射，剪取',
    'leaves_pile':'固体或液体，剪取，不叠层',
    'moor_grass':'固体或液体，排除湿泥炭与泥潭，剪取 5→4',
    'blossom_slab':'0 上半，1–5 下半，不合并',
    'wax_wood':'yaw 四向 + 0/4，普通丛林原木，精准回收分组',
    'larvae':'普通 2–3 生幼虫，精准自身，依赖 TileEntityLarvae',
    'lure_block':'BlockContainer，方块实体独立行为 UNKNOWN',
    'soft_quicksand':'1/2 下移尝试，熔岩→沙',
    'quicksand':'1/5 下移尝试，熔岩→干流沙',
    'soft_gravel':'1/2 下移尝试，熔岩→砂砾，保留变体',
    'sinking_rug':'1/5 下移尝试，保留颜色',
    'moor':'无遮挡可转为 morass，具体成熟随机分支 PARTIAL',
}
fix = {'custom_lily_pad':'源与掉落','tendrils':'宿主、剪取','moor_grass':'支撑、形状、成熟、剪取',
       'leaves_pile':'撤底、剪取','blossom_slab':'禁拼合','larvae':'掉落','soft_gravel':'计划刻与随机刻',
       'sinking_rug':'计划刻与随机刻','quicksand':'计划刻、邻液顺序','soft_quicksand':'计划刻、邻液顺序'}
rows = []
for batch, label, key, family, entry in inputs:
    name, _, sub = key.partition(':')
    matches = [r for r in legacy if r['modern_registry_id']=='mfqm:'+name
               and (name!='mud' or r['old_damage']==(sub or '0'))]
    assert len(matches)<=1
    old = matches[0] if matches else {}
    meta = old.get('old_damage','N/A')
    powder = key=='bucket_of_chocolate_powder'
    bucket = 'bucket' in key
    expected = expect.get(family,'原栈对应状态，后续行为 UNKNOWN')
    target = 'mfqm:'+family
    change = fix.get(family,'保留')
    if entry=='DEV-006':
        expected,change='现代新增，无旧栈','排除松散更新'
    if bucket:
        target = {'bucket_of_sand':'minecraft:sand','mineral_clay_bucket':'mfqm:brown_clay',
                  'bucket_of_chocolate_powder':'minecraft:air'}.get(key,'mfqm:'+key.removesuffix('_bucket'))
        expected = '配方材料，不倾倒' if powder else ('倾倒并返空桶' if old else '旧栈 UNKNOWN，现代桶')
    if batch=='C 流体方块':
        expected='现代独立方块入口，旧手持可用性 UNKNOWN'
    index=(key,'false','false','0')
    world,hand,normal,shears,removed = cases[index]
    cr=cases[key,'true','false','0']
    rejected=cases[key,'false','true','0']
    coord, start, *_ = placed[key]
    endcoord,end,silk,destroy=loaded[key]
    assert cr[0]==world and cr[1]=='1 '+name,(key,cr)
    assert rejected[0].startswith('Block{minecraft:chest}') and rejected[1]=='1 '+name
    assert hand==('1 '+name if powder else '1 bucket' if bucket else '0 air'),(key,hand)
    assert world.startswith('Block{'+target+'}') and world==start and coord==endcoord,(key,target,world,start)
    if not bucket and meta.isdigit() and ('variant=' in world or 'depth=' in world):
        code=(1 if key=='mineral_clay' else int(meta))+(2 if family=='wax_wood' else 0)
        assert re.search(r'(variant|depth)='+str(code)+r'[,\]]',world),(key,code,world)
    if family=='wax_wood':
        assert silk=='[1 '+key+']'

        for yaw, offset in [('0',2),('90',3),('180',0),('270',1)]:
            assert 'variant='+str(int(meta)+offset)+']' in cases[key,'false','false',yaw][0]
    if family=='sinking_rug':
        assert normal=='[1 '+key+']' and silk==normal
    if family in ('tendrils','leaves_pile'):
        assert shears=='[1 '+key+']' and normal=='[]' and removed=='Block{minecraft:air}'
    if key=='larvae':
        assert normal in ('[2 larva_raw]','[3 larva_raw]') and silk=='[1 larvae]'
    assert end==start or (key=='moor' and end.startswith('Block{mfqm:morass}')),(key,start,end)
    assert destroy==('false' if powder else 'true')
    rows.append([batch,label,key,old.get('original_object_id','N/A' if entry=='DEV-006' else 'UNKNOWN'),
                 old.get('original_stack_id','—'),old.get('original_owner',entry),meta,expected,
                 state(before[index][0]) if index in before else 'NOT_RUN',change,state(world),hand,cr[1],
                 rejected[1],state(removed),state(end),destroy,normal,shears,silk,
                 'N/A 材料' if powder else 'PASS','N/A' if entry=='DEV-006' else 'PARTIAL' if family in expect else 'UNKNOWN',
                 'logs/gametest + write + read 按栈键检索'])
with (mapping/'DEV008_PLACEMENT.csv').open('w',encoding='utf-8',newline='') as f:
    out=csv.writer(f,lineterminator='\n')
    out.writerow('批次 名称 栈键 original_object_id original_stack_id 来源 meta 原版预期或边界 修前放置 本批改动 放置状态 生存余物 创造余物 拒绝余物 撤底即时 重载状态 拆除成功 空手掉落采样 剪刀采样 精准采样 主用例 旧版等价性 日志'.split())
    out.writerows(rows)
print('137 entries, 136 placement paths, one crafting ingredient, 504 environment observations')
