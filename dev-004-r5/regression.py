"""Check actual packaged-client traces. No original dynamic credit."""

from pathlib import Path
from collections import Counter

logs = Path(__file__).parent / "logs"
for name in ["modern4", "modern5", "short4", "short5", "eye"]:
    rows = [l.split() for l in (logs / (name + ".log")).read_text().splitlines()]
    writes = [r for r in rows if r[:2] == ["R5", "INPUT"]]
    assert len(writes) == len({r[2] for r in writes})
    assert bool(writes) == (name.endswith("5") or name == "eye")
    for r in writes:
        assert r[3] == "quicksand"
        x, z, s, t = map(float, r[4:])
        assert abs(s - 0.2 * x) < 1e-6 and abs(t - 0.2 * z) < 1e-6
    print(
        name,
        "new input events",
        len(writes),
        "forward",
        sum(float(r[5]) > 0 for r in writes),
    )
    print("bubble events", Counter(r[1] for r in rows if r[0] == "R3"))
    print(
        "sources",
        Counter(r[3].split("#")[0] for r in rows if r[:2] == ["R3", "CREATE"]),
    )
    if name != "eye":
        clients = [r for r in rows if r[:2] == ["R5", "C"]]
        print(
            "sprint frames",
            sum(r[16] == "true" for r in clients),
            "min health",
            min(float(r[17]) for r in clients),
        )
        continue
    frames = [r for r in rows if r[:2] == ["E4", "F"]]
    assert len([r for r in rows if r[:2] == ["E4", "S"]]) == 1264
    assert frames
    print("coverage", Counter((r[16], r[10]) for r in frames))
    wrong = [
        r
        for r in frames
        if (r[19] != r[20]) != (r[10] == "true" and r[16] == "FIRST_PERSON")
    ]
    print("pixel mismatches", len(wrong))
    assert not wrong
    swim = [r for r in rows if r[:2] == ["D4", "MOVE"] and r[5] == "R2_SWIM"]
    print("swim", len(swim), "deep", sum(float(r[7]) >= 1.5 for r in swim))
    for r in swim:
        depth, y, actual = map(float, r[7:10])
        if depth >= 1.5 or y > 0 or y < -0.08:
            assert actual == y
        else:
            assert actual <= 0.025 * (1.5 - depth) ** 2 + 1e-10
