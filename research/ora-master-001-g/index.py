from pathlib import Path
import csv, io, subprocess, re, sys, collections

root = Path(__file__).resolve().parent
sys.path.insert(0, str(root.parent / "ora-master-001-b/tooling"))
import common as b

B = b.OUT
b.OUT = root / "ledger"
F = "2e1f1236a13759cdfc4860c3156e7766d51dbfd9"


def frozen(path):
    return list(
        csv.DictReader(
            io.StringIO(
                subprocess.check_output(
                    [
                        "git",
                        "show",
                        F + ":research/ora-master-001-f/ledger/" + path + ".csv",
                    ],
                    cwd=root,
                    text=True,
                )
            )
        )
    )


db = b.database()
M = {r["id"]: r for r in db.execute("select * from method")}
gen = {r["id"]: r["sha"] for r in frozen("phase-g")}
assert (
    len(M) == 1955
    and len(gen) == 201
    and all(M[i]["code_sha256"] == sha for i, sha in gen.items())
)
regs = b.rows(B / "registry-objects.csv")
config = collections.defaultdict(set)
for r in b.rows(B / "method-to-config.csv"):
    config[r["method"]].add(r["field"])
refs = collections.defaultdict(list)
for i, pc, op, name, sym, a in db.execute(
    "select caller,pc,opcode,target_name,symbol,mcp_alias from reference order by caller,pc"
):
    refs[i].append((pc, op, name, sym, a or name or ""))


def collect(i, pat):
    return "|".join(
        f"{pc}:{a}"
        for pc, op, n, sym, a in refs[i]
        if re.search(pat, a + " " + str(n), re.I)
    )


def cfg(i):
    return "|".join(sorted(config[i]))


def line(i):
    r = M[i]
    return [
        i,
        r["code_sha256"],
        r["cfr_line"],
        r["javap_line"],
        r["decompile_status"],
        cfg(i),
    ]


base = "method sha cfr javap decompile directConfig"
b.table(
    "world",
    base + " biome terrain rng writes calls naturalRate",
    [
        line(i)
        + [
            collect(i, "biome|dimension|height|altitude|field_76574_g"),
            collect(i, "^valid|^genIs|^isGround|^get.*Type|^soilBlock|^fillerBlock"),
            collect(i, "^next"),
            collect(i, "setBlock|setTile|func_147465_d|func_72921_c"),
            collect(i, "^(generate|spawn|place)"),
            "UNKNOWN",
        ]
        for i in gen
    ],
)
tool = [
    i
    for i in M
    if re.search(
        r"/(items/|(?:Rope|Hook|Rescue)Message|entity/Entity(?:Rope|Hook|Rescue|LongStick|LiqBall))",
        i,
    )
]
b.table(
    "tools",
    base + " use damage net movement effects",
    [
        line(i)
        + [
            collect(i, "item|use|equip|armor|stack"),
            collect(i, "damage|durab|func_77964_b"),
            collect(i, "len|send|byte|message|arrayPlayers"),
            collect(i, "motion|velocity|position|movFactor|MaxYSpeed|minAbs"),
            collect(i, "sound|particle|icon"),
        ]
        for i in sorted(tool)
    ],
)
recipes = [
    r
    for r in b.rows(B / "registry-sites.csv")
    if re.search("Recipe|Smelting", r["target"])
]
b.table(
    "recipes",
    "method pc target cfr guard fields",
    [
        (
            r["method"],
            r["pc"],
            r["target"],
            r["cfr_line"],
            r["enclosing_condition"],
            r["selected_fields"],
        )
        for r in recipes
    ],
)
eggs = b.rows(B / "spawn-eggs.csv")
pools = b.rows(B / "spawn-pools.csv")
bind = {r["object"]: r["renderer"] for r in frozen("bindings")}
ents = []
detail = []
for r in regs:
    if r["kind"] != "ENTITY":
        continue
    k = r["static_owner"]
    owner = "MoreFunQuicksandMod/main/entity/" + k
    ids = [i for i, m in M.items() if m["owner"] == owner]
    assert ids
    rows = [x for x in pools if x["entity"].endswith("." + k)]
    ents.append(
        [
            r["object_id"],
            k,
            r["key_or_name"],
            r["enclosing_guard"],
            r["method_pc"],
            int("client-default" in r["seen_in"]),
            int("client-off" in r["seen_in"]),
            int("server-spawn-off" in r["seen_in"]),
            bind.get(k, "UNKNOWN"),
            len(ids),
            len(rows),
            "|".join(sorted({x["weight"] for x in rows})),
            "|".join(
                x["global_id"]
                for x in eggs
                if x["entity"].endswith("." + k) and x["run"] == "client-default"
            ),
        ]
    )
    for i in sorted(ids):
        detail.append(
            line(i)
            + [
                M[i]["mcp_alias"],
                collect(i, "target|task|attack|damage|health|defen|armor|path"),
                collect(i, "slime|mud|block|quicksand|tentacle|spawn|material"),
                collect(i, "drop|item|loot"),
                collect(i, "tag|nbt|watcher|write|read"),
                collect(i, "sound|particle|texture"),
            ]
        )
