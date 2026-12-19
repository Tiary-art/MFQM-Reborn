"""Check observed requests separately from measured displacement."""

from pathlib import Path
import csv, collections

root = Path(__file__).resolve().parents[1]
bubbles = list(csv.DictReader((root / "bubbles.csv").open()))
for label in ["public", "private", "matrix"]:
    group = [r for r in bubbles if r["run"] == label]
    assert len(group) > 0
    errors = [
        abs(float(r["drawSurface"]) - float(r["drawCenter"]))
        for r in group
        if r["drawCenter"]
    ]
    assert errors and max(errors) < 1e-5
    if label != "matrix":
        assert len(group) >= (100 if label == "public" else 2)
        assert max(int(r["active"]) for r in group) > 1
        assert all(r["result"] == "pop" for r in group)
        for k in ("angle", "size", "u", "v"):
            assert len({r[k] for r in group}) > 1
        if label == "public":
            assert any(
                float(r["u"]) < 0.2 and float(r["v"]) < 0.2 for r in group
            ) or any(
                min(float(r["u"]), 1 - float(r["u"])) < 0.15
                and min(float(r["v"]), 1 - float(r["v"])) < 0.15
                for r in group
            )
    print(label, "draw height n", len(errors), "max", max(errors))
calls = collections.Counter()
for line in (root / "logs/matrix.log").read_text().splitlines():
    if " R2_SWIM " not in line:
        continue
    r = line.split()
    depth, dy, out = map(float, r[7:10])
    assert depth >= 0.5
    if dy > 0 or depth >= 1.5:
        assert dy == out
    else:
        assert out <= 0.025 * (1.5 - depth) ** 2 + 1e-10
    calls[r[6], depth >= 1.5] += 1
print("requests by id/deep", calls)
samples = list(csv.DictReader((root / "steps.csv").open()))
for medium in ("quicksand", "soft_quicksand", "mud", "bog", "morass"):
    g = [
        r
        for r in samples
        if r["actual"] == medium
        and r["side"] == "C"
        and 5 <= int(r["phase"]) <= 47
        and r["priorInput"] != "stop"
    ]
    deep = [r for r in g if float(r["priorDepth"]) >= 1.5]
    violations = [
        r
        for r in g
        if 0.5 <= float(r["priorDepth"]) < 1.5
        and float(r["dy"]) > 0.025 * (1.5 - float(r["priorDepth"])) ** 2 + 1e-5
    ]
    print(
        medium,
        "active samples",
        len(g),
        "deep",
        len(deep),
        "deep positive",
        sum(float(r["dy"]) > 1e-5 for r in deep),
        "above shallow bound",
        len(violations),
        "sprint or swim",
        sum(r["sprint"] == "true" or r["swim"] == "true" for r in g),
    )
    assert deep and not violations
    assert not any(float(r["dy"]) > 1e-5 for r in deep)
    assert not any(r["sprint"] == "true" or r["swim"] == "true" for r in g)
for side in ("C", "S"):
    active = [r for r in samples if r["side"] == side and 31 <= int(r["phase"]) < 40]
    selected = [r for r in active if r["actual"] != "none"]
    assert selected and all(
        r["sprint"] == "false" and r["swim"] == "false" and r["pose"] != "SWIMMING"
        for r in selected
    )
    assert any(
        r["water"] == "true" and r["swim"] == "true" and r["pose"] == "SWIMMING"
        for r in active
    )
    assert any(int(r["case"]) >= 36 and r["sprint"] == "true" for r in active)
    print(
        side,
        "peak horizontal during sprint window",
        max(float(r["horizontal"]) for r in selected),
        "water swim",
        max(float(r["horizontal"]) for r in active if r["swim"] == "true"),
    )
print("PASS captured matrix only")
