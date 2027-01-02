"""Build conservative call-site index from local ORA inputs. Does not export source."""
from pathlib import Path
import re,csv,json,collections
root=Path('research/ora-001/private/cfr/MoreFunQuicksandMod/main')
out=Path('dev-014')
res=Path('forge-1.20.1/src/main/resources')
cat=json.loads((res/'data/mfqm/legacy_block_catalog.json').read_text())
cat.append(dict(id="custom_lily_pad",legacy_id="CustomLilyPad",legacy_field="CustomLilyPadBlock",legacy_class="BlockCustomLilyPad"))
mapping={b['legacy_field']:b['id'] for b in cat}
src=lambda name:(root/(name+'.java')).read_text()
cfg=dict(re.findall(r'(\w+) = config.get\("[^"]+", "[^"]+", (true|false)\)',src('MFQM')))
lines=['']+src('CustomWorldGen').splitlines()
defs={i:m[1] for i,l in enumerate(lines) if (m:=re.match(r'    (?:private|public|protected) [^()]+? (\w+)\(',l))}
methods={n:list(range(i,next((j for j in defs if j>i),len(lines)))) for i,n in defs.items()}
def writer(l):
    result=set()
    for m in re.finditer(r'(func_147465_d|func_147449_b|func_150818_a|setBlock)\(.*?(?:MFQM\.(\w+Block)|Blocks\.(field_\w+))\b([^;]*)',l):
        field=m[2] or m[3]
        val=re.match(r',\s*(-?\d+)(?:,|\))',m[4])
        result.add(field+'@'+(val[1] if val else '0' if m[1]=='func_147449_b' else '?'))
    if 'func_147468_f(' in l: result.add('air@0')
    return result
def collect(name,seen):
    if name in seen:return set()
    seen.add(name)
    if name in methods:body=[lines[i] for i in methods[name]]
    elif not (root/(name+".java")).exists():return set()
    else:body=src(name).splitlines()
    writes=set()
    for l in body:
        writes.update(writer(l))
        for sub in re.findall(r'this\.(generate\w+|spawnMorass)\(',l):writes.update(collect(sub,seen))
    return writes
names=dict(zip('DesertTombs MucusBlossom CustomWorldGenLakes WaxTree Honeycomb HoneyNest Slime DenseWeb Web CaveWeb Larvae Snow SoftSand GravelPit Morass FlatMud LiquidMire Bog Mud Mud2 Mire Mire2 MireM MireO MireD MireOD ForcedMud Clay OnlyClay MineralClay BrownClay Tendrils Blood Blood2 Blood3 Vore Slurry Ass Wax Hill MossQS RockTar CliffsTar FlatTar Moss SoftQuicksand SoftQuicksandForest Tar ClearWater SolidHoney'.split(),
'沙漠墓穴 黏液花 焦油湖 蜡树 蜂巢 蜂窝群 黏液池 密网 蜘蛛网 洞网 幼虫层 松雪 松沙 松软砾石坑 草面沼泽 平泥滩 液态泥潭 泥沼 泥浆 泥浆Ⅱ 介质池 介质池Ⅱ 介质池M 介质池O 深池 深池O 强制泥浆 黏土 纯黏土 矿质黏土 棕黏土 卷须 血池 血池Ⅱ 血池Ⅲ 吞噬陷阱 浆池 肉壁结构 蜡 丘 苔藓流沙 岩石焦油 崖壁焦油 平面焦油 苔藓 松软流沙 林间软沙 焦油 清水 固态蜂蜜'.split()))
groups=collections.defaultdict(list)
dispatch=[n for n in methods if re.fullmatch('generate(Surface|Custom|Nether|End|AOADim.*|TBL|WLD|EUDimDeepDark|ABC.)',n)]
for n in dispatch:
    flags='UNKNOWN'; biome='UNKNOWN'
    for i in methods[n]:
        l=lines[i]
        f=re.findall(r'MFQM\.(Gen\w+)',l)
        if f:flags='/'.join(dict.fromkeys(f))
        b=re.findall(r'BiomeGen(?!Base)(\w+)|get(\w+)Type\(|MFQM\.(\w+Biomes\[\d+\])',l)
        if b:biome='/'.join(sorted({''.join(p) for p in b}))
        for m in re.finditer(r'this\.(generate\w+|spawnMorass)\(|new (Generate\w+|CustomWorldGenLakes)\(',l):
            cal=m[1] or m[2]
            if cal in ['generateLeavesAround','generateMoorGrass','generateWater']:continue
            args=','.join(re.findall(r'MFQM\.(\w+Block)|(?!)',l))
            opt=re.search(r', (true|false|\d+)\);',l)
            variant=args+(':'+opt[1] if opt else '')
            groups[n,flags,biome,cal,variant].append(i)
        for output in writer(l):
            groups[n,flags,biome,'inline',output].append(i)
    if not any(k[0]==n for k in groups):groups[n,'UNKNOWN','UNKNOWN','none',''].append(methods[n][0])
