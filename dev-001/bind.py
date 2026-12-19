import csv, json, hashlib, zipfile
from pathlib import Path


def rows(f):
    return list(csv.DictReader(f.open()))


C = Path("../research/ora-master-001-c/ledger")
D = Path("../research/ora-master-001-d/ledger")
M = Path("../forge-1.20.1/src/main/resources/data/mfqm")
modern = {
    r["legacy_id"]: r["id"]
    for r in json.loads((M / "legacy_block_catalog.json").read_text())
}
materials = rows(D / "materials.csv")


def write(name, data):
    with open(name + ".tsv", "w") as f:
        csv.writer(f, delimiter="\t", lineterminator="\n").writerows(data)


cat = [
    [
        "original",
        "modernCatalog",
        "mode",
        "requestedToObserved",
        "configReferences",
        "shapeEvidence",
        "strategy",
        "profile",
        "status",
    ]
]
for r in materials:
    id = r["registry"]
    n = id[5:]
    mode = {"固态陷入": "SOLID", "流体陷入": "FLUID", "外部继承/功能装饰": "OTHER"}.get(
        r["category"], "SPECIAL"
    )
    states = ";".join(
        a["request"] + "=" + a["actualBefore"]
        for a in rows(D / "metadata.csv")
        if a["registry"] == id
    )
    cat.append(
        [
            id,
            "mfqm:" + modern[n],
            mode,
            states,
            r["classConfig"] or "UNKNOWN",
            "ledger/shapes.csv#" + id,
            n if n in ("Quicksand", "SoftQuicksand", "Mud", "Morass") else "UNKNOWN",
            "profiles/" + n + ".md",
            r["status"],
        ]
    )
write("catalog", cat)
ev = [["function", "method", "codeSHA", "PC", "source", "condition"]]
for r in materials:
    n = r["registry"][5:]
    if n in ("Quicksand", "SoftQuicksand", "Mud", "Morass"):
        pc = {
            "Quicksand": "0-170,571-612,1669,1960-2386",
            "Mud": "0-170,937-950,1822-1882,2448",
            "SoftQuicksand": "0-170,552-600,1526-1582,1744,2107,2166",
            "Morass": "2976-3049",
        }[n]
        ev.append(
            [
                (
                    "k/gate/pig"
                    if n in ("Quicksand", "Mud")
                    else "k/gate/pig/softPosition" if n == "SoftQuicksand" else "morass"
                ),
                r["contact"],
                r["codeSHA"],
                pc,
                "C/FORMULAS.zh-CN.md + D/FORMULAS.md",
                (
                    "D entities meta0 nonliving"
                    if n == "Morass"
                    else "C predictions pig meta0 or Mud meta3 no boots, no rotation, vy<=0; D Soft position .9<=K<1.2"
                ),
            ]
        )
for r in rows(C / "delta.csv"):
    if "#getMovFactor" in r["method"]:
        ev.append(
            [
                "traction",
                r["method"],
                r["code_sha256"],
                r["pc"],
                "C/TOOLS.zh-CN.md",
                "server pig with decoded hardness",
            ]
        )
v = next(r for r in rows(C / "vanilla.csv") if r["srg"].endswith("Entity/func_70091_d"))
ev.append(
    [
        "consume",
        "net/minecraft/entity/Entity#func_70091_d(DDD)V",
        v["code_sha256"],
        "131-174",
        "D/EXPERIMENTS.md",
        "pending web, unrestricted movement",
    ]
)
write("evidence", ev)
assert len(cat) == 50 and len(ev) == 9
