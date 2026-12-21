"""Use test-only telemetry. Do not export a user's game log."""

import csv, sys
from pathlib import Path
from collections import defaultdict


def read(run):
    return Path("logs", run + ".log").read_text().splitlines()


if "--collect" in sys.argv:
    for run in ["ma72", "so72", "sw72", "off72", "cat72", "wash72"]:
        path = Path("/tmp", run + ".log")
        if not path.exists():
            continue
        lines = path.read_text(errors="replace").splitlines()
        keep = [
            s
            for s in lines
            if s.startswith(
                ("R2 skin ", "T7 spawn ", "T7 shot ", "M7 ", "SKIN7 ", "CLEAR7 ")
            )
        ]
        keep.append("PLAYER_TOUCHES " + str(sum("PIXEL_HIT " in s for s in lines)))
        keep.append("STOP " + str(any("Stopping!" in s for s in lines)))
        Path("logs", run + ".log").write_text("\n".join(keep) + "\n")


def track(run):
    slots = {}
    requested = set()
    for line in read(run):
        r = line.split()
        if line.startswith("R2 skin "):
            requested.add(r[2])
        if line.startswith("T7 spawn "):
            slots[r[2]] = len(slots)
        if line.startswith("SKIN7 "):
            texture = r[2].replace(":textures/entity/", ":").removesuffix(".png")
            current[r[1]] = texture
            yield slots[r[1]], texture, None
        if line.startswith("M7 "):
            if run == "cat72" and (
                current[r[1]] not in requested or float(r[3]) >= 181
            ):
                continue
            yield slots[r[1]], current[r[1]], tuple(map(int, r[5:8]))


current = {}


def measure(run):
    d = defaultdict(list)
    controls = []
    for slot, k, v in track(run):
        if v is None:
            continue
        if slot:
            controls.append(v[0])
        else:
            d[k].append(v)
    assert controls and max(controls) == 0
    print(run, "control", len(controls), "peak 0")
    for k, v in d.items():
        print(
            k,
            len(v),
            "peak",
            max(x[0] for x in v),
            "wash",
            sum(x[1] for x in v),
            "end",
            v[-1][0],
            "maxDraw",
            max(x[2] for x in v),
        )
        assert max(x[1] for x in v) <= 48
    return d


if __name__ == "__main__":
    measure("ma72")
    if "--partial" in sys.argv:
        sys.exit()
    for run in ["ma72", "so72", "sw72", "off72", "cat72", "wash72"]:
        assert read(run)[-1] == "STOP True", run
    assert not any(l.startswith(("M7 ", "SKIN7 ")) for l in read("off72"))
    assert sum(l.startswith("T7 spawn") for l in read("off72")) == 2
    assert any(
        l.startswith("PLAYER_TOUCHES ") and int(l.split()[1]) > 0 for l in read("so72")
    )
    print("PASS no optional dependencies and off switches")
    swap = measure("sw72")
    assert (
        len(swap) == 2
        and list(swap.values())[0][-1][0] > 0
        and list(swap.values())[1][0][0] == 0
    )
    print("PASS dirty skin switch")
    bath = measure("wash72")
    assert len(bath) == 5 and all(
        max(x[0] for x in v) > 0 and sum(x[1] for x in v) > 0 for v in bath.values()
    )
    assert sum(line.startswith("R2 skin ") for line in read("cat72")) == 207
    assert any(line.startswith("CLEAR7 0 0") for line in read("sw72"))
    vanilla = read("vanilla")
    assert any("route=VANILLA" in l and "end=288 full=288" in l for l in vanilla)
    print("PASS automatic VANILLA scope and cleanup markers")
    smoke = defaultdict(list)
    for slot, k, v in track("cat72"):
        if not slot and v is not None:
            smoke[k].append(v)
    rows = list(csv.DictReader(open("skins.csv")))
    with open("runtime.csv", "w") as out:
        w = csv.writer(out, lineterminator="\n")
        w.writerow([*rows[0], "samples", "maxDraw", "result"])
        for row in rows:
            v = smoke[row["model"]]
            peak = max((x[2] for x in v), default=0)
            status = (
                "GECKO_SKIP"
                if row["static"] == "GECKO_SKIP"
                else "DRAW" if peak else "SAMPLED" if v else "UNCONFIRMED"
            )
            w.writerow([*row.values(), len(v), peak, status])
