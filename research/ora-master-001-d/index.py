import sys, re, collections
from pathlib import Path

root = Path(__file__).resolve().parent
sys.path.insert(0, str(root.parent / "ora-master-001-b/tooling"))
import common as b

prior = b.OUT
b.OUT = root / "ledger"
db = b.database()
materials = b.rows(root.parent / "ora-master-001-c/ledger/materials.csv")


def body(m):
    if "#" not in m["contact"]:
        return ""
    return (
        "\n".join(b.evidence("private/cfr/" + m["owner"] + ".java"))
        .split("void func_149670_a(")[-1]
        .split("\n    }")[0]
    )


special = {
    "HPeat": "泥炭实体块",
    "SandstoneTrapBlock": "连锁换块陷阱，检查 chainReaction",
    "HardenedClay": "硬化黏土",
    "Honeycomb": "蜂巢",
    "ChocolateBlock": "固体巧克力",
    "LureBlock": "诱饵功能块",
    "WaxWood": "木材",
    "CustomLilyPad": "浮叶",
    "MoorGrass": "草本",
    "LeavesPile": "落叶",
    "Moor": "仅 web，更新可转 Mire 或 Morass",
    "Tendrils": "仅 web",
    "Gas": "气体状态与伤害",
    "SolidHoney": "黏性支撑面",
    "BlossomBlock": "陷阱主体，水平乘 0.9",
    "BlossomBlockSlab": "方向推移",
    "MeatWall": "方向推移与减速",
    "TempVore": "花陷阱临时吸入",
    "TempMeat": "肉墙临时吸入",
}


def classify(m):
    key = m["registry"][5:]
    if "#" not in m["contact"]:
        return "换块陷阱" if key == "SandstoneTrapBlock" else "外部继承/功能装饰"
    if key in special:
        return "临时陷阱" if key.startswith("Temp") else "特殊接触"
    return "流体陷入" if m["parent"].endswith("BlockFluidClassic") else "固态陷入"


