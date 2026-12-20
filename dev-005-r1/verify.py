import csv, gzip, statistics, collections, pathlib

base = pathlib.Path(__file__).parent


def read(p):
    with gzip.open(p, "rt") as f:
        return [l.split() for l in f if l.strip()]


def walk(path, length):
    data = read(path)
    rows = [r for r in data if r[:2] == ["W5", "C"]]
    for index in sorted(set(int(r[2]) // length for r in rows)):
        seq = [
            r for r in rows if int(r[2]) // length == index and int(r[2]) % length >= 32
        ]
        if not seq:
            continue
        target = seq[0][4]
        seq = [r for r in seq if r[17] == target and float(r[5]) > 19.69]
        if not seq:
            print("NO CONTACT", path.name, index)
            continue
        a = seq[0]
        cut = next((r for r in seq if float(r[11]) >= 0.05), None)
        if not cut:
            print("NO CUT", path.name, index, target)
            continue
        moves = [
            r
            for r in data
            if r[:2] == ["E5", "C"] and int(a[3]) <= int(r[2]) <= int(cut[3])
        ]
        assert not any(r[3] == "sinky_liquid" for r in moves)
        ages = [int(r[6]) for r in moves if r[5] == "true"]
        assert ages == sorted(ages)
        yield [
            path.name.split(".")[0],
            index,
            target,
            int(cut[3]) - int(a[3]),
            float(cut[5]) - float(a[5]),
            float(cut[5]) - 20,
            a[21],
            len(ages),
        ]


with (base / "entry.csv").open("w") as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow("test repeat material ticks distance edgeDistance sprint active".split())
    for path in sorted((base / "logs").glob("*.log.gz")):
        if path.name.startswith(("old", "new", "route")):
            rows = list(walk(path, 155 if not path.name.startswith("route") else 130))
            w.writerows(rows)
            if rows:
                print(
                    path.name,
                    len(rows),
                    statistics.mean(r[3] for r in rows),
                    statistics.mean(r[4] for r in rows),
                )
amounts = collections.defaultdict(list)
for path in sorted((base / "logs").glob("trial*.log.gz")):
    data = read(path)
    server = [r for r in data if r[:2] == ["H1", "S"]]
    f = [r for r in data if r[0] == "F1"]
    print(path, len(f), len(server))
    assert len(server) == len(set(r[2] for r in server))
    byTick = {r[2]: r for r in server}
    sprint = [
        r
        for r in f
        if r[1] == "0"
        and int(r[2]) >= 45
        and 22 <= float(r[6]) <= 69
        and r[7] == "151.0"
        and r[8] == "true"
    ]
    if sprint:
        events = [
            float(r[3])
            for r in data
            if r[:2] == ["H1", "N"]
            and int(sprint[0][3]) <= int(r[2]) < int(sprint[-1][3])
        ]
        if events:
            print(
                "flat movement events",
                len(events),
                "blocks/event",
                (float(sprint[-1][6]) - float(sprint[0][6])) / len(events),
                "exhaustion/event",
                statistics.mean(events),
                collections.Counter(events),
            )
    samples = [r for r in data if r[:2] == ["H1", "C"] and int(r[4]) <= 6]
    print(
        "low food client",
        len(samples),
        "unexpected",
        sum(r[5:7] != ["false", "false"] for r in samples),
    )
    assert all(r[5:7] == ["false", "false"] for r in samples)
    for s in range(1, 8):
        a = [
            byTick[r[3]]
            for r in f
            if int(r[1]) == s and int(r[2]) >= 26 and r[3] in byTick
        ]
        print("scene", s, collections.Counter((r[4], r[6]) for r in a))
        if s <= 5:
            target = [0, 0, 2, 2, 2, 4][s]
            amounts[s].extend(
                float(r[7]) + float(r[8])
                for r in a
                if int(r[6]) == target and int(r[5]) >= 0
            )
        for n in ["2", "4"]:
            sub = [float(r[7]) + float(r[8]) for r in a if r[6] == n][:100]
            if sub:
                print(n, len(sub), sum(sub))
    assert all(float(r[8]) == 0 for r in server if int(r[4]) <= 6)

for scene, vals in amounts.items():
    print(
        "scene",
        scene,
        "eligible",
        len(vals),
        "first",
        min(100, len(vals)),
        "total",
        sum(vals[:100]),
    )
    if len(vals) >= 100:
        assert abs(sum(vals[:100]) - [0, 0, 5.6, 5.6, 5.6, 11.2][scene]) < 1e-4
with (base / "cases.csv").open("w") as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow("object legacy modern change case cleanup depth5 hunger".split())
    observed = {
        r["material"]
        for r in csv.DictReader((base / "entry.csv").open())
        if r["test"] == "route" and int(r["active"])
    }
    for r in csv.DictReader((base.parent / "dev-005/materials.csv").open()):
        key = r["id"].split(":")[1]
        w.writerow(
            [
                r["object"],
                r["legacy"],
                r["id"],
                "DEV_ONLY",
                r["case"],
                "KEEP_ID",
                "OBSERVED" if key in observed else "UNKNOWN",
                "PARTIAL" if key == "quicksand" else "NOT_RUN/isolated",
            ]
        )
if (base / "logs/point.log.gz").exists():

    def collect(path, i):
        return [
            float(r[8])
            for r in read(path)
            if r[0] == "P6" and int(r[1]) == i and 10 <= int(r[3]) - 1 - 25 * i < 25
        ]

    for i in range(22):
        a, b = [
            collect(d / "logs/point.log.gz", i) for d in (base.parent / "dev-005", base)
        ]
        print(
            "point",
            i,
            len(a),
            len(b),
            statistics.median(a) if a else "-",
            statistics.median(b) if b else "-",
        )
if (base / "logs/eye.log.gz").exists():
    eyes = [r for r in read(base / "logs/eye.log.gz") if r[:2] == ["E4", "F"]]
    print(
        "eye",
        collections.Counter(r[16] for r in eyes),
        "mismatch",
        sum(
            (r[19] != r[20]) != (r[10] == "true" and r[16] == "FIRST_PERSON")
            for r in eyes
        ),
    )
if (base / "logs/route.log.gz").exists():
    data = read(base / "logs/route.log.gz")
    assert not any(r[3] == "sinky_liquid" for r in data if r[0] in ("E5", "H1"))
    print("R3 creates", sum(r[:2] == ["R3", "CREATE"] for r in data))
for path in sorted((base / "logs").glob("trial*.log.gz")):
    rows = read(path)
    client = {r[2]: r for r in rows if r[:2] == ["H1", "C"]}
    settled = [r for r in rows if r[:2] == ["H1", "S"] and r[5] != "-1"]
    assert len(set(r[5] for r in settled)) == len(settled)
    for r in settled:
        c = client[r[5]]
        expected = 0 if int(r[4]) <= 6 else 2 * ((c[5] == "true") + (c[6] == "true"))
        assert int(r[6]) == expected
        assert abs(float(r[8]) - max(0, expected * 0.028 - float(r[7]))) < 0.00001
    print(
        "matched actions",
        path.name,
        len(settled),
        "native credit",
        sum(float(r[7]) > 0 for r in settled),
    )
    for food in [5, 6, 7]:
        sub = [r for r in rows if r[:2] == ["H1", "S"] and r[4] == str(food)]
        print("food", food, len(sub), sum(float(r[8]) > 0 for r in sub))
