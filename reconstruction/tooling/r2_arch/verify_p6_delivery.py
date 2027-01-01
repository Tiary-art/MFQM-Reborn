"""Verify the downloadable P6 bundle, model/texture provenance and the recorded acceptance run."""
import csv
import hashlib
import json
import re
import xml.etree.ElementTree as ET
import zipfile
from pathlib import Path

root = Path(__file__).resolve().parents[3]
bundle = root / "deliverables/r2-arch-p6"
logs = bundle / "logs"
record = json.loads((bundle / "ARTIFACTS.json").read_text(encoding="utf-8"))
def digest(data):
    return hashlib.sha256(data).hexdigest()

for name, artifact in record["artifacts"].items():
    assert digest((bundle / name).read_bytes()) == artifact["sha256"], name
public = bundle / "mfqm-reborn-r2-arch-p6-public.jar"
art = bundle / "mfqm-reborn-r2-arch-p6-original-assets.jar"
with (root / "docs/r2-arch-p6/ASSET_RIGHTS.csv").open(encoding="utf-8") as source:
    approved = {Path(row["original_path"]).name.lower():row["sha256"] for row in csv.DictReader(source) if row["decision"] == "PUBLIC"}
with zipfile.ZipFile(public) as a, zipfile.ZipFile(art) as b:
    classes = {n for n in a.namelist() if n.endswith(".class")}
    assert classes == {n for n in b.namelist() if n.endswith(".class")}
    assert all(a.read(n) == b.read(n) for n in classes)
    assert "art/tiary/mfqm/content/MoorRuptures.class" in classes
    assert all("CoatingHands" not in n and "r2afixture" not in n for n in classes)
    assert all(not n.endswith((".png",".ogg")) for n in a.namelist())
    assert {Path(n).name:digest(b.read(n)) for n in b.namelist() if n.endswith(".png")} == approved
    assert not any(n.endswith(".ogg") for n in b.namelist())
    assert "META-INF/MFQM-ASSET-LICENSE.txt" in b.namelist()

runtime = json.loads((logs / "runtime.json").read_text(encoding="utf-8"))
assert runtime == json.loads((root / "deliverables/r2b1/logs/runtime.json").read_text(encoding="utf-8"))
xml = [ET.parse(p).getroot() for p in (logs / "junit").glob("TEST-*.xml")]
assert sum(int(s.get("tests")) for s in xml) == 53
assert not any(int(s.get(k,0)) for s in xml for k in ("failures","errors","skipped"))
test = (logs / "closure-gradle.log").read_text(encoding="utf-8")
assert "All 62 required tests passed" in test and "BUILD SUCCESSFUL" in test
assert len(set(re.findall(r"P6_MINED (\w+) level=(\d+)",test))) == 208
assert len(re.findall(r"P6_FLOOR variant=",test)) == 72
assert "fail=29930 intermediate=50204 direct=19866" in test
for name in ("client-single.log", "final-dedicated.log"):
    trace = (logs / name).read_text(encoding="utf-8")
    assert sorted(re.findall(r"P6_VERIFIED case=(\d+) events=1",trace)) == list("01234567"), name
    assert all(re.search(rf"P6_BREAK case={case} [^\n]*underwater=true",trace) for case in (4,5))
    assert "P6_VERIFIED case=7 events=1 later=Block{mfqm:sinky_liquid}" in trace
camera = (logs / "camera-target.log").read_text(encoding="utf-8")
assert all(name in camera for name in ("THIRD_PERSON_BACK","THIRD_PERSON_FRONT","inside=true","P0_CLIENT_COMPLETE"))
assert "P1_FRAME washed_hand ready=true keys={0=32, 144=33}" in (logs / "coating.log").read_text(encoding="utf-8")
disk = (logs / "rupture-disk-final.log").read_text(encoding="utf-8")
replayed = {int(i) for i in re.findall(r"P6_RESUMED_(\d+)_OK", disk)}
assert replayed == set(range(25))
assert "Matched all 25 saved position/outcome pairs" in (logs / "rupture-final-driver.log").read_text(encoding="utf-8")
print(f"P6 archive verified: {len(classes)} identical gameplay classes, {len(approved)} approved PNGs, {len(runtime['creative'])} creative entries, 53 unit tests, 62 GameTests.")
