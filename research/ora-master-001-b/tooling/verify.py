"""Check the pinned baseline, regenerated tables and independently captured game observations."""

import hashlib
from collections import Counter
from common import *
from registry import MODES
from import_claims import pcs


def verify():
    c = database()
    assert c.execute("pragma integrity_check").fetchone()[0] == "ok"
    assert c.execute("select count(*) from branch").fetchone()[0] == 25971
    methods = rows(OUT / "method-classification.csv")
    assert {r["method"]: r["code_sha256"] for r in methods} == dict(
        c.execute("select id,code_sha256 from method")
    )
    assert len(methods) == 1955 and all(
        r["system_ids"] and r["priority"] for r in methods
    )
    for m in c.execute("select * from method"):
        assert len(pcs(m)) == m["instructions"], m["id"]
    a = load(A / "ledger/coverage.json")
    for label, col in [
        ("semantics", "semantic"),
        ("dynamic", "dynamic"),
        ("port", "port"),
    ]:
        assert Counter(r[col] for r in methods) == a["after_statuses"][label]
    metrics = {
        k: dict(
            before=v["after"], after=v["after"], delta=0, denominator=v["denominator"]
        )
        for k, v in a["metrics"].items()
    }
    (OUT / "coverage.json").write_text(
        json.dumps(
            dict(
                metrics=metrics, stage_b_L1_rows=len(methods), new_attributed_branches=0
            ),
            indent=2,
        )
        + "\n"
    )
    print(
        "PASS SQLite, 1955 method hashes and instruction boundaries, 25971 outcomes, Stage A semantic/dynamic/port distributions"
    )
    options = rows(OUT / "config-options.csv")
    assert len(options) == 209 and len(rows(OUT / "config-read-sites.csv")) == 216
    assert len([o for o in options if o["file"] == "MFQM.cfg"]) == 82
    assert Counter(
        tuple(x.values()) for x in rows(OUT / "config-to-method.csv")
    ) == Counter(tuple(x.values()) for x in rows(OUT / "method-to-config.csv"))
    assert all(r["cfr_line"] for r in rows(OUT / "registry-sites.csv"))
    for mode in MODES:
        assert "ORA_B_COMPLETE " + mode.split("-")[0] in (
            B / "logs" / mode / "game.log"
        ).read_text(errors="replace")
    runs = {mode: load(B / "logs" / mode / "observation.json") for mode in MODES}
    default = runs["client-default"]
    for mode, d in runs.items():
        off = mode in ("client-off", "server-off")
        assert [len(d[k]) for k in ("blocks", "items", "fluids")] == [49, 92, 13]
        assert all(r[2] for r in d["fluids"])
        assert sum(r[2] for r in d["items"]) == 49
        assert [len(d[k]) for k in ("entities", "eggs", "recipeOutputs")] == (
            [10, 1, 180] if off else [16, 5, 198]
        )
        for k in ("items", "blocks", "fluids", "entities", "eggs", "recipeOutputs"):
            assert sorted(d[k]) == sorted(
                runs["client-off" if off else "client-default"][k]
            ), (mode, k)
        assert len(d["tiles"]) == (4 if mode.startswith("client") else 1)
    legacy = load(REPO / "deliverables/r1_1/logs/legacy-visible.json")
    actual = [
        dict(registry=r[2], damage=r[3], tab=r[0], position=r[1], name=r[5])
        for r in default["creative"]
        if r[2].startswith("MFQM:")
    ]
    assert actual == legacy and len(actual) == 139
    assert [r for r in runs["client-off"]["creative"] if r[2].startswith("MFQM:")] == [
        r for r in default["creative"] if r[2].startswith("MFQM:")
    ]
    stacks = rows(OUT / "metadata-stacks.csv")
    assert len(stacks) == 174 and sum(bool(r["observed_tab"]) for r in stacks) == 139
    assert len({(r["registry"], r["damage"]) for r in stacks}) == 174
    for kind, group in [
        ("ITEM", "items"),
        ("BLOCK", "blocks"),
        ("FLUID", "fluids"),
        ("ENTITY", "entities"),
        ("TILEENTITY", "tiles"),
    ]:
        observed = {
            r["key_or_name"]
            for r in rows(OUT / "registry-objects.csv")
            if r["kind"] == kind and r["role"] == "OBSERVED" and r["method_pc"]
        }
        assert observed == {
            r[int(kind == "FLUID")]
            for r in default[group]
            if group != "items" or not r[2]
        }
    assert (
        len(runs["server-detail-default"]["spawnPools"]) == 140
        and runs["server-detail-spawn-off"]["spawnPools"] == []
    )
    assert (
        len(
            [r for r in runs["server-detail-default"]["objectFields"] if r[2] == "null"]
        )
        == 24
    )
    assert dict(runs["server-air-off"]["fields"])["QSCAir"] == "false"
    assert (
        'B:"Use custom Air HUD"=true'
        in (B / "logs/server-air-off/effective.cfg").read_text()
    )
    conflict = dict(runs["server-conflict"]["fields"])
    assert [conflict[k] for k in ("MuddyLevel", "MuddyAir", "MuddyMobsAir")] == [
        "25",
        "29",
        "29",
    ]
    print(
        "PASS 209 configuration keys, 216 reads, reverse index, 9 game logs, registry identities, eggs, outputs, 139 R1.1 client rows, spawn pools, watcher conflict and air flags"
    )


if __name__ == "__main__":
    verify()
