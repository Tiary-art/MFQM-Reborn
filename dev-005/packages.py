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
                "move.js",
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

base = Path(__file__).resolve().parents[1]
with zipfile.ZipFile(
    base / "dev-004-r6/mfqm-dev004r6-public-experimental.jar"
) as old, zipfile.ZipFile(sys.argv[1]) as new:
    names = [k for k in old.namelist() if k.endswith(".class")]
    changed = [k for k in names if digest(old.read(k)) != digest(new.read(k))]
    print("R6 existing classes compared", len(names), "different", changed)
    assert set(changed) <= {
        "art/tiary/mfqm/" + k + ".class"
        for k in (
            "physics/MotionRuntime",
            "physics/SinkEngine",
            "content/LegacyBlocks",
            "content/LegacyBlocks$1",
            "content/LegacyBlocks$MaterialBlock",
            "content/LegacyBlocks$Solid",
            "content/LegacyBlocks$Plant",
            "content/LegacyBlocks$Trap",
            "content/LegacyBlocks$Thin",
        )
    } | {
        "dev004/" + k + ".class"
        for k in ("Horizontal", "Client", "Natural", "Swim", "Vertical")
    }
    for name in ["dev004/Transition", "dev004/Flow", "dev004/Additional"]:
        assert name + ".class" in new.namelist()
    for name in ["physics/MotionRuntime", "physics/SinkEngine"]:
        assert b"dev004/Transition" in new.read("art/tiary/mfqm/" + name + ".class")
    for name in (
        "move.js",
        "META-INF/coremods.json",
        "data/mfqm/legacy_block_catalog.json",
        "data/mfqm/coating_palette_v2.json",
    ):
        assert old.read(name) == new.read(name)
    print("PASS stable registry, coating and coremod resources")
