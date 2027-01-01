"""Generate L1 inventory and a separate, conservative Stage C worklist."""

from collections import defaultdict, deque
import re
from common import *


def gather(c):
    members = defaultdict(set)
    for mid, system in c.execute("select method_id,system_id from membership"):
        members[mid].add(system)
    methods = {r["id"]: r for r in c.execute("select * from method order by id")}
    prior = {r["method_id"]: r for r in rows(A / "ledger/methods-delta.csv")}
    config_fields = {r["field"] for r in rows(OUT / "config-read-sites.csv")}
    refs = defaultdict(list)
    types = defaultdict(list)
    for r in c.execute("select * from reference order by caller,pc"):
        refs[r["caller"]].append(r)
    for mid, pc, typ in c.execute(
        "select method_id,pc,type from type_use where method_id is not null order by method_id,pc"
    ):
        types[mid].append((pc, typ))
    topics = [
        (
            "接触入口",
            "onEntityCollidedWithBlock|func_149670_a|isEntityInsideOfBlock|isTrulySink|isEntityInsideOfMaterial|func_149668_a",
        ),
        ("陷入位置与深度", "posY|prevPosY|boundingBox|minY|maxY|getEntityBoundingBox"),
        ("下沉与垂直速度", "motionY|fallDistance|setVelocity"),
        (
            "挣扎与跳跃",
            "jump|Jump|PotionStuck|Struggle|struggle|moveForward|moveStrafing",
        ),
        ("水平移动限制", "motionX|motionZ|setInWeb|jumpMovementFactor"),
        ("实体类别", "EntityLivingBase|EntityPlayer|EntityItem|EntityMob"),
        ("船", "EntityBoat"),
        (
            "骑乘候选",
            "ridingEntity|riddenByEntity|mountEntity|field_70154_o|field_70153_n",
        ),
        ("模式", "isCreativeMode|capabilities|disableDamage|allowFlying|isFlying"),
    ]
    topics = [(k, re.compile(v)) for k, v in topics]
    stage_c = []
    classlist = []
    physics = set()
    for mid, m in methods.items():
        original = members[mid]
        assert original
        tags = set(original)
        ev = []
        for code, pattern in [
            ("01", "#(?:registerEntityEgg|registerClientEntity|getUniqueEntityEggId)"),
            ("08", "#get(?:Last)?Muddy(?:Type|Level)"),
            ("24", "#Sign"),
            ("14", "/entity/Entity"),
            ("06", "#(?:jumpKey|crouchKey|getPlayerMC)"),
            ("02", "/CustomMaterial"),
            ("16", "/CustomGenerationEvent"),
            ("23", "/HandEvent"),
            ("13", "/CustomFuelHandler"),
            ("24", "/Fields#"),
            ("01", "/(?:ClientProxy|CommonProxy)#"),
        ]:
            if re.search(pattern, mid):
                tags.add(code)
                ev.append(code + "=owner or method")
        cfg = sorted(
            {
                r["target_name"]
                for r in refs[mid]
                if r["target_owner"] == MFQM and r["target_name"] in config_fields
            }
        )
        if cfg:
            tags.add("19")
            ev.append("config fields " + ",".join(cfg))
        tokens = mid + " " + " ".join(r["symbol"] for r in refs[mid])
        for k, p in [
            (
                "22",
                "ItemArmor|Item(?:Pre)?WadingBoots|ItemBoots|ItemGasMask|ItemLifeJacket|armorInventory|field_70460_b",
            ),
            (
                "23",
                "EntityInteractEvent|onEntityInteract|onEntityCollidedWithBlock|func_149670_a|interactFirst",
            ),
            ("24", "isChildOf|clamp_|floor_double|MathHelper|java/lang/Math#"),
        ]:
            if match := re.search(p, tokens):
                tags.add(k)
                ev.append(k + "=" + match[0])
        if len(tags) > 1:
            tags.discard("21")
        priority = (
            "P0"
            if tags & {"19", "01", "05", "06"}
            else (
                "P1"
                if tags & {"04", "12", "16", "17", "18", "20", "23"}
                else "P3" if tags == {"21"} else "P2"
            )
        )
        d = prior.get(mid, {})
        classlist.append(
            (
                mid,
                m["r0_id"],
                m["owner"],
                m["name"],
                m["descriptor"],
                m["code_sha256"],
                ",".join(sorted(tags)),
                priority,
                "; ".join(ev),
                d.get("new_semantic", m["semantic_status"]),
                d.get("new_dynamic", m["dynamic_status"]),
                m["port_status"],
            )
        )
        occurrences = (
            [("", "signature", mid, "")]
            + [(r["pc"], r["opcode"], r["symbol"], r["mcp_alias"]) for r in refs[mid]]
            + [(pc, "type", t, "") for pc, t in types[mid]]
        )
        for pc, op, sym, alias in occurrences:
            hits = [k for k, p in topics if p.search(sym + " " + alias)]
            if not hits:
                continue
            if set(hits) - {"实体类别"} or tags & {"05", "06"}:
                physics.add(mid)
            stage_c.append((mid, m["owner"], pc, op, sym, alias, ",".join(hits)))
    assert len(classlist) == 1955
    table(
        "method-classification",
        "method r0_id owner name descriptor code_sha256 system_ids priority additional_basis semantic dynamic port",
        classlist,
    )
    table(
        "physics-sites",
        "method owner pc opcode_or_basis target_or_type mcp_alias research_topics",
        stage_c,
    )
    edges = list(
        c.execute(
            "select caller,pc,opcode,symbol from calls where symbol in (select id from method) order by caller,pc"
        )
    )
    graph = defaultdict(list)
    reverse = defaultdict(list)
    for src, pc, op, dst in edges:
        graph[src].append(dst)
        reverse[dst].append(src)

    def distances(g):
        dist = dict.fromkeys(physics, 0)
        queue = deque(sorted(dist))
        while queue:
            src = queue.popleft()
            for dst in g[src]:
                if dst not in dist:
                    dist[dst] = dist[src] + 1
                    queue.append(dst)
        return dist

    forward, back = distances(graph), distances(reverse)
    table(
        "physics-methods",
        "method owner direct_seed depth_from_seed depth_to_seed",
        [
            (
                mid,
                methods[mid]["owner"],
                int(mid in physics),
                forward.get(mid, ""),
                back.get(mid, ""),
            )
            for mid in sorted(forward.keys() | back.keys())
        ],
    )
    fields = [
        (
            r["caller"],
            r["pc"],
            r["opcode"],
            r["target_owner"],
            r["target_name"],
            r["descriptor"],
            r["mcp_alias"],
        )
        for mid in sorted(forward.keys() | back.keys())
        for r in refs[mid]
        if r["opcode"].startswith(("put", "get"))
    ]
    table(
        "physics-field-access",
        "method pc opcode field_owner field_name descriptor alias",
        fields,
    )
    table("internal-calls", "caller pc opcode symbolic_callee", edges)
    table(
        "systems",
        "id meaning",
        list(c.execute("select id,name_zh from system order by id"))
        + [
            ("22", "装备及装备访问"),
            ("23", "实体交互入口或引用"),
            ("24", "通用辅助操作或其调用者"),
        ],
    )


if __name__ == "__main__":
    gather(database())
