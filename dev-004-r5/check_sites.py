"""Verify each horizontal field store against frozen javap and the ORA-D guard index."""

from pathlib import Path
import csv, zipfile, re

base = Path(__file__).parent
research = base.parent / "research"
rows = list(csv.DictReader((base / "materials.csv").open()))
assert len(rows) == len({r["registry"] for r in rows}) == 49
assert [r["registry"] for r in rows if r["factor"] != "1"] == ["MFQM:Quicksand"]
guards = list(csv.DictReader((research / "ora-master-001-d/ledger/guards.csv").open()))
with zipfile.ZipFile(research / "ora-001/ledger/source-and-disassembly.zip") as archive:
    for r in rows:
        if r["registry"] not in ("MFQM:Quicksand", "MFQM:DryQuicksand", "MFQM:Bog"):
            continue
        owner, method = r["method"].split("#")
        text = archive.read("private/javap/" + owner + ".txt").decode()
        body = text.split(" " + method.split("(")[0] + "(", 1)[1]
        body = re.split(r"\n  \S", body, 1)[0]
        sites = set(
            re.findall(
                r"(?m)^\s*(\d+): putfield .*Entity\.(field_70159_w|field_70179_y):D",
                body,
            )
        )
        expected = {
            (g["pc"], g["target"])
            for g in guards
            if g["method"] == r["method"]
            and g["target"] in ("field_70159_w", "field_70179_y")
        }
        assert sites == expected and sites, (owner, sites, expected)
        print(r["registry"], sorted(sites, key=lambda x: int(x[0])))
