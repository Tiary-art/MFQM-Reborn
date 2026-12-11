"""Re-evaluate original server/client observations from raw logs (no modelled samples)."""

from collections import defaultdict
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
LOG = ROOT / "logs"


def check(ok, label):
    if not ok:
        raise ValueError(label)


def parse_server(run):
    data = defaultdict(list)
    raw = (LOG / run / "game.log").read_text(encoding="utf-8", errors="replace")
    for tick, time, name, value in re.findall(
        r"STAGE_A\t(\d+)\t(\d+)\t([^\t\r\n]+)\t([^\r\n]+)", raw
    ):
        data[name].append((int(tick), int(time), value))
    enabled = not run.endswith(("off",))
    check("STAGE_A_COMPLETE " + str(enabled).lower() in raw, run)
    authority = data["authoritative"]
    check([(t, u) for t, u, _ in authority] == [(i, i) for i in range(1, 129)], run)

    def val(k, clock=None):
        entries = data[k]
        check(len(entries) == 1, (run, k))
        if clock is not None:
            check(entries[0][1] == clock, (run, k, clock))
        return entries[0][2]

    check(val("world", 1) == f"42,{str(enabled).lower()},1064,160,808", run)
    report = {"authority_ticks": 128, "config": enabled, "direct_calls": {}}
    for name in (
        "offtime-meat",
        "offtime-pig",
        "meat",
        "apple",
        "stick",
        "eligible-pig",
        "weak-fatigue2",
        "weak-fatigue3",
        "vertical",
    ):
        clock = (
            63
            if name.startswith("offtime")
            else 64 if name in ("apple", "meat", "stick") else 128
        )
        n, *out = map(int, val(name, clock).split(","))
        report["direct_calls"][name] = [n, *out]
        if name == "meat":
            check(out[0] == out[1], (run, name))
        positive = enabled and name in ("meat", "eligible-pig", "weak-fatigue2")
        check((0 < out[-1] <= n) if positive else out[-1] == 0, (run, name))
    check(
        val("blob-before", 128) == "null"
        and val("blob-effect", 128) == "10,5,1,13458603",
        run,
    )
    colors = {
        tuple(round(float(c) * 255) for c in v.split(",")[1:4])
        for _, _, v in data["blob-particle"]
    }
    check(colors == {(205, 92, 171)}, run)
    report["pink_events"] = len(data["blob-particle"])
    if run.startswith("verified-"):
        # Match observations to their immediately preceding recorded block layout.
        layouts = {}
        names = re.findall(r"STAGE_A\t\d+\t\d+\t([^\t\r\n]+)\t([^\r\n]+)", raw)
        for (name, value), (next_name, _) in zip(names, names[1:]):
            if name == "layout":
                layouts[next_name] = value.split(",", 2)[-1].split("|")
        mud = "MFQM:Mud"
        air = "minecraft:air"
        stone = "minecraft:stone"
        base = [mud, air, mud, mud, mud, mud, mud] + [air] * 6
        check(layouts["cross-no-diagonals"] == base, (run, "bare cross"))
        full = base[:]
        full[7:11] = [mud] * 4
        check(layouts["cross-with-diagonals"] == full, (run, "full"))
        wanted = {
            "cross-no-diagonals": enabled,
            "cross-with-diagonals": enabled,
            "covered-same": False,
            "roof15": False,
            "roof16": enabled,
            "center-air": enabled,
            "passed-meta-15": enabled,
        }
        for i, k in enumerate(
            (
                "missing-[-1, 0, 0]",
                "missing-[1, 0, 0]",
                "missing-[0, 0, -1]",
                "missing-[0, 0, 1]",
                "missing-[0, -1, 0]",
            )
        ):
            expected = full[:]
            expected[(3, 4, 5, 6, 2)[i]] = air
            check(layouts[k] == expected, (run, k))
            wanted[k] = False
        for name, index, material in [
            ("covered-same", 1, mud),
            ("roof15", 11, stone),
            ("roof16", 12, stone),
            ("center-air", 0, air),
        ]:
            expected = full[:]
            expected[index] = material
            check(layouts[name] == expected, (run, name))
        for k, v in wanted.items():
            check(val(k) == str(v).lower(), (run, k))
        for bound in (10, 20, 40):
            check(val("chunk-" + str(bound)) == "0," + str(enabled).lower(), run)
        check(val("adjacent-chunk") == "30,false", run)
        for k in ("width-equal", "null-target", "item-target", "fatigue3-alone"):
            n, h = map(int, val(k, 128).split(","))
            report["direct_calls"][k] = [n, h]
            check(
                (0 < h <= n) if enabled and k == "fatigue3-alone" else h == 0, (run, k)
            )
        report["layout_control"] = "PASS"
    else:
        report["layout_control"] = "PILOT_CONFOUNDED"
    return report


