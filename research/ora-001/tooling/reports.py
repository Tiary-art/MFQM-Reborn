"""Export reports from the verified database. Compare actual sites to historical Phase 1 evidence."""
import csv
import hashlib
import io
import json
import re
import zipfile
from collections import Counter
from pathlib import Path
from coverage import ROOT, database

c=database();out=ROOT/"ledger"; repo=ROOT.parents[1]
def emit(name,sql):
    q=c.execute(sql)
    with (out/name).open("w",encoding="utf-8",newline="") as f:
        writer=csv.writer(f,lineterminator="\n");writer.writerow([x[0] for x in q.description]);writer.writerows(q)
emit("files.csv","SELECT * FROM file ORDER BY path")
emit("systems.csv","SELECT s.id,s.name_zh,count(DISTINCT m.id) methods,count(DISTINCT m.owner) classes FROM system s LEFT JOIN membership l ON l.system_id=s.id LEFT JOIN method m ON m.id=l.method_id GROUP BY s.id ORDER BY s.id")
emit("class-systems.csv","SELECT DISTINCT m.owner,s.id,s.name_zh FROM method m JOIN membership l ON m.id=l.method_id JOIN system s ON s.id=l.system_id ORDER BY 1,2")
emit("runtime-edges.csv","SELECT * FROM branch WHERE observed ORDER BY method_id,pc")
emit("method-source-differences.csv","SELECT m.id,m.decompile_status,a.tool,a.line,a.status,a.lexical_counts,a.warning FROM method m JOIN source_check a ON m.id=a.method_id WHERE EXISTS (SELECT 1 FROM source_check b WHERE b.method_id=m.id AND b.tool!=a.tool) ORDER BY 1,3")
emit("event-map.csv","SELECT id,annotations FROM method WHERE annotations LIKE '%SubscribeEvent%' OR annotations LIKE '%EventHandler%' ORDER BY id")
emit("registration-sites.csv","SELECT caller,pc,symbol FROM calls WHERE target_name IN ('register','registerMessage','registerWorldGenerator','registerTileEntity','registerBlock','registerItem','registerModEntity') ORDER BY caller,pc")
emit("external-owners.csv","SELECT dependency,target_owner,count(*) sites,count(DISTINCT caller) methods FROM reference WHERE dependency!='MFQM' GROUP BY 1,2 ORDER BY 1,2")
emit("optional-mod-sites.csv","SELECT * FROM dependency_condition WHERE next_call LIKE '%#isModLoaded' ORDER BY method_id,pc")
emit("risk-sites.csv","SELECT m.id, (SELECT count(*) FROM feature WHERE method_id=m.id AND kind='DIVISION') division,(SELECT count(*) FROM feature WHERE method_id=m.id AND kind='CONVERSION') casts,(SELECT count(*) FROM feature WHERE method_id=m.id AND kind='RETURN') returns,(SELECT count(*) FROM handler WHERE method_id=m.id) handlers,(SELECT count(*) FROM random_calls WHERE caller=m.id) rng_api,(SELECT count(DISTINCT pc) FROM branch WHERE method_id=m.id AND target<pc) backward_sites,(SELECT count(*) FROM side_network WHERE caller=m.id) side_refs FROM method m ORDER BY m.id")
# Independent exports are joined by full descriptor and bytecode PC, never by row order.
phase=repo/"research/original-mechanics-phase1"
old=json.loads((phase/"manifest.json").read_text(encoding="utf-8"))
readone=lambda q:c.execute(q).fetchone()[0]
files_by_kind=dict(c.execute("SELECT kind,count(*) FROM file GROUP BY kind"))
counts=dict(file_count=sum(files_by_kind.values()),class_count=readone("SELECT count(*) FROM class"),method_count=readone("SELECT count(*) FROM method"),call_sites=readone("SELECT count(*) FROM calls"),branch_sites=readone("SELECT count(*) FROM (SELECT DISTINCT method_id,pc FROM branch)"),png_count=files_by_kind["PNG"],ogg_count=files_by_kind["SOUND"],mcmeta_count=files_by_kind["ANIMATION"])
audit=dict(counts=counts,historical_delta={k:counts[k]-old[k] for k in counts},file_kinds=files_by_kind)
with zipfile.ZipFile(next(phase.glob("*.zip"))) as z:
    for name,prefix,sql in [("branches","","SELECT DISTINCT method_id,pc,opcode FROM branch"),("calls","caller_","SELECT caller,pc,opcode FROM calls")]:
        path=next(n for n in z.namelist() if n.endswith("/indexes/"+name+".csv"))
        old_sites={(r[prefix+"class"].replace(".","/")+"#"+r[prefix+"method"]+r[prefix+"descriptor"],int(r["offset"]),r["opcode"]) for r in csv.DictReader(io.StringIO(z.read(path).decode("utf-8-sig")))}
        current={tuple(r) for r in c.execute(sql)}
        audit[name+"_site_difference"]={"old_only":sorted(old_sites-current),"new_only":sorted(current-old_sites)}
(out/"historical-comparison.json").write_text(json.dumps(audit,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
# Distribute text evidence only; regenerating it does not require publishing the original JAR.
with zipfile.ZipFile(out/"source-and-disassembly.zip","w",zipfile.ZIP_DEFLATED) as z:
    for folder,extensions in [("javap",{".txt"}),("cfr",{".map",".java"}),("procyon",{".java"}),("vine",{".java"})]:
        for f in sorted((ROOT/"private"/folder).rglob("*")):
            if f.is_file() and f.suffix in extensions:
                info=zipfile.ZipInfo(f.relative_to(ROOT).as_posix());info.compress_type=zipfile.ZIP_DEFLATED
                z.writestr(info,f.read_bytes())
print(json.dumps(counts), "complete. Historical site discrepancies:",[(k,len(v["old_only"]),len(v["new_only"])) for k,v in audit.items() if k.endswith("difference")])
flags={"BoP":"BiomesOPlenty","PBoP":"BiomesOPlenty","TF":"TwilightForest","TBL":"thebetweenlands","ABC":"abyssalcraft","WLD":"nolpfij_wildycraft","AOA":"nevermine","EUD":"ExtraUtilities"}
with (out/"optional-mod-impact.csv").open("w",newline="",encoding="utf-8") as f:
    w=csv.writer(f,lineterminator="\n");w.writerow(["mod_id","version_constraint","flag","using_method","pc","access","reachability"])
    for r in c.execute("SELECT caller,pc,opcode,target_name FROM reference WHERE target_owner='MoreFunQuicksandMod/main/MFQM' ORDER BY caller,pc"):
        if r[3] in flags:w.writerow([flags[r[3]],"UNKNOWN (ID gate)",r[3],r[0],r[1],r[2],"direct flag access; transitive impacts open"])
with (ROOT/"logs/decompiler-warnings.txt").open("w",encoding="utf-8") as f:
    for r in c.execute("SELECT method_id,tool,path,line,warning FROM source_check WHERE warning!='' ORDER BY 1,2"):
        print(*r,sep="\t",file=f)
