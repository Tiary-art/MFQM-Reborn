"""Replay after-GUI pixel measurements. Never use HUD % to choose an overlay."""

from pathlib import Path
from collections import Counter
import csv

base = Path(__file__).parent
scenes = [
    "quicksand",
    "soft_quicksand",
    "mud",
    "bog",
    "morass",
    "bog_flow",
    "mixed",
    "creative",
]
with (base / "frames.csv").open("w") as dest:
    table = csv.writer(dest, lineterminator="\n")
    table.writerow(
        "jar scene frames open covered early missed third third_changed".split()
    )
    for version in (3, 4):
        lines = [
            r.split()
            for r in (base / f"logs/view{version}.log").read_text().splitlines()
        ]
        frames = [r for r in lines if r[:2] == ["E4", "F"]]
        print(
            "R",
            version,
            "frames",
            len(frames),
            "server",
            sum(r[:2] == ["E4", "S"] for r in lines),
        )
        assert frames
        for n, scene in enumerate(scenes):
            batch = [r for r in frames if int(r[2]) // 158 == n]
            c = Counter()
            for r in batch:
                first = r[16] == "FIRST_PERSON"
                eye = r[10] == "true"
                before, after = map(int, r[19:21])
                changed = before != after
                if not first:
                    c["third"] += 1
                    c["third_changed"] += changed
                    continue
                c["covered" if eye else "open"] += 1
                c["early"] += changed and not eye
                c["missed"] += eye and not changed
            data = [
                version,
                scene,
                len(batch),
                *(
                    c[k]
                    for k in "open covered early missed third third_changed".split()
                ),
            ]
            table.writerow(data)
            print(*data)
        assert len([r for r in lines if r[:2] == ["E4", "S"]]) == 1264
        first = [r for r in frames if r[16] == "FIRST_PERSON"]
        print(
            "first, covered, open, early, missing, third",
            len(first),
            sum(r[10] == "true" for r in first),
            sum(r[10] == "false" for r in first),
            sum(r[10] == "false" and r[19] != r[20] for r in first),
            sum(r[10] == "true" and r[19] == r[20] for r in first),
            len(frames) - len(first),
        )
        print(
            "crouch, submerged with effect, block ray under cover, jump input",
            sum(r[12] == "CROUCHING" for r in first),
            sum(r[10] == "true" and r[15] == "true" for r in first),
            sum(r[10] == "true" and r[21] == "BLOCK" for r in first),
            sum(r[22] == "true" for r in first),
        )
        print(
            "adjacent first-person exit pairs",
            sum(
                r[10] == "true"
                and s[10] == "false"
                and r[16] == s[16] == "FIRST_PERSON"
                for r, s in zip(frames, frames[1:])
            ),
        )
        if version == 4:
            assert all(
                (r[19] != r[20]) == (r[10] == "true" and r[16] == "FIRST_PERSON")
                for r in frames
            )
            assert all((int(r[20]) <= 26) == (r[10] == "true") for r in first)
        held = [
            r.split()
            for r in (base / f"logs/hold{version}.log").read_text().splitlines()
            if r.startswith("E4 F ")
        ]
        for n, hud in enumerate(["79", "73"]):
            exact = [
                r
                for r in held
                if int(r[2]) // 158 == n
                and r[4] == hud
                and r[16] == "FIRST_PERSON"
                and r[10] == "false"
            ]
            print(
                "held",
                version,
                hud,
                len(exact),
                "changed",
                sum(r[19] != r[20] for r in exact),
            )
            if exact:
                print("example", " ".join(exact[len(exact) // 2]))
        if version == 4:
            print(Counter(r[1] for r in lines if r[0] == "R3"))
repeat = [
    r.split()
    for r in (base / "logs/repeat3.log").read_text().splitlines()
    if r.startswith("E4 F ")
]
exact = [
    r
    for r in repeat
    if int(r[2]) < 158 and r[4] == "79" and r[16] == "FIRST_PERSON" and r[10] == "false"
]
print("repeat3 79", len(exact), "changed", sum(r[19] != r[20] for r in exact))
assert exact and all(r[19] != r[20] for r in exact)
assert all(
    (r[19] != r[20]) == (r[10] == "true" and r[16] == "FIRST_PERSON") for r in held
)
