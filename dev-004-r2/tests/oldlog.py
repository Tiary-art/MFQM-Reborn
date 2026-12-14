from pathlib import Path
import json, sys

rows = json.loads(Path(sys.argv[1]).read_text())
for r in rows:
    if r[0] in ("pre", "post", "bubble") or r[0] == "sound" and 179 <= r[1] < 225:
        print(*r)
