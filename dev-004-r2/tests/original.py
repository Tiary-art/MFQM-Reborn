"""Patch only ORA-F fixture in a temporary directory. Never edits game classes."""

from pathlib import Path
import sys, tempfile, runpy

repo = Path(__file__).resolve().parents[2]
old = repo / "research/ora-master-001-f"
runner = repo / "research/ora-master-001-b/lab/run.py"
with tempfile.TemporaryDirectory() as w:
    root = Path(w)
    (root / "lab").mkdir()
    source = (old / "bubble/lab/RegistryProbe.java").read_text()
    source = (
        source.replace(
            "view=(n/15)%3;",
            """view=0;
 p.getClass().getField("field_70177_z").setFloat(p,-90f);
 p.getClass().getField("field_70125_A").setFloat(p,38f);""",
        )
        .replace("k == -3 ? stone", "(k == -3 || (k==0 && i==0 && j==0)) ? stone")
        .replace("],148.1);", "],151.1);")
    )
    (root / "lab/RegistryProbe.java").write_text(source)
    code = runner.read_text().replace(
        'BASE = ROOT.parent / "ora-001"',
        'BASE = ROOT.parent / "ora-001"\nROOT=Path(' + repr(str(root)) + ")",
    )
    exec(
        compile(code, str(runner), "exec"),
        dict(__file__=str(runner), __name__="__main__"),
    )
