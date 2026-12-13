from index import *


def split(v):
    return [v & 255, (v // 256) & 255, v // 65536] if v is not None else ["NA"] * 3


def run():
    assert len(blocks) == 49 and len(b.rows(b.OUT / "slots.csv")) == 33
    assert len(b.rows(b.OUT / "delta.csv")) == 27
    assert len(b.rows(b.OUT / "masks.csv")) == 20
    matrix = raw("matrix")
    assert len(matrix) == len({tuple(a[:3]) for a in matrix}) == 225
    pairs = {(a[0], a[2]): a[4:7] for a in matrix if a[1] == "player"}
    assert len(pairs) == 75
    for name, kind, d, eye, air, one, two, meta in matrix:
        if kind == "boots":
            assert pairs[name, d] == [air, one, two]
        assert air in (119, 125)
        if d == 2.4:
            assert air == (
                125 if name in ("LiquidMire0", "LiquidMire1", "Larvae", "Acid") else 119
            )
    assert split(pairs["Mud", 2.4][1]) == [9, 10, 50]
    assert split(pairs["Quicksand", 2.4][2]) == [4, 10, 200]
    b.table(
        "matrix",
        "key subject inset eye air type1 level1 time1 type2 level2 time2 meta",
        [(n, k, d, e, v, *split(a), *split(c), m) for n, k, d, e, v, a, c, m in matrix],
    )
    print(
        "PASS 225 direct updates, 75 equipment pairs; no observed air/coating difference"
    )
    life = raw("life")
    assert len(life) == 257
    for row in life[:-1]:
        if row[0] == "wash":
            _, t, key, wet, actual, lvl, tm = row
            assert actual == wet
            eligible = wet and key == "minecraft:air"
            assert lvl == 9 - int(eligible and t % 16 == 0)
            assert tm == (1183 if eligible else 1200 - int(not wet and t % 2 == 0))
        else:
            _, t, immune, drown, v = row
            assert drown == (not immune and t % 16 == 0) and v == (0 if drown else -1)
    assert life[-1] == ["death", 32, 65535, 255, 255, 0]
    print("PASS 192 wash, 64 drown gates and death packed state", life[-1])
    log = (root / "logs/controlled/game.log").read_text()
    levels = re.findall(r"E_LEVEL ([\d.]+) (\d+)", log)
    assert len(levels) == 31
    limits = [0.7, 1.04, 1.1, 1.21, 1.32, 1.53, 1.67, 1.98, 2.14, 2.4]
    for d, v in levels:
        # Original double subtraction at the supplied reference Y, not decimal rounding.
        s = next(r for r in raw("controlled") if r[0] == "server" and r[1] == 225)
        import struct

        eye = s[4] + struct.unpack("f", struct.pack("f", s[5]))[0]
        actual = eye - (eye - float(d))
        assert int(v) == sum(actual < limit for limit in limits), (d, v, actual)
    print("PASS 31 depth levels")
    align = []
    for key, count in [("player", 620), ("controlled", 260), ("off", 260)]:
        data = raw(key)
        s = [r for r in data if r[0] == "server"]
        c = [r for r in data if r[0] == "client"]
        assert [r[1] for r in s] == list(range(1, count + 1)) and c
        for r in s:
            peer = min(c, key=lambda a: abs(a[12] - r[12]))
            align.append(
                [
                    key,
                    r[1],
                    r[3],
                    peer[2],
                    (peer[12] - r[12]) / 1e6,
                    r[6],
                    peer[6],
                    r[7],
                    peer[7],
                    r[8],
                    r[9],
                    *split(r[10]),
                    *split(peer[10]),
                ]
            )
        if key == "player":
            assert s[398][7] == 88 and s[468][7] == 300
            assert split(s[469][10]) == [4, 10, 4956] and split(s[588][10]) == [
                4,
                5,
                1288,
            ]
            assert split(s[618][10]) == [17, 10, 2000]
            assert (
                "E_NBT 52431108 2308 52431108"
                in (root / "logs/player/game.log").read_text()
            )
        elif key == "controlled":
            assert s[79][7:9] == [-1, 20] and s[80][7:9] == [0, 18]
            assert s[153][11] and s[153][7] == -1 and s[188][7] == -1
        else:
            assert all(r[10] is None for r in s) and s[93][8] == 14
        print(
            "PASS",
            key,
            len(s),
            "server",
            len(c),
            "client",
            sum(abs(r[4]) < 25 for r in align if r[0] == key),
            "pairs <25ms",
        )
    b.table(
        "paired",
        "run n worldTime frame offsetMs nativeS nativeC customS customC health wet type level time cType cLevel cTime",
        align,
    )


if __name__ == "__main__":
    run()