rows=[]
by=collections.defaultdict(list)
def join(items):return '|'.join(sorted(set(items))) or 'UNKNOWN'
def emit(dim,bio,conf,entry,title,writes,extra,proof,variant='',state='候选入口，未移植',rate='UNKNOWN/区块',height='UNKNOWN',condition='UNKNOWN',shape='UNKNOWN',entity='UNKNOWN',priority='待排'):
    code='W%03d'%(len(rows)+1)
    ids={mapping[v.split('@')[0]] for v in writes if v.split('@')[0] in mapping}
    for key in ids:by[key].append(code)
    rows.append([code,title,dim,bio,conf,entry,variant or '-',rate,height,condition,shape,join(writes),extra,entity,join('mfqm:'+k for k in ids),proof,state,priority])
for (n,flags,bio,cal,var),loc in groups.items():
    dim={'generateSurface':'主世界','generateCustom':'CWG/TF/兼容','generateNether':'下界','generateEnd':'末地'}.get(n,'兼容/'+n[8:])
    entry='generate>'+n+'>'+cal
    proof='CustomWorldGen:'+','.join(map(str,loc))
    if cal=='generateGravelPit':
        emit(dim,'Hills/BoP MineralBiomes','GenGP=true',entry,'松软砾石坑',{'SoftGravelBlock@0','SoftGravelBlock@1','gravel@0','stone@0','air@0'},'无',proof+';3140-3245;PC4684/5048','','试点 PARTIAL','合格且未互斥区块 1/52','69..100+偏移','八点支撑/非水/净空','群5..14，半径10..24','无','本轮')
        continue
    seen=set()
    writes={var} if cal=='inline' else set() if cal=='none' else collect(cal,seen)
    if cal=="generateMorass":writes.update(collect("generateWater",seen))
    if cal=="generateBog":writes.update(collect("generateMoorGrass",seen))
    if "JungleQuicksandBlock" in var:writes.update(collect("generateLeavesAround",seen))
    for field in var.split(':')[0].split(','):
        if field in mapping and cal!='inline':writes.add(field+'@?')
    sub=cal.removeprefix('generate').removeprefix('Generate')
    name=names.get(sub,{'inline':'就地写入','none':'无明确写入'}.get(sub,'环境变体'))+' '+sub
    conf=join(k+'='+cfg.get(k,'UNKNOWN') for k in flags.split('/'))
    detail={'generateSnow':'1','generateLarvae':'2','generateWaxTree':'3'}.get(cal,'待排') if dim=='主世界' else '待排'
    emit(dim,bio,conf,entry,name,writes,join(seen-{cal}),proof,var,
         '空实现' if n=='generateEnd' else '兼容候选' if '兼容' in dim else '静态入口待复核',priority=detail,entity='Skeleton/Zombie 刷怪笼' if cal=='GenerateDesertTombs' else 'UNKNOWN')
for title,dim,conf,start,end in [('神庙陷阱','主世界','GenTempleQS',75,79),('群系泥浆替换','主世界','BoP',81,98),('蜂蜜替换','下界','GenHoney2',106,130),('泥与焦油替换','TBL','TBL',132,185)]:
    text=src('CustomGenerationEvent').splitlines()[start-1:end]
    emit(dim,'UNKNOWN',conf+'='+cfg.get(conf,'UNKNOWN'),'Post>populateChunk',title,set().union(*(writer(l) for l in text)),'UNKNOWN','CustomGenerationEvent:'+str(start),'','后处理待复核')
# Reviewed composites retain subcall lines and each output, without counting decorators as scenes.
assert rows[164][1]=='松软砾石坑' and len(rows)==195
index={int(r[0][1:]):r for r in rows}
for group,title in [
    ([75,76,77,78,79,80,81,82,83,84],'WLD 地下替换与填料'),
    ([102,103],'ABC4 石砂替换'),([59,60,61],'深地崖壁焦油组'),([71,72,73],'深暗崖壁焦油组'),
    ([97,98,99],'WLD 崖壁焦油组'),([110,111,112],'ABC2 崖壁焦油组'),
    ([155,156,157],'密网及洞网'),([158,159],'幼虫层与伴生网'),([174,173,175],'松软流沙与崖壁围岩')]:
    target=index[group[0]]
    target[1]=title
    for slot in [5,6,11,12,14,15]:
        target[slot]=join(v for k in group for v in index[k][slot].split('|') if v not in ['-','UNKNOWN'])
    for k in group[1:]:del index[k]
