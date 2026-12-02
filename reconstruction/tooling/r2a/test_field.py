"""Package a deterministic, explicitly installed blank-dimension test range."""
import csv
import json
import zipfile
from variant_resources import ROOT, CAT, families, read

DEST = ROOT / "deliverables/r2a/mfqm-r2a-test-field.zip"
OUT = ROOT / "docs/reconstruction/r2a/R2A_TEST_FIELD_MANIFEST.csv"
files = {}
def put(path,obj):
    files[path] = json.dumps(obj,ensure_ascii=False) if isinstance(obj,dict) else "\n".join(obj)+"\n"

def function(name,lines):
    put(f"data/r2a/functions/{name}.mcfunction",lines)

put("pack.mcmeta",{"pack":{"pack_format":15,"description":"MFQM R2-A 可选隔离测试场"}})
put("data/r2a/dimension/lab.json",{"type":"minecraft:overworld","generator":{"type":"minecraft:flat","settings":{
    "biome":"minecraft:the_void","features":False,"lakes":False,"layers":[],"structure_overrides":[]}}})
catalog=read(CAT/"legacy_block_catalog.json")
variants=families()
cells={}
stations=[]
kits={}
for block in catalog:
    family=block["id"]
    entries=[(0,family),*variants.get(family,{}).items()]
    if family=="mud": entries+= [(i,"mud") for i in (1,2,3)]
    for damage,item in entries:
        x,z=4+(len(stations)%9)*6,4+(len(stations)//9)*6
        pos=(x,101,z)
        props={}
        if family in variants: props["variant"]=1 if family=="brown_clay" and damage else damage
        if family=="blossom_slab": props["type"]="bottom" if damage else "top"
        if family=="mud": props["depth"]=damage
        state="mfqm:"+family
        if props: state+="["+",".join(f"{k}={v}" for k,v in props.items())+"]"
        liquid=bool(block["fluid"])
        if liquid or block["kind"]=="LILY":
            y=101 if liquid else 100
            for xx in range(x-1,x+3):
                for zz in range(z-1,z+2):
                    cells[xx,y-1,zz]="minecraft:glass"
                    if xx in (x-1,x+2) or zz!=z: cells[xx,y,zz]="minecraft:glass"
            if not liquid:cells[x,100,z]="minecraft:water";cells[x+1,100,z]="minecraft:glass"
        else: cells[x,100,z]="minecraft:dirt" if block["kind"]=="PLANT" else "minecraft:glass"
        cells[pos]=state
        stations.append((item,state,*pos,"fluid" if liquid else "static",family))
        stack=f'mfqm:mud{{BlockStateTag:{{depth:"{damage}"}}}}' if family=="mud" and damage else "mfqm:"+item
        kits.setdefault(family,[]).append("give @s "+stack)
        if liquid:kits[family].append("give @s mfqm:"+family+"_bucket")
for family,cmds in kits.items():function("kit/"+family,cmds)
function("kit/buckets",["give @s mfqm:"+b["id"]+"_bucket" for b in catalog if b["fluid"]]+["give @s minecraft:bucket 13"])
with OUT.open("w",newline="",encoding="utf-8") as f:
    w=csv.writer(f,lineterminator="\n");w.writerow(["item_id","block_state","x","y","z","zone","kit_function"]);w.writerows([["mfqm:"+i,s,x,y,z,t,"r2a:kit/"+g] for i,s,x,y,z,t,g in stations])
# Preflight every cell within a modest fixed volume, including display headroom.
bounds=(2,55,99,103,2,max(p[2] for p in cells)+1)
volume=[(x,y,z) for x in range(bounds[0],bounds[1]+1) for y in range(bounds[2],bounds[3]+1) for z in range(bounds[4],bounds[5]+1)]
def xyz(p):return " ".join(map(str,p))
store="storage r2a:lab"
dim="execute if dimension r2a:lab "
for action,active in [("build",False),("clean",True)]:
    which="if" if active else "unless"
    function(action+"_confirm",["tellraw @s {\"text\":\"R2-A 仅在 r2a:lab 工作；需要加载全部场地，请查看指南。\"}",
        dim+f"{which} data {store} active run function r2a:internal/check_{action}"])
    scan=[f"data modify {store} ok set value 1b"]
    for p in volume:
        pos=xyz(p)
        cond=f"execute unless block {pos} minecraft:air"
        if active and p in cells:cond+=" unless block "+pos+" "+cells[p]
        if active:
            for _,state,x,y,z,zone,_ in stations:
                if zone=="fluid" and p in ((x+1,y,z),(x,y,z)):
                    cond+=f" unless block {pos} "+state.split("[")[0]
        scan.append(cond+f" run data modify {store} ok set value 0b")
    for x in range(0,bounds[1]+1,16):
        for z in range(0,bounds[5]+1,16):
            scan.append(f"execute unless loaded {x} 101 {z} run data modify {store} ok set value 0b")
    scan+=[f'execute if data {store} {{ok:0b}} run say R2A_FIELD_ABORT occupied, changed, or unloaded',
           f'execute if data {store} {{ok:1b}} run data modify {store} phase set value "{action}"',
           f'execute if data {store} {{ok:1b}} run function r2a:internal/{action}',f"data remove {store} ok",f"data remove {store} phase"]
    function("internal/check_"+action,[dim+f"{which} data {store} active run "+s for s in scan])
    commands=[]
    if active:
        for _,state,x,y,z,zone,_ in stations:
            if zone=="fluid":commands.append(f"execute if block {x+1} {y} {z} {state} run setblock {x+1} {y} {z} air")
        commands.extend(f"execute if block {xyz(p)} {s} run setblock {xyz(p)} air" for p,s in reversed(cells.items()))
        commands+=["kill @e[type=text_display,tag=r2a_station,x=2,y=99,z=2,dx=53,dy=5,dz="+str(bounds[5]-2)+"]",f"data remove {store} active","say R2A_FIELD_CLEANED"]
    else:
        commands.extend(f"setblock {xyz(p)} {s}" for p,s in cells.items())
        for item,state,x,y,z,zone,_ in stations:
            label=json.dumps(json.dumps({"text":item+" | "+state},separators=(",",":")))
            commands.append(f'summon minecraft:text_display {x+.5} {y+1.4} {z+.5} {{Tags:["r2a_station"],billboard:"center",alignment:"center",text:{label},line_width:260}}')
        commands += [f"data modify {store} active set value 1b","say R2A_FIELD_BUILT"]
    commands += [f"data remove {store} ok", f"data remove {store} phase"]
    function("internal/"+action,[dim+f'if data {store} {{phase:"{action}"}} run '+s for s in commands])
with zipfile.ZipFile(DEST,"w",compression=zipfile.ZIP_DEFLATED) as z:
    for path,text in sorted(files.items()):
        info=zipfile.ZipInfo(path);info.compress_type=zipfile.ZIP_DEFLATED
        z.writestr(info,text.encode())
