"""Stage the already-installed, version-locked 1.7.10 runtime. Never downloads or publishes game files."""
import argparse
import csv
import hashlib
import json
import os
from pathlib import Path
import platform
import shutil
import tempfile
import zipfile

p=argparse.ArgumentParser()
for key in ("forge","vanilla","libraries","assets","output"):p.add_argument("--"+key,type=Path,required=True)
p.add_argument("--natives",type=Path,help="Already extracted native libraries for this OS")
p.add_argument("--version-json",type=Path,help="Official vanilla 1.7.10 version JSON, for native classifiers")
a=p.parse_args()
if not (a.assets/"indexes/1.7.10.json").is_file():p.error("Start the official 1.7.10 game once to install assets.")
if a.output.exists():p.error("Choose a new runtime directory")
a.output.parent.mkdir(exist_ok=True,parents=True)
with tempfile.TemporaryDirectory(dir=a.output.parent) as tmp:
    rt=Path(tmp)/"stage";rt.mkdir()
    with Path(__file__).with_name("runtime-files.csv").open() as src:
        entries=list(csv.DictReader(src))
    for row in entries:
        key=row["path"]
        f=a.forge if key=="forge.jar" else a.vanilla if key=="vanilla.jar" else a.libraries/key.removeprefix("lib/")
        if hashlib.sha256(f.read_bytes()).hexdigest()!=row["sha256"]:raise ValueError("Runtime artifact differs: "+str(f))
        dest=rt/key;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(f,dest)
    if a.natives:shutil.copytree(a.natives,rt/"natives")
    else:
        if not a.version_json:p.error("Supply --version-json or --natives")
        v=json.loads(a.version_json.read_text(encoding="utf-8"));assert v["id"]=="1.7.10"
        oskey={"Windows":"windows","Linux":"linux","Darwin":"osx"}[platform.system()]
        (rt/"natives").mkdir()
        for lib in v["libraries"]:
            native=lib.get("natives",{}).get(oskey)
            if not native:continue
            native=native.replace("${arch}","64" if platform.architecture()[0]=="64bit" else "32")
            info=lib["downloads"]["classifiers"][native];f=a.libraries/info["path"]
            if hashlib.sha1(f.read_bytes()).hexdigest()!=info["sha1"]:raise ValueError(str(f))
            with zipfile.ZipFile(f) as jar:
                for n in jar.namelist():
                    if Path(n).suffix.lower() in (".dll",".so",".dylib",".jnilib"):
                        (rt/"natives"/Path(n).name).write_bytes(jar.read(n))
    (rt/"classpath").write_text("\n".join(row["path"] for row in entries),encoding="utf-8")
    (rt/"assets-path").write_text(str(a.assets.resolve()),encoding="utf-8")
    rt.rename(a.output)
print("Verified",len(entries),"Java artifacts and staged runtime in",a.output)
