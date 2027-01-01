"""Read-only ORA baseline. This overlay never rewrites prior ledgers."""

from pathlib import Path
import sys, re, collections, json

root = Path(__file__).resolve().parent
sys.path.insert(0, str(root.parent / "ora-master-001-b/tooling"))
import common as b

B = b.OUT
C = root.parent / "ora-master-001-c/ledger"
D = root.parent / "ora-master-001-d/ledger"
b.OUT = root / "ledger"
db = b.database()
methods = {r["method"]: r for r in b.rows(B / "method-classification.csv")}
assert len(methods) == 1955
blocks = b.rows(D / "materials.csv")


def raw(run):
    return b.load(root / "logs" / run / "observation.json")


def code(owner):
    return "\n".join(b.evidence("private/cfr/" + owner + ".java"))


def main():
    m = code(b.MFQM)
    ids = (
        re.search(
            r"quicksandIDS = new Block\[\]\{([^}]+)",
            code(b.MFQM[:-4] + "entity/EntityRope"),
        )[1]
        .replace("MFQM.", "")
        .split(", ")
    )

    def array(name):
        return [
            int(n.strip(), 0)
            for n in re.search(name + r" = new int\[\]\{([^}]+)", m)[1].split(",")
        ]

    arrays = [
        array(k)
        for k in ("mudMaxOpacity", "mudIncOpacity", "mudLastOpacity", "mudTypesColors")
    ]
    assert len(ids) == 33 and all(len(a) == 33 for a in arrays)
    b.table(
        "slots",
        "i field air max inc dryFloor RGB family",
        [
            (
                i,
                n,
                "skip" if i in (6, 7, 13, 15, 21) else "M" if i == 22 else "eye",
                *[a[i] for a in arrays],
                (
                    "slime"
                    if i in (0, 1, 3, 6, 7, 8, 15, 19, 20, 21, 25, 28, 31)
                    else "mud"
                ),
            )
            for i, n in enumerate(ids)
        ],
    )
    state = re.compile(
        "Muddy|checkEntityUnder|isEntityInsideOfBlock|CustomVarPlayer|[Aa]irEvent|CustomVarPlayer|CustomPotionEvent|PotionStuck|Drown|[Ss]tuck|[Aa]ir$|Boots|DmgMul|Taint|DamageSource|func_70097_a|func_70690_d|func_70086_ai|func_70050_g|func_70026_G|func_70648_aU|isEntityInsideOfBlock|QSCover|[Pp]otion|MudModelRenderer|RenderOverlayEvent"
    )
    visual = re.compile(
        "render|overlay|camera|model|particle|bubble|sound|surface|icon|texture|func_72980_b|func_72908_a|func_72869_a|func_149691_a|func_149669_A|func_149719_a",
        re.I,
    )
    refs = list(
        db.execute(
            "select caller,pc,opcode,target_name,symbol,mcp_alias from reference order by caller,pc"
        )
    )
    selected = {
        mid for mid, r in methods.items() if state.search(r["owner"] + "#" + r["name"])
    }
    F = []
    for mid, pc, op, name, sym, alias in refs:
        if state.search(sym + " " + (alias or "")) or state.search(name):
            selected.add(mid)
        if visual.search(sym + " " + (alias or "")) or visual.search(mid):
            F.append([mid, pc, op, sym, alias])
    b.table("phase-f", "caller pc op target alias", F)
    b.table(
        "sites",
        "caller pc op target alias",
        [
            (i, p, o, s, a)
            for i, p, o, n, s, a in refs
            if i in selected or s in selected
        ],
    )
    cfg = b.rows(B / "method-to-config.csv")
    b.table(
        "config",
        "method pc field access key",
        [
            (r["method"], r["pc"], r["field"], r["access"], r["key_id"])
            for r in cfg
            if r["method"] in selected
        ],
    )
    lookup = {r["registry"][5:]: r["owner"] for r in blocks}
    mat = []
    for key, owner in lookup.items():
        targets = collections.defaultdict(list)
        for i, p, o, n, s, a in refs:
            if methods[i]["owner"] == owner and (
                state.search(n) or n == "field_72995_K"
            ):
                targets[n].append(methods[i]["name"] + "@" + str(p))
        mat.append(
            [
                key,
                owner,
                *[
                    "|".join(targets[n])
                    for n in (
                        "checkPlayerMuddy",
                        "checkEntityUnder",
                        "isDrowning",
                        "func_70097_a",
                        "func_70690_d",
                        "WadingBoots",
                        "field_72995_K",
                    )
                ],
            ]
        )
    b.table(
        "materials", "key owner coating under drowning hit potion boots remote", mat
    )
    old = {k: v["dynamic"] for k, v in methods.items()}
    for path in (C, D):
        old.update({r["method"]: r["dynamic"] for r in b.rows(path / "delta.csv")})
    credit = {}

    def evidence(owner, name, run, where):
        hit = [
            k for k, v in methods.items() if v["owner"] == owner and v["name"] == name
        ]
        assert len(hit) == 1, (owner, name)
        k = hit[0]
        selected.add(k)
        credit[k] = [k, methods[k]["code_sha256"], 0, old[k], "PARTIAL", run, where]

    base = b.MFQM[:-4]
    for owner, name, run, label in [
        ("AirEvent", "onLivingUpdateEvent", "matrix", "all 225 direct calls"),
        ("MuddyEvent", "onLivingUpdateEvent", "life", "wash"),
        ("MuddyEvent", "onLivingDeathEvent", "life", "death"),
        ("MFQM", "isDrowning", "life", "drown"),
        ("MFQM", "getMuddyLevel", "controlled", "game.log E_LEVEL"),
        ("MFQM", "getMuddyAir", "matrix", "after"),
        ("MFQM", "setMuddyAir", "matrix", "120"),
        ("CustomVarPlayer", "saveNBTData", "player", "E_NBT"),
        ("CustomVarPlayer", "loadNBTData", "player", "E_NBT"),
    ]:
        evidence(base + owner, name, run, label)
    for name in (
        "getData",
        "setMuddyTime",
        "setMuddyLevel",
        "setMuddyType",
        "getMuddyTime",
        "getMuddyType",
        "getMuddyLevel",
    ):
        evidence(
            base + "CustomVarPlayer",
            name,
            "life" if name.startswith("get") else "matrix",
            "death" if name.startswith("get") else "reset",
        )
    for key in sorted({r[0] for r in raw("matrix") if r[5] != None}):
        evidence(lookup[key], "checkPlayerMuddy", "matrix", key + " player/boots x5 x2")
    b.table(
        "delta", "method codeSHA entryPC prior dynamic run locator", credit.values()
    )
    b.table(
        "methods",
        "method codeSHA javapLine cfrLine priorDynamic thisBatch",
        [
            (
                i,
                methods[i]["code_sha256"],
                *db.execute(
                    "select javap_line,cfr_line from method where id=?", (i,)
                ).fetchone(),
                old[i],
                "PARTIAL" if i in credit else "NOT_ATTRIBUTED",
            )
            for i in sorted(selected)
        ],
    )
    assert all(v[3] in ("NOT_RUN", "PARTIAL") for v in credit.values())
    new = sum(r[3] == "NOT_RUN" for r in credit.values())
    cov = {}
    for key, v in b.load(D / "coverage.json").items():
        n = new if key == "dynamic_attributed" else 0
        cov[key] = dict(
            before=v["after"],
            delta=n,
            after=v["after"] + n,
            denominator=v["denominator"],
        )
    (b.OUT / "coverage.json").write_text(json.dumps(cov, indent=2) + "\n")
    print(
        "scope",
        len(selected),
        "phase F indexed sites",
        len(F),
        "attributed",
        len(credit),
        "new PARTIAL",
        new,
    )


if __name__ == "__main__":
    main()
