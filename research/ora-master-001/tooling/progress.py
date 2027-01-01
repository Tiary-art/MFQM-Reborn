"""Apply a checked research delta to a copy of the frozen ledger. Never writes the ORA-001 database."""

import argparse
import csv
import gzip
import hashlib
import json
from pathlib import Path
import sqlite3
import sys
from zipfile import ZipFile

from results import ROOT, calculate as run_results, check

BASE = ROOT.parent / "ora-001"
sys.path.insert(0, str(BASE / "tooling"))
from coverage import database, calculate

LEDGER = ROOT / "ledger"


def read(path):
    with path.open(encoding="utf-8", newline="") as stream:
        return list(
            csv.DictReader(stream, delimiter="\t" if path.suffix == ".tsv" else ",")
        )


def csvtext(header, rows):
    import io

    s = io.StringIO(newline="")
    w = csv.writer(s, lineterminator="\n")
    w.writerow(header)
    w.writerows(rows)
    return s.getvalue()


def jsontext(doc):
    return json.dumps(doc, ensure_ascii=False, indent=2) + "\n"


def publish(path, text, write):
    if write:
        path.write_bytes(text.encode())
    else:
        check(path.read_bytes() == text.encode(), str(path))


def add_table(db, name, records):
    cols = list(records[0])
    check(all(c.replace("_", "").isalnum() for c in cols), "column names")
    db.execute(
        f"CREATE TABLE a_{name} (" + ",".join('"' + c + '" TEXT' for c in cols) + ")"
    )
    db.executemany(
        f"INSERT INTO a_{name} VALUES (" + ",".join("?" for _ in cols) + ")",
        ([r[k] for k in cols] for r in records),
    )


