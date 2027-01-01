"""Verify ORA-001 using only the public research directory and the Python standard library."""
import argparse
import csv
import gzip
import hashlib
import itertools
import json
import re
import sys
import zipfile
from pathlib import Path

from coverage import ROOT, calculate, database

sys.path.insert(0, str(ROOT / "lab"))
from compare import compare

LEDGER = ROOT / "ledger"
LOGS = ROOT / "logs"


def require(condition, message):
    if not condition:
        raise ValueError(message)


def rows(path):
    with path.open(newline="", encoding="utf-8") as stream:
        return list(csv.DictReader(stream))


def load(path):
    return json.loads(path.read_text(encoding="utf-8"))


def verify_database(db):
    require(db.execute("PRAGMA integrity_check").fetchone()[0] == "ok", "SQLite integrity")
    require(not db.execute("PRAGMA foreign_key_check").fetchall(), "Broken SQLite references")
    require(calculate(db) == load(LEDGER / "coverage.json"), "Stale coverage totals")
    for table, key, export, column, expected in [
        ("file", "path", "files.csv", "path", 463),
        ("class", "owner", "classes.csv", "owner", 161),
        ("method", "id", "methods.csv", "method", 1955),
    ]:
        exported = [r[column] for r in rows(LEDGER / export)]
        identifiers = {r[0] for r in db.execute(f"SELECT {key} FROM {table}")}
        require(len(exported) == len(identifiers) == expected and set(exported) == identifiers, export)
    missing = db.execute("""
        SELECT id FROM method m WHERE id != owner || '#' || name || descriptor
        OR NOT EXISTS (SELECT 1 FROM membership WHERE method_id=m.id)
        OR NOT EXISTS (SELECT 1 FROM article_link WHERE method_id=m.id)
    """).fetchall()
    require(not missing, "Missing method key, classification or article association")
    history = load(LEDGER / "historical-comparison.json")
    require(not any(history["historical_delta"].values()), "Historical count discrepancy")
    for k in ("calls", "branches"):
        require(history[k+"_site_difference"] == {"old_only": [], "new_only": []}, k)
    print("PASS SQLite integrity, references, complete file/class/method indexes and coverage")


def verify_text(db):
    with zipfile.ZipFile(LEDGER / "source-and-disassembly.zip") as archive:
        names = archive.namelist()
        require(len(names) == len(set(names)) and archive.testzip() is None, "Damaged evidence archive")
        require(all(Path(n).suffix in {".java", ".txt", ".map"} for n in names), "Unexpected payload")
        for c in db.execute("SELECT owner,path_javap,path_cfr FROM class"):
            lines = archive.read(c["path_javap"]).decode("utf-8").splitlines()
            require(c["path_cfr"] in names and c["path_cfr"][:-5]+".map" in names, c["owner"])
            for m in db.execute("SELECT descriptor,javap_line FROM method WHERE owner=?", (c["owner"],)):
                require(lines[m["javap_line"]-1].strip() == "descriptor: "+m["descriptor"], c["owner"])
        for (source,) in db.execute("SELECT DISTINCT path FROM source_check"):
            require(source in names, source)
    excerpts = gzip.decompress((LEDGER / "worldgen-five.javap.txt.gz").read_bytes()).decode("utf-8")
    sections = re.split(r"^(MoreFunQuicksandMod/[^\n]+)$", excerpts, flags=re.M)
    require(len(sections) == 11, "Missing world generation excerpts")
    for method, body in zip(sections[1::2], sections[2::2]):
        count = len(re.findall(r"^\s*\d+:\s+[a-z][a-z0-9_]*\b", body, re.M))
        record = db.execute("SELECT instructions FROM method WHERE id=?", (method,)).fetchone()
        require(count > 0 and record and record[0] == count, method)
    print("PASS archived evidence paths and descriptor lines for 1,955 methods; five complete bytecode excerpts")


def verify_runs(db):
    materials = {"Mud", "SoftQuicksand", "Bog", "Morass", "Moor"}
    schedule = set(itertools.product(materials, range(1, 65)))
    for run in ("server-1", "server-2", "server-jdi", "client-2", "client-3", "client-from-server", "client-input"):
        path = LOGS / run
        log = (path / "game.log").read_text(encoding="utf-8", errors="replace")
        require("ORA_COMPLETE" in log and "ORA_WORLD\t42\t" in log, run)
        for filename, tag, expected in [("ticks.csv", "ROW", 320), ("shapes.csv", "BOX", 10)]:
            raw = [line.split("\t") for line in re.findall(r"ORA_"+tag+r"\t([^\r\n]+)", log)]
            csv_rows = rows(path / filename)
            require(len(raw) == expected and raw == [list(r.values()) for r in csv_rows], run+"/"+filename)
            if tag == "ROW":
                require({(r["material"], int(r["tick"])) for r in csv_rows} == schedule, run)
    require("TimeoutExpired" in (LOGS / "client-1.driver").read_text(), "Missing failed run")
    for report in ("repeat-client", "repeat-server", "jdi-control"):
        result = load(LOGS / (report+".json"))
        require(compare(LOGS/result["left"], LOGS/result["right"]) == result, report)
    recorded = db.execute("SELECT method_id,pc,target,proof FROM branch WHERE observed").fetchall()
    require(len(recorded) == 7, "Observed edge count")
    for row in recorded:
        trace = (ROOT / row["proof"]).read_text()
        pcs = list(map(int, re.findall(r"^PC (\d+)$", trace, re.M)))
        require((row["pc"], row["target"]) in zip(pcs, pcs[1:]), row["method_id"])
    print("PASS 7 real runs, 2,240 tick records, 70 shape queries, 3 repeated-run comparisons and 7 JDI edges")
    print("PASS initial client timeout retained separately")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--release", action="store_true", help="Also verify the published byte-for-byte checksums")
    options = parser.parse_args()
    db = database()
    verify_database(db)
    verify_text(db)
    verify_runs(db)
    manifest = ROOT / "SHA256SUMS"
    if options.release:
        for line in manifest.read_text(encoding="utf-8").splitlines():
            digest, path = line.split("  ", 1)
            require(hashlib.sha256((ROOT/path).read_bytes()).hexdigest() == digest, path)
        print("PASS published SHA-256 manifest")
