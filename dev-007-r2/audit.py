from pathlib import Path
from zipfile import ZipFile
import hashlib, sys


def files(j):
    with ZipFile(j) as z:
        assert z.testzip() is None
        assert not any(
            n.startswith(
                (
                    "trial/",
                    "art/tiary/r2afixture/",
                    "field/",
                    "com/github/",
                    "com/elfmcys/",
                    "assets/touhou_little_maid/",
                    "assets/yes_steve_model/",
                )
            )
            or n.endswith((".so", ".dll", ".jar"))
            for n in z.namelist()
        )
        return {n: z.read(n) for n in z.namelist() if not n.endswith("/")}


base = files("../dev-007/mfqm-dev007-public.jar")
pub = files("mfqm-dev007-r2-public.jar")
pixel = "art/tiary/mfqm/client/coating/PixelSkin.class"
assert all(n in pub for n in base)
for k, b in pub.items():
    if k.startswith(("dev007r2/", "dev007/MaidCoat", "dev007/Grid")) or k in (
        "probe.js",
        "META-INF/coremods.json",
        "META-INF/MANIFEST.MF",
    ):
        continue
    assert base[k] == b, k
assert not any(k.endswith((".png", ".ogg")) for k in pub)
assert (
    b"meterR2" in pub["META-INF/coremods.json"]
    and b"maid7" in pub["META-INF/coremods.json"]
)
assert "dev007/MaidCoat.class" in pub
print(
    "PASS production entries unchanged, public payload changes restricted to manifest, client hook and DEV007 experiment classes"
)
if len(sys.argv) > 1:
    private = files(sys.argv[1])
    assert {k: v for k, v in pub.items() if k.endswith(".class")} == {
        k: v for k, v in private.items() if k.endswith(".class")
    }
    print(
        "Private identical classes",
        hashlib.sha256(Path(sys.argv[1]).read_bytes()).hexdigest(),
    )
