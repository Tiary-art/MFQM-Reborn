"""Generate the public state/loot tables from the reviewed original catalog; no old pixels."""
import json
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
RES = ROOT / "forge-1.20.1/src/main/resources"
ASSETS = RES / "assets/mfqm"
CAT = RES / "data/mfqm"
def read(path):
    return json.loads(path.read_text(encoding="utf-8"))

def put(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, indent=2) + "\n", encoding="utf-8")

def families():
    blocks = {r["legacy_id"]: r["id"] for r in read(CAT / "legacy_block_catalog.json")}
    groups = defaultdict(dict)
    for row in read(CAT / "r1_content.json"):
        if row["mode"] == "sample" and row["owner"].startswith("Block"):
            groups[blocks[row["legacy"]]][row["damage"]] = row["id"]
    return groups

def model(parent):
    return {"parent": parent}

def private_overlay(output):
    for stage in range(9):
        source = "block/morass" if stage == 0 else f"item/morass_{stage}"
        output[f"assets/mfqm/models/block/morass_surface_{stage}.json"] = json.dumps(
            model("mfqm:"+source), indent=2).encode()
    # R1.1 has already bound the six faces of each inventory variant.
    for item in families()["blossom_slab"].values():
        path = f"assets/mfqm/models/item/{item}.json"
        for suffix, low, high in [("top",8,16), ("double",0,16)]:
            doc = json.loads(output[path])
            element = doc["elements"][0]
            element["from"][1], element["to"][1] = low, high
            output[f"assets/mfqm/models/block/{item}_{suffix}.json"] = (json.dumps(doc,indent=2)+"\n").encode()

def states(family, variants):
    doc = {}
    for value in range((7 if family == "wax_wood" else 1 if family == "brown_clay" else max(variants)) + 1):
        damage = value
        if family == "wax_wood": damage = value // 4 * 4
        if family == "brown_clay": damage = value * 4
        item = variants.get(damage, family)
        base = "mfqm:block/" + family if damage == 0 else "mfqm:item/" + item
        key = f"variant={value}"
        if family == "blossom_slab":
            for shape in ("bottom","top","double"):
                target = base if shape == "bottom" else f"mfqm:block/{item}_{shape}"
                doc[f"{key},type={shape}"] = {"model":target}
                if damage and shape != "bottom":
                    put(ASSETS/f"models/block/{item}_{shape}.json",model(f"mfqm:block/{family}_{shape}"))
        else:
            doc[key] = {"model":base}
            if family == "wax_wood" and value % 4: doc[key]["y"] = 90*(value%4)
        if damage and family != "sinking_rug":
            put(ASSETS/f"models/item/{item}.json", model("mfqm:block/"+family))
    if family == "morass":
        # Resource-pack and private builds can override each world surface without changing item models.
        public_tops = ["moss_block","moss_block","rooted_dirt","rooted_dirt","podzol_top",
                       "podzol_top","coarse_dirt","coarse_dirt","mud"]
        for stage, top in enumerate(public_tops):
            name = f"morass_surface_{stage}"
            doc[f"variant={stage}"] = {"model":f"mfqm:block/{name}"}
            put(ASSETS/f"models/block/{name}.json", {"parent":"minecraft:block/cube_bottom_top",
                "textures":{"top":"minecraft:block/"+top,"side":"minecraft:block/dirt",
                            "bottom":"minecraft:block/mud","particle":"minecraft:block/dirt"}})
        doc["variant=9"] = {"model":"mfqm:block/morass_broken"}
    put(ASSETS/f"blockstates/{family}.json",{"variants":doc})

SILK = {"condition":"minecraft:match_tool","predicate":{"enchantments":[{"enchantment":"minecraft:silk_touch","levels":{"min":1}}]}}
def loot(family, variants):
    pools = []
    def add(value, silk, item, count=1, choices=None):
        cond = [{"condition":"minecraft:block_state_property","block":"mfqm:"+family,"properties":{"variant":str(value)}},
                {"condition":"minecraft:survives_explosion"}, SILK if silk else {"condition":"minecraft:inverted","term":SILK}]
        entries = [{"type":"minecraft:item","name":item}]
        if choices:
            entries = [{"type":"minecraft:item","name":"minecraft:"+name,"weight":weight} for name,weight in choices]
        if count != 1:
            n = {"type":"minecraft:uniform","min":count[0],"max":count[1]} if isinstance(count,tuple) else count
            entries[0]["functions"] = [{"function":"minecraft:set_count","count":n}]
        pools.append({"rolls":1,"conditions":cond,"entries":entries})
    maximum = 7 if family=="wax_wood" else 1 if family=="brown_clay" else max(variants)
    for v in range(maximum+1):
        damage = v//4*4 if family=="wax_wood" else v*4 if family=="brown_clay" else v
        item = variants.get(damage,family)
        silk_item = item
        if family=="honeycomb" or (family=="meat_wall" and v==10): silk_item = family
        if family=="morass" and not v: silk_item = variants[1]
        if family!="blossom" or v!=11: add(v,True,"mfqm:"+silk_item)
        if family=="brown_clay": add(v,False,"minecraft:clay_ball",4)
        elif family=="wax_wood":
            add(v,False,"minecraft:jungle_log")
            add(v,False,"mfqm:wax_piece",(2,5) if v<4 else (1,2))
        elif family=="soft_gravel":
            if v:
                add(v,False,None,choices=[("gravel",5),("dirt",4),("sand",16)])
                add(v,False,"minecraft:clay_ball",(1,3))
            else: add(v,False,"minecraft:gravel")
        elif family=="honeycomb": add(v,False,"mfqm:honeycomb_item" if v==2 else "mfqm:emptycomb",(0,1) if v==2 else (1,3))
        elif family=="morass": add(v,False,"mfqm:peat_item")
        elif family=="meat_wall": add(v,False,"mfqm:meat_wall")
        elif family=="sinking_rug" or (family=="soft_snow" and not v): add(v,False,"mfqm:"+item)
    if family == "morass":
        add(9,True,"mfqm:"+variants[8])
        add(9,False,"mfqm:peat_item")
    put(CAT/f"loot_tables/blocks/{family}.json",{"type":"minecraft:block","pools":pools})

if __name__ == "__main__":
    for family, variants in families().items():
        states(family,variants)
        loot(family,variants)
