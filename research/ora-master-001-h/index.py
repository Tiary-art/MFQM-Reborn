from pathlib import Path
import csv, json, collections, sys

H = Path(__file__).resolve().parent
F = H.parents[1] / "forge-1.20.1"


def rows(stage, key):
    return list(
        csv.DictReader(
            (H.parent / ("ora-master-001-" + stage) / "ledger" / (key + ".csv")).open(
                encoding="utf8"
            )
        )
    )


def write(name, fields, data):
    with (H / "ledger" / (name + ".csv")).open("w", encoding="utf8", newline="") as f:
        w = csv.writer(f, lineterminator="\n")
        w.writerow(fields.split())
        w.writerows(data)


m = {r["method"]: r for r in rows("b", "method-classification")}
g = {r["method"]: r for r in rows("g", "method-map")}
assert len(m) == 1955 and m.keys() == g.keys()
for r in m.values():
    r["source"] = "B"
for stage in "cde":
    for i, r in enumerate(rows(stage, "delta"), 2):
        x = m[r["method"]]
        assert x["code_sha256"] == r.get("codeSHA", r.get("code_sha256"))
        if stage == "c":
            x["semantic"] = r["semantic"]
        x["dynamic"] = r["dynamic"]
        x["source"] += f"+{stage.upper()}:{i}"
summary = collections.Counter((r["semantic"], r["dynamic"]) for r in m.values())
print(summary)
totals = [
    sum(x["semantic"] in ("STATIC_UNDERSTOOD", "VERIFIED") for x in m.values()),
    sum(x["dynamic"] in ("PASS", "PARTIAL") for x in m.values()),
    sum(x["semantic"] == "VERIFIED" for x in m.values()),
    sum(x["dynamic"] == "PASS" for x in m.values()),
]
assert totals == [395, 87, 2, 2], totals
write(
    "methods",
    "method codeSHA systems priority semantics dynamic attribution config internalEdges triage",
    (
        [
            k,
            x["code_sha256"],
            g[k]["systems"],
            x["priority"],
            x["semantic"],
            x["dynamic"],
            x["source"],
            g[k]["config"],
            g[k]["internalDependencies"],
            (
                "REVIEW"
                if x["semantic"] == "VERIFIED"
                else "BLOCK_PORT" if x["priority"] == "P0" else "BACKLOG"
            ),
        ]
        for k, x in m.items()
    ),
)
decisions = rows("g", "decisions")
matrix = []
for d in decisions:
    key = d["id"]
    a = [x for k, x in m.items() if key in g[k]["systems"].split(",")]
    p = F / "src/main/java/art/tiary/mfqm" / d["reviewPath"]
    status = (
        "REVIEW_ONLY"
        if p.is_file() and p.name != "package-info.java"
        else "NO_CONFIRMED_FUNCTION"
    )
    matrix.append(
        [
            key,
            d["feature"],
            len(a),
            sum(x["semantic"] == "VERIFIED" for x in a),
            d["reviewPath"],
            status,
            d["action"].replace("IMPROVE", "EXTENSION"),
            d["priority"],
            d["resource"],
            d["test"],
            d["gap"],
            ",".join(
                sorted(
                    set(c for x in a for c in g[x["method"]]["config"].split("|") if c)
                )
            ),
            (
                "隔离回归"
                if key in ["01", "02", "03", "17"]
                else "仅原型" if status == "REVIEW_ONLY" else "先补证据"
            ),
        ]
    )
assert len(matrix) == 24
write(
    "systems",
    "id feature methods verified modern status action priority resource test blocker config next",
    matrix,
)
world = [
    (r["method"], r["sha"], r["javap"], r["directConfig"], r["naturalRate"])
    for r in rows("g", "world")
    if r["decompile"] == "PARTIAL"
]
assert len(world) == 6
write("world-review", "method codeSHA javap config naturalRate", world)


def resource(name):
    return json.loads(
        (F / "src/main/resources/data/mfqm" / (name + ".json")).read_text()
    )


runtime = Path(sys.argv[1]) if len(sys.argv) > 1 else F / "run/dev004/r1-runtime.json"
snap = json.loads(runtime.read_bytes())
reg = snap["registries"]
blocks = {x["legacy_id"]: x["id"] for x in resource("legacy_block_catalog")}
items = {(x["legacy"], x["damage"]): x["id"] for x in resource("r1_content")}


def resolve(name, damage=0):
    k = name.removeprefix("MFQM:")
    return items.get(
        (k, damage), blocks.get(k, "UNKNOWN") + (":" + str(damage) if damage else "")
    )


out = []
for i, x in enumerate(rows("b", "registry-objects"), 2):
    kind = x["kind"]
    if "client-default" not in x["seen_in"] or kind not in (
        "BLOCK",
        "ITEM",
        "ENTITY",
        "FLUID",
    ):
        continue
    k = x["key_or_name"]
    old = json.loads(x["default_observation"])[0]
    mid = resolve(old[-1] if kind == "FLUID" else k)
    profile = ""
    if kind == "BLOCK":
        profile = (
            (H.parent / "ora-master-001-d/profiles" / (k[5:] + ".md"))
            .read_text()
            .splitlines()[0]
        )
    for cat in [kind, "ItemBlock"] if kind == "BLOCK" else [kind]:
        group = "ITEM" if cat == "ItemBlock" else cat
        found = "mfqm:" + mid in reg.get(group, [])
        out.append(
            [
                cat,
                k,
                mid,
                "KEY_ONLY" if found else "UNCONFIRMED",
                f"B/registry-objects:{i}",
                profile,
                x["default_tab_rows"],
                x["method_pc"],
            ]
        )
for i, x in enumerate(rows("b", "spawn-eggs"), 2):
    if x["run"] == "client-default":
        out.append(
            [
                "EGG",
                x["entity"],
                "UNKNOWN",
                "UNCONFIRMED",
                f"B/spawn-eggs:{i}",
                "",
                "",
                "",
            ]
        )
print(collections.Counter((x[0], x[3]) for x in out))
assert len(out) == 175
write("objects", "kind legacy modern status source profile tabRows pc", out)
old = [
    x
    for x in rows("b", "creative-order")
    if x["run"] == "client-default" and x["registry"].startswith("MFQM:")
]
order = resource("creative_order")
old.sort(key=lambda x: ["tabMFQM", "decorations", "food"].index(x["tab"]))
assert len(old) == 139 and len(order) == len(snap["creative"])
tab = []
for i, (key, actual) in enumerate(zip(order, snap["creative"])):
    x = old[i] if i < len(old) else {}
    expected = resolve(x["registry"], int(x["damage"])) if x else ""
    tab.append(
        [
            i,
            x.get("tab", ""),
            x.get("position", ""),
            x.get("registry", ""),
            x.get("damage", ""),
            expected,
            key,
            actual["id"],
            actual["nbt"],
            actual["type"],
            (
                "EXTRA"
                if not x
                else (
                    "ID_MATCH"
                    if expected == key and actual["id"] == "mfqm:" + key.split(":")[0]
                    else "REVIEW"
                )
            ),
        ]
    )
print(collections.Counter(x[-1] for x in tab))
write(
    "tab",
    "offset tab position legacy damage expected definition observed nbt type result",
    tab,
)
