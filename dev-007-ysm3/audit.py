from zipfile import ZipFile
from hashlib import sha256
from pathlib import Path

jar = Path("mfqm-dev007-ysm3-public.jar")
with ZipFile(jar) as current, ZipFile("../dev-007-pair/mfqm-dev007-pair-public.jar") as base:
    assert not current.testzip()
    def files(z):
        return {n for n in z.namelist() if not n.endswith("/")}
    extra = files(current) - files(base)
    assert extra == {"dev007/SnapshotGate.class", "dev007/SnapshotCoat.class"}, extra
    assert not any(n.startswith(("trial/", "com/elfmcys/", "pair/", "assets/ysm/"))
                   or n.endswith((".so", ".dll", ".jar")) for n in files(current))
    unchanged = [n for n in files(base) if n.startswith(("assets/", "art/", "dev007/", "dev004/"))]
    assert all(base.read(n) == current.read(n) for n in unchanged)
    print("PASS unchanged assets and existing classes", len(unchanged))
    print("PASS only additions", sorted(extra))
    print(sha256(jar.read_bytes()).hexdigest(), jar)
