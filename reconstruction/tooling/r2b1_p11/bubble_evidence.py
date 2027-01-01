import argparse, re, json, csv, collections, subprocess, hashlib
from pathlib import Path as P
doc=P('docs/r2b1-mud-p1_1');ev=doc/'evidence';ev.mkdir(parents=True,exist_ok=True)
def read(p):return list(csv.DictReader(open(p)))
def save(p,rs):
 with open(p,'w',newline='') as f:
  wr=csv.DictWriter(f,fieldnames=rs[0],lineterminator='\n');wr.writeheader();wr.writerows(rs)
cat=json.load(open('forge-1.20.1/src/main/resources/data/mfqm/legacy_block_catalog.json'))
methods={r['member_id']:r for r in read('reconstruction/manifest/ORIGINAL_METHODS.csv')}
names={c['legacy_class'] for c in cat}|{'MFQM','EntityRope','EntityLongStick','ItemLongStick','EntityBubble','RenderBubble'}
classes={m['owner'] for m in methods.values() if m['owner'].split('/')[-1] in names}
p=argparse.ArgumentParser(description='Run from repository root; keep the original JAR local.')
p.add_argument('--jar',type=P,required=True)
jar=p.parse_args().jar
assert hashlib.sha256(jar.read_bytes()).hexdigest()=='2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b'
dump=subprocess.check_output(['javap','-s','-p','-c','-classpath',str(jar),*sorted(c.replace('/','.') for c in classes)],text=True)
parts={};name=desc=owner=None
for line in dump.splitlines():
 match=re.search(r'(?:class|interface) ([\w.$]+)',line) if line.endswith('{') else None
 if match:owner=match[1].replace('.','/');continue
 if re.match(r'^  \S.*\(.*\).*;$',line):name=line.split('(')[0].split()[-1].split('.')[-1];desc=None
 if line.startswith('  static {};'):name='<clinit>'
 if line.startswith('    descriptor: '):desc=line.split(': ',1)[1]
 m=re.match(r'\s*(\d+):\s+(invoke\w+)\s+.*// .*',line)
 if m:parts[(owner,name,desc,m[1])]=line
edges=collections.defaultdict(list);out=[]
for edge in read('reconstruction/mapping/CALL_GRAPH.csv'):
 m=methods[edge['caller_id']];own=m['owner'];cls=own.split('/')[-1];op=edge['target_name'];meth=m['name']
 if own not in classes or not edge['opcode'].startswith('invoke'):continue
 if not ('Bubble' in op or op in ('Breaking','func_72921_c','func_147465_d','func_72980_b','func_72869_a','spawnParticle','playSuction','playSound') or (cls=='ItemLongStick' and meth in ('func_77648_a','func_77659_a') and op in ('func_71008_a','func_72838_d','func_71038_i'))):continue
 j=parts.get((own,meth,m['descriptor'],edge['offset']),'')
 if op not in j:continue
 row=dict(legacy_class=cls,method=meth,descriptor=m['descriptor'],offset=edge['offset'],called=op,target_descriptor=edge['target_descriptor'],original_method_id=m['member_id'],evidence=edge['evidence_ref'])
 out.append(row);edges[cls].append(row)
save(ev/'R2B2_CALL_SITES.csv',out)
rope=P('research/task-001/evidence/EntityRope.analysis.txt').read_text();ids=re.findall(r'MFQM\.(\w+)',next(l for l in rope.splitlines() if 'quicksandIDS = new' in l))
st=P('research/task-001/evidence/EntityLongStick.analysis.txt').read_text()
cases={int(x):s for x,s in re.findall(r'case (\d+): \{(.*?)(?=\d+:\s+case \d+:|\d+:\s+default:|\Z)',st,re.S)}
origres=[r['path'] for r in read('reconstruction/manifest/ORIGINAL_RESOURCES.csv')]
placed = {}
for row in read('reconstruction/mapping/CONTENT_PARITY_MATRIX.csv'):
    match = re.search(r'Name:"([^"]+)".*variant:"(\d+)"', row['modern_variant_encoding'])
    if match:
        placed[match.group(1), match.group(2)] = row['old_damage']
    elif row['modern_variant_encoding'] == 'default':
        placed[row['modern_registry_id'], '0'] = row['old_damage']
