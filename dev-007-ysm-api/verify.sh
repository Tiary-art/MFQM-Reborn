#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
old=$1
snap=$2
classpath=$3
check() {
  [[ $(sha256sum "$1" | cut -d' ' -f1) == "$2" ]] || exit 2
}
check "$old" 25b5e902b96f4c298690208f8b433cbc31737c23f87590354dbd86f00207bc8f
check "$snap" 2e199bb92487acd217304613ce5841461c32dec52c9b8f71ed412adf22af277e
python3 - "$old" "$snap" <<'PY'
from zipfile import ZipFile
import sys
names = ['api/rendering/event/RenderModelEvent','api/rendering/event/RenderLayerEvent',
         'api/model/event/RegisterModelLocatorEvent','event/api/SpecialPlayerRenderEvent']
for path, count in zip(sys.argv[1:], [0,4]):
    with ZipFile(path) as jar:
        classes = [n for n in jar.namelist() if n.endswith('.class')]
        found = [n for n in names if 'com/elfmcys/ysm/'+n+'.class' in classes]
        print(len(classes), 'classes;', len(found), 'snapshot events')
        if len(found) != count:
            raise SystemExit(1)
PY
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 17 -proc:none -cp "$snap:$classpath" -d "$out" SnapshotContract.java
echo "PASS compile only; no client or extension loaded"
