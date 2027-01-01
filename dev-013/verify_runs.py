"""Check the saved fixture logs, without constraining the number of random successes."""
import gzip
import re
from pathlib import Path

logs = Path(__file__).parent / "logs"
def load(name):
    with gzip.open(logs / (name + ".log.gz"), "rt", errors="replace") as f:
        return f.read()

legacy = load("legacy")
assert "done" in legacy and "left " not in legacy
for i, direction in enumerate([0,1,2,3,0,2,3,1]):
    name, hole = ("Blossom","Vore") if i<4 else ("Meat","Meat")
    adjacent = ["BlockAir:0"]*4
    adjacent[direction] = f"Block{hole}Hole:0"
    assert f"Block{name}:{6+i%4} N E S W " + " ".join(adjacent) in legacy

for tag in ("public-first","public","private","reload"):
    trace = load(tag)
    read = tag=="reload"
    for key,hole in (("blossom","temp_vore"),("meat_wall","temp_meat")):
        for n in range(6,10):
            assert f"DEV13 reload={str(read).lower()} Block{{mfqm:{key}}}[variant={n}] -> Block{{mfqm:{hole}}}" in trace
    if read:
        assert "Block{mfqm:moor_grass}" in trace
        continue
    assert len(re.findall(r"DEV13 click \d up .* SUCCESS",trace))==6
    results = re.findall(r"DEV13 mode=(\d) variant=(\d) mined=(\d+) bees=(\d+) left=(\S+)",trace)
    assert len(results)==9
    for mode,variant,mined,bees,left in results:
        assert int(mined)==(32 if variant=="0" else 1)
        assert 0<=int(bees)<=int(mined)
        if mode=="2" or variant!="0":
            assert int(bees)==0
        assert ("mfqm:honey" in left)==(mode=="0" and variant=="2")
    assert trace.count("DEV13 minecraft:bee")==sum(int(row[3])>0 for row in results)
    print(tag, "bee counts (32 each):", [row[3] for row in results if row[1]=="0"])