matrix=[];worldrows=read('docs/r2b1-mud-p1/MATERIAL_COATING_MATRIX.csv')
for w in worldrows:
 if w['object_kind']!='BLOCK':continue
 id=w['modern_id'].split(':')[-1];c=next((c for c in cat if c['id']==id),{});cls=c.get('legacy_class','NONE')
 rows=edges[cls];hook=lambda regex:sorted({r['method']+'@'+r['offset']+' '+r['called'] for r in rows if re.fullmatch(regex,r['called'])})
 e=[r for r in rows if 'Bubble' in r['called']];entity=[r for r in e if r['method']=='func_149670_a'];display=[r for r in e if r['method']=='func_149734_b'];indices=[i for i,f in enumerate(ids) if f==c.get('legacy_field')]
 idx=indices[-1] if indices else None;case=cases.get(idx,'')
 stick=('case '+str(idx)+' '+('spawnStickBubble' if 'spawnStickBubble' in case else 'no direct stick bubble in this case')+'; EntityRope:85; EntityLongStick:'+str(next((i for i,l in enumerate(st.splitlines(),1) if 'case '+str(idx)+':' in l),0))) if indices else 'not listed in original stick index'
 test='Compare idle / moving / submerged entity; air above or blocked; bare use vs stick; one vs two supported cells; record seed, tick, side, metadata and packet count.'
 tex=c.get('texture','');res=[p for p in origres if tex and re.search('/'+re.escape(tex)+r'(?:[0-9_s.-]|\.png)',p,re.I)]
 right=any(x['owner'].endswith('/'+cls) and x['name']=='func_149727_a' for x in methods.values())
 variant = re.search(r'variant=(\d+)', w['world_state'])
 old_damage = placed.get((w['modern_id'], variant[1] if variant else '0'))
 meta = ('Placement item damage '+old_damage+'; dynamic original world metadata UNKNOWN'
         if old_damage is not None else 'Original metadata mapping UNKNOWN')
 matrix.append(dict(modern_id=w['modern_id'],modern_state=w['world_state'],legacy_class=cls,old_metadata=meta,contact_sites=';'.join(r['method']+'@'+r['offset']+' '+r['called'] for r in entity) or 'UNKNOWN direct contact bubble',display_sites=';'.join(r['called']+'@'+r['offset'] for r in display) or 'UNKNOWN',surface_write_candidates=';'.join(hook('Breaking|func_72921_c|func_147465_d')) or 'UNKNOWN',right_click='original block activation declared; inspect method separately' if right else 'UNKNOWN bare-use effect',stick=stick,other_effects=';'.join(sorted({r['called'] for r in rows if 'Bubble' in r['called'] or r['called'] in ('func_72980_b','func_72869_a')})) or 'UNKNOWN',timing='Mire: recovery -2 above 5 else -1 above 0 per eligible update; display RNG lines 618–632' if id=='mire' else 'Exact duration and RNG order UNKNOWN; preserve call offsets',side_sync='Display callback client; item-on-block stick entity spawned server. Per-state packets UNKNOWN',resource_candidates=';'.join(res) or 'UNKNOWN',modern_entry='LegacyFluids.MaterialLiquid' if c.get('kind')=='VISCOUS' else ('SinkingBlock and subclasses' if c.get('kind')=='SINKING' else 'ModBlocks/LegacyBlocks'),test_plan=test,evidence='evidence/R2B2_CALL_SITES.csv; research/task-001/evidence/'+cls+'.analysis.txt' if c else 'ModBlocks.DEV_TEST_BLOCK',status='BYTECODE_CALLS_VERIFIED' if rows else 'NO_RELEVANT_DIRECT_CALL_VERIFIED',dynamic_bubble_surface='ORIGINAL_RUNTIME_NOT_RUN'))
save(doc/'R2B2_EVIDENCE_MATRIX.csv',matrix)
print('states',len(matrix),'confirmed static call sites',len(out),'classes',len(classes))
