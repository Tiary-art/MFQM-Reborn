import re, hashlib, collections
from index import b, root, materials
from observations import checks, depth, raw, records, grouped, meta_samples, entities
from formulas import (
    gate,
    clay,
    morass,
    solid_honey,
    soft_shallow,
    wave,
    morass_entry,
    morass_nonliving,
)


def symbolic(m):
    lines = b.evidence("private/javap/" + m["owner"] + ".txt")
    start = next(i for i, l in enumerate(lines) if "void func_149670_a(" in l)
    code = []
    for l in lines[start + 3 :]:
        if not l.strip():
            break
        code.append(" ".join(re.sub(r"#\d+(?=\s+//)", "", l).split()))
    assert code and code[0].startswith("0:")
    return "\n".join(code)


def verify():
    checks()
    data = b.rows(b.OUT / "materials.csv")
    assert len(data) == len({a["registry"] for a in data}) == 49
    assert len(list((root / "profiles").glob("*.md"))) == 49
    eq = collections.defaultdict(list)
    for m in materials:
        if "#" in m["contact"]:
            s = symbolic(m)
            eq[hashlib.sha256(s.encode()).hexdigest()].append(m["registry"])
    b.table("symbolic", "sha256 registry", [(h, "|".join(v)) for h, v in eq.items()])
    print("matching instruction listings", [g for g in eq.values() if len(g) > 1])
    assert sum(map(len, eq.values())) == 39
    assert sum(r["fragment"].startswith("gate") for r in data) == 26
    assert gate(-0.1, -0.1, 2) == -0.05 and gate(-0.099, -0.1, 2) == 0
    assert clay(-0.3, 4) == -0.03 and abs(clay(-0.3, 5) + 0.2) < 1e-12
    assert morass(6) == 0.1 and morass(7) == 0.15
    counts = collections.Counter()
    for key, meta, d, x, v, x1, v1, z1, web, dx, dy, dz, ground, dead in depth:
        d, x, v = map(float, (d, x, v))
        if key == "MFQM:SolidHoney":
            out, g, w = solid_honey(151 - d, 150, True, False)
            assert (
                abs(out - v1) < 1e-12
                and x1 == z1 == 0
                and ground == g
                and (web == "true") == w
            )
        elif key == "MFQM:BlossomBlock":
            assert abs(x1 - 0.9 * x) < 1e-12 and v1 == v
        elif key == "MFQM:SoftQuicksand" and d == 0.12 and v <= 0:
            corr, out = soft_shallow(1.3 - d, v, x)
            assert (
                abs(dx - corr) < 1e-10
                and abs(out - v1) < 1e-10
                and abs(0.71 * x - x1) < 1e-10
            )
        elif key in ["MFQM:LiquidMire0", "MFQM:LiquidMire1", "MFQM:Acid"]:
            assert meta == 0
            acid = key == "MFQM:Acid"
            k = 1.5 - d - (0 if acid else 0.075)
            # t=1 sine monotone on this narrow interval. Include both random outcomes.
            ranges = [
                sorted(
                    wave(k, k - v, v, 1 + x / 2, 1, acid, u, 0, extra=extra)
                    for u in (0, 1)
                )
                for extra in (False, True)
            ]
            assert any(lo - 1e-12 <= v1 <= hi + 1e-12 for lo, hi in ranges), (
                key,
                d,
                x,
                v,
                v1,
                ranges,
            )
        else:
            continue
        counts[key] += 1
    print("PASS callback comparisons (wave is bounded)", counts)
    shifts = b.rows(root / "logs/shift/callbacks.csv")
    assert len(shifts) == 34
    rev = [r for r in shifts if r["move"] == "7"]
    assert len(rev) == 2 and abs(float(rev[1]["posX"]) - 152.71) < 1e-10
    assert len(raw("rescue")) == 288 and not list(records("rescue", "CAST_D"))
    for key, g in grouped(
        (list(records("cast", "CAST_D")) + list(records("hand", "CAST_D")))
    ).items():
        assert [int(r[1]) for r in g] == list(range(36))
        assert any(r[3] == "true" and r[5] == "false" for r in g)
    print("PASS shift and real tool attachment checks")
    for key, i, meta, block, after, x, v, z, w, dx in meta_samples():
        if key == "MFQM:Morass":
            assert i == meta and abs(x - morass_entry(i, 0.09, -0.32)[0]) < 1e-12
        if key == "MFQM:SinkingClay":
            assert (
                i == meta
                and abs(x - (0 if i > 4 else 0.09 * 0.9100000262260437)) < 1e-12
            )
            assert abs(v - (clay(-0.32, i) if i > 4 else 0.08)) < 1e-12
    for key, meta, kind, x, v, z, g, dead in entities:
        if key == "MFQM:Morass" and kind != "passive.EntityPig":
            assert (x, v) == morass_nonliving(meta, 1.15, 0.08, -0.22)[:2]
    for key, g in grouped(raw("awake")).items():
        name = key.split("/")[0]
        bottom = next((r[1] for r in g if r[17] <= 147.000001), None)
        assert bottom == {
            "MFQM:Quicksand": 1762,
            "MFQM:Bog": 1762,
            "MFQM:SoftQuicksand": 1873,
            "minecraft:air": 14,
        }.get(name)
        assert g[-1][16] == (name == "minecraft:air")
    assert len(b.rows(b.OUT / "guards.csv")) == 1504
    print(
        "PASS 784 requests (769 callbacks, 15 replacements), 32 metadata comparisons, two Morass nonliving, 14 boat floor checks"
    )


if __name__ == "__main__":
    verify()
