"""Complete-case error for the same side, time, stack and intended input."""

import csv, statistics
from collections import defaultdict
from report import D, table

matched = defaultdict(dict)
deltas = defaultdict(dict)
for r in csv.DictReader((D / "errors.csv").open()):
    if r["requested"] != r["originalInput"]:
        continue
    key = (r["side"], r["material"], r["layers"], int(r["elapsed"]), r["requested"])
    matched[key][r["runMinusA"]] = abs(float(r["deltaFeet"]))
    deltas[key][r["runMinusA"]] = (
        abs(float(r["deltaDY"])),
        abs(float(r["deltaHorizontal"])),
    )
groups = defaultdict(list)
for (side, m, l, t, action), values in matched.items():
    if len(values) != 3:
        continue
    for w in ["all", "early"] if 12 <= t <= 34 else ["all"]:
        for material in (m, "ALL"):
            groups[side, w, material].append([values[x] for x in ["A2", "C", "R"]])
rows = []
for key, series in sorted(groups.items()):
    row = [*key, len(series), *map(statistics.mean, zip(*series))]
    rows.append(row)
    print(*row)
table("paired", "side window material n A2 C R", rows)

actions = defaultdict(list)
for (side, material, layers, elapsed, action), values in deltas.items():
    if set(values) != {"A2", "C", "R"}:
        continue
    for m in (material, "ALL"):
        actions[side, m, action].append(
            [v for version in ("A2", "C", "R") for v in values[version]]
        )
table(
    "actions",
    "side material input n A2_DY A2_XZ C_DY C_XZ R_DY R_XZ",
    (
        [*k, len(series), *map(statistics.mean, zip(*series))]
        for k, series in sorted(actions.items())
    ),
)
