"""Compare the actual DEV014 jar(s) with R4. Run from repo root."""
import csv, json, re, sys
from pathlib import Path
from zipfile import ZipFile
from subprocess import check_output
root=Path("dev-014-r1")
public=root/"mfqm-dev014r1-public.jar"
old=ZipFile("dev-009-r4/mfqm-dev009r4-public.jar")
expected=set()
for row in csv.reader(open("dev-006/tabs.csv",encoding="utf8")):
    if row[0]!="materials": continue
    key=re.sub(r'_\d+$','',row[1].split(':')[0])
    if key.startswith("honeycomb") or key=="larvae": continue
    expected.add({"soft_ash":"soft_snow","mineral_clay":"brown_clay"}.get(key,key))
def check(path):
    with ZipFile(path) as z:
        assert z.testzip() is None
        assert 'mfqm-morass-floor-r4.txt' in z.namelist()
        assert not any(n.startswith('trial/') or n.endswith(('.jar','.java','SecondTests.class','PlantTests.class','HarvestTests.class','HazardTests.class','GasTests.class','TransportTests.class','FluidTests.class','PaleTests.class','LeaveTests.class','FloorTests.class','MireTests.class','BeeTests.class','WallTests.class')) for n in z.namelist())
        if path==public: assert not any(n.endswith(('.png','.ogg')) for n in z.namelist())
        assert not any(n.startswith("assets/minecraft/") for n in z.namelist())
        for kind in ("block","item"):
            name=f"assets/mfqm/models/{kind}/moor_grass.json"
            assert z.read(name)==Path("forge-1.20.1/src/main/resources",name).read_bytes()
            model=json.loads(z.read(name))
            assert model["textures"]["grass"]=="minecraft:block/grass"
            assert len(model["elements"])==(2 if kind=="block" else 1)
            for plane in model["elements"]:
                assert plane["from"][1]==0 and plane["to"][1]==11
                assert len(plane["faces"])==2
                for face in plane["faces"].values():
                    assert face["tintindex"]==0 and not face.get("rotation")
                    a,b,c,d=face["uv"]
                    assert (a,c)==(0,16)
                    for scale in (1,2,4):
                        # One marker per physical row. Sample from the blade tip to the base.
                        rows=list(range(16*scale))
                        samples=[rows[int(scale*b+(y+.5)*(d-b)/11)] for y in range(11*scale)]
                        assert samples==rows[:11*scale]
            print(path.name,kind,"marked rows 16/32/64 OK")
        changed=set()
        count=0
        for n in old.namelist():
            if not n.startswith('assets/mfqm/blockstates/') or not n.endswith('.json'): continue
            if old.read(n)==z.read(n): continue
            if Path(n).stem=='honeycomb':
                base=json.loads(old.read(n))['variants']
                assert json.loads(z.read(n))['variants']==dict(base, **{'variant=3':base['variant=2']})
                continue
            changed.add(Path(n).stem)
            before=json.loads(old.read(n))['variants']
            after=json.loads(z.read(n))['variants']
            if Path(n).stem=='wax':
                before={f'variant={i}':dict(model='mfqm:block/wax'+(str(min(4,i//3)) if i>=3 else '')) for i in range(16)}
            assert before.keys()==after.keys()
            for k,v in before.items():
                count+=1
                assert after[k]==[dict(model,y=(model.get('y',0)+r)%360) for model in (v if isinstance(v,list) else [v]) for r in range(0,360,90)],n
        assert changed==expected,changed^expected
        code=check_output(['javap','-p','-c','-classpath',str(path),'art.tiary.mfqm.content.LegacyFluids$MaterialType$1'],text=True)
        assert 'NatureSprites.still' in code
        fluid=check_output(["javap","-p","-c","-classpath",str(path),"art.tiary.mfqm.content.SafeMaterialFluid"],text=True)
        assert all(k in fluid for k in ["secondBatch:","sinkyUpdate:","fuseBed:","freezeBound:","react:","descend:","MoorSurface.mire","authorized:"])
        for cls,markers in {
            "content.LegacyBlocks$Wax":["climate:", "soften:"],
            "content.MoorBlocks$Morass":["canSustainPlant"],
            "content.LegacyVariants$Meltable":["melts:", "SafeMaterialFluid.change:"],
            "content.LegacyVariants$Comb":["MoorSurface.fill:","releaseBee:"],
            "worldgen.GravelPit":["m_142674_(","supported:","Plan.commit:"],
            "content.FleshWalls$Hole":["hosted:", "RenderShape"],
            "content.FleshWalls$Flesh":["grow:", "descend:"],
            "content.LegacyVariants$Honey":["SafeMaterialFluid.change:"],
            "content.LegacyBlocks$Gas":["protectedHead:", "expose:", "RandomSource.m_188503_:", "first:"],
            "content.LegacyFluids$MaterialLiquid":["acidRequest:", "acidMeta:", "Gas.first:"],
            "registry.RestoredItems":["gas_mask","ArmorItem$Type.HELMET"],
        }.items():
            bytecode=check_output(["javap","-p","-c","-classpath",str(path),"art.tiary.mfqm."+cls],text=True)
            assert all(m in bytecode for m in markers),cls
            print(path.name,cls,"present")
        print(path.name,len(changed),'blocks',count,'state keys',sorted(changed))
        return {n:z.read(n) for n in z.namelist() if n.endswith('.class')}
classes=check(public)
if len(sys.argv)>1:
    assert classes==check(Path(sys.argv[1]))
    print(len(classes),'classes identical')
with ZipFile(public) as z:
    assert not any(n.startswith(("trial/","data/mfqm/forge/biome_modifier/")) or n.endswith(("PitTests.class","LayoutTests.class")) for n in z.namelist())
    pools=json.loads(z.read('data/mfqm/loot_tables/blocks/soft_gravel.json'))['pools']
    assert [item.get('weight') for item in pools[3]['entries']]==[5,4,16]
    assert [p['entries'][0]['name'] for p in pools]==['mfqm:soft_gravel','minecraft:gravel','mfqm:soft_gravel_1','minecraft:gravel','minecraft:clay_ball']
with ZipFile(root/'mfqm-dev014r1-worldgen.zip') as z:
    assert set(z.namelist())=={str(f.relative_to(Path('dev-014/pack'))) for f in (Path('dev-014/pack')).rglob('*') if f.is_file()}
    for path in z.namelist():
        assert z.read(path)==(Path('dev-014/pack')/path).read_bytes()
        json.loads(z.read(path))
print('pack, loot and isolation OK')