for k,r in index.items():
    if k in (2,3,4):r[16]='空实现'
    if r[4]=='UNKNOWN=UNKNOWN':r[4]='UNKNOWN'
    if 'CustomWorldGenLakes' in r[5]:
        r[10]='16×16×8 掩膜叠加，按模式修边'
        r[11]=r[11].replace('TarBlock@?','TarBlock@0')
        r[9]='下半边界实心或同液，检查上层液体'
    if k in (148,151,154,158,160):
        r[7:11]={
            148:['约1/750 尝试/候选区块','61..70+偏移再减8..16','沙漠地表','墓穴含刷怪笼'],
            151:['1/85 尝试/合格区块，最多52次','68..75+偏移','jngT 0或3','树形，尺寸待核'],
            154:['1/75 尝试/候选区块','96+偏移向下到17','UNKNOWN','75..84 次候选'],
            158:['sT 0/1/2/3 分母150/75/100/150 每候选区块','96+偏移向下','地面且上方非液体','R5..9，伴生网入参8R'],
            160:['sT 0/1/2 分母60/60/30 每候选区块','96..61+偏移，下移1','雪或雪块，上方非液体','R5..24，20..29次候选']}[k]
    if k in (154,163,170,171,172,174,191):r[3]='UNKNOWN'
    if k in (75,102):r[4]='UNKNOWN'
    if k==191:r[4]='GenHPClay=true，沉陷分支另查GenSClay'
    if k==11:r[11]=r[11].replace('SoftGravelBlock@?','SoftGravelBlock@1')
    if k==162:r[13]='TileEntityLure → EntityCreature'
    if k==192:r[9]='field_150335_W 上为 field_150322_A，检查原陷阱结构'
rows=list(index.values())
by.clear()
for r in rows:
    for field in r[14].split('|'):
        if field.startswith('mfqm:'):by[field[5:]].append(r[0])

def save(name,header,body):
    with (out/(name+'.csv')).open('w',encoding='utf-8-sig',newline='') as f:
        w=csv.writer(f,lineterminator='\n');w.writerow(header.split());w.writerows(body)
save('WORLDGEN','编号 中文场景 维度 群系线索 配置线索及声明默认值 入口 变体参数 频率 高度 基底邻域 尺寸 写入候选及meta 附属调用 实体 现代映射 证据 状态 顺序',rows)
legacy={b['id']:b for b in cat}
reg={r['registry_id'].split(':')[1] for r in csv.DictReader(open('reconstruction/manifest/MODERN_REGISTRY.csv')) if r['kind']=='BLOCK'}
materials={r['registry'].split(':')[-1]:r for r in csv.DictReader(open('research/ora-master-001-d/ledger/materials.csv'))}
stacks=collections.defaultdict(list)
for it in csv.DictReader(open('reconstruction/manifest/ORIGINAL_CREATIVE_OUTPUT.csv')):
    stacks[it['owner']].append(it['damage'])
blocks=[]
for key in sorted(reg|legacy.keys()):
    b=legacy.get(key,{})
    old=b.get('legacy_id','现代新增')
    mat=materials.get(old,{})
    states=res/('assets/mfqm/blockstates/'+key+'.json')
    variants=json.loads(states.read_text()).get('variants',{}) if states.exists() else {}
    todo={'lure_block':'引诱生物寻路与方块实体','larvae':'幼虫更新、空中挖掘与网','soft_gravel':'专属滑移与装备','tendrils':'卷须贴图','meat_wall':'动画与吸附','blossom':'动画与吸附','temp_vore':'交互临时格','temp_meat':'交互临时格'}.get(key,'逐态核验')
    for state in variants or ['UNKNOWN']:
        cls=b.get('legacy_class','-')
        source={'temp_meat':'肉壁交互','temp_vore':'植物墙交互','dev_test_block':'现代测试','gas':'酸反应专项','liquid_mire':'稳定液态泥潭更新待查'}.get(key,'UNKNOWN')
        candidates=join(by[key]) if by[key] else source
        if key=='soft_gravel' and state=='variant=0':candidates='W165'
        blocks.append([old,cls,join(stacks[cls]),key if key in reg else '旧版独有',state or '默认',candidates,mat.get('category',b.get('kind','UNKNOWN')),mat.get('fragment','UNKNOWN') or 'UNKNOWN',b.get('profile','UNKNOWN'),'已注册，完整性未知' if key!='soft_gravel' else '碰撞分层 PARTIAL','PitTests' if key=='soft_gravel' else 'UNKNOWN',todo,'场景复查' if by[key] else '独立来源专项'])
save('BLOCK_COVERAGE','旧注册 旧类 旧创造damage候选 现代键 blockstate键 所属场景候选不分态 类别 机制索引 现代配置 现状 测试 缺口 排期',blocks)
print(len(rows),len(reg),len(legacy),len(blocks),sorted((reg|legacy.keys())-{k for k in by if by[k]}))
