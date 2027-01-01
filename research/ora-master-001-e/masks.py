"""Read only. Only numeric region totals and file identities leave the process."""

import hashlib, io, sys, zipfile, re
from PIL import Image
from index import b, Path

p = Path(sys.argv[1])
assert hashlib.sha256(p.read_bytes()).hexdigest() == b.PIN
data = []
with zipfile.ZipFile(p) as z:
    for name in sorted(z.namelist()):
        hit = re.search(r"/(Slime|Mud)Overlay([0-9])\.png$", name)
        if not hit:
            continue
        buf = z.read(name)
        a = Image.open(io.BytesIO(buf)).convert("RGBA").getchannel("A")
        assert a.size == (64, 32)
        regions = [
            (0, 0, 32, 16),
            (32, 0, 64, 16),
            (0, 16, 16, 32),
            (16, 16, 40, 32),
            (40, 16, 56, 32),
        ]
        data.append(
            [
                name,
                hashlib.sha256(buf).hexdigest(),
                int(hit[2]) + 1,
                *[sum(a.crop(r).histogram()[1:]) for r in regions],
                sum(a.histogram()[1:255]),
            ]
        )
assert len(data) == 20
b.table("masks", "asset SHA level head hat leg torso arm semiTransparent", data)
print("PASS 20 masks, pinned original SHA", b.PIN)
