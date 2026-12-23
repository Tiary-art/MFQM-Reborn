"""Run from dev-007-pair with local YSM, maid and private Pair JARs."""
import shutil
import subprocess
import sys
from pathlib import Path
from tempfile import TemporaryDirectory
from zipfile import ZipFile

ysm, maid, private = map(Path, sys.argv[1:])
with ZipFile(maid) as t, ZipFile(ysm) as y:
    prefix = 'com/github/tartaricacid/touhoulittlemaid/compat/ysm/event/'
    symbols = {prefix + name for name in ('OpenYsmMaidScreenEvent', 'YsmMaidClientTickEvent')}
    assert all(name + '.class' in t.namelist() for name in symbols)
    for name in y.namelist():
        if name.endswith('.class'):
            data = y.read(name)
            symbols = {s for s in symbols if s.encode() not in data}
            if not symbols:
                break
    assert not symbols, symbols
    print('PASS maid event references (static only)', flush=True)

with TemporaryDirectory() as temp:
    root = Path(temp)

    def install(source, name):
        shutil.copyfile(source, root / name)

    def expect(label, code):
        result = subprocess.run([sys.executable, 'check265.py', temp], capture_output=True)
        if result.returncode != code or result.stderr:
            raise RuntimeError((label, result.stdout, result.stderr))
        print('PASS', label, flush=True)

    install(ysm, 'y.jar')
    install(maid, 'm.jar')
    install('mfqm-dev007-pair-public.jar', 'a.jar')
    expect('public', 0)
    install('../dev-007-ysm3/mfqm-dev007-ysm3-public.jar', 'b.jar')
    expect('duplicate MFQM rejected', 1)
    (root / 'a.jar').unlink()
    expect('snap adapter rejected', 1)
    install(private, 'b.jar')
    expect('private', 0)
    (root / 'y.jar').unlink()
    expect('missing YSM rejected', 1)
