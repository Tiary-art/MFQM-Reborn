"""Derive searchable site indexes from the ORA database and B, without copying code."""

import sys, csv, re, json
from collections import defaultdict, Counter
from pathlib import Path

root = Path(__file__).resolve().parent
sys.path.insert(0, str(root.parent / "ora-master-001-b/tooling"))
import common as b

prior = b.OUT
b.OUT = root / "ledger"
db = b.database()
methods = {m["id"]: m for m in db.execute("select * from method")}
candidates = {r["method"]: r for r in b.rows(prior / "physics-methods.csv")}
assert (
    len(candidates) == 503
    and sum(int(r["direct_seed"]) for r in candidates.values()) == 319
)
assert (
    len(methods) == 1955
    and db.execute("select count(*) from branch").fetchone()[0] == 25971
)
assert len(b.rows(prior / "internal-calls.csv")) == 12282
refs = defaultdict(list)
for r in db.execute("select * from reference order by caller,pc"):
    refs[r["caller"]].append(r)
config = defaultdict(set)
for r in b.rows(prior / "method-to-config.csv"):
    if r["access"] == "getstatic":
        config[r["method"]].add(r["field"])
topics = defaultdict(set)
for r in b.rows(prior / "physics-sites.csv"):
    topics[r["method"]].update(r["research_topics"].split(","))
status = {r["method"]: r for r in b.rows(prior / "method-classification.csv")}
join = lambda a: "|".join(sorted(set(a)))


def fieldwrites(mid):
    return [
        r
        for r in refs[mid]
        if r["opcode"] == "putfield"
        and r["mcp_alias"]
        in (
            "motionX",
            "motionY",
            "motionZ",
            "onGround",
            "fallDistance",
            "posX",
            "posY",
            "posZ",
        )
    ]


def brief(mid):
    return join(str(r["pc"]) + "=" + r["mcp_alias"] for r in fieldwrites(mid))


inventory = []
chains = []
for mid, r in candidates.items():
    m = methods[mid]
    inventory.append(
        (
            *r.values(),
            m["code_sha256"],
            status[mid]["semantic"],
            status[mid]["dynamic"],
            join(topics[mid]),
            join(config[mid]),
            brief(mid),
            sum(t["random_call"] for t in refs[mid]),
            m["javap_line"],
        )
    )
    for t in refs[mid]:
        if t["opcode"].startswith("invoke") and (
            t["symbol"] in methods
            or t["random_call"]
            or t["mcp_alias"]
            in (
                "setInWeb",
                "moveEntity",
                "setPosition",
                "setVelocity",
                "addVelocity",
                "setPositionAndUpdate",
                "getTotalWorldTime",
            )
        ):
            chains.append((mid, t["pc"], t["symbol"], t["mcp_alias"], t["opcode"]))
b.table(
    "candidates",
    "method owner seed depth_from depth_to code_sha256 inherited_semantic inherited_dynamic topics config_reads writes random_count javap_line",
    inventory,
)
b.table("chains", "method pc target alias opcode", chains)
parents = dict(db.execute("select owner,super from class"))
byclass = {(m["owner"], m["name"]): m["id"] for m in methods.values()}


def resolve(owner, name):
    while owner in parents:
        if (owner, name) in byclass:
            return byclass[owner, name]
        owner = parents[owner]
    return "EXTERNAL_OR_UNKNOWN"


materials = []
for key, cls in b.load(b.B / "logs/client-default/observation.json")["blocks"]:
    owner = cls.replace(".", "/")
    mid = resolve(owner, "func_149670_a")
    rr = refs[mid]
    flags = []
    for flag, pattern in [
        ("web", "func_70110_aj"),
        ("stuck", "setStuckEffect"),
        ("jump", "antiHoldJumpScript"),
        ("suction", "suctionWorldCheck"),
        ("meta", "func_72805_g"),
        ("effects", "func_70690_d|func_70097_a"),
        ("surface_change_candidate", "func_147465_d|func_72921_c|func_147468_f"),
    ]:
        if any(re.search(pattern, r["symbol"]) for r in rr):
            flags.append(flag)
    if fieldwrites(mid):
        flags.append("direct_motion_or_state")
    if any("Fluid" in s for s in (owner, parents[owner])):
        flags.append("fluid_candidate")
    special = join(
        r[0]
        for r in db.execute(
            "select type from type_use where method_id=? and kind='instanceof' and type like '%entity/%'",
            (mid,),
        )
    )
    materials.append(
        (
            key,
            owner,
            parents[owner],
            mid,
            resolve(owner, "func_149668_a"),
            join(flags),
            special,
            join(config[mid]),
            "PARTIAL" if flags else "UNKNOWN",
        )
    )
b.table(
    "materials",
    "registry owner parent contact collision_box signals entity_tests config status",
    materials,
)
tools = []
for mid, m in methods.items():
    if re.search("Hook|Rope|Rescue|HandEvent|LongStick", m["owner"]):
        for t in refs[mid]:
            if (
                t in fieldwrites(mid)
                or t["target_name"]
                in (
                    "curLen",
                    "Len",
                    "sendToServer",
                    "onMessage",
                    "handleCurLen",
                    "handleCurLenHook",
                )
                or t["mcp_alias"]
                in (
                    "moveEntity",
                    "setPosition",
                    "setPositionAndUpdate",
                    "addVelocity",
                    "setVelocity",
                    "mountEntity",
                )
            ):
                tools.append((mid, t["pc"], t["opcode"], t["symbol"], t["mcp_alias"]))
b.table("tools", "method pc opcode target alias", tools)
constants = []
for mid, m in methods.items():
    if m["name"] not in (
        "func_149670_a",
        "isTrulySink",
        "suctionWorldCheck",
        "Sign",
        "antiHoldJumpScript",
        "getMudSafe",
        "getMudDepth",
    ):
        continue
    for line in b.evidence("private/javap/" + m["owner"] + ".txt")[m["javap_line"] :]:
        if not line.strip():
            break
        match = re.search(r"^\s*(\d+):.*// (double|float|int|long) (.*)", line)
        if match:
            constants.append((mid, *match.groups()))
b.table("numeric-pool-sites", "method pc type literal", constants)
print(
    "candidates, selected calls, materials, tool refs, pool literals",
    *[len(x) for x in (inventory, chains, materials, tools, constants)]
)
print(Counter(r[5] for r in materials).most_common(6))
# Reconstruct the pre-enrichment B membership rule independently of the committed CSV.
base_motion = {
    r[0]
    for r in db.execute(
        "select method_id from membership where system_id in ('05','06')"
    )
}
seed = {
    mid for mid, v in topics.items() if v and (v - {"实体类别"} or mid in base_motion)
}
reach = set(seed)
for source, target in [("caller", "symbolic_callee"), ("symbolic_callee", "caller")]:
    edges = defaultdict(set)
    for r in b.rows(prior / "internal-calls.csv"):
        edges[r[source]].add(r[target])
    seen = set(seed)
    queue = list(seed)
    while queue:
        for other in edges[queue.pop()] - seen:
            seen.add(other)
            queue.append(other)
    reach.update(seen)
print("reconstructed", len(seed), len(reach - seed))
assert (len(seed), len(reach - seed)) == (311, 190)
b.table(
    "scope",
    "method original_scope committed_scope",
    [
        (
            mid,
            "seed" if mid in seed else "linked" if mid in reach else "outside",
            "seed" if candidates[mid]["direct_seed"] == "1" else "linked",
        )
        for mid in sorted(reach | candidates.keys())
    ],
)
