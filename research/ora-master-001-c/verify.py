from index import *
import math


def check(run):
    data = b.load(root / "logs" / run / "observation.json")
    world = [r for r in data if r[3] == "world"]
    direct = [r for r in data if r[3] != "world"]
    assert len(world) == 5600 and len(direct) == 3360
    assert len(set(r[0] for r in world)) == 70
    for r in world:
        if "/item.EntityBoat/" in r[0]:
            assert r[18] == r[1] - 1 and not r[16]
            if r[1] == 60:
                assert r[4] == r[0].split("/")[0]
    results = []
    for start, end in zip(direct[::2], direct[1::2]):
        assert start[0] == end[0] and start[3] == "before" and end[3] == "after"
        mat, kind, meta, depth, vy, vx = start[0].split("/")
        assert mat == start[4] and int(meta) == start[5]
        if kind != "passive.EntityPig" or start[12] > 0:
            continue
        # Non-player depth proxy; no rotation, boots, upward displacement or water.
        k = start[9] - 150 + 0.5
        speed = start[12]
        horizontal = abs(start[11])
        tick = start[2]
        expected = None
        if mat == "MFQM:Quicksand" and k >= 0.9:
            expected = 0 if speed > -0.1 else speed / 2
            if k < 1.2 or speed >= -0.1:
                a = (
                    (0.07485 if tick % 4 == 0 else 0.075)
                    if k >= 1.2
                    else (0.0748 if tick % 2 == 0 else 0.075)
                )
                expected += (
                    a
                    / max(horizontal / 2 * max(k - 0.5, 0.75) * 1.6, 1)
                    / max(k / 1.25, 1) ** 2
                )
            assert end[11] == end[13] == 0
        if mat == "MFQM:Quicksand" and k < 0.9:
            expected = 0 if speed > -0.1 else speed / 2
            period = math.floor(min(4, max(8 - 8 * k, 1)))
            amplitude = 1.01 if k >= 0.5 and tick % period == 0 else 1.05
            divisor = (
                1 + horizontal / 2 + (0.075 if k >= 0.5 else 0.025) if horizontal else 1
            )
            expected += 0.0725 * amplitude / divisor
        if mat == "MFQM:Mud" and k >= 1.3:
            expected = 0 if speed > -0.1 else speed / 10
            if speed >= -0.1:
                expected += (
                    (0.07485 if tick % 8 == 0 else 0.075)
                    / max(
                        ((1 + horizontal * 5) / 3 - 1)
                        * max(k - 0.5, 0.75)
                        * 1.6
                        * 2
                        * 17.5,
                        1,
                    )
                    / max(k / 1.25, 1) ** 2
                )
            assert math.isclose(end[11], start[11] * 0.71)
        if mat == "MFQM:SoftQuicksand":
            k -= 0.2
            if k >= 1.2:
                expected = 0 if speed > -0.1 else speed / 2
                if k < 1.3 and speed >= -0.1:
                    expected += (
                        0.0735
                        / max(2 * horizontal * max(k - 0.5, 0.75) * 1.01 * 17.5, 1)
                        / max(k / 1.475, 1) ** 2
                    )
        if expected is not None:
            assert math.isclose(expected, end[12], abs_tol=1e-10), (
                start[0],
                expected,
                end[12],
            )
            results.append((start[0], k, tick, expected, end[12]))
    assert len(results) == 56
    print(run, "PASS", len(results), "controlled pig callback comparisons")
    return results, world, direct


for run in ("trace2", "tools", "supported"):
    results, world, direct = check(run)
b.table("predictions", "case k tick predicted measured", results)
b.table(
    "depth-speed",
    "case world_time top_minus_posY feet_depth vx_before vy_before vx_after vy_after on_ground fall_distance",
    [
        (s[0], s[2], 151 - s[9], 151 - s[17], s[11], s[12], e[11], e[12], e[14], e[15])
        for s, e in zip(direct[::2], direct[1::2])
    ],
)
b.table(
    "world-summary",
    "case tick actual meta posY feet_depth vy age dead",
    [
        (r[0], r[1], r[4], r[5], r[9], 151 - r[17], r[12], r[18], r[16])
        for r in world
        if r[1] in (1, 15, 30, 60, 62, 80)
    ],
)
toolrows = []
hardness = [
    7,
    1,
    2,
    20,
    20,
    25,
    5,
    5,
    25,
    25,
    28,
    15,
    30,
    5,
    3,
    5,
    20,
    25,
    30,
    25,
    25,
    5,
    30,
    15,
    15,
    10,
    25,
    25,
    15,
    2,
    25,
    30,
    5,
]
for line in (root / "logs/tools/game.log").read_text().splitlines():
    if "TOOL_C " not in line:
        continue
    parts = line.split("TOOL_C ")[1].split()
    key, name, depth, q, f, v, y = parts
    q = int(q)
    v = float(v)
    y = float(y)
    i = q // 100 - 1 if q >= 100 else q - 1
    coeff = 1 if q == -1 else 1 / (hardness[i] * (0.625 if q >= 100 else 1))
    predicted = min(max(coeff, 0.01) * (10 if name == "EntityHook" else 5), 1)
    assert math.isclose(float(f), predicted), parts
    allowed = 3 <= i <= 5 or 8 <= i <= 12 or 14 <= i <= 22 or i == 26
    assert y == v or (allowed and y == min(0.01625, v))
    toolrows.append(parts)
