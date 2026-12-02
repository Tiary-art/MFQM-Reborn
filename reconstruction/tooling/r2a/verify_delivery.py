"""Verify public/private isolation, registry stability, model graph, immutable files and source build."""
import argparse
import csv
import hashlib
import json
import os
from pathlib import Path
import sys
from zipfile import ZipFile
from variant_resources import ROOT, put

def digest(data):
    return hashlib.sha256(data).hexdigest()

def verify(private,source):
    dest=ROOT/"deliverables/r2a"
    pub=dest/"mfqm-reborn-r2a-public.jar"
    field=dest/"mfqm-r2a-test-field.zip"
    old=json.loads((ROOT/"deliverables/r1_1/logs/r1-runtime.json").read_text(encoding="utf8"))
    current=json.loads((dest/"logs/r1-runtime.json").read_text(encoding="utf8"))
    assert old["registries"]==current["registries"]
    def stacks(run):
        return [(r["id"],r["nbt"]) for r in run["creative"]]
    assert len(stacks(current))==153 and set(stacks(old))==set(stacks(current))
    expected=list(csv.DictReader((ROOT/"docs/reconstruction/r2a/R2A_CREATIVE_ORDER.csv").open(encoding="utf8")))
    assert stacks(current)==[(r['id'],r['nbt']) for r in expected]
    cache=Path(os.environ.get("GRADLE_USER_HOME",Path.home()/".gradle"))
    game=cache/"caches/forge_gradle/minecraft_repo/versions/1.20.1/client.jar"
    sys.path.insert(0,str(ROOT/"reconstruction/tooling/r1_1"))
    from model_graph import Models
    with ZipFile(pub) as a,ZipFile(private) as b,ZipFile(game) as vanilla:
        acls={p:digest(a.read(p)) for p in a.namelist() if p.endswith(".class")}
        bcls={p:digest(b.read(p)) for p in b.namelist() if p.endswith(".class")}
        assert acls==bcls
        assert not any("r2afixture" in p for p in a.namelist())
        assert not any(p.endswith((".png",".ogg")) for p in a.namelist())
        assert all("art/tiary/mfqm/content/"+p+".class" in acls for p in ("SafeMaterialFluid","MaterialBucket","LegacyVariants$Sample","SolidMaterialBucket","MaterialFluidItem"))
        for archive in [a,b]: Models(archive,vanilla).registry(current["registries"])
        inventory=dest/"JAR_FILES.csv"
        with inventory.open("w",encoding="utf8",newline="") as out:
            w=csv.writer(out,lineterminator="\n");w.writerow(["path","public_sha256","private_sha256"])
            for path in sorted(set(a.namelist())|set(b.namelist())):
                if not path.endswith("/"):
                    w.writerow([path,digest(a.read(path)) if path in a.NameToInfo else "",digest(b.read(path)) if path in b.NameToInfo else ""])
    records={p.name:digest(p.read_bytes()) for p in (pub,field)}
    (dest/"SHA256SUMS").write_text("".join(f"{v}  {k}\n" for k,v in records.items()),encoding="utf8")
    result=dict(source_commit=source,original_public_build="e40b7e200c8daa36e0a28dfdb3fd824a8c558bab",
                mode="PUBLIC_SOURCE_BUILD",minecraft="1.20.1",forge="47.2.0",java="17",gradle="8.1.1",
                artifacts=records,private_jar_sha256=digest(private.read_bytes()),private_mode="PRIVATE_ORIGINAL_ASSETS_BUILD",
                same_class_payloads=len(acls),registry_counts={k:len(v) for k,v in current["registries"].items()},
                creative_stacks=153,creative_order_as_manifest=True,public_original_png_ogg=0,fixture_packaged=False,
                models="all registered models, blockstate variants, parents and sprites resolved in both modes",
                build_log="logs/public-after-private.log",private_log="logs/private-gradle.log",file_inventory="JAR_FILES.csv")
    put(dest/"ARTIFACTS.json",result)
    print(json.dumps(result,indent=2))
if __name__=="__main__":
    p=argparse.ArgumentParser()
    p.add_argument("--private",type=Path,required=True);p.add_argument("--source",required=True)
    a=p.parse_args();verify(a.private,a.source)
