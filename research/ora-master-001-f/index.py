"""Phase F reference overlay. Only indices, counters and scalar observations leave the lab."""

from pathlib import Path
import re, sys, collections, json, statistics

root = Path(__file__).resolve().parent
sys.path.insert(0, str(root.parent / "ora-master-001-b/tooling"))
import common as b

b.OUT = root / "ledger"
db = b.database()
methods = {r["id"]: r for r in db.execute("select * from method")}
assert len(methods) == 1955
E = root.parent / "ora-master-001-e/ledger"
refs = b.rows(E / "phase-f.csv")
assert len(refs) == 5049


def kind(r):
    a = r["alias"] or ""
    t = r["target"]
    if "#RenderOverlay(" in r["caller"] and "CustomRenderOverlayEvent" in r["caller"]:
        return "overlay_context"
    if "MudModelRenderer" in r["caller"] or "CustomRenderPlayerEvent" in r["caller"]:
        return "coating_context"
    if re.match("playSound|setStepSound|get.*Sound", a):
        return "sound"
    if "Bubble" in t:
        return "bubble"
    if "Particle" in a:
        return "particle"
    if re.search("Icon|Texture|bindTexture", a):
        return "sprite"
    if re.search("org/lwjgl/opengl|Tessellator|/renderer/|/model/", t):
        return "graphics"
    if a in ["nextInt", "floor", "worldObj", "xCoord", "yCoord", "zCoord", "rand"]:
        return "support_not_render_call"
    return "UNKNOWN_context"


b.table(
    "references",
    "class caller pc op target alias",
    [(kind(r), *r.values()) for r in refs],
)
print(collections.Counter(map(kind, refs)))
groups = collections.defaultdict(list)
by = collections.defaultdict(list)
for i, m in methods.items():
    by[m["owner"]].append(i)
for caller, pc, op, name, sym, alias in db.execute(
    "select caller,pc,opcode,target_name,symbol,mcp_alias from reference order by caller,pc"
):
    groups[caller].append((pc, name, alias or "", sym))
seen = {r["caller"] for r in refs}
sounds = []
mat = []
queue = []
for owner, ids in sorted(by.items()):
    if "$" in owner:
        continue
    src = b.evidence("private/cfr/" + owner + ".java")
    for i in ids:
        m = methods[i]
        start = m["cfr_line"] or 0
        end = min(
            [
                methods[j]["cfr_line"]
                for j in ids
                if (methods[j]["cfr_line"] or 0) > start
            ]
            + [len(src) + 1]
        )
        for name in sorted(
            {
                n
                for pc, n, a, s in groups[i]
                if n
                in (
                    "func_72908_a",
                    "func_72980_b",
                    "playSound",
                    "func_85030_a",
                    "func_72956_a",
                )
                or a.startswith("playSound")
            }
        ):
            sites = [pc for pc, n, a, s in groups[i] if n == name]
            lines = (
                [
                    (k + 1, l)
                    for k, l in enumerate(src[start - 1 : end - 1], start - 1)
                    if "." + name + "(" in l
                ]
                if start
                else []
            )
            for j, pc in enumerate(sites):
                line, txt = lines[j] if len(sites) == len(lines) else (0, "")
                match = re.search(r'"([\w.:/-]+)"\s*,\s*(.*)\);', txt)
                args = (
                    match[2]
                    .replace("world.field_73012_v.nextFloat()", "U")
                    .replace("this.field_70170_p.field_73012_v.nextFloat()", "U")
                    if match
                    else ""
                )
                sounds.append(
                    (
                        i,
                        pc,
                        name,
                        line,
                        match[1] if match else "UNKNOWN",
                        (
                            args
                            if len(args) < 140 and not any(c in args for c in "{};")
                            else "UNKNOWN"
                        ),
                        "CFR_ORDER" if line else "UNKNOWN",
                    )
                )
                seen.add(i)
        if (
            "/client/" in owner
            or "Bubble" in owner
            or m["name"] in ["func_149691_a", "func_149651_a"]
        ):
            seen.add(i)
        if re.search("WorldGen|Generator|generate|Biome|Structure", i.split("(")[0]):
            queue.append((i, m["code_sha256"], "candidate"))
