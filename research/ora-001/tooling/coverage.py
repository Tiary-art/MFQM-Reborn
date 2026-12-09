"""Recompute the ORA metrics from the public ledger. Python 3.11+, no JVM or original assets needed."""
import argparse
import gzip
import json
import sqlite3
from pathlib import Path

ROOT=Path(__file__).resolve().parents[1]
def database(path=None):
    c=sqlite3.connect(":memory:")
    c.deserialize(gzip.decompress((path or ROOT/"ledger/audit.sqlite.gz").read_bytes()))
    c.row_factory=sqlite3.Row
    return c

def calculate(c):
    def count(query):return c.execute(query).fetchone()[0]
    methods=count("SELECT count(*) FROM method")
    files=count("SELECT count(*) FROM file")
    classes=count("SELECT count(*) FROM class")
    outcomes=count("SELECT count(*) FROM branch")
    grouped=lambda column:dict(c.execute(f"SELECT {column},count(*) FROM method GROUP BY {column}"))
    decomp,sem,dyn,port=map(grouped,("decompile_status","semantic_status","dynamic_status","port_status"))
    def metric(p,n,unit):return dict(numerator=p,denominator=n,unit=unit,percent=round(p*100/n,4) if n else None)
    observed=count("SELECT count(*) FROM branch WHERE observed")
    return dict(
        file_inventory=metric(count("SELECT count(*) FROM file WHERE length(sha256)=64"),files,"non-directory ZIP entries"),
        class_inventory=metric(count("SELECT count(DISTINCT owner) FROM method"),classes,"JVM classes"),
        decompile_attempted=metric(methods-decomp.get("NOT_ATTEMPTED",0),methods,"declared methods including constructors and class initializers"),
        decompile_readable=metric(decomp.get("READABLE",0)+decomp.get("BYTECODE_CROSSCHECKED",0),methods,"methods"),
        instruction_offsets_crosschecked=metric(count("SELECT count(*) FROM method WHERE bytecode_check='JAWA_JAVAP_ALL_OPCODE_OFFSETS'"),methods,"methods"),
        source_semantics_crosschecked=metric(decomp.get("BYTECODE_CROSSCHECKED",0),methods,"methods with a crosschecked source return body"),
        semantics_static_or_verified=metric(sem.get("STATIC_UNDERSTOOD",0)+sem.get("VERIFIED",0),methods,"methods"),
        semantics_verified=metric(sem.get("VERIFIED",0),methods,"methods"),
        dynamic_attributed=metric(dyn.get("PASS",0)+dyn.get("PARTIAL",0)+dyn.get("FAIL",0),methods,"methods with directly attributed observations"),
        dynamic_pass=metric(dyn.get("PASS",0),methods,"methods"),
        branch_outcomes_observed=metric(observed,outcomes,"normal explicit jump outcomes including goto, switch labels and fallthrough; unreachable not subtracted"),
        choice_outcomes_observed=metric(count("SELECT count(*) FROM branch WHERE observed AND opcode NOT LIKE 'goto%'"),count("SELECT count(*) FROM branch WHERE opcode NOT LIKE 'goto%'"),"conditional and switch outcomes only"),
        exception_table_entries_observed=metric(0,count("SELECT count(*) FROM handler"),"declared handler ranges; no exception probe"),
        encyclopedia_evidence_accepted=metric(count("SELECT count(DISTINCT method_id) FROM article_link WHERE edition_status='ENCYCLOPEDIA_VERIFIED'"),methods,"original methods linked to verified passages in supplied encyclopedia"),
        port_implemented_or_differential=metric(port.get("IMPLEMENTED",0)+port.get("DIFFERENTIAL_TESTED",0),methods,"original methods with method-level port evidence accepted here"),
        differential_tested=metric(port.get("DIFFERENTIAL_TESTED",0),methods,"original methods"),
        statuses=dict(decompilation=decomp,semantics=sem,dynamic=dyn,port=port))

if __name__=="__main__":
    p=argparse.ArgumentParser();p.add_argument("--check",action="store_true");a=p.parse_args()
    path=ROOT/"ledger/coverage.json"
    data=calculate(database())
    if a.check:
        assert data==json.loads(path.read_text(encoding="utf-8"))
        print("Coverage matches the public database.")
    else:path.write_text(json.dumps(data,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")
