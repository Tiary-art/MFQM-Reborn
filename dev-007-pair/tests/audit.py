"""Read public signatures without running YSM. Run from dev-007-pair."""
import hashlib
from pathlib import Path
import re
import subprocess
import sys
import zipfile

ysm = Path(sys.argv[1])
assert hashlib.sha256(ysm.read_bytes()).hexdigest() == '25b5e902b96f4c298690208f8b433cbc31737c23f87590354dbd86f00207bc8f'
classes = ['oo0o0oOo0O0o00o0oO0O0OO0','o0O0oOooOo0OoOo0oOo00O00','oOo00OoOO00O000ooO0Oo00o','oOo0oO0OOo0ooOoo0oOo0oOo','Oo0o0o0o0OOo0000ooo00o00','O0OO0oooo0oO0oOOo0OOooO0']
out = subprocess.check_output(['javap','-public','-classpath',str(ysm),*['com.elfmcys.yesstevemodel.'+c for c in classes]],text=True)
src = Path('java/Pair.java').read_text()
methods = re.findall(r'getMethod\("([Oo0]+)"',src)
assert len(methods)==11
for name in methods:
    assert ' '+name+'(' in out,name
print('PASS public method names, no class loading',len(methods))
with zipfile.ZipFile('mfqm-dev007-pair-public.jar') as z:
    names=set(z.namelist())
    assert not z.testzip()
    assert {'pair/Pair.class','pair/Atlas.class','dev007/MaidCoat.class','pose7.js'}<=names
    assert not any(n.endswith(('.jar','.ogg')) or 'r2afixture' in n or 'builtin/' in n or n.startswith('com/') for n in names)
    with zipfile.ZipFile('../dev-007-r21/mfqm-dev007-r21-public.jar') as ref:
        for n in names:
            if n.startswith(('assets/','dev007/','dev004/','art/tiary/mfqm/')) and not n.endswith('/'):
                assert ref.read(n)==z.read(n),n
    print('PASS package',len(names),'entries; compared existing assets, maid, dev004, mfqm classes')
