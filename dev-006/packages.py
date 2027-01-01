import sys, hashlib, zipfile, json
from pathlib import Path


def digest(b):
    return hashlib.sha256(b).hexdigest()


def check(p, local):
    with zipfile.ZipFile(p) as z:
        a = z.namelist()
        assert len(a) == len(set(a)) and z.testzip() is None
        assert not any(
            k.startswith(("trial/", "r2afixture/", "MoreFunQuicksandMod/"))
            or k.endswith((".java", ".zip", ".jar"))
            for k in a
        )
        assert all(
            k in a
            for k in [
                "dev004/Motion.class",
                "dev004/Swim.class",
                "dev004/Limit.class",
                "dev004/Surface.class",
                "dev004/Reference.class",
                "dev004/Descent.class",
                "dev004/Still.class",
                "META-INF/coremods.json",
                "dev004/Client$Keys.class",
            ]
        )
        for owner, path in [
            ("physics/MotionRuntime", b"prepare"),
            ("physics/SinkEngine", b"owns"),
            ("client/coating/MaterialBrush", b"coat"),
            ("client/coating/PixelSkin", b"coat"),
        ]:
            cls = z.read("art/tiary/mfqm/" + owner + ".class")
            assert b"dev004/Motion" in cls and path in cls, owner
        hooks = z.read("move.js")
        assert all(x in hooks for x in (b"jumpInFluid", b"fluidJump", b"m_6478_"))
        code = {k: digest(z.read(k)) for k in a if k.endswith(".class")}
        for k in code:
            if k.startswith("dev004/"):
                assert all(
                    b not in z.read(k)
                    for b in (b"TrialFour", b"FreePlay", b"r1.matrix", b"fixture")
                )
        if local:
            files = json.loads(Path(sys.argv[3]).read_text())["files"]
            assert all(digest(z.read(k)) == v for k, v in files.items())
            print("exact private manifest files", len(files))
        else:
            assert not any(k.endswith((".png", ".ogg")) for k in a)
        print(
            "private" if local else "public",
            digest(Path(p).read_bytes()),
            len(code),
            "classes",
        )
        return code


assert check(sys.argv[1], False) == check(sys.argv[2], True)
print("PASS identical public/private class bytes")

import csv

base = Path(__file__).parent
rows = list(csv.DictReader((base / "tabs.csv").open()))
old = json.loads(
    (
        base.parent / "forge-1.20.1/src/main/resources/data/mfqm/creative_order.json"
    ).read_text()
)
assert len(old) == 152 and len(rows) == len(set(r["stack"] for r in rows)) == 168
assert sorted(old) == sorted(r["stack"] for r in rows if r["legacyIndex"] != "-")
for tab, count in zip(["materials", "artificial", "countermeasures"], [85, 56, 27]):
    keys = [r["stack"] for r in rows if r["tab"] == tab]
    assert len(keys) == count and [k for k in keys if k in old] == [
        k for k in old if k in keys
    ]
with zipfile.ZipFile(base.parent / "dev-005-r1/mfqm-dev005r1-public.jar") as r1:
    for path in sys.argv[1:3]:
        with zipfile.ZipFile(path) as z:
            assert z.read("data/mfqm/tabs006.csv") == (base / "tabs.csv").read_bytes()
            for name in r1.namelist():
                if (
                    name.startswith("dev004/")
                    and name.endswith(".class")
                    and name not in ["dev004/Natural.class", "dev004/Client.class"]
                ):
                    assert z.read(name) == r1.read(name), name
            for name in [
                "creative_order",
                "r1_content",
                "coating_palette_v2",
                "legacy_block_catalog",
            ]:
                key = "data/mfqm/" + name + ".json"
                if name in ("creative_order", "legacy_block_catalog"):
                    prior = json.loads(r1.read(key))
                    assert json.loads(z.read(key)) == [
                        row for row in prior
                        if (row if isinstance(row, str) else row["id"]) != "custom_lily_pad"
                    ]
                else:
                    assert z.read(key) == r1.read(key)
            assert not any(k.startswith(("trial/", "field/")) for k in z.namelist())
            for row in rows:
                if row["source"] != "MODERNIZED":
                    continue
                k = row["stack"]
                model = "minecraft:block/" + k.replace("_sinking", "")
                assert (
                    json.loads(z.read("assets/mfqm/blockstates/" + k + ".json"))[
                        "variants"
                    ][""]["model"]
                    == model
                )
                assert (
                    json.loads(z.read("assets/mfqm/models/item/" + k + ".json"))[
                        "parent"
                    ]
                    == model
                )
                assert (
                    json.loads(z.read("data/mfqm/loot_tables/blocks/" + k + ".json"))[
                        "pools"
                    ][0]["entries"][0]["name"]
                    == "mfqm:" + k
                )
            zh = json.loads(z.read("assets/mfqm/lang/zh_cn.json"))
            assert [
                zh["itemGroup.mfqm." + i]
                for i in ["materials", "artificial", "countermeasures"]
            ] == ["MFQM 自然", "MFQM 人造沉陷", "MFQM 应对措施"]
            print("PASS old catalog, motion, 168 stacks, titles, models and loot")
