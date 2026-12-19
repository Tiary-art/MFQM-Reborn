from index import b, root
from collections import defaultdict, Counter


def raw(run):
    return b.load(root / "logs" / run / "observation.json")


def records(run, tag):
    for line in (root / "logs" / run / "game.log").read_text().splitlines():
        if ": " + tag + " " in line:
            yield line.split(": " + tag + " ")[1].split()


def grouped(rows):
    d = defaultdict(list)
    for r in rows:
        d[r[0]].append(r)
    return d


shapes = list(records("matrix", "SHAPE"))
other = list(records("jdi", "SHAPE"))
assert len(shapes) == len(other) == 245
print("shape differences", [(a, c) for a, c in zip(shapes, other) if a != c][:6])
b.table("shapes", "request actual meta boundsTop collisionWorldTop", shapes)
web = dict(records("depth", "DEPTH_D"))
D = raw("depth")
assert len(D) == 1764 and len(web) == 882
depth = []
for a, c in zip(D[::2], D[1::2]):
    key, d, vx, vy = a[0].split("/")
    assert a[0] == c[0] and key == a[4] == c[4] and a[3] == "pre" and c[3] == "post"
    depth.append(
        [
            key,
            a[5],
            d,
            vx,
            vy,
            *c[11:14],
            web[a[0]],
            c[8] - a[8],
            c[9] - a[9],
            c[10] - a[10],
            c[14],
            c[16],
        ]
    )
b.table(
    "depth",
    "key actualMeta inset inputX inputY vx vy vz web dx dy dz grounded dead",
    depth,
)
entities = [
    [r[4], r[5], r[0].split("/")[-1], *r[11:14], r[14], r[16]]
    for r in raw("matrix")
    if r[3] == "after"
]
assert len(entities) == 141
b.table("entities", "registry meta kind vx vy vz ground dead", entities)


def checks():
    j = b.rows(root / "logs/jdi/callbacks.csv")
    assert len(j) == 34
    for n in range(1, 13):
        hits = [r for r in j if int(r["move"]) == n]
        coords = [tuple(int(r[k]) for k in "xyz") for r in hits]
        assert (
            coords == sorted(set(coords))
            and len(hits) == [2, 2, 2, 2, 1, 8][(n - 1) // 2]
        )
        if n % 2 == 0:
            assert (
                hits[0]["web"] == "false"
                and float(hits[0]["vy"]) == float(hits[0]["vx"]) == 0
            )
            for run in ["matrix", "jdi"]:
                a, c = grouped(raw(run))["case" + str(n // 2 - 1)][2:]
                assert (
                    abs(c[8] - a[8] - 0.04 * 0.25) < 1e-10
                    and abs(c[9] - a[9] + 0.01 * 0.05000000074505806) < 1e-10
                )
    print("PASS matrix & JDI 12 moves / 34 entries")
    boats = []
    for run, T in [("long", 1400), ("awake", 2300)]:
        status = {(int(t), key): (w, m) for t, key, w, m, h in records(run, "BOAT_D")}
        groups = grouped(raw(run))
        assert len(groups) == 14
        for key, g in groups.items():
            assert [a[1] for a in g] == list(range(1, T + 1))
            a = g[-1]
            if not a[16]:
                assert a[18] == (1199 if run == "long" else 2299)
            ys = [r[9] for r in g[-200:]]
            ride = sum(status[t, key][1] == "true" for t in range(1, T + 1))
            boats.append(
                [
                    run,
                    key,
                    a[16],
                    a[18],
                    ride,
                    *status[T, key],
                    *[g[t - 1][9] for t in (60, 600, 1199, T)],
                    min(ys),
                    max(ys),
                    ys[-1] - ys[0],
                    a[17],
                    a[12],
                ]
            )
            if run == "awake":
                print(
                    key,
                    a[16],
                    a[18],
                    ride,
                    *[
                        round(x, 6)
                        for x in (g[59][9], a[9], max(ys) - min(ys), ys[-1] - ys[0])
                    ],
                )
    b.table(
        "boats",
        "run case dead age attachedSamples finalWeb finalRider y60 y600 y1199 yEnd min200 max200 delta199 minYEnd vyEnd",
        boats,
    )
    p = grouped(raw("player"))
    assert len(p["server"]) == 450 and len(p["client"]) == 387
    pairs = []
    for s in p["server"]:
        c = min(p["client"], key=lambda a: abs(a[15] - s[15]))
        pairs.append(
            [
                s[1],
                c[1],
                c[2],
                (c[15] - s[15]) / 1e6,
                s[16],
                c[16],
                s[13],
                c[13],
                c[13] - s[13],
                s[9],
                c[9],
                s[18],
                c[18],
            ]
        )
        if s[1] in (50, 74, 109, 144, 179, 209, 210, 239, 250, 300, 370, 400):
            print(
                s[1],
                s[16],
                *[round(x, 4) for x in [*s[4:7], s[9], s[13], s[17]]],
                s[12],
                s[18],
            )
    b.table(
        "pairs",
        "serverN clientObservedN frame offsetMs serverLabel clientLabel sMinY cMinY delta sVy cVy sRiding cRiding",
        pairs,
    )
    casts = list(records("cast", "CAST_D")) + list(records("hand", "CAST_D"))
    assert len(casts) == 432
    b.table("casts", "case phase grab target length dead damage", casts)
    for key, g in grouped(casts).items():
        hit = [int(r[1]) for r in g if r[3] == "true" and r[5] == "false"]
        t = [
            r
            for r in grouped(raw("hand" if key.startswith("Rescue") else "cast"))[key]
            if r[3] == "target"
        ]
        print(
            key,
            (min(hit), max(hit)) if hit else "-",
            round(t[27][10] - t[8][10], 5),
            g[27][4:],
        )
    pulls = [
        [run, r[0], r[3], *r[8:14]]
        for run in ("matrix", "jdi")
        for r in raw(run)
        if r[0].startswith(("Hook", "Rope", "Rescue"))
    ]
    assert len(pulls) == 288
    b.table("pulls", "run case phase x y z vx vy vz", pulls)
    print(
        "PASS 245 shapes x2, 882 depth, 141 entities, 51800 boat rows, 837 player rows, 432 cast phases, 288 pull rows"
    )


if __name__ == "__main__":
    checks()


def meta_samples():
    captured = grouped(raw("meta"))
    skipped = {key for key, in records("meta", "D_REPLACED")}
    marks = dict(records("meta", "META_D"))
    assert len(captured) == len(marks) == 769 and len(skipped) == 15
    assert not list(records("meta", "D_META_ERROR"))
    matrix = []
    for m in b.rows(root.parent / "ora-master-001-c/ledger/materials.csv"):
        name = m["registry"]
        for i in range(16):
            key = f"{name}/{i}"
            if key in skipped:
                matrix.append([name, i, "REPLACED"] + ["NA"] * 7)
                continue
            pre, post = captured[key]
            assert pre[4] == name and pre[3] == "pre" and post[3] == "post"
            matrix.append(
                [
                    name,
                    i,
                    pre[5],
                    post[4],
                    post[5],
                    *post[11:14],
                    marks[key],
                    post[8] - pre[8],
                ]
            )
    b.table(
        "metadata",
        "registry request actualBefore keyAfter metaAfter vx vy vz web dx",
        matrix,
    )
    return matrix