b.table(
    "sounds",
    "caller pc call cfrLine event volume_pitch_optionalDelay alignment",
    sounds,
)
print("sound", len(sounds), sum(r[4] != "UNKNOWN" for r in sounds))
b.table("phase-g", "id sha scope", queue)
b.table(
    "methods",
    "id sha cfrLine javapLine directRefs",
    [
        (
            i,
            methods[i]["code_sha256"],
            methods[i]["cfr_line"],
            methods[i]["javap_line"],
            len(groups[i]),
        )
        for i in sorted(seen)
    ],
)
rules = {
    "icon": "func_149691_a|func_149651_a|getIcon|registerBlockIcons",
    "bubble": "Bubble",
    "particle": "Particle",
    "audio": "Sound",
    "write": "setBlock|setTile|func_147465_d|func_72921_c",
    "geometry": "Bounds|BoundingBox|Collision|RenderType",
    "input": "onBlockActivated|onEntityCollidedWithBlock|updateTick|randomDisplayTick|func_149727_a|func_149670_a|func_149674_a|func_149734_b",
}
for r in b.rows(root.parent / "ora-master-001-d/ledger/materials.csv"):
    ids = by[r["owner"]]

    def find(pattern):
        result = []
        for i in ids:
            m = methods[i]
            if re.search(pattern, m["name"] + " " + (m["mcp_alias"] or ""), re.I):
                result.append(m["name"] + "#L" + str(m["cfr_line"]))
            for pc, n, a, s in groups[i]:
                if re.search(pattern, str(n) + " " + a, re.I):
                    result.append(m["name"] + "@" + str(pc) + "=" + str(n))
        return "|".join(result) or "UNKNOWN"

    mat.append(
        (r["registry"], r["owner"], r["parent"], *[find(p) for p in rules.values()])
    )
assert len(mat) == 49
b.table("surface-bubbles", "registry owner parent " + " ".join(rules), mat)
files = b.rows(b.BASE / "ledger/files.csv")
b.table(
    "resources",
    "path sha role",
    [
        (
            r["path"],
            r["sha256"],
            (
                "animation"
                if r["path"].endswith(".mcmeta")
                else "audio" if "sound" in r["path"] else "sprite_or_model_texture"
            ),
        )
        for r in files
        if r["path"].endswith((".mcmeta", ".ogg", ".png", "sounds.json"))
    ],
)
cov = b.load(E / "coverage.json")
for r in cov.values():
    r.update(before=r["after"], delta=0)
(b.OUT / "coverage.json").write_text(json.dumps(cov, indent=2) + "\n")
for run in ("player", "camera", "optional"):
    data = b.load(root / "logs" / run / "observation.json")
    print(run, collections.Counter(r[0] for r in data))
    print([(r[1], r[-1]) for r in data if r[0] == "sound"])
    if run != "player":
        summary = []
        for n in range(45, 448, 45):
            for view in range(3):

                def select(tag):
                    return [
                        r
                        for r in data
                        if r[0] == tag and n + 5 <= r[1] < n + 45 and r[3] == view
                    ]

                a = select("before")
                z = select("after")
                summary.append(
                    (
                        n,
                        view,
                        len(a),
                        len(z),
                        sum(r[4] != view for r in z),
                        *[
                            (
                                round(statistics.median(abs(r[-1]) for r in v), 4)
                                if v
                                else "UNKNOWN"
                            )
                            for v in (a, z)
                        ],
                    )
                )
        assert (
            sum(r[0] == "before" for r in data)
            == sum(r[0] == "after" for r in data)
            > 0
        )
        assert all(r[5] == (run == "camera") for r in data if r[0] == "after")
        b.table(
            run,
            "start requested before after switched medianAbsZBefore medianAbsZAfter",
            summary,
        )
