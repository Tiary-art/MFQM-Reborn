"""Regenerate the read-only evidence cache from a local copy of the pinned input."""
import argparse
from concurrent.futures import ThreadPoolExecutor
from hashlib import sha256
from pathlib import Path
import subprocess
import zipfile

ROOT = Path(__file__).resolve().parents[1]
DIGEST = "2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b"

def main():
    p = argparse.ArgumentParser()
    p.add_argument("--jar", type=Path, required=True)
    p.add_argument("--jdk", type=Path, required=True)
    p.add_argument("--cfr", type=Path, required=True)
    p.add_argument("--vineflower", type=Path, required=True)
    args = p.parse_args()
    jar = args.jar.resolve()
    if sha256(jar.read_bytes()).hexdigest() != DIGEST:
        raise ValueError("Unexpected original JAR")
    cache = ROOT / "private"
    for d in ("classes","javap","cfr","vine","tool"):
        (cache/d).mkdir(exist_ok=True,parents=True)
    with zipfile.ZipFile(jar) as z:
        owners = sorted(n[:-6] for n in z.namelist() if n.endswith(".class"))
        for owner in owners:
            z.extract(owner+".class", cache/"classes")
    (cache/"owners.txt").write_text("\n".join(owners)+"\n",encoding="utf-8")
    def java(tool,*cmd,**kw):
        subprocess.run([str(args.jdk/"bin"/tool), *map(str,cmd)],check=True,**kw)
    def javap(owner):
        path=cache/"javap"/(owner+".txt")
        path.parent.mkdir(parents=True,exist_ok=True)
        with path.open("wb") as out:
            java("javap","-p","-s","-c","-classpath",jar,owner.replace("/","."),stdout=out)
    def dumps():
        for owner in owners: javap(owner)
    def decompile():
        import os
        java("javac","-cp",args.cfr,"-d",cache/"tool",ROOT/"tooling/CfrIndex.java")
        with (ROOT/"logs/cfr.log").open("wb") as out:
            java("java","-Xmx1400m","-XX:ActiveProcessorCount=2","-cp",os.pathsep.join(map(str,[cache/"tool",args.cfr])),"CfrIndex",cache/"classes",cache/"cfr",cache/"owners.txt",stdout=out,stderr=subprocess.STDOUT)
        with (ROOT/"logs/vineflower.log").open("wb") as out:
            java("java","-Xmx1200m","-jar",args.vineflower,"--folder","--thread-count=1","--bytecode-source-mapping=true",cache/"classes/MoreFunQuicksandMod/main/CustomWorldGen.class",cache/"vine",stdout=out,stderr=subprocess.STDOUT)
    with ThreadPoolExecutor(2) as pool:
        jobs=[pool.submit(job) for job in (dumps,decompile)]
        for job in jobs: job.result()
    assert sha256(jar.read_bytes()).hexdigest()==DIGEST

if __name__=="__main__": main()
