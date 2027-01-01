"""Run from repository root with Java 17. Optional private JAR path as argument."""
from pathlib import Path
from zipfile import ZipFile
from subprocess import check_output
import sys

public=Path('dev-009-r2/mfqm-dev009r2-public.jar')
def inspect(path):
    with ZipFile(path) as jar:
        assert jar.testzip() is None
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
with ZipFile('dev-009-r1/mfqm-dev009r1-public.jar') as old:
    changed=[n for n,b in current.items() if old.read(n)!=b]
    assert set(current)=={n for n in old.namelist() if n.endswith('.class')}
    for n in changed:
        if n.split('/')[-1] in ('MoorBlocks$Mire.class','MoorSurface.class'): continue
        # javap -c without debug line tables, shifted by the added method.
        def instructions(jar):
            return check_output(['javap','-classpath',str(jar),'-p','-c',n[:-6].replace('/','.')])
        assert instructions(old.filename)==instructions(public),n
        print('same instructions:',n)
    print('binary differences vs R1:',changed)
