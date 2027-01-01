import json, csv
from pathlib import Path
from collections import Counter

base = Path(__file__).resolve().parents[1]
catalog = json.loads(
    (
        base.parent
        / "forge-1.20.1/src/main/resources/data/mfqm/legacy_block_catalog.json"
    ).read_text()
)
fluids = {
    r["modern"] for r in csv.DictReader((base.parent / "dev-004-r1/fluids.csv").open())
}
tested = {"quicksand", "soft_quicksand", "mud", "bog", "morass"}
assert (
    len(fluids) == 13 and {r["id"] for r in catalog if r["kind"] == "VISCOUS"} == fluids
)
with (base / "scope.csv").open("w") as f:
    writer = csv.writer(f, lineterminator="\n")
    writer.writerow("id legacy kind entry gate".split())
    for r in catalog:
        i, k = r["id"], r["kind"]
        entry = {
            "quicksand": "CoreSinkingBlock",
            "soft_quicksand": "CoreSinkingBlock",
            "mud": "MudBlock",
            "moor": "MoorBlocks.Moor",
            "morass": "MoorBlocks.Morass",
            "mire": "MoorBlocks.Mire",
            "soft_snow": "SoftSnowBlock",
        }.get(
            i,
            {
                "SINKING": "LegacyBlocks.MaterialBlock",
                "VISCOUS": "LegacyFluids.MaterialLiquid",
            }.get(k, "outside"),
        )
        writer.writerow(
            [i, r["legacy_id"], k, entry, "opt_in" if i in tested else "excluded"]
        )
print(len(catalog), Counter(r["kind"] for r in catalog), len(fluids), "fluids")
