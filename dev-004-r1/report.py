"""Rebuild matched kinematics from recorded runs. Report unmatched inputs, never interpolate."""

import csv, json, math, re, statistics
from pathlib import Path
from collections import defaultdict

D = Path(__file__).resolve().parent
L = D / "logs"
materials = ["Quicksand", "SoftQuicksand", "Mud", "Morass", "Bog"]


def table(name, fields, rows):
    with (D / (name + ".csv")).open("w", newline="") as f:
        w = csv.writer(f, lineterminator="\n")
        w.writerow(fields.split())
        w.writerows(rows)


def evidence():
    data = []
    pc = ["571-612", "552-600", "1814-1882", "857-962", "621-669"]
    for x in csv.DictReader(
        (D.parent / "research/ora-master-001-d/ledger/materials.csv").open()
    ):
        key = x["registry"][5:]
        if key in materials:
            data.append(
                [
                    key,
                    x["contact"],
                    x["codeSHA"],
                    x["javapLine"],
                    pc[materials.index(key)],
                    x["oy"],
                    x["xThreshold"],
                    x["movingDiv"],
                    x["jumpThreshold"],
                    x["Klimits"],
                    x["signals"],
                    "ENTRY_AND_LIMITED_STILL",
                ]
            )
    assert len(data) == 5
    with (D.parent / "research/ora-master-001-d/ledger/guards.csv").open() as g:
        rows = csv.DictReader(g)
        table(
            "guards",
            "registry method pc target requiredNormalEdges",
            (list(x.values()) for x in rows if x["method"] in {r[1] for r in data}),
        )
    table(
        "evidence",
        "id method codeSHA javapLine entryPC oy dx movingDiv jump limits signals implemented",
        data,
    )
    fluids = [
        [
            x["legacy"],
            x["modern"],
            x["pc"],
            "LegacyFluids.MaterialType",
            "false",
            "LOCAL_JUMP_GUARD" if x["modern"] == "bog" else "POSSIBLE_NOT_RUN",
        ]
        for x in csv.DictReader(
            (D.parent / "research/ora-master-001-h/ledger/objects.csv").open()
        )
        if x["kind"] == "FLUID"
    ]
    assert len(fluids) == 13
    table("fluids", "legacy modern originalSite path canSwim status", fluids)


def free(key):
    # X11 held space; 'air' here means no selected MFQM medium (including vanilla water).
    data = (L / (key + "-free.log")).read_text()
    runs = []
    for line in data.splitlines():
        if "Successfully filled" in line and "[CHAT]" in line:
            runs.append([])
        if line.startswith("D4 MOVE C ") and " END " in line and runs:
            runs[-1].append(float(line.split(", ")[1]))
    real = [r for r in runs if len(r) >= 30]
    print(
        key, [(len(r), min(r), max(r)) for r in real], data.count("BOG_SWIM_SUPPRESSED")
    )
    if key != "C":
        assert "R1 B DRAW" in data and "R1 B Pop frames=" in data
        assert "BOG_SWIM_SUPPRESSED" in data
        assert max(real[-1]) - min(real[-1]) > 2
        assert max(real[-2]) - min(real[-2]) < 0.01


def frames(run):
    if run.startswith("A"):
        for r in json.loads((L / (run + ".json")).read_text()):
            yield r[0], r[1], r[2] if r[0] == "client" else r[1], *r[4:7], r[8], r[
                13
            ], r[16], r[14], r[10], "UNKNOWN", "UNKNOWN"
    else:
        for row in (L / (run + ".log")).read_text().splitlines():
            if row.startswith("R1 T "):
                _, _, side, t, tick, x, y, z, v, feet, label, state, g, vc, hc = (
                    row.split()
                )
                yield side, int(t), int(tick), *map(
                    float, (x, y, z, v, feet)
                ), label, state, g, vc, hc


def analyse():
    samples = []
    observed = {}
    for run in ["A", "A2", "C", "R"]:
        prev = {}
        start = {}
        for side, t, tick, x, y, z, v, feet, label, state, g, vc, hc in frames(run):
            if not 65 <= t < 1565:
                continue
            idx = (t - 65) // 100
            mat = materials[idx % 5]
            layers = [1, 3, 6][idx // 5]
            key = (idx, side)
            if key not in start:
                if abs(feet - 154) > 0.0001:
                    continue
                start[key] = tick
            delta = tick - start[key]
            last = prev.get(key)
            prev[key] = (tick, x, feet, z)
            valid = last and tick == last[0] + 1
            dy = feet - last[2] if valid else None
            dxz = math.hypot(x - last[1], z - last[3]) if valid else None
            samples.append(
                [
                    run,
                    side,
                    mat,
                    layers,
                    t,
                    tick,
                    delta,
                    label,
                    y,
                    feet,
                    151 - feet,
                    dxz,
                    dy,
                    v,
                    state,
                    g,
                    vc,
                    hc,
                ]
            )
            observed[run, side, mat, layers, delta] = (label, feet, dy, dxz)
        print(run, "aligned starts", len(start), "/30")
    table(
        "trajectory",
        "run side material layers serverClock tick elapsed requested posY feet signedTopDepth horizontal dy velocityY centerBlock grounded verticalCollision horizontalCollision",
        samples,
    )
    errors = []
    stats = defaultdict(list)
    for (run, side, mat, layers, t), (label, y, dy, h) in observed.items():
        if run == "A" or dy is None:
            continue
        a = observed.get(("A", side, mat, layers, t))
        if not a or a[2] is None:
            continue
        errors.append(
            [run, side, mat, layers, t, a[0], label, y - a[1], dy - a[2], h - a[3]]
        )
        if a[0] == label and 12 <= t <= 34:
            stats[run, side, mat, layers].append(abs(y - a[1]))
    table(
        "errors",
        "runMinusA side material layers elapsed originalInput requested deltaFeet deltaDY deltaHorizontal",
        errors,
    )
    table(
        "early",
        "run side material layers n meanAbsoluteFeetError",
        (
            [*k, len(values), statistics.mean(values)]
            for k, values in sorted(stats.items())
        ),
    )
    for run in ["A2", "C", "R"]:
        a = [
            v
            for k, values in stats.items()
            if k[0] == run and k[1] == "client"
            for v in values
        ]
        if a:
            print(run, "early client rows", len(a), "MAE", statistics.mean(a))
    print("raw aligned", len(samples), "differences", len(errors))


if __name__ == "__main__":
    evidence()
    for key in ["C", "public", "private"]:
        free(key)
    analyse()