assert len(toolrows) == 216
b.table("traction", "medium tool depth code factor vy_in vy_out", toolrows)
print("PASS 216 tool factor and allowed cap observations")
players = b.load(root / "logs/player3/observation.json")
assert sum(r[0] == "server" for r in players) == 150 and any(r[12] for r in players)
print("PASS integrated samples", Counter(r[0] for r in players))


def edges(path):
    return {
        (r["method_id"], int(r["pc"]), r["outcome"], int(r["target"]))
        for r in b.rows(path)
    }


old = set(
    tuple(r)
    for r in db.execute(
        "select method_id,pc,outcome,target from branch where observed=1"
    )
)
old.update(edges(b.A / "logs/server-jdi/edges.csv"))
traced = edges(root / "logs/trace2/edges.csv")
offsets = (root / "logs/trace2/offsets.log").read_text().splitlines()
matched = set()
for line in offsets:
    if line.startswith("METHOD "):
        _, key, disk, *_ = line.split()
        assert disk == "disk=" + methods[b.MFQM + "#" + key]["code_sha256"]
    if line.startswith("PCS "):
        _, key, *pcs = line.split()
        mid = b.MFQM + "#" + key
        for pc, target in zip(pcs, pcs[1:]):
            found = list(
                db.execute(
                    "select method_id,pc,outcome,target from branch where method_id=? and pc=? and target=?",
                    (mid, pc, target),
                )
            )
            if len(found) == 1:
                matched.add(tuple(found[0]))
assert matched == traced and len(old) == 37 and len(traced - old) == 4
review = {
    "Sign": "0-19",
    "minAbs": "0-13",
    "setStuckEffect": "0-15",
    "setStuckLevel": "0-5",
    "isTrulySink": "0-16",
    "suctionWorldCheck": "0-111",
    "getMovFactor": "0-168",
    "getMaxYSpeed": "0-100",
}
delta = []
for mid, m in methods.items():
    if m["name"] not in review:
        continue
    assert status[mid]["semantic"] == "UNKNOWN" and status[mid]["dynamic"] == "NOT_RUN"
    jdi = any(e[0] == mid for e in traced)
    direct = m["name"] in ("getMovFactor", "getMaxYSpeed")
    dynamic = jdi or direct
    delta.append(
        (
            mid,
            m["code_sha256"],
            review[m["name"]],
            m["javap_line"],
            "STATIC_UNDERSTOOD",
            "PARTIAL" if dynamic else "NOT_RUN",
            (
                "logs/trace2/offsets.log"
                if jdi
                else "logs/tools/game.log" if direct else "static credit only"
            ),
        )
    )
assert len(delta) == 12
b.table(
    "delta",
    "method code_sha256 pc javap_descriptor_line semantic dynamic attribution",
    delta,
)
print("PASS 12 static reviews; 3 JDI PARTIAL, new unique outcomes", len(traced - old))
assert sum(r[-2] == "PARTIAL" for r in delta) == 9
metrics = b.load(b.A / "ledger/coverage.json")["metrics"]
report = {}
for key, change in [
    ("semantics_static_or_verified", len(delta)),
    ("semantics_verified", 0),
    ("dynamic_attributed", 9),
    ("dynamic_pass", 0),
    ("branch_outcomes_observed", len(traced - old)),
]:
    value = metrics[key]
    report[key] = dict(
        before=value["after"],
        delta=change,
        after=value["after"] + change,
        denominator=value["denominator"],
    )
(root / "ledger/coverage.json").write_text(json.dumps(report, indent=2) + "\n")
print("PASS 6 additional direct tool PARTIAL, no new full PASS")
boats = []
for line in (root / "logs/mounted/game.log").read_text().splitlines():
    if "BOAT_C " in line:
        boats.append(line.split("BOAT_C ")[1].split())
assert len(boats) == 1120
b.table("boats", "tick case web mounted rider_y", boats)
for run in ("supported", "mounted"):
    series = {
        (r[0], r[1]): r
        for r in b.load(root / "logs" / run / "observation.json")
        if r[3] == "world"
    }
    for medium in ("MFQM:Quicksand", "MFQM:SoftQuicksand", "MFQM:Bog"):
        case = medium + "/item.EntityBoat/3"
        for tick in (60, 61, 62, 63):
            r = series[case, tick]
            delta = r[9] - series[case, tick - 1][9]
            assert math.isclose(
                delta,
                -0.03999999910593033 * (0.05000000074505806 if tick <= 62 else 1),
                abs_tol=1e-10,
            )
            if run == "mounted":
                assert [x[2:4] for x in boats if x[:2] == [str(tick), case]] == [
                    ["true" if tick <= 61 else "false", "true"]
                ]
print(
    "PASS 24 boat movement deltas, including release after tick 61 and mounted status"
)
