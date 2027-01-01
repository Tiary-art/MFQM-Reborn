from pathlib import Path
import hashlib, zipfile, sys, re

root = Path(__file__).resolve().parent
log = (root / "logs/control.log").read_text().splitlines()
s = {int(t[2]): t for t in map(str.split, log) if t[1] == "S"}
sounds = [(int(t[2]), t[3]) for t in map(str.split, log) if t[1] == "SOUND"]
assert set(range(1, 1201)) <= s.keys()
assert float(s[100][5]) == 15 and all(
    any(key in v and t < 120 for t, v in sounds)
    for key in ["big_fall", "stone.fall", "player.hurt"]
)
assert not any(120 <= t < 570 and ("fall" in v or "hurt" in v) for t, v in sounds)
for i, key in enumerate(["mud", "morass", "quicksand", "soft_quicksand", "bog"]):
    a = 120 + 90 * i
    assert all(float(s[t][5]) == 20 for t in range(a, a + 90))
    assert any("mfqm:" + key + "}" in s[t][8] for t in range(a, a + 90))
    assert any(l.startswith("D4 MOVE C ") and f" {key} (" in l for l in log)
    print(key, s[a + 89][3:9])
assert all(int(s[t][6]) == 300 for t in range(575, 625))
assert all(int(s[t][6]) == 930 - t for t in range(631, 931))
assert int(s[979][6]) == 0 and float(s[979][5]) < 20
assert all(int(s[t][6]) <= int(s[t + 1][6]) for t in range(980, 1059))
assert all(int(s[t][6]) == 300 for t in range(1055, 1100))
mask = [int(t[-1]) for t in map(str.split, log) if t[1] == "C" and int(t[2]) >= 1090]
assert mask[0] > 0 and mask[-1] == 0 and len(set(mask)) >= 5
print("mask", list(dict.fromkeys(mask)))
print(
    "max server sample rise",
    max(float(s[i][3]) - float(s[i - 1][3]) for i in range(650, 980)),
)
print("PASS bounded landing, oxygen, mask series only")
if len(sys.argv) > 1:
    p = Path(sys.argv[1])
    with zipfile.ZipFile(p) as z:
        assert z.testzip() is None
        assert "dev004/Motion.class" in z.namelist()
        for key in z.namelist():
            assert not key.startswith(
                ("trial/", "r2afixture/", "dev003/")
            ) and not key.endswith((".png", ".ogg", ".jar", ".java", ".zip"))
            if key.startswith("dev004/"):
                assert not re.search(
                    rb"TrialFour|D3Scratch|dev004.fixture|r2afixture", z.read(key)
                )
    print("public", hashlib.sha256(p.read_bytes()).hexdigest())
