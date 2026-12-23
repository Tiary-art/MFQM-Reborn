"""Count sampled draws only. No screenshots, player names or texture identifiers."""
from pathlib import Path
import re
import sys

for file in sys.argv[1:]:
    rows = Path(file).read_text().splitlines()
    windows = []
    for row in rows:
        if "MFQM-S3" in row and "events=" in row:
            windows.append({k:int(v) for k,v in re.findall(r"(\w+)=(\d+)",row)})
    print(Path(file).name)
    if not windows:
        print("NO WINDOWS")
        continue
    for field in ("events","captured","vertices","drawn","washed"):
        print(field, sum(row[field] for row in windows))
    print("max_dirty",max(row["dirty"] for row in windows),"last_dirty",windows[-1]["dirty"])
    print("vertices_per_capture",sorted(set(w["vertices"]/w["captured"] for w in windows if w["captured"])))
