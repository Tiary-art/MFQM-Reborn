"""Check local arbitration and the GUI framebuffer from independent fixtures."""

from collections import Counter
from pathlib import Path
import sys

import math

root = Path(__file__).parent
prefix = "final-" if "--final" in sys.argv else ""

for name in (
    ["r6.wall6", "r5.lane6", "r6.point6"] if prefix else ["r6.wall6", "r5.lane6", "eye"]
):
    lines = [
        r.split() for r in (root / f"logs/{prefix}{name}.log").read_text().splitlines()
    ]
    moves = [r for r in lines if r[:2] == ["R6", "MOVE"]]
    assert moves and len(moves) == len(set(r[2] for r in moves))
    print(name, len(moves), "climb", sum(r[13] == "true" for r in moves))
    print(
        "sources",
        Counter(r[3].split("#")[0] for r in lines if r[:2] == ["R3", "CREATE"]),
    )
    for r in moves:
        depth, immersion, expected, dy, assist, cap = map(float, r[4:10])
        own, steady, jump, active = [x == "true" for x in r[10:14]]
        out = float(r[14])
        assert (
            abs(cap - 0.00625 * min(1, max(0, (0.75 - immersion) / 0.5)) ** 2) < 1e-10
        )
        if not own or dy > 0:
            assert out == dy
        if active:
            assert (
                immersion < 0.75
                and steady
                and r[15] == "true"
                and r[3] not in ("bog", "dry_quicksand")
            )
            assert out == max(assist * 0.25, cap)
        if own and steady and not active and dy <= 0 and r[16] == "false":
            assert out == (assist * 0.25 if assist > 0 else assist * 0.5)
        if depth >= 1.5 and dy <= 0 and not active:
            assert out <= 0
    if name == "eye":
        frames = [r for r in lines if r[:2] == ["E4", "F"]]
        print("frames", Counter((r[16], r[10]) for r in frames))
        wrong = [
            r
            for r in frames
            if (r[19] != r[20]) != (r[10] == "true" and r[16] == "FIRST_PERSON")
        ]
        print("pixel mismatches", len(wrong))
        assert (
            len([r for r in lines if r[:2] == ["E4", "S"]]) == 1264
            and frames
            and not wrong
        )