def make():
    from observations import shapes, depth, entities, meta_samples

    meta = meta_samples()
    stacks = b.rows(prior / "metadata-stacks.csv")
    reg = {
        a["key_or_name"]: a
        for a in b.rows(prior / "registry-objects.csv")
        if a["kind"] == "BLOCK"
    }
    cfg = b.rows(prior / "method-to-config.csv")
    profiles = []
    sites = []
    groups = collections.defaultdict(list)
    for m in materials:
        key = m["registry"]
        n = key[5:]
        owner = m["owner"]
        c = m["contact"]
        t = body(m)
        r = reg[key]
        method = db.execute(
            "select code_sha256,javap_line,cfr_line from method where id=?", (c,)
        ).fetchone()
        sha, javap, cfr = method or ("", "", "")
        gates = re.findall(r"70181_x > ([-.0-9]+).*?70181_x /= ([.0-9]+)", t)
        gate = "|".join(a + "/" + d for a, d in gates)
        family = (
            "gate " + gate
            if gate
            else (
                "wave"
                if "Math.min(entity.field_70181_x / 1.25" in t
                else (
                    "web-only"
                    if n in ("Tendrils", "Moor")
                    else "external" if not t else "independent " + n
                )
            )
        )
        groups[family].append(n)
        tags = collections.defaultdict(list)
        for caller, pc, op, target, alias, symbol in db.execute(
            "select caller,pc,opcode,target_name,reference.mcp_alias,symbol from reference join method on id=caller where owner=? order by caller,pc",
            (owner,),
        ):
            tag = next(
                (
                    name
                    for name, pat in [
                        (
                            "运动",
                            "70159_w|70181_x|70179_y|70107_b|70110_aj|70122_E|70143_R|70134_J|70091_d|[Ss]tuck|suction",
                        ),
                        ("状态", "[Uu]nder|[Aa]ir|[Dd]rown|70097_a|70690_d|[Dd]amage"),
                        (
                            "表现",
                            "[Mm]uddy|[Bb]ubble|[Ss]ound|[Pp]article|72980_b|72956_a|72869_a|[Tt]entacle",
                        ),
                        (
                            "环境",
                            "72805_g|147439_a|147465_d|72921_c|147468_f|[Ff]low|[Ss]pread|[Dd]epth|[Ss]afe|[Ss]urface|[Ss]hape|[Gg]ravity|[Ss]etBlock",
                        ),
                        ("分端", "72995_K|[Cc]lient"),
                        ("工具", "[Rr]ope|[Hh]ook|[Rr]escue|[Bb]oot"),
                        ("时间", "nextInt|nextFloat|82737_E"),
                    ]
                    if re.search(pat, target + " " + (alias or ""))
                ),
                None,
            )
            if tag:
                sites.append([key, tag, caller, pc, op, symbol, alias])
                if caller == c:
                    tags[target].append(str(pc))

        def pc(*names):
            return (
                " ".join(f"{k}@{','.join(v)}" for k, v in tags.items() if k in names)
                or "—"
            )

        def fmt(rows):
            return (
                "\n".join("- " + " / ".join(str(v) for v in a) for a in rows)
                or "UNKNOWN"
            )

        loc = [
            s["damage"] + "→" + s["candidate_name"]
            for s in stacks
            if s["registry"] == key
        ]
        opt = sorted({s["field"] for s in cfg if s["method"].startswith(owner + "#")})
        ys = [a for a in depth if a[0] == key]
        bounds = [a for a in shapes if a[0].startswith(key + "/")]
        assert len(ys) == 18 and len(bounds) == 5
        expr = [
            re.sub(
                r"\(double\)|entity.field_70163_u|EposY",
                lambda m: "" if m[0] == "(double)" else "p",
                l.split("=")[1].strip(" ;"),
            )
            for l in t.splitlines()
            if re.match(r"\s*(double )?oy = ", l)
        ]
        xops = [
            l.strip()
            .replace("entity.field_70159_w", "X")
            .replace("(double)", "")
            .rstrip(";")
            for l in t.splitlines()
            if l.strip().startswith("entity.field_70159_w ")
        ]
        limits = sorted(set(re.findall(r"\bkof1 [<>]=? (-?[\d.]+)", t)))
        trigger = re.findall(r"if \(entRotate \|\| Math.abs\([^)]*\) > ([\d.]+)", t)
        drag = re.findall(r"movKofDiv = (1\.0 [^;]*movDis[^;]*);", t)
        jump = re.findall(r"if \(EposY - EprevPosY > ([\d.]+)\) \{\s*entJump", t)
        typ = classify(m)
        note = special.get(n, "按独立分支保留，见算法表")
        profiles.append(
            [
                key,
                typ,
                "|".join(trigger),
                "|".join(drag),
                "|".join(jump),
                note,
                owner,
                m["parent"],
                c,
                sha,
                javap,
                cfr,
                family,
                "|".join(expr),
                "|".join(limits),
                "|".join(xops),
                m["signals"],
                m["entity_tests"],
                "|".join(opt),
                "|".join(loc),
                r["method_pc"],
                "PARTIAL",
            ]
        )
        doc = f"""# {key} · {typ} · PARTIAL

{note}。注册 {r['field']}，{r['method_pc']}，条件 {r['enclosing_guard']}。默认创造栏 damage→候选名称 {', '.join(loc) or '未见栈，不能据此断言不可获得'}。B 类内直接配置字段 {', '.join(opt) or '未检出'}，不含外部事件与间接配置。

- {owner} → {m['parent']}
- 接触 {c}，原 Code {sha or '外部'}，javap / CFR 行 {javap} / {cfr or "—"}
- 碰撞 {m['collision_box']}
- 状态用途与依赖线索 {m['signals'] or '见父类'}。特殊实体类型检查 {m['entity_tests'] or '未检出'}，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

{fmt(bounds)}

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

{fmt([a[1:] for a in meta if a[0]==key])}

## 回调路径

- 移动判据候选 |ΔX| > {', '.join(trigger) or '—'}，移动项 {', '.join(drag) or '—'}，跳跃候选 ΔY > {', '.join(jump) or '—'}。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 {family}。取负前 oy 按源码顺序为 { '；'.join(expr) or '未提取'}。K 比较常量 {', '.join(limits) or '—'}，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 {'；'.join(xops) or '未提取'}。不能串行为一个公式。坐标修正 {pc('func_70107_b')}。
- Y 读写 {pc('field_70181_x')}。web、受困及吸附候选 {pc('func_70110_aj','setStuckEffect','suctionWorldCheck')}。
- 客户端标记 {pc('field_72995_K')}。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

{fmt([a[1:] for a in ys])}

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

{fmt([a[1:] for a in entities if a[0]==key])}
"""
        (root / "profiles" / (n + ".md")).write_text(doc)
    b.table(
        "materials",
        "registry category xThreshold movingDiv jumpThreshold note owner parent contact codeSHA javapLine cfrLine fragment oy Klimits Xops signals entityTests classConfig stacks registration status",
        profiles,
    )
    b.table("sites", "registry topic caller pc op symbol alias", sites)
    b.table(
        "families",
        "fragment count materials",
        [(k, len(v), "|".join(v)) for k, v in groups.items()],
    )
    print(
        collections.Counter(p[1] for p in profiles),
        len(sites),
        collections.Counter(p[9] for p in profiles if p[9]).most_common(2),
    )


if __name__ == "__main__":
    make()