# Compact cross-index of visual dependencies, no bytecode or model payloads.
events = []
for i in sorted(methods):
    m = methods[i]
    if i in seen or m["name"] == "isEntityInsideOfBlockS" or "Bubble" in m["name"]:
        for pc, n, a, s in groups[i]:
            if re.search(
                "spawn.*Bubble|Icon|Texture|Sound|Particle|func_149733_h|glColor|glScale|glBlend|glDepth|isEntityInside|ThirdPerson|thirdPersonView|func_94245_a|setBlock|QSCover",
                str(n) + " " + a,
            ):
                events.append((i, pc, s, a))
b.table("events", "method pc symbol alias", events)
overlay = b.evidence(
    "private/cfr/MoreFunQuicksandMod/main/client/CustomRenderOverlayEvent.java"
)
keys = re.findall(r"MFQM\.(\w+)", next(x for x in overlay if "quicksandIDS = new" in x))
assert keys[19] == "MossBlock"
b.table(
    "overlay",
    "order field side",
    [(i, k, 1 if i == 19 else 2) for i, k in enumerate(keys)],
)
for run in ["player", "camera", "optional"]:
    data = b.load(root / "logs" / run / "observation.json")
    assert sum(r[0] == "server" for r in data) == 448
    assert all(len(r) == 7 for r in data if r[0] == "pixel")
    print(
        run,
        "RGBA RGB distinct",
        len(set(tuple(r[4:]) for r in data if r[0] == "pixel")),
    )
# Expand direct calls with the preceding RNG/config references, never infer dominance.
context = []
for i, sites in sorted(groups.items()):
    for j, (pc, n, a, s) in enumerate(sites):
        if n and (
            n.startswith("spawn")
            and "Bubble" in n
            or a.startswith("playSound")
            or n == "func_72869_a"
        ):
            near = [
                str(p) + "=" + str(k)
                for p, k, alias, symbol in sites[:j]
                if pc - p <= 160
                and (
                    k
                    in [
                        "nextInt",
                        "nextFloat",
                        "func_82737_E",
                        "field_72995_K",
                        "field_73012_v",
                    ]
                    or symbol.startswith(b.MFQM + "#QS")
                )
            ]
            context.append((i, pc, n, "|".join(near), "UNKNOWN_guard"))
b.table("trigger-context", "method pc entry preceding160PC state", context)
proxy = b.evidence("private/cfr/MoreFunQuicksandMod/main/client/ClientProxy.java")
models = []
for line, txt in enumerate(proxy, 1):
    pair = re.search(
        r"register(?:EntityRenderingHandler|TileEntity)\((\w+)\.class,.*?new (\w+)\(",
        txt,
    )
    if pair:
        models.append(
            (line, *pair.groups(), "|".join(re.findall(r"new (Model\w+)\(", txt)))
        )
b.table("bindings", "proxyLine object renderer models", models)
# Regression checks on measured samples; this does not update the frozen coverage ledger.
for run in ["camera", "optional"]:
    summary = b.rows(b.OUT / (run + ".csv"))
    for r in summary:
        n = int(r["start"])
        if int(r["requested"]) == 0:
            continue
        assert int(r["after"]) > 0
        if 135 <= n <= 270:
            assert 1.4 < float(r["medianAbsZBefore"]) < 1.7
        if n in (90, 405):
            assert float(r["medianAbsZBefore"]) > 3.9
        if n in (315, 360):
            assert int(r["switched"]) == (int(r["after"]) if run == "camera" else 0)
    print(run, "wall and force checks PASS")
trace = b.load(root / "logs/bubble/observation.json")
calls = [r for r in trace if r[0] in ("pre", "post")]
assert [(r[0], r[2]) for r in calls] == [
    ("pre", 0.4),
    ("post", 0.4),
    ("pre", 0.401),
    ("post", 0.401),
]
assert calls[1][3] == calls[0][3] and calls[3][3] == calls[2][3] + 1
assert any(
    r[0] == "sound" and r[3] == "liquid.lavapop"
    for r in trace[trace.index(calls[0]) : trace.index(calls[1])]
)
print("bubble threshold PASS", calls)
print("bubble events", [r for r in trace if r[0] == "sound"])
