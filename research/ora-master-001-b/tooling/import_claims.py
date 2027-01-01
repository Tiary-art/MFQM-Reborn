"""Validate and stage supplemental findings in a separate, unreviewed evidence ledger."""

import argparse
import hashlib
import re
import sqlite3
from collections import defaultdict
from common import *

HEADER = "source release jar_sha256 owner name descriptor code_sha256 pc target dimension status topic claim evidence_file evidence_sha256 locator".split()
STATES = {
    "semantic": {"UNKNOWN", "PARTIAL", "STATIC_UNDERSTOOD", "VERIFIED"},
    "dynamic": {"NOT_RUN", "BLOCKED", "PARTIAL", "PASS", "FAIL", "NOT_APPLICABLE"},
    "decompile": {
        "NOT_ATTEMPTED",
        "FAILED",
        "PARTIAL",
        "READABLE",
        "BYTECODE_CROSSCHECKED",
    },
    "port": {
        "NOT_STARTED",
        "PARTIAL",
        "IMPLEMENTED",
        "DIFFERENTIAL_TESTED",
        "USER_DESIGN",
        "NOT_APPLICABLE",
    },
}


def pcs(method):
    lines = evidence("private/javap/" + method["owner"] + ".txt")
    offsets = set()
    for line in lines[method["javap_line"] :]:
        if not line.strip():
            break
        if m := re.match(r"^\s*(\d+):\s+[a-z][a-z_0-9]*\b", line):
            offsets.add(int(m[1]))
    return offsets


def ingest(sheet, evidence_dir, dbfile):
    baseline = database()
    with sheet.open(encoding="utf-8-sig", newline="") as f:
        reader = csv.DictReader(f)
        if reader.fieldnames != HEADER:
            raise ValueError("unexpected template columns")
        data = list(reader)
    validated = []
    for i, row in enumerate(data, 2):
        if None in row or any(not row[k] for k in HEADER if k not in ("pc", "target")):
            raise ValueError(f"row {i}: required value missing")
        mid = row["owner"] + "#" + row["name"] + row["descriptor"]
        method = baseline.execute("select * from method where id=?", (mid,)).fetchone()
        if not (
            row["jar_sha256"] == PIN
            and method
            and all(method[k] == row[k] for k in ("owner", "name", "descriptor"))
            and row["code_sha256"] == method["code_sha256"]
            and row["release"] == "MFQM-1.1.1_MC-1.7.10"
        ):
            raise ValueError(f"row {i}: original identity mismatch")
        if row["status"] not in STATES.get(row["dimension"], set()):
            raise ValueError(f"row {i}: incompatible status")
        if row["pc"] and (
            not row["pc"].isdecimal()
            or str(int(row["pc"])) != row["pc"]
            or int(row["pc"]) not in pcs(method)
        ):
            raise ValueError(f"row {i}: not an instruction start")
        if row["target"] and (
            not row["target"].isdecimal() or str(int(row["target"])) != row["target"]
        ):
            raise ValueError(f"row {i}: noncanonical target")
        if (
            row["target"]
            and not baseline.execute(
                "select 1 from branch where method_id=? and pc=? and target=?",
                (mid, row["pc"], row["target"]),
            ).fetchone()
        ):
            raise ValueError(f"row {i}: no such control-flow edge")
        rel = Path(row["evidence_file"])
        ep = (evidence_dir / rel).resolve()
        if (
            rel.is_absolute()
            or not ep.is_relative_to(evidence_dir.resolve())
            or hashlib.sha256(ep.read_bytes()).hexdigest() != row["evidence_sha256"]
        ):
            raise ValueError(f"row {i}: invalid evidence file or digest")
        scope = json.dumps(
            [mid, row["pc"], row["target"], row["dimension"], row["topic"]],
            ensure_ascii=False,
        )
        payload = json.dumps(row, sort_keys=True, ensure_ascii=False)
        validated.append(
            (
                hashlib.sha256(payload.encode()).hexdigest(),
                scope,
                row["source"],
                row["status"],
                row["claim"],
                payload,
            )
        )
    if dbfile.resolve() in (
        BASE / "ledger"
    ).resolve().parents or dbfile.resolve().is_relative_to(BASE.resolve()):
        raise ValueError("choose a separate supplemental database")
    db = sqlite3.connect(dbfile)
    with db:
        db.execute(
            "create table if not exists evidence(id text primary key,scope text,source text,status text,claim text,payload text,review text default 'UNREVIEWED')"
        )
        db.execute(
            "create view if not exists conflicts as select a.scope,a.id left_id,b.id right_id from evidence a join evidence b on a.scope=b.scope and a.id<b.id where a.claim!=b.claim or a.status!=b.status"
        )
        db.executemany(
            "insert or ignore into evidence(id,scope,source,status,claim,payload) values (?,?,?,?,?,?)",
            validated,
        )
        result = dict(
            rows=len(validated),
            inserted=db.total_changes,
            unique_claims=db.execute("select count(*) from evidence").fetchone()[0],
            possible_conflicts=db.execute("select count(*) from conflicts").fetchone()[
                0
            ],
        )
    db.close()
    return result


if __name__ == "__main__":
    ap = argparse.ArgumentParser()
    for arg in ("sheet", "evidence_dir", "db"):
        ap.add_argument(arg, type=Path)
    args = ap.parse_args()
    print(json.dumps(ingest(args.sheet, args.evidence_dir, args.db)))
