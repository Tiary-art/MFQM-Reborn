"""Check the recorded vanilla probe run, never a claim about YSM geometry."""
from pathlib import Path
import re

rows = Path("logs/vanilla.log").read_text().splitlines()
assert "ysm=ABSENT sample=true trace=true" in rows[0]
events = [line for line in rows if line.startswith("tick=")]
times = [int(line.split()[0][5:]) for line in events]
assert times and all(b - a >= 20 for a, b in zip(times, times[1:]))
assert all("route=VANILLA result=CALLS" in line and "finiteXYZ=288 finiteUV=288" in line for line in events)
assert any("previous=SCREEN previousTicks=75" in line for line in rows)
assert any("stop=GATE_THIRD" in line for line in rows)
assert any("previous=THIRD previousTicks=60" in line and "stop=CALLS" in line for line in rows)
assert not any(219 <= t < 294 or 374 <= t < 434 for t in times)
assert any(t < 219 for t in times) and any(294 <= t < 374 for t in times) and any(t >= 434 for t in times)
assert rows[-1].startswith("EXIT ")
assert f"windows={len(times)} YSM=0 VANILLA={len(times)}" in rows[-1]
increments = [int(x) for line in rows for x in re.findall(r"windows=(\d+)", line.partition("delta=")[2])]
assert sum(increments) == len(times)
print("PASS vanilla paired windows",len(times),"menu and first person blocked, recovered, delta sum",sum(increments))
