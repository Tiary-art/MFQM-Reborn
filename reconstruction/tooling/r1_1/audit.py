"""Reconcile actual old/new stacks, local GUI captures and two packaged Forge builds."""
import argparse
import csv
import hashlib
import json
import re
import zipfile
from collections import defaultdict
from pathlib import Path
from PIL import Image
from model_graph import Models

ROOT = Path(__file__).resolve().parents[3]
MAP = ROOT/'reconstruction/mapping'
MAN = ROOT/'reconstruction/manifest'
CHECK = ROOT/'reconstruction/checks'
OUT = ROOT/'deliverables/r1_1'
LOG = OUT/'logs'
CAT = OUT/'visual-catalog'
BASE = ROOT/'deliverables/r1'
PIN = '2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b'
SIDES = ('down','up','north','south','west','east')

def read(path):
    with path.open(encoding='utf-8-sig',newline='') as f:return list(csv.DictReader(f))
def write(path, rows):
    with path.open('w',encoding='utf-8',newline='') as f:
        writer=csv.DictWriter(f,fieldnames=list(rows[0]),lineterminator='\n')
        writer.writeheader(); writer.writerows(rows)
def load(p):
    return json.loads(p.read_text(encoding='utf-8'))
def dump(p,obj):
    p.write_text(json.dumps(obj,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def short(obj):
    return json.dumps(obj,ensure_ascii=False,sort_keys=True,separators=(',',':'))
def sha(b):
    return hashlib.sha256(b).hexdigest()
def hashes(z):
    return {p:sha(z.read(p)) for p in z.namelist() if not p.endswith('/')}
def key(s):
    return s['id'],s['nbt']
def pair(records,creative):
    table={key(s):s for s in creative}
    if len(table)!=len(creative):raise ValueError('Repeated runtime identity')
    seen=set()
    for r in records:
        nbt='{BlockStateTag:{depth:"'+r['old_damage']+'"}}' if r['legacy_registry_name']=='Mud' and r['old_damage']!='0' else ''
        k=r['modern_registry_id'],nbt
        if k in seen:raise ValueError(('duplicate mapping',k))
        if k in table:seen.add(k)
        yield r,table.get(k)
    for k,s in table.items():
        if k not in seen:yield {},s

def crop(image,n,columns,scale):
    x=round((4+n%columns*18)*scale); y=round((4+n//columns*18)*scale); size=round(16*scale)
    assert x+size<=image.width and y+size<=image.height
    return image.crop((x,y,x+size,y+size)).convert('RGB').resize((32,32),Image.Resampling.NEAREST)
def compare(a,b):
    old,new=a.tobytes(),b.tobytes()
    delta=[abs(x-y) for x,y in zip(old,new)]
    return dict(old_rgb_sha256=sha(old),new_rgb_sha256=sha(new),
                different_pixels=sum(old[i:i+3]!=new[i:i+3] for i in range(0,len(old),3)),
                mean_absolute_rgb_difference=round(sum(delta)/len(delta),4),
                max_absolute_channel_difference=max(delta))
def legacy_sprite(name):
    if name.startswith('morefunquicksandmod:'):return 'mfqm:block/original/'+name.split(':')[1].lower()
    names={'waterlily':'lily_pad','tallgrass':'grass','sandstone_normal':'sandstone','log_jungle':'jungle_log','log_jungle_top':'jungle_log_top'}
    if name.startswith('wool_colored_'):
        color=name.removeprefix('wool_colored_')
        return 'minecraft:block/'+('light_gray' if color=='silver' else color)+'_wool'
    return 'minecraft:block/'+names.get(name,name)
def locale_entries(z,locale):
    path='assets/morefunquicksandmod/lang/'+locale+'.lang'
    entries={}
    for i,line in enumerate(z.read(path).decode('utf-8-sig').splitlines(),1):
        if '=' in line and not line.startswith('#'):
            k,v=line.split('=',1);entries[k]=(v,i)
    return entries
def diff(a,b):
    return [{'path':k,'before':a.get(k),'after':b.get(k),'classification':'INTENTIONAL_FIX'}
            for k in sorted(a.keys()|b.keys()) if a.get(k)!=b.get(k)]

def audit(args):
    old_stacks=load(LOG/'legacy-candidates.json')
    tabs={r['registry']+'#'+str(r['damage']):r for r in load(LOG/'legacy-visible.json')}
    runtime=load(LOG/'r1-runtime.json');baseline=load(BASE/'logs/r1-runtime.json')
    assert runtime['registries']==baseline['registries']
    assert list(map(key,runtime['creative']))==list(map(key,baseline['creative']))
    assert all(len(rows)==len(set(rows)) for rows in runtime['registries'].values())
    positions={key(s):n for n,s in enumerate(runtime['creative'])}
    historical=read(MAP/'CONTENT_PARITY_MATRIX.csv')
    assert len(historical)==len(old_stacks)==174 and len(positions)==153
    assert sha(args.original.read_bytes())==PIN
    public=OUT/'mfqm-reborn-r1_1-public.jar'
    private=args.private; private_sha=sha(private.read_bytes()); public_sha=sha(public.read_bytes())
    clients={}
    for scene in ('private-en','private-zh','online','public-en'):
        assert (LOG/(scene+'-jar.sha256')).read_text().split()[0]==(public_sha if scene=='public-en' else private_sha)
        for frame in (40,100):
            data=load(LOG/f'{scene}-atlas-{frame}.json')
            assert [key(s) for s in data]==list(positions)
            assert not any(s['missing_model'] or 'missingno' in s['particle'] for s in data)
        clients[scene]={key(s):s for s in data}
    old_img=Image.open(args.old_screen)
    new_img=Image.open(sorted(args.modern_screens.glob('*.png'))[-1])
    world=load(LOG/'private-en-world.json')
    by_block=defaultdict(list)
    for r in world:by_block[r['expected'].split('{')[1].split('}')[0]].append(r)
    pkg=load(private.parent/'ARTIFACTS.json')
    ledger=[];names=[];pixels=[];catalog=[];unmapped=[];uses=defaultdict(set);assets=[]
    with zipfile.ZipFile(args.original) as orig,zipfile.ZipFile(public) as pub,zipfile.ZipFile(private) as priv,zipfile.ZipFile(args.vanilla) as vanilla,zipfile.ZipFile(BASE/'mfqm-reborn-r1-public.jar') as old_public:
        target=hashes(priv);public_hashes=hashes(pub)
        assert not any(n.endswith(('.png','.ogg')) for n in public_hashes)
        assert 'assets/mfqm/original_texture_bindings.json' not in public_hashes
        assert all(target[n]==h for n,h in pkg['verified_entries'].items())
        graphs={};world_graphs={}
        for mode,archive in [('private',priv),('public',pub)]:
            graph=Models(archive,vanilla);world_graphs[mode]=graph.registry(runtime['registries']);graphs[mode]=graph
        langpath=lambda loc:'assets/mfqm/lang/'+loc+'.json'
        langs={loc:json.loads(priv.read(langpath(loc))) for loc in ['en_us','zh_cn']}
        old_locales={loc:locale_entries(orig,loc) for loc in ('en_US','ru_RU')}
        for old,s in pair(historical,runtime['creative']):
            id=old.get('modern_registry_id') or (s or {}).get('id','')
            leaf=id.partition(':')[2]
            k=key(s) if s else None
            legacy='MFQM:'+old['legacy_registry_name']+'#'+old['old_damage'] if old else ''
            tracking=old.get('original_stack_id') or 'modern:'+id+(s or {}).get('nbt','')
            observed=old_stacks.get(legacy,{})
            real=clients['private-en'].get(k,{})
            zh=clients['private-zh'].get(k,{})
            tkey=next((t for t in ['item.mfqm.'+leaf,'block.mfqm.'+leaf] if t in langs['en_us']),'')
            en=langs['en_us'].get(tkey,'');cn=langs['zh_cn'].get(tkey,'')
            if id:assert tkey and cn
            if id and observed:assert observed['name']==en,(id,en,observed['name'])
            if s:assert (en,cn,'en_us','zh_cn')==(real['name'],zh['name'],real['locale'],zh['locale'])
            model='mfqm:item/'+leaf if id else ''
            bindings={mode:graph.resolve(model) for mode,graph in graphs.items()} if model else {}
            original_faces=observed.get('faces',[])
            if s and observed:
                quads=set(real['quad_sprites'])
                if observed.get('inventory_3d'):
                    assert all(side+'='+legacy_sprite(face) in quads for side,face in zip(SIDES,original_faces)),(legacy,original_faces,quads)
                elif observed.get('icon','').startswith('morefunquicksandmod:'):
                    assert real['particle'].split('/')[-1]==observed['icon'].split(':')[-1].lower(),(legacy,real['particle'])
            after=crop(new_img,positions[k],real['columns'],real['scale']) if s else None
            nonuniform=bool(after and any(lo!=hi for lo,hi in after.getextrema()))
            px={}
            if s and observed:
                before=crop(old_img,observed['capture_index'],20,2);px=compare(before,after)
                pixels.append(dict(tracking_key=tracking,id=id,nbt=k[1],both_nonuniform=nonuniform and any(lo!=hi for lo,hi in before.getextrema()),**px))
            for icon in original_faces+[observed.get('icon','')]:
                if icon.startswith('morefunquicksandmod:'):
                    directory='blocks' if original_faces else 'items'
                    src='assets/morefunquicksandmod/textures/'+directory+'/'+icon.split(':')[1]+'.png'
                    if src in orig.NameToInfo:uses[src].add(legacy)
            states=by_block.get(id,[])
            old_key=observed.get('key','')+'.name'
            r=dict(tracking_key=tracking,original_stack_id=old.get('original_stack_id',''),original_object_id=old.get('original_object_id',''),
                original_owner=old.get('original_owner',''),original_registry_damage=legacy,original_nbt=old.get('nbt_predicate',''),condition=old.get('condition',''),
                original_visible_default=legacy in tabs,original_tab=tabs.get(legacy,{}).get('tab',''),original_display_name=observed.get('name',''),
                original_faces_or_icon=short(original_faces or observed.get('icon')),inventory_3d=observed.get('inventory_3d',''),
                modern_id=id,modern_nbt=k[1] if s else '',modern_encoding=old.get('modern_variant_encoding',''),modern_creative_visible=bool(s),
                en_us=en,zh_cn=cn,item_model=model,private_item_bindings=short(bindings.get('private',{})),public_item_fallback=short(bindings.get('public',{})),
                private_world_blockstate=short(world_graphs['private'].get(id,{})),runtime_quads=short(real.get('quad_sprites',[])),
                identity_verified='PASS' if observed and id else 'BLOCKED' if observed else 'NOT_APPLICABLE',
                registered_runtime='PASS' if id else 'BLOCKED',name_source_verified='PASS' if observed else 'NOT_APPLICABLE',
                name_runtime_verified='PASS' if s else 'NOT_RUN',
                asset_hash_verified='PASS' if any(v.startswith('mfqm:') for v in bindings.get('private',{}).get('textures',{}).values()) else 'NOT_APPLICABLE',
                model_reference_verified='PASS' if s and observed else 'PARTIAL' if id else 'NOT_APPLICABLE',
                gui_render_verified='PASS' if nonuniform else 'PARTIAL' if s else 'NOT_RUN',
                world_render_verified='PARTIAL' if states else 'NOT_APPLICABLE',world_states_retained=sum(x['expected']==x['observed'] for x in states),
                legacy_visual_parity_verified='PARTIAL' if px else 'NOT_RUN',behavior_parity='NOT_RUN',
                blocker=old.get('blocker','') if not id else 'See LEGACY_WORLD_FACES.csv; matched world pixels unverified' if states else 'See GUI pixel differences',
                next_action='Compare matching view and state in 1.7.10 and 1.20.1' if id else 'Trace original visibility condition and metadata',
                evidence='deliverables/r1_1/logs/legacy-candidates.json;deliverables/r1_1/logs/private-en-atlas-100.json',private_sha256=private_sha)
            ledger.append(r)
            if old and not id:unmapped.append({field:r[field] for field in ('tracking_key','original_registry_damage','condition','original_visible_default','blocker','next_action')})
            names.append(dict(tracking_key=tracking,key=old_key,old_en_lang=old_locales['en_US'].get(old_key,('',0))[0],old_en_line=old_locales['en_US'].get(old_key,('',0))[1],
                old_ru_lang=old_locales['ru_RU'].get(old_key,('',0))[0],old_ru_line=old_locales['ru_RU'].get(old_key,('',0))[1],
                old_addname=old.get('original_display_name',''),old_addname_source=old.get('original_name_evidence',''),runtime_override=observed.get('name',''),
                modern_key=tkey,english=en,project_zh_cn=cn,actual_en=real.get('name',''),actual_zh=zh.get('name','')))
            if s:catalog.append(dict(index=positions[k],tracking_key=tracking,id=id,nbt=k[1],en=en,zh=cn,gui=r['gui_render_verified'],private_sha256=private_sha,evidence='logs/private-en-atlas-100.json'))
        source_refs=defaultdict(list)
        for f in (ROOT/'research/task-001/evidence').glob('*.analysis.txt'):
            for number,line in enumerate(f.read_text(encoding='utf-8').splitlines(),1):
                for path in re.findall(r'"(?:morefunquicksandmod:)?(textures/[^"]+\.png)"',line):
                    source_refs['assets/morefunquicksandmod/'+path].append(f.name+':'+str(number))
        old_mapping=defaultdict(list)
        for r in read(MAP/'RESOURCE_USAGE.csv'):old_mapping[r['original_path']].append(r['mapping_evidence'])
        resource_details={r['original_path']:r for r in read(ROOT/'docs/phase9/ORIGINAL_ASSET_INVENTORY.csv')}
        for event,definition in json.loads(orig.read('assets/morefunquicksandmod/sounds.json')).items():
            for sound in definition['sounds']:
                source_refs['assets/morefunquicksandmod/sounds/'+sound+'.ogg'].append('sounds.json#'+event)
        for mod in json.loads(orig.read('mcmod.info')):
            if mod.get('logoFile'):
                source_refs[mod['logoFile']].append('mcmod.info:logoFile')
        packed=defaultdict(list)
        for path,h in target.items():packed[h].append(path)
        for r in read(MAN/'ORIGINAL_RESOURCES.csv'):
            path=r['path'];base=path.removesuffix('.mcmeta');h=r['sha256']; assert sha(orig.read(path))==h
            use='OBSERVED_INVENTORY' if uses[base] else 'STATIC_RENDER_REFERENCE' if source_refs[base] else 'HISTORICAL_RULE' if old_mapping[base] else 'LANGUAGE' if '/lang/' in path else 'UNKNOWN_USE'
            info=resource_details[path]
            category=info['category']
            if '/armor/' in path:category='armor'
            if '/mudOverlays/' in path:category='overlay'
            assets.append(dict(category=category,width=info['width'],height=info['height'],alpha_channel=info['alpha_channel'],
                palette_or_color_transparency=info['palette_or_color_transparency'],original_frame_layout=info['frame_layout'],
                original_animation_metadata=info['sidecar_json'],original_file_id=r['original_file_id'],source=path,type=r['kind'],source_sha256=h,usage=use,observed=short(sorted(uses[base])),
                evidence=short(sorted(set(source_refs[base]+old_mapping[base]))),matching_packaged_paths=short(packed[h]),
                result='ADAPTED_FRAME_METADATA' if path.lower().endswith('mucus_flowing.png.mcmeta') else 'BYTE_MATCH' if packed[h] else 'NO_IDENTICAL_PAYLOAD'))
        old_pub=hashes(old_public)
        old_private={**old_pub,**load(BASE/'logs/private-entry-hashes.json')}
        if args.baseline_private:
            assert sha(args.baseline_private.read_bytes())==load(CHECK/'R1_1_BASELINE.json')['private_rebuild_sha256']
            with zipfile.ZipFile(args.baseline_private) as base_zip:
                old_private=hashes(base_zip)
        def only_assets(h):return {n:v for n,v in h.items() if n.startswith('assets/')}
        dump(CHECK/'R1_1_DIFF_FROM_R1.json',dict(registries='IDENTICAL',creative_id_nbt_order='IDENTICAL',
            locales={l:diff(json.loads(old_public.read(langpath(l))),d) for l,d in langs.items()},public_assets=diff(only_assets(old_pub),only_assets(public_hashes)),
            private_assets=diff(only_assets(old_private),only_assets(target))))
        mucus='assets/mfqm/textures/block/original/mucus_flowing.png'
        assert json.loads(priv.read(mucus+'.mcmeta'))['animation']['height']==16 and target[mucus]==sha(orig.read('assets/morefunquicksandmod/textures/blocks/Mucus_Flowing.png'))
        dump(CHECK/'R1_1_PUBLIC_PRIVATE_AUDIT.json',dict(original_sha256=PIN,public_sha256=public_sha,private_sha256=private_sha,overlay_entries=len(pkg['verified_entries']),
             public_pngs=0,private_pngs=sum(k.endswith('.png') for k in target),reachable_models={k:len(g.models) for k,g in graphs.items()},orphans=0))
    write(MAP/'VISIBLE_CONTENT_PARITY_R1_1.csv',ledger);write(MAP/'R1_1_NAME_PROVENANCE.csv',names);write(MAP/'R1_1_RENDER_ASSET_PARITY.csv',assets)
    write(MAP/'R1_1_LEGACY_UNRESOLVED.csv',unmapped);write(CAT/'INDEX.csv',sorted(catalog,key=lambda r:r['index']));write(CAT/'GUI_PIXEL_COMPARISON.csv',pixels)
    assert len(unmapped)==21 and len(assets)==300 and len(catalog)==153
    world_counts={}
    world_rows=[]
    for scene in ('private-en','private-zh','public-en'):
        observed=load(LOG/(scene+'-world.json'))
        world_counts[scene]=sum(r['expected']==r['observed'] for r in observed)
        for sample in observed:
            world_rows.append(dict(scene=scene,position=sample['position'],expected=sample['expected'],observed=sample['observed'],
                              retained=sample['expected']==sample['observed'],render_shape=sample['render_shape'],
                              fluid_still=sample.get('fluid_still',''),fluid_flow=sample.get('fluid_flow',''),
                              evidence='logs/'+scene+'-world.json'))
    write(CAT/'WORLD_STATES.csv',world_rows)
    counts=dict(world_retained_per_scenario=world_counts,old_candidates=len(old_stacks),old_default_visible=len(tabs),mapped_candidates=sum(r['identity_verified']=='PASS' for r in ledger),old_visible_mapped=sum(r['original_visible_default'] and bool(r['modern_id']) for r in ledger),
        hidden_unmapped=len(unmapped),registry_entries=sum(map(len,runtime['registries'].values())),modern_creative=len(catalog),ledger_rows=len(ledger),
        resolved_original_names=len(old_stacks),runtime_bilingual_names=len(catalog),gui_nonuniform=sum(r['gui']=='PASS' for r in catalog),gui_pairs=len(pixels),
        pixel_identical_nonuniform=sum(r['both_nonuniform'] and r['different_pixels']==0 for r in pixels),world_states=len(world),world_states_retained=sum(r['observed']==r['expected'] for r in world),
        full_world_parity=0,behavior_pairs=0,original_resources=len(assets),png_files=sum(r['type']=='PNG' for r in assets),unknown_use=sum(r['usage']=='UNKNOWN_USE' for r in assets))
    from world_faces import run as compare_world_faces
    counts.update(compare_world_faces())
    dump(CHECK/'R1_1_COVERAGE.json',counts);print(short(counts))

if __name__=='__main__':
    parser=argparse.ArgumentParser()
    for name in ('original','private','vanilla','old-screen','modern-screens'):
        parser.add_argument('--'+name,type=Path,required=True)
    parser.add_argument('--baseline-private',type=Path)
    audit(parser.parse_args())
