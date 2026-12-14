"""Offline conditional velocity candidates, never injected into gameplay.
Zero movement/rotation, no suction/gear, exposed metadata 0, no water.
One callback, non-splash, pre-impulse vy > -.1. No branch credit.
"""

from math import floor
from pathlib import Path
import json, collections
from report import table, materials, L


def stationary(m, k, t):
    if not 0 <= k <= 1.63:
        return []
    if m == "Quicksand":
        if k >= 1.2:
            return [(0.07485 if t % 4 == 0 else 0.075) / max(k / 1.25, 1) ** 2]
        if k >= 0.9:
            return [0.0748 if t % 2 == 0 else 0.075]
        a = 1.01 if t % floor(min(4, max(8.0 - k * 8.0, 1))) == 0 else 1.05
        return [0.0725 * (a if k >= 0.5 else 1.05)]
    if m == "SoftQuicksand":
        if k >= 1.3:
            return [0.0]
        if k >= 1.2:
            return [0.0735]
        if k >= 0.9:
            a = 0.0715 if t % max(floor(max((k + 0.1) ** 5, 0.0)), 1.0) == 0 else 0.0735
            return [a / max(max(k - 0.5, 0.75) * 1.6, 1.0)]
        return [
            0.0725 * (1.01 if t % floor(min(2, max(32.0 - k * 32.0, 1))) == 0 else 1.05)
        ]
    if m == "Mud":
        if k >= 0.9:
            return [
                (0.07485 if t % (8 if k >= 1.3 else 4) == 0 else 0.075)
                / max(k / 1.25, 1) ** 2
            ]
        a = 0.95 if t % floor(min(2, max(4.0 - k * 4.0, 1))) == 0 else 1.0
        if k < 0.475:
            a = 1.05
        return [0.0725 * a] + (
            [0.075 * a] if k >= 0.5 and floor(max(k * 5.0 / 2.0, 1.0)) > 1 else []
        )
    if m == "Morass":
        if k >= 0.9:
            return [0.085]
        a = 1.01 if t % floor(min(2, max(32.0 - k * 32.0, 1))) == 0 else 1.05
        return [0.0725 * a] + ([0.075 * a] if k >= 0.5 else [])
    if m == "Bog":
        if k >= 1.35:
            return [0.0]
        if k >= 0.9:
            return [(0.07485 if t % 3 == 0 else 0.075) / max(k / 1.25, 1) ** 2]
        a = 0.9 if t % floor(min(4, max(8.0 - k * 8.0, 1))) == 0 else 1.05
        return [0.0725 * a] + ([0.075] if k >= 0.5 else [])
    raise ValueError(m)


rows = []
for name in ("A", "A2"):
    data = json.loads((L / (name + ".json")).read_text())
    prev = None
    for r in data:
        if r[0] != "client":
            continue
        last, prev = prev, r
        if (
            not last
            or not 65 <= r[1] < 1565
            or not 16 <= (r[1] - 65) % 100 <= 32
            or r[16] != "stop"
        ):
            continue
        m = materials[((r[1] - 65) // 100) % 5]
        if (
            r[14] != "Block" + m
            or not 150 <= r[13] < 151
            or last[8] <= -0.1
            or r[13] - last[13] > 0.001
        ):
            continue
        if abs(last[4] - r[4]) + abs(last[6] - r[6]) > 1.0e-7:
            continue
        k = -(150.0 - r[5] + 1.0 + (0.2 if m == "SoftQuicksand" else 0))
        candidates = [(v - 0.08) * 0.9800000190734863 for v in stationary(m, k, r[3])]
        earlier = [(v - 0.08) * 0.9800000190734863 for v in stationary(m, k, r[3] - 1)]
        if candidates:
            rows.append(
                [
                    name,
                    r[2],
                    r[3],
                    m,
                    k,
                    r[8],
                    "|".join(map(str, candidates)),
                    len(candidates),
                    min(abs(r[8] - x) for x in candidates),
                    "|".join(map(str, earlier)),
                    min(abs(r[8] - x) for x in earlier),
                ]
            )
table(
    "idle",
    "run frame worldTick material K observedVy candidateVy alternatives sameTickResidual priorCandidateVy priorTickResidual",
    rows,
)
for run in ("A", "A2"):
    for m in materials:
        subset = [x for x in rows if x[3] == m and x[0] == run]
        print(
            run,
            m,
            "rows",
            len(subset),
            "multiple candidate rows",
            sum(x[7] > 1 for x in subset),
            "sameTick residual<1e-9",
            sum(x[8] < 1e-9 for x in subset),
            "priorTick residual<1e-9",
            sum(x[10] < 1e-9 for x in subset),
        )
