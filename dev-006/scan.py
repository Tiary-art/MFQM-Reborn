from pathlib import Path
import zipfile, re, subprocess

root = Path(__file__).resolve().parent.parent
jar = next((root / "dev-006").glob("*.jar"))
regex = rb"(?i)\bbat\b|minecraft:bat\b|entitytype\.bat\b|entity/ambient/bat\b"
for file in [root / "dev-005-r1/mfqm-dev005r1-public.jar", jar]:
    with zipfile.ZipFile(file) as z:
        print(
            file.name,
            "bat symbols",
            [k for k in z.namelist() if re.search(regex, z.read(k))],
        )
        print(
            "fixture",
            [
                k
                for k in z.namelist()
                if k.startswith(("trial/", "field/", "r2afixture/"))
            ],
        )
        for name in ["dev004/Client.class", "dev004/Natural.class"]:
            print(
                name, "sand alias", b"art/tiary/mfqm/registry/ModTabs" in z.read(name)
            )
for name in sorted((root / "forge-1.20.1/src").rglob("*")):
    if name.suffix in (".java", ".json", ".js") and re.search(regex, name.read_bytes()):
        print("source", name.relative_to(root))
for folder in root.glob("dev-00*"):
    for d in ["fixture", "java", "res", "lab"]:
        for file in (folder / d).rglob("*"):
            if file.is_file() and re.search(regex, file.read_bytes()):
                print("experiment", file.relative_to(root))
