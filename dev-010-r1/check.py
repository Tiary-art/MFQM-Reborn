"""Compare the actual DEV010R1 jar(s) with R4. Run from repo root."""
import csv, json, re, sys
from pathlib import Path
from zipfile import ZipFile
from subprocess import check_output
root=Path("dev-010-r1")
public=root/"mfqm-dev010r1-public.jar"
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
        assert not any(n.startswith('trial/') or n.endswith(('.jar','.java','SecondTests.class','GasTests.class','TransportTests.class','FluidTests.class','PaleTests.class','LeaveTests.class','FloorTests.class','MireTests.class')) for n in z.namelist())
        if path==public: assert not any(n.endswith(('.png','.ogg')) for n in z.namelist())
        changed=set()
        count=0
        for n in old.namelist():
            if not n.startswith('assets/mfqm/blockstates/') or not n.endswith('.json'): continue
            if old.read(n)==z.read(n): continue
            changed.add(Path(n).stem)
            before=json.loads(old.read(n))['variants']
            after=json.loads(z.read(n))['variants']
            assert before.keys()==after.keys()
            for k,v in before.items():
                count+=1
                assert after[k]==[dict(model,y=(model.get('y',0)+r)%360) for model in (v if isinstance(v,list) else [v]) for r in range(0,360,90)],n
        assert changed==expected,changed^expected
        code=check_output(['javap','-p','-c','-classpath',str(path),'art.tiary.mfqm.content.LegacyFluids$MaterialType$1'],text=True)
        assert 'NatureSprites.still' in code
        fluid=check_output(["javap","-p","-c","-classpath",str(path),"art.tiary.mfqm.content.SafeMaterialFluid"],text=True)
        assert all(k in fluid for k in ["secondBatch:","sinkyUpdate:","fuseBed:","freezeBound:","react:","descend:","MoorSurface.mire","authorized:"])
        print(path.name,len(changed),'blocks',count,'state keys',sorted(changed))
        return {n:z.read(n) for n in z.namelist() if n.endswith('.class')}
classes=check(public)
if len(sys.argv)>1:
    assert classes==check(Path(sys.argv[1]))
    print(len(classes),'classes identical')
