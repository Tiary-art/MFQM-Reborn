"""Export only observer events. Run without arguments to verify retained logs."""

from pathlib import Path
from collections import Counter
import csv, json, sys

root = Path(__file__).resolve().parents[1]
logs = root / "logs"
out = logs / "original.json"
if len(sys.argv) > 1:
    obs = json.loads(Path(sys.argv[1]).read_text())
    out.write_text(
        "[\n"
        + ",\n".join(
            json.dumps(x, separators=(",", ":"))
            for x in obs
            if x[0] in ("join", "server", "client", "sound", "bubble")
        )
        + "\n]\n"
    )
for name, src in zip(["original-stick", "original-mud3"], sys.argv[2:]):
    obs = json.loads(Path(src).read_text())
    (logs / (name + ".json")).write_text(
        "[\n"
        + ",\n".join(
            json.dumps(x, separators=(",", ":"))
            for x in obs
            if x[0] in ("join", "use", "bubble", "sound")
        )
        + "\n]\n"
    )
for extra in sorted(logs.glob("original-*.json")):
    events = json.loads(extra.read_text())
    group = None
    attempts = Counter()
    counts = Counter()
    for r in events:
        if r[0] == "use":
            group = (r[3], r[5])
            attempts[group] += 1
        elif r[0] == "join" and "spawnStickBubble/" in r[-1]:
            counts[group] += 1
    print(extra.name, attempts, counts)
a = json.loads(out.read_text())
joins = {r[3]: r for r in a if r[0] == "join"}
print("original", Counter(r[0] for r in a))
print("join stacks", Counter(r[4].split()[1].split("/")[0] for r in joins.values()))
print("sampled ids", len({r[3] for r in a if r[0] == "bubble"} & joins.keys()))
assert max(r[1] for r in a if r[0] == "server") == 1440
with (root / "materials.csv").open("w") as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow(
        ["registry", "owner", "ORA-F direct sites (PC)", "R3 natural", "stick switch"]
    )
    rows = list(
        csv.DictReader(
            (
                root.parent / "research/ora-master-001-f/ledger/surface-bubbles.csv"
            ).open()
        )
    )
    assert len(rows) == 49
    for r in rows:
        name = r["registry"].split(":")[1]
        w.writerow(
            [
                r["registry"],
                r["owner"],
                r["bubble"],
                "PARTIAL" if name in ("Mud", "Bog", "Quicksand") else "UNKNOWN/off",
                dict(
                    Mud="29 depth>2",
                    Bog="0",
                    Quicksand="4",
                    SoftQuicksand="17 no bubble",
                    Morass="3 no bubble",
                ).get(name, "UNKNOWN"),
            ]
        )
for path in sorted(logs.glob("*.log")):
    rows = [
        line.split() for line in path.read_text().splitlines() if line.startswith("R3 ")
    ]
    if not rows:
        continue
    created = {r[2]: r for r in rows if r[1] == "CREATE"}
    seen = {r[2]: int(r[3]) for r in rows if r[1] == "VISIBLE"}
    pop = {r[2]: int(r[3]) for r in rows if r[1] == "POP"}
    cancel = {r[2] for r in rows if r[1] == "CANCEL"}
    assert not cancel & pop.keys() and pop.keys() <= seen.keys() <= created.keys()
    print(path.name, Counter(r[1] for r in rows))
    for tag in sorted({r[3].split("#")[0] for r in created.values()}):
        ids = {k for k, r in created.items() if r[3].split("#")[0] == tag}
        delays = [int(created[k][5]) - int(created[k][4]) for k in ids]
        print(
            tag,
            "queued/drawn/pop/cancel",
            len(ids),
            len(ids & seen.keys()),
            len(ids & pop.keys()),
            len(ids & cancel),
            "wait_ms",
            min(delays),
            max(delays),
        )
    for k, r in created.items():
        assert int(r[5]) >= int(r[4]) and (int(r[5]) - int(r[4])) % 100 == 0
        assert 0 <= float(r[9]) < 360 and int(r[12]) <= 64
        if k in seen:
            assert seen[k] >= int(r[5])
        if k in pop:
            assert pop[k] - seen[k] >= int(r[11])
    if created:
        print(
            "peak queue",
            max(int(r[12]) for r in created.values()),
            "actors",
            len({r[3].split("#")[-1] for r in created.values() if "#" in r[3]}),
        )
    print(
        "cancel before draw",
        len(cancel - seen.keys()),
        "no terminal",
        len(created.keys() - pop.keys() - cancel),
    )
    draws = [abs(float(r[3]) - float(r[4])) for r in rows if r[1] == "DRAW"]
    if draws:
        print("center error max", max(draws))
        assert max(draws) < 0.0001
    if path.name == "walk.log":
        assert sum(r[1] == "WALK" for r in rows) == 6
    if path.name == "final.log":
        assert len([r for r in rows if r[1] == "RESET"]) == 14
        assert all(r[3] != "manual" for r in created.values())
        gates = [tuple(r[2:4]) for r in rows if r[1] == "GATE"]
        assert len(gates) == len(set(gates))
    if path.name.startswith("walk"):
        splashes = Counter()
        lane = None
        for row in rows:
            if row[1] == "WALK":
                lane = int(row[2])
            elif row[1] == "GATE" and "splash=true" in row:
                splashes[lane] += 1
        print("splash gates per walk", [splashes[i] for i in range(6)])
        if path.name == "walk.log":
            assert max(splashes.values(), default=0) <= 1
    if path.name in ("final.log", "walk.log", "stick-final.log"):
        # Check time and dimension domains independent of the recorded RNG draws.
        assert len(created) == sum(r[1] == "CREATE" for r in rows)
        assert sum(r[1] == "ATTEMPT" and r[-1] == "queued" for r in rows) == sum(
            r[3] != "manual" for r in created.values()
        )
        for r in created.values():
            tag = r[3].split("#")[0]
            size = float(r[10])
            lo, hi = {
                "manual": (0.75, 2.5),
                "drown": (0.25, 1.25),
                "stick": (0.25, 1.25),
            }.get(tag, (0.75, 1.25))
            assert lo <= size <= hi
            assert 700 * size - 2 <= int(r[11]) <= 1049.3 * size + 1
            delay = int(r[5]) - int(r[4])
            assert (
                delay
                <= {
                    "manual": 900,
                    "entry": 3900,
                    "move": 3900,
                    "jump": 3900,
                    "idle": 2000,
                    "stick": 4500,
                    "drown": 6700,
                }[tag]
            )
            if tag == "idle":
                assert delay % 400 == 0
        print(
            "queued by material and path",
            Counter(
                (r[13].split("[")[0], r[3].split("#")[0]) for r in created.values()
            ),
        )
