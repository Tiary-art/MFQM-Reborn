"""Assemble the reviewed P6 edition from the compatibility build and locally imported resources."""
import argparse
import csv
import hashlib
import json
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
docs = ROOT / "docs/r2-arch-p6"
parser = argparse.ArgumentParser()
parser.add_argument("--base", type=Path, required=True)
parser.add_argument("--resources", type=Path, required=True)
parser.add_argument("--out", type=Path, required=True)
args = parser.parse_args()
if args.base.resolve() == args.out.resolve():
    parser.error("--out must differ from --base")
assets = "assets/mfqm/"
overlay = {}
with (docs / "ASSET_RIGHTS.csv").open(encoding="utf-8") as source:
    for row in csv.DictReader(source):
        if row["decision"] != "PUBLIC":
            continue
        key = assets + "textures/block/original/" + Path(row["original_path"]).name.lower()
        data = (args.resources / key).read_bytes()
        if hashlib.sha256(data).hexdigest() != row["sha256"]:
            raise ValueError("Mismatch for " + key)
        overlay[key] = data

# Unreviewed faces continue using the installed Minecraft dirt resource.
model_dir = args.resources / assets / "models"
for model in sorted(model_dir.rglob("*.json")):
    if model.stem != "moor" and not model.stem.startswith("morass"):
        continue
    data = model.read_text(encoding="utf-8")
    model_data = json.loads(data)
    for slot, location in model_data.get("textures", {}).items():
        if location in {"mfqm:block/original/moor_side0", "mfqm:block/original/moor8"}:
            model_data["textures"][slot] = "minecraft:block/dirt"
        elif location.startswith("mfqm:block/original/"):
            if assets + "textures/" + location.split(":")[1] + ".png" not in overlay:
                raise ValueError("Unreviewed texture " + location)
    overlay[model.relative_to(args.resources).as_posix()] = json.dumps(model_data,indent=2).encode()
overlay["META-INF/MFQM-ASSET-LICENSE.txt"] = (docs / "MFQM-ASSET-LICENSE.txt").read_bytes()
with zipfile.ZipFile(args.base) as base, zipfile.ZipFile(args.out, "w") as output:
    if any(name.endswith((".png",".ogg")) for name in base.namelist()):
        raise ValueError("Expected a compatibility JAR without original art")
    key = "META-INF/mods.toml"
    text = base.read(key).decode()
    before = "Public placeholder build using vanilla Minecraft textures."
    if before not in text:
        raise ValueError("Unexpected compatibility edition description")
    overlay[key] = text.replace(before,"Original-Assets Edition with nine reviewed Moor textures. See META-INF/MFQM-ASSET-LICENSE.txt.").encode()
    for entry in base.infolist():
        if entry.filename not in overlay:
            output.writestr(entry,base.read(entry))
    for name, data in sorted(overlay.items()):
        output.writestr(zipfile.ZipInfo(name),data,compress_type=zipfile.ZIP_DEFLATED)
print(f"{args.out}: {len(overlay)} overlay entries")
