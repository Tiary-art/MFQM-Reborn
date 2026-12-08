"""Verify the R2-ARCH public package from a clone or a downloaded PR ZIP (Python 3)."""
import hashlib
import json
from pathlib import Path
from zipfile import ZipFile

root = Path(__file__).resolve().parents[3]
base = root / "deliverables/r2-arch"
manifest = json.loads((base / "ARTIFACTS.json").read_text(encoding="utf-8"))
for name, entry in manifest["artifacts"].items():
    path = base / name
    digest = hashlib.sha256(path.read_bytes()).hexdigest()
    if digest != entry["sha256"] or path.stat().st_size != entry["bytes"]:
        raise SystemExit(f"Wrong size or SHA-256 for {name}")
    print(f"{digest}  {name}")

with ZipFile(base / "mfqm-reborn-r2-arch-public.jar") as jar:
    names = set(jar.namelist())
    required = {
        "META-INF/mods.toml",
        "art/tiary/mfqm/physics/MaterialDefinition.class",
        "art/tiary/mfqm/content/MoorBlocks$Morass.class",
        "art/tiary/mfqm/content/MoorSurface.class",
        "art/tiary/mfqm/content/SafeMaterialFluid.class",
    }
    if required - names:
        raise SystemExit(f"Missing production entries: {sorted(required - names)}")
    if any(name.endswith((".ogg", ".png")) or "/r2afixture/" in name for name in names):
        raise SystemExit("Unexpected media payload or test fixture in public package")
    for block, key in [("morass", "variant=9"), ("mire", "ruptured=true")]:
        states = json.loads(jar.read(f"assets/mfqm/blockstates/{block}.json"))["variants"]
        if key not in states:
            raise SystemExit(f"Missing state {block}[{key}]")
print("Public archive and recorded artifacts verified.")