def main(args):
    db = database()
    old = calculate(db)
    check(
        old == json.loads((BASE / "ledger/coverage.json").read_bytes()),
        "baseline coverage",
    )
    reviews = read(LEDGER / "reviews.tsv")
    sources = {r["evidence_id"] for r in read(LEDGER / "evidence.tsv")}
    ids = {}
    delta = []
    rules = []
    refs = []
    with ZipFile(BASE / "ledger/source-and-disassembly.zip") as z:
        for r in reviews:
            owner = "MoreFunQuicksandMod/main/" + r["owner_suffix"]
            methods = db.execute(
                "SELECT * FROM method_research WHERE owner=? AND name=?",
                (owner, r["name"]),
            ).fetchall()
            check(len(methods) == 1, r["id"])
            m = methods[0]
            ids[r["id"]] = m["id"]
            check(set(r["primary_evidence"].split(";")) <= sources, r["id"])
            check(
                m["semantic_status"] == "UNKNOWN" and m["dynamic_status"] == "NOT_RUN",
                m["id"],
            )
            delta.append(
                [
                    r["id"],
                    "BC-" + r["id"],
                    m["id"],
                    m["r0_id"],
                    m["code_sha256"],
                    m["path_javap"],
                    m["javap_line"],
                    m["path_cfr"],
                    m["cfr_line"],
                    m["semantic_status"],
                    r["semantic_status"],
                    m["dynamic_status"],
                    r["dynamic_status"],
                    m["port_status"],
                    m["modern_paths"],
                ]
            )
            code = z.read(m["path_javap"]).decode().splitlines()[m["javap_line"] :]
            import re

            lines = []
            for l in code:
                if re.match(r"^  \S", l):
                    break
                lines.append(l)
            pcs = {
                int(n)
                for n in re.findall(r"^\s*(\d+):\s+[a-z]", "\n".join(lines), re.M)
            }
            if r["pc_scope"] != "see calls and branches":
                check(
                    all(
                        int(pc) in pcs
                        for scope in r["pc_scope"].split(";")
                        for pc in scope.split("-")
                    ),
                    r["id"] + " offset",
                )
            db.execute(
                """UPDATE method SET semantic_status=?,dynamic_status=?,explanation_zh=?,dynamic_reason=?,unresolved=? WHERE id=?""",
                (
                    r["semantic_status"],
                    r["dynamic_status"],
                    r["meaning"],
                    r["primary_evidence"],
                    r["open"],
                    m["id"],
                ),
            )
            if r["id"] in ("A01", "A02", "A03", "A04"):
                for ref in db.execute(
                    "SELECT pc,opcode,target_owner,target_name,descriptor,mcp_alias FROM reference WHERE caller=? ORDER BY pc",
                    (m["id"],),
                ):
                    refs.append((m["id"], *tuple(ref)))
    check(len(ids) == len(reviews), "repeated review id")
    claims = read(LEDGER / "claims.tsv")
    passages = {r["passage_key"] for r in read(LEDGER / "wiki-passages.csv")}
    for c in claims:
        check(
            c["wiki_passage"] in passages
            and set(c["reviews"].split(";")) <= ids.keys(),
            c["claim"],
        )
        for key in c["reviews"].split(";"):
            db.execute(
                "INSERT INTO article_link VALUES(?,?,?,?,?)",
                (
                    ids[key],
                    c["wiki_passage"],
                    None,
                    c["claim"] + " " + c["verdict"],
                    "WIKI_REFERENCE_STAGE_A",
                ),
            )
    branch_rules = read(LEDGER / "branch-rules.tsv")
    for key in ("A01", "A02", "A03"):
        branch_rows = db.execute(
            "SELECT pc,outcome,target FROM branch WHERE method_id=? ORDER BY pc,outcome",
            (ids[key],),
        ).fetchall()
        labels = {
            int(r["pc"]): r["taken_or_jump_meaning"]
            for r in branch_rules
            if r["review"] == key
        }
        check(set(labels) == {r["pc"] for r in branch_rows}, key + " branch scope")
        rules.extend(
            (
                ids[key],
                r["pc"],
                r["outcome"],
                r["target"],
                (
                    labels[r["pc"]]
                    if r["outcome"] != "fallthrough"
                    else "条件未取；继续执行目标PC"
                ),
            )
            for r in branch_rows
        )
    transcript = (ROOT / "logs/server-jdi/offsets.log").read_text()
    check("TRACE_COMPLETE" in transcript, "JDI")
    import re

    trace_edges = set()
    for key in ("A01", "A02", "A03"):
        full = ids[key].split("#", 1)[1]
        record = db.execute(
            "SELECT code_sha256 FROM method WHERE id=?", (ids[key],)
        ).fetchone()
        check("METHOD " + full + " disk=" + record[0] in transcript, full)
        pcs = list(
            map(
                int,
                re.search(r"^PCS " + re.escape(full) + r" (.+)$", transcript, re.M)[
                    1
                ].split(),
            )
        )
        for pc, target in set(zip(pcs, pcs[1:])):
            candidates = db.execute(
                "SELECT outcome FROM branch WHERE method_id=? AND pc=? AND target=?",
                (ids[key], pc, target),
            ).fetchall()
            if len(candidates) == 1:
                trace_edges.add((ids[key], pc, candidates[0][0], target))
    edge_rows = read(ROOT / "logs/server-jdi/edges.csv")
    check(
        trace_edges
        == {
            (r["method_id"], int(r["pc"]), r["outcome"], int(r["target"]))
            for r in edge_rows
        },
        "edge evidence",
    )
    for method, pc, outcome, target in trace_edges:
        db.execute(
            "UPDATE branch SET observed=1,proof=? WHERE method_id=? AND pc=? AND outcome=? AND target=?",
            (
                "../ora-master-001/logs/server-jdi/offsets.log",
                method,
                pc,
                outcome,
                target,
            ),
        )
    after = calculate(db)
    for k in old:
        if k != "statuses":
            check(old[k]["denominator"] == after[k]["denominator"], k)
    changes = {
        k: {
            "before": v["numerator"],
            "after": after[k]["numerator"],
            "delta": after[k]["numerator"] - v["numerator"],
            "denominator": v["denominator"],
        }
        for k, v in old.items()
        if k != "statuses"
    }
    runtime = run_results()
    check(
        runtime == json.loads((LEDGER / "runtime.json").read_bytes()), "runtime cases"
    )

    def output(name, header, rows):
        publish(LEDGER / name, csvtext(header, rows), args.write)

    output(
        "methods-delta.csv",
        "review evidence_id method_id r0_id code_sha256 javap_path descriptor_line cfr_path cfr_line prior_semantic new_semantic prior_dynamic new_dynamic inherited_port inherited_modern_paths".split(),
        delta,
    )
    output("control-flow.csv", "method_id pc outcome target meaning".split(), rules)
    output(
        "srg-sites.csv",
        "method_id pc opcode target_owner srg_or_original descriptor stable12_or_original".split(),
        refs,
    )
    publish(
        LEDGER / "coverage.json",
        jsontext(
            {
                "baseline": "67b70eff18ec88f0f3e4aa9797d629b773d7df9d",
                "metrics": changes,
                "before_statuses": old["statuses"],
                "after_statuses": after["statuses"],
            }
        ),
        args.write,
    )
    delta_db = sqlite3.connect(":memory:")
    for p in [*sorted(LEDGER.glob("*.tsv")), *sorted(LEDGER.glob("*.csv"))]:
        rows = read(p)
        name = p.stem.replace("-", "_")
        add_table(db, name, rows)
        add_table(delta_db, name, rows)
    for con in (db, delta_db):
        con.execute("CREATE UNIQUE INDEX a_method_key ON a_methods_delta(method_id)")
        con.execute("CREATE UNIQUE INDEX a_review_id ON a_reviews(id)")
        con.execute("CREATE UNIQUE INDEX a_page_key ON a_wiki_pages(page_key)")
        con.execute("CREATE UNIQUE INDEX a_passage_key ON a_wiki_passages(passage_key)")
        con.execute("CREATE UNIQUE INDEX a_field_key ON a_wiki_fields(field_key)")
    delta_db.commit()
    snapshot = LEDGER / "stage-a.sqlite.gz"
    if args.write:
        snapshot.write_bytes(gzip.compress(delta_db.serialize(), mtime=0))
    else:
        published = database(snapshot)
        check(
            list(delta_db.iterdump()) == list(published.iterdump()),
            "SQLite delta differs from CSV/TSV records",
        )
        published.close()
    delta_db.close()
    db.commit()
    check(
        db.execute("PRAGMA integrity_check").fetchone()[0] == "ok"
        and not db.execute("PRAGMA foreign_key_check").fetchall(),
        "combined integrity",
    )
    if args.sqlite:
        with args.sqlite.open("xb") as f:
            f.write(db.serialize())
    print(
        f"PASS baseline and SQLite integrity. {len(ids)} reviewed methods, {len(rules)} directed explanations, {len(trace_edges)} new observed edges, {len(claims)} linked literature claims."
    )
    print(
        "PASS 8 dedicated runs (4 pilot, 3 Mud layout protocols, 1 Jungle geometry matrix) and 1 client run. Raw log comparisons and release metrics match."
    )


if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("--write", action="store_true")
    p.add_argument(
        "--sqlite",
        type=Path,
        help="New path for the combined queryable SQLite database",
    )
    main(p.parse_args())
