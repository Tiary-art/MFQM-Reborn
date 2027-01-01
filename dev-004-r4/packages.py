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
    base / "dev-004-r3/mfqm-dev004r3-public-experimental.jar"
) as old, zipfile.ZipFile(sys.argv[1]) as new:
    names = [k for k in old.namelist() if k.endswith(".class")]
    changed = [k for k in names if digest(old.read(k)) != digest(new.read(k))]
    print("R3 existing classes compared", len(names), "different", changed)
    assert sorted(changed) == [
        "art/tiary/mfqm/client/MaterialView.class",
        "dev004/Client.class",
    ]
    assert {k for k in new.namelist() if k.endswith(".class")} - set(names) == {
        "art/tiary/mfqm/client/BreathingView.class"
    }
    assert old.read("dev004/Client.class").replace(
        b"DEV-004-R3", b"DEV-004-R4"
    ).replace(b"R3 status", b"R4 status") == new.read("dev004/Client.class")
    assert b"BreathingView" in new.read(changed[0])
    assert b"ContactSampler" in new.read("art/tiary/mfqm/client/BreathingView.class")
    print("PASS R3 Client version label only, shared contact sampler linked")
