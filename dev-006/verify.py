"""Only count actually recorded events. Client ticks need not match server clocks."""

import csv, gzip, pathlib, collections, statistics

base = pathlib.Path(__file__).parent


def read(k):
    path = base / "logs" / (k + ".log.gz")
    if not path.exists():
        return []
    with gzip.open(path, "rt") as f:
        return [line.split() for line in f if line.strip()]


rows = list(csv.DictReader((base / "tabs.csv").open()))
colors = [r["stack"] for r in rows if r["source"] == "MODERNIZED"]
for k in ["tabs-first", "tabs"]:
    data = read(k)
    if not data:
        continue
    for phase in ["5", "70"]:
        stacks = [r for r in data if r[:3] == ["TAB6", "STACK", phase]]
        assert [r[3] for r in stacks] == [r["stack"] for r in rows]
        assert all(r[4:] == ["true", "true"] for r in stacks)
        assert [r[-1] for r in data if r[:3] == ["TAB6", "PAGE", phase]] == [
            "86",
            "56",
            "27",
        ]
        print(k, phase, len(stacks), "matched, search membership, page counts PASS")
    for r in data:
        if r[1] in ["UI", "FAIL", "ORDER", "PAGE"]:
            print(*r)
    blocks = [r for r in data if r[:2] == ["TAB6", "BLOCK"]]
    assert len(blocks) == 16
    for i, b in enumerate(blocks):
        assert b[2] == colors[i] and b[3:8] == ["true"] * 5 and int(b[8]) == 496 + i
        assert [r[4] for r in data if r[:2] == ["TAB6", "MODEL"] and r[3] == b[2]] == [
            "minecraft:block/" + b[2].replace("_sinking", "")
        ] * 2
    print("16 setBlock, profile, item, coat decode, drops, sprites PASS")
walk = read("walk")
if walk:
    with (base / "colors.csv").open("w") as f:
        w = csv.writer(f, lineterminator="\n")
        w.writerow(
            "id type behavior coatKey cleanup ticks distance active maxDepth".split()
        )
        for i, key in enumerate(["quicksand"] + colors + ["sinky_liquid"]):
            seq = [
                r
                for r in walk
                if r[:2] == ["W5", "C"]
                and r[4] == key
                and int(r[2]) % 155 >= 32
                and float(r[5]) >= 19.69
                and r[17] in ["quicksand", "sinky_liquid"]
            ]
            if not seq:
                print("missing", key)
                continue
            a = seq[0]
            b = next((r for r in seq if float(r[11]) >= 0.05), None)
            if not b:
                print("no handoff", key)
                continue
            ages = [
                int(r[6])
                for r in walk
                if r[:2] == ["E5", "C"]
                and int(a[3]) <= int(r[2]) <= int(b[3])
                and r[5] == "true"
            ]
            assert ages == sorted(ages)
            result = [
                key,
                "MODERNIZED" if key in colors else "CONTROL",
                a[17],
                495 + i if key in colors else "-",
                "KEEP_ID",
                int(b[3]) - int(a[3]),
                float(b[5]) - float(a[5]),
                len(ages),
                max(float(r[11]) for r in seq),
            ]
            w.writerow(result)
            print(*result)
motion = read("motion")
if motion:
    server = {r[2]: r for r in motion if r[:2] == ["H1", "S"]}
    assert len(server) == sum(r[:2] == ["H1", "S"] for r in motion)
    for id in [
        "quicksand",
        "white_sinking_concrete",
        "red_sinking_concrete",
        "black_sinking_concrete",
    ]:
        for i in range(8):
            seq = [
                r
                for r in motion
                if r[0] == "F1" and r[1] == id and int(r[2]) == i and int(r[3]) >= 26
            ]
            if not seq:
                continue
            fees = [server[r[4]] for r in seq if r[4] in server]
            assert all(float(r[8]) == 0 for r in fees if int(r[4]) <= 6)
            print(
                id,
                i,
                "dy",
                round(float(seq[-1][8]) - float(seq[0][8]), 6),
                "dz",
                round(float(seq[-1][7]) - float(seq[0][7]), 6),
                "multipliers",
                collections.Counter(r[6] for r in fees),
                "added",
                sum(float(r[8]) for r in fees),
            )
for run in ["forge", "r1false", "r1true", "d6false", "d6true"]:
    d = read(run)
    if not d:
        continue
    events = [r for r in d if r[0] == "BAT6"]
    sample = [r for r in d if r[:2] == ["FIELD", "SAMPLE"]]
    print(
        run,
        "samples",
        len(sample),
        "sky/raw/visible",
        collections.Counter((r[-6], r[-4], r[-3]) for r in sample),
        "UUIDs",
        len(set(r[2] for r in events)),
        collections.Counter((r[1], r[6]) for r in events),
    )
