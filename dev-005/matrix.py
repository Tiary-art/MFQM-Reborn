import json, csv, pathlib, gzip

base = pathlib.Path(__file__).parent
repo = base.parent
assets = repo / "forge-1.20.1/src/main/resources/data/mfqm"


def records(path):
    with (repo / path).open() as f:
        return list(csv.DictReader(f))


def index(path, key):
    return {r[key]: r for r in records(path)}


def export(name, rows):
    with (base / name).open("w") as f:
        w = csv.DictWriter(f, fieldnames=rows[0].keys(), lineterminator="\n")
        w.writeheader()
        w.writerows(rows)


orig = index("research/ora-master-001-d/ledger/materials.csv", "registry")
effects = index("research/ora-master-001-e/ledger/materials.csv", "key")
bubbles = index("dev-004-r3/materials.csv", "registry")
identity = {
    r["legacy_registry_name"]: r
    for r in records("reconstruction/manifest/ORIGINAL_REGISTRY_OBJECTS.csv")
    if r["kind"] == "BLOCK"
}
tabs = records("research/ora-master-001-h/ledger/tab.csv")
h = {
    r["legacy"]: r
    for r in records("research/ora-master-001-h/ledger/objects.csv")
    if r["kind"] == "BLOCK"
}
palette = {
    r["id"]: r for r in json.loads((assets / "coating_palette_v2.json").read_text())
}
groups = [
    "quicksand soft_quicksand mud bog morass",
    "dry_quicksand jungle_quicksand mire wet_peat brown_clay sinking_clay wax soft_snow soft_gravel",
    "tangle_root_moss dense_webbing larvae corrupted_sand swallowing_flesh sinking_rug",
    "liquid_mire stable_liquid_mire sinking_slime mucus tar acid slurry honey liquid_chocolate",
]
ids = {v: g for g, s in zip("ABCD", groups) for v in s.split()}
catalog = {
    s["id"]: s for s in json.loads((assets / "legacy_block_catalog.json").read_text())
}
strategy = []
objects = []
matrix = []
variants = []
metrics = {r["material"]: r for r in records("dev-005/walk.csv") if r["run"] == "final"}
from collections import Counter

counts = Counter()
if (base / "logs/final.log.gz").exists():
    with gzip.open(base / "logs/final.log.gz", "rt") as f:
        for line in f:
            r = line.split()
            if r[:2] == ["R3", "CREATE"]:
                counts[r[13].split("}")[0].split(":")[-1]] += 1
for id, batch in ids.items():
    s = catalog[id]
    k = s["legacy_id"]
    old = "MFQM:" + k
    new = "mfqm:" + id
    assert h[old]["modern"] == id
    d = orig[old]
    e = effects[k]
    b = bubbles[old]
    o = identity[k]
    p = palette.get(new, {})
    fluid = bool(s["fluid"])
    cases = [r for r in tabs if r["legacy"] == old]
    for r in cases:
        variants.append(
            dict(
                batch=batch,
                modern=new,
                legacy=old,
                originalMeta=r["damage"],
                item=r["observed"],
                inventory_H=r["result"],
                stateTag=r["nbt"],
                variantMotion="UNKNOWN",
            )
        )
    strategy.append(
        dict(
            batch=batch,
            id=new,
            profile=s["profile"],
            scaleY=s["motion_scale"],
            R5input=0.20 if id == "quicksand" else 1,
            viscosityOverride="dev005.viscosity." + id,
            legacyOps=d["Xops"],
            legacyMove=d["movingDiv"],
            method=d["contact"],
            codeSHA=d["codeSHA"],
            status="TEMPORARY_APPROXIMATION",
        )
    )
    objects.append(
        dict(
            batch=batch,
            id=new,
            legacy=old,
            object=o["original_object_id"],
            calls=o["r0_call_ids"],
            preInit=h[old]["pc"],
            classification=d["category"],
            kind=s["kind"],
            cleanup="KEEP_ID",
            case="walk/" + id,
            baseHeight=s["height"],
            publicTexture=s["texture"],
            coatSlot=p.get("slot", "-"),
            coatProperty=p.get("property", "-"),
            coatStates=p.get("states", 0),
            viewSource="fluid.still" if fluid else "model.DOWN",
            blockstate="assets/mfqm/blockstates/" + id + ".json",
            coatEvidence=p.get("evidence", "UNKNOWN"),
            coatPC=e["coating"],
            drownPC=e["drowning"],
            damagePC=e["hit"],
            bootsPC=e["boots"],
            potionPC=e["potion"],
            damage=s["damage"],
            bubblePC=b["ORA-F direct sites (PC)"],
            stick=b["stick switch"],
            tile=s["tile_dependency"],
        )
    )
    matrix.append(
        dict(
            batch=batch,
            id=new,
            registered_H=h[old]["status"],
            tab_H="|".join(sorted(set(r["result"] for r in cases))) or "UNKNOWN",
            place="UNKNOWN",
            surface="UNKNOWN",
            entry="UNKNOWN",
            settle="PARTIAL",
            horizontal="PARTIAL",
            deep="UNKNOWN",
            swim="PARTIAL",
            sprintBlock="PARTIAL",
            climb="NOT_APPLICABLE" if fluid else "PARTIAL",
            eye="PARTIAL",
            camera="PARTIAL",
            mining="PARTIAL",
            coat=p.get("evidence", "UNKNOWN"),
            wash="UNKNOWN",
            bubbles=b["R3 natural"],
            airDamage="PARTIAL",
            special="UNKNOWN",
            public="UNKNOWN",
            private="UNKNOWN",
        )
    )
    m = metrics.get(id, {})
    sampled = bool(m.get("surface"))
    crossed = bool(m.get("at5Tick")) and int(m["active"]) > 0
    matrix[-1].update(
        setBlockContact="PASS" if sampled else "UNKNOWN",
        surface="PARTIAL" if sampled else "UNKNOWN",
        surfaceY=m.get("surface"),
        entry="PARTIAL" if sampled else "UNKNOWN",
        walk5="PASS" if crossed else "UNKNOWN",
        peakFraction=m.get("maxDepth"),
        coatEvidence=p.get("evidence", "UNKNOWN"),
        coat="PARTIAL" if p else "UNKNOWN",
        bubbles=(
            "PARTIAL"
            if id in ["jungle_quicksand", "brown_clay", "slurry", "liquid_chocolate"]
            else b["R3 natural"]
        ),
        created=counts[id],
        public="PARTIAL",
        private="PARTIAL",
    )
    policy = "dynamic * motionScale"
    if s["profile"] == "MUD":
        policy = "R6 MUD retention"
    if id == "morass":
        policy = "R6 Morass stage retention"
    if id == "soft_quicksand":
        policy = "R6 until centerDeep, dynamic + centering"
    strategy[-1].update(normalPolicy=policy, denominator=1)
assert len(objects) == 29 and "sinky_liquid" not in ids
export("materials.csv", objects)
export("viscosity.csv", strategy)
export("variants.csv", variants)
export("acceptance.csv", matrix)
