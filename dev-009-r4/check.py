"""Run from repository root with Java 17. Optional private JAR path as argument."""
from pathlib import Path
from zipfile import ZipFile
from subprocess import check_output
import sys

public=Path('dev-009-r4/mfqm-dev009r4-public.jar')
def inspect(path):
    with ZipFile(path) as jar:
        assert jar.testzip() is None
        assert jar.read("mfqm-morass-floor-r4.txt").strip()==b"DEV-009-R4"
        assert not any("FloorTests" in n for n in jar.namelist())
        assert not any(n.startswith("trial/") or n.endswith((".jar",".java",".ogg","SurfaceTests.class","EcologyTests.class")) or "MireTests" in n for n in jar.namelist())
        if path==public:
            assert not any(n.endswith(".png") for n in jar.namelist())
        classes={n:jar.read(n) for n in jar.namelist() if n.endswith('.class')}
    code=check_output(['javap','-classpath',str(path),'-c','art.tiary.mfqm.content.MoorBlocks$Mire'],text=True)
    assert 'm_7892_' in code and code.count('MoorSurface.mireContact:')==1 and 'MoorSurface.weather:' in code
    print(path.name,len(classes),'classes, contact and weather present')
    return classes

current=inspect(public)
if len(sys.argv)>1:
    assert current==inspect(Path(sys.argv[1]))
    print('public/private bytecode identical')
with ZipFile('dev-009-r3/mfqm-dev009r3-public.jar') as old:
    assert set(old.namelist()).issubset(set(ZipFile(public).namelist()))
    changed=[n for n,b in current.items() if n not in old.namelist() or b!=old.read(n)]
    print(changed)
    assert all(n.split('/')[-1].split('$')[0].split('.')[0] in
               ('MoorBlocks','MoorSurfaceGameTests') for n in changed)
code=check_output(['javap','-p','-c','-classpath',str(public),'art.tiary.mfqm.content.MoorSurface'],text=True)
assert 'originalContact' not in code and 'MoorRuptures.outcome:' in code and 'MoorRuptures.schedule:' in code
for suffix in ('','$Mire','$WetPeat'):
    def instructions(r):
        return check_output(['javap','-p','-c','-classpath',f'dev-009-r{r}/mfqm-dev009r{r}-public.jar',
                             'art.tiary.mfqm.content.MoorBlocks'+suffix],text=True)
    assert instructions(3)==instructions(4)
print("Mire, WetPeat and outer instructions unchanged")
rows=Path('dev-009-r4/logs/original.txt').read_text().splitlines()
assert len(rows)==len(set(rows))==80
for line in rows:
    side,solid,i,height=line.split('|')
    if solid=='false' and int(i)<9: assert abs(float(height)-.51)<1e-6
    else: assert height=='empty'
print('80 legacy collision calls OK')