old = list(
    csv.DictReader((base.parent / "research/ora-master-001-h/ledger/tab.csv").open())
)
parity = list(
    csv.DictReader(
        (base.parent / "reconstruction/mapping/CONTENT_PARITY_MATRIX.csv").open()
    )
)
with (base / "mapping.csv").open("w") as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow(
        [
            "tab",
            "stack",
            "legacy",
            "damage",
            "oraH",
            "source",
            "originalObject",
            "originalStack",
            "case",
            "cleanup",
        ]
    )
    for row in rows:
        item = row["stack"]
        a = {}
        if row["source"] == "KEEP_ID":
            a = old[int(row["legacyIndex"])]
            assert a["definition"] == item, (a, item)
        matches = [
            m
            for m in parity
            if m["modern_registry_id"] == "mfqm:" + item.split(":")[0]
            and m["legacy_registry_name"] == a.get("legacy", "").split(":")[-1]
            and m["old_damage"] == a.get("damage")
            and m["legacy_registry_name"]
        ]
        m = matches[0] if len(matches) == 1 else {}
        w.writerow(
            [
                row["tab"],
                item,
                a.get("legacy", ""),
                a.get("damage", ""),
                a.get("result", "NEW"),
                row["source"],
                m.get("original_object_id", ""),
                m.get("original_stack_id", ""),
                "tab/" + item,
                "KEEP_ID",
            ]
        )
for run in ["r1true", "d6true", "fixed"]:
    data = read(run)
    if not data:
        continue
    events = collections.defaultdict(list)
    for r in data:
        if r[0] == "BAT6":
            events[r[2]].append(r)
    print(
        run,
        "denials",
        sum(r[0] == "DENY6" for r in data),
        "samples",
        sum(r[:2] == ["FIELD", "SAMPLE"] for r in data),
    )
    for uuid, seq in events.items():
        a = seq[0]

        def inside(r):
            x, y, z = map(float, r[7:10])
            return 0 <= x < 41 and 46 <= z < 51 and 48 <= y < 53

        print(
            uuid,
            a[1],
            a[6],
            a[7:10],
            "first sampled exit",
            next((int(r[3]) - int(a[3]) for r in seq if not inside(r)), None),
            "last",
            int(seq[-1][3]) - int(a[3]),
        )
for key in ["write", "read"]:
    data = read(key)
    if not data:
        continue
    values = [r for r in data if r[:2] == ["SAVE6", key]]
    assert len(values) == 16 and all(r[3] == "true" for r in values)
    print(key, "16 identities PASS")
    if key == "write":
        print(collections.Counter(r[-1] for r in data if r[:2] == ["SAVE6", "place"]))
        for r in data:
            if (
                r[:2] == ["SAVE6", "rule"]
                or (r[:2] == ["SAVE6", "pig"] and r[3] == "124")
                or (r[:2] == ["SAVE6", "player"] and r[2] in ["69", "90", "124"])
            ):
                print(*r)
for key, n in [("mixed", 150), ("cross", 140)]:
    data = read(key)
    for scene in sorted(set(int(r[2]) // n for r in data if r[:2] == ["W5", "C"])):
        seq = [
            r
            for r in data
            if r[:2] == ["W5", "C"]
            and int(r[2]) // n == scene
            and int(r[2]) % n >= 32
            and float(r[5]) >= 19.69
            and r[17] == "quicksand"
        ]
        if not seq:
            continue
        a = seq[0]
        b = next((r for r in seq if float(r[11]) >= 0.05), seq[-1])
        ages = [
            int(r[6])
            for r in data
            if r[:2] == ["E5", "C"]
            and int(a[3]) <= int(r[2]) <= int(b[3])
            and r[5] == "true"
        ]
        print(
            key,
            scene,
            a[4],
            a[5],
            b[5],
            int(b[3]) - int(a[3]),
            b[11],
            "sprint",
            sum(r[21] == "true" for r in seq),
            "age resets",
            sum(j < i for i, j in zip(ages, ages[1:])),
            len(ages),
        )
    fees = [r[2] for r in data if r[:2] == ["H1", "S"]]
    if fees:
        print(key, "duplicate H1 ticks", len(fees) - len(set(fees)))
frames = [r for r in read("eye") if r[:2] == ["E4", "F"]]
if frames:
    print(
        "eye",
        collections.Counter(r[16] for r in frames),
        "brightness mismatch",
        sum(
            (r[19] != r[20]) != (r[10] == "true" and r[16] == "FIRST_PERSON")
            for r in frames
        ),
    )