assert len(ents) == 16
b.table(
    "entities",
    "object class key guard registration defaultClient clientOff spawnOff renderer methodCount poolRows weights eggIDs",
    ents,
)
b.table(
    "entity-methods",
    base + " alias combat environment drop persistence effects",
    detail,
)
print(
    "world,tools,recipes,entities,entity methods",
    len(gen),
    len(tool),
    len(recipes),
    len(ents),
    len(detail),
)
print("default/off/spawnOff", [sum(r[j] for r in ents) for j in (5, 6, 7)])
raw = b.load(root / "logs/controlled/observation.json")
assert len(raw) == 75
checks = []
for r in raw:
    if ":" in r[0]:
        (i,) = [i for i in gen if "#" + r[1] + "(" in i and "/CustomWorldGen#" in i]
        checks.append([i, gen[i], r[0], r[2], r[3]])
    else:
        assert r[2] == 4 and r[1] == r[3]
assert len(set(tuple(r[:4]) for r in checks)) == 63
b.table("predicates", "method sha block variant observed", checks)
print("PASS 63 direct predicate cases and 12 codec roundtrips")
# The decision is a review plan, not an assertion of behavioral parity.
plan = """registry/ModBlocks KEEP P0 注册键 旧存档加载 旧名别名
content/LegacyVariants ADAPT P0 状态表 变体往返 非法meta
content/SafeMaterialFluid KEEP P0 流体模型 冲毁与含水 其他流体
physics/MudGeometry ADAPT P0 形状 边界射线 硬底
physics/MotionRuntime REWRITE P0 D公式 入射与出界 多介质
physics/SinkEngine ADAPT P0 玩家输入 跳跃与潜行 重复写
physics/NativeAir ADAPT P0 HUD 脱离回气 装备组合
client/coating/PixelSkin IMPROVE P1 UV 双端清洗 远端姿态
client/MaterialView IMPROVE P0 底面图 前后视角 混合边界
client/CoatingLayer UNKNOWN P2 模型 装备穿透 特殊模型
content/MaterialEffects ADAPT P1 音频 破裂与落地 冷却
content/MoorSurface ADAPT P1 顶面 邻居更新 恢复条件
registry/RestoredItems ADAPT P1 配方 耐久与使用 占位功能
UNKNOWN UNKNOWN P1 生物模型 AI与掉落 生态平衡
UNKNOWN UNKNOWN P2 方块实体 存读与渲染 数据版本
worldgen/package-info REWRITE P1 群系标签 多种子统计 维度联动
state/SinkState KEEP P0 存档键 重登与死亡 迁移
network/SinkNetwork ADAPT P0 协议 延时与重放 工具授权
physics/SinkConfig ADAPT P0 选项 配置矩阵 同步
integration/OriginalContactBridge UNKNOWN P2 许可证 联动环境 依赖版本
UNKNOWN UNKNOWN P2 待定 静态复核 未分类
registry/RestoredItems UNKNOWN P1 护甲层 靴子与背心 保护条件
rescue/package-info REPLACE P1 合规授权 牵引与脱离 多人约束
UNKNOWN UNKNOWN P2 工具链 重载调用 上下文"""
systems = b.rows(B / "systems.csv")
classification = b.rows(B / "method-classification.csv")
assert len(systems) == len(plan.splitlines()) == 24 and len(classification) == 1955
rows = []
for r, l in zip(systems, plan.splitlines()):
    path, decision, priority, resource, test, unknown = l.split()
    if path != "UNKNOWN":
        path += ".java"
        assert (
            b.REPO / "forge-1.20.1/src/main/java/art/tiary/mfqm" / path
        ).exists(), path
    rows.append(
        [r["id"], r["meaning"], path, decision, priority, resource, test, unknown]
    )
b.table("decisions", "id feature reviewPath action priority resource test gap", rows)
b.table(
    "method-map",
    "method originalID systems config internalDependencies status",
    [
        (
            r["method"],
            r["r0_id"],
            r["system_ids"],
            cfg(r["method"]),
            len([1 for pc, op, n, s, a in refs[r["method"]] if s in M]),
            r["semantic"],
        )
        for r in classification
    ],
)
assert set(x["method"] for x in classification) == set(M)
assert len(b.rows(B / "internal-calls.csv")) == 12282
coverage = b.load(root.parent / "ora-master-001-e/ledger/coverage.json")
for v in coverage.values():
    v.update(before=v["after"], delta=0)
(b.OUT / "coverage.json").write_text(b.json.dumps(coverage, indent=2) + "\n")
print(
    "PASS 24 classifications, 1955 method links, 12282 inherited exact internal edges"
)
flow = []
for i in sorted(tool):
    for pc, op, name, symbol, alias in refs[i]:
        if re.search(
            "Len|Watcher|Message|[Mm]ovFactor|MaxYSpeed|arrayPlayers|sendToServer|[Rr]eadFloat|[Ww]riteFloat|[Mm]otion[XYZ]|[Ss]etPosition",
            symbol + " " + alias,
        ):
            flow.append([i, pc, op, symbol, alias])
b.table("flow", "method pc op symbol alias", flow)
items = [r for r in regs if r["kind"] == "ITEM"]
b.table(
    "items",
    "object key field owner guard defaultSeen recipeLineCandidates action",
    [
        (
            r["object_id"],
            r["key_or_name"],
            r["field"],
            r["static_owner"],
            r["enclosing_guard"],
            int("client-default" in r["seen_in"]),
            "|".join(
                x["cfr_line"]
                for x in recipes
                if r["field"]
                and x["cfr_line"]
                and re.search(
                    r"\b" + re.escape(r["field"]) + r"\b",
                    b.evidence(x["cfr_member"])[int(x["cfr_line"]) - 1],
                )
            ),
            "IMPROVE" if re.search("Hook|Rope|Rescue", r["key_or_name"]) else "UNKNOWN",
        )
        for r in items
    ],
)
print("flow sites, item candidates", len(flow), len(items))