def read_jungle_geometry():
    raw = (LOG / "jungle-geometry/game.log").read_text(encoding="utf-8")
    check("JUNGLE_WORLD 42 1 66 50 0 true" in raw, "Jungle world")
    check("STAGE_A_COMPLETE true" in raw, "Jungle completion marker")
    # Offsets: center, below, W/E/N/S, NW/NE/SW/SE, above, Y+15, Y+16.
    expected = {
        "full": ("JJJJJJJJJJAAA", True),
        "no-diagonals": ("JJJJJJAAAAAAA", True),
        "same-above": ("JJJJJJJJJJJAA", False),
        "stone-above": ("JJJJJJJJJJSAA", False),
        "roof15": ("JJJJJJJJJJASA", False),
        "roof16": ("JJJJJJJJJJAAS", True),
    }
    for index, side in enumerate(("below","west","east","north","south","nw","ne","sw","se"), 1):
        layout = list("JJJJJJJJJJAAA")
        layout[index] = "A"
        expected["missing-" + side] = ("".join(layout), index >= 6)
    observations = {}
    occupied = set()
    for name, x, y, z, meta, layout, value in re.findall(
        r"JUNGLE_CASE (\S+) (\d+) (\d+) (\d+) (\d+) ([JAS]+) (true|false)", raw
    ):
        x, z = int(x), int(z)
        check((x // 16, z // 16, int(y), int(meta)) == (66, 50, 160, 0), name)
        footprint = {(x+dx, z+dz) for dx in (-1,0,1) for dz in (-1,0,1)}
        check(not occupied.intersection(footprint) and name not in observations, name)
        occupied.update(footprint)
        observations[name] = (layout, value == "true")
    check(observations == expected, "Jungle snapshot and results")
    return {"cases": len(observations), "eligible_chunk_draw": 0,
            "qualified": sorted(name for name, (_, ok) in observations.items() if ok),
            "protocol": "dedicated_direct_helper", "new_traced_edges": 0}


def calculate():
    servers = (
        "server-1",
        "server-2",
        "server-config-off",
        "server-jdi",
        "verified-1",
        "verified-2",
        "verified-off",
    )
    out = {n: parse_server(n) for n in servers}
    log = (LOG / "client/game.log").read_text(encoding="utf-8", errors="replace")
    colors = re.findall(r"CLIENT_A_BLOB (\d+) ([\d.]+) ([\d.]+) ([\d.]+)", log)
    count = int(re.search(r"CLIENT_A_COMPLETE (\d+)", log)[1])
    check(
        len(colors) == count > 0
        and all(
            tuple(round(float(v) * 255) for v in r[1:]) == (205, 92, 171)
            for r in colors
        ),
        "client blob",
    )
    check(
        "CLIENT_A_REMOTE false" in log
        and re.search(r"CLIENT_A_SERVER_SPAWN -?\d+ -?\d+ -?\d+ true", log),
        "client world",
    )
    textures = re.findall(
        r"CLIENT_A_TEXTURE (\w+) (\d+) morefunquicksandmod:textures/blocks/(\S+)", log
    )
    ages = {0: 0, 60: 0, 61: 1, 80: 1, 81: 2, 10020: 1, 10040: 0, 10100: 0}
    expected = {
        (who, str(age), f"Tentacles{stage}{suffix}.png")
        for who, suffix in [("EntityTentacles", ""), ("EntityMudTentacles", "_1")]
        for age, stage in ages.items()
    }
    check(set(textures) == expected and len(textures) == 16, "renderer boundary")
    out["client"] = {
        "pink_events": count,
        "rgb": "CD5CAB",
        "texture_cases": 16,
        "observation_ticks": 180,
        "remote_can": False,
    }
    out["jungle-geometry"] = read_jungle_geometry()
    return out


if __name__ == "__main__":
    print(json.dumps(calculate(), indent=2))
