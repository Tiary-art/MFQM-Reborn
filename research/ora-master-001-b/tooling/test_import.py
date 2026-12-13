"""Synthetic fixtures exercise validation only. No external findings are bundled."""

import hashlib
import tempfile
from import_claims import *


def run_test():
    c = database()
    m = c.execute(
        "select m.*,b.pc,b.target from method m join branch b on m.id=b.method_id where b.pc>1 limit 1"
    ).fetchone()
    with tempfile.TemporaryDirectory() as tmp:
        root = Path(tmp)
        sheet = root / "input.csv"
        external = root / "external.sqlite"
        sample = root / "note.txt"
        sample.write_bytes(b"synthetic validator fixture")
        row = dict(
            zip(
                HEADER,
                [
                    "fixture",
                    "MFQM-1.1.1_MC-1.7.10",
                    PIN,
                    m["owner"],
                    m["name"],
                    m["descriptor"],
                    m["code_sha256"],
                    str(m["pc"]),
                    str(m["target"]),
                    "semantic",
                    "PARTIAL",
                    "synthetic topic",
                    "fixture one",
                    sample.name,
                    hashlib.sha256(sample.read_bytes()).hexdigest(),
                    "fixture line 1",
                ],
            )
        )

        def write(*items):
            with sheet.open("w", newline="") as f:
                w = csv.DictWriter(f, HEADER)
                w.writeheader()
                w.writerows(items)

        write(row)
        assert ingest(sheet, root, external)["inserted"] == 1
        assert ingest(sheet, root, external)["inserted"] == 0
        write(dict(row, claim="fixture two"))
        assert ingest(sheet, root, external)["possible_conflicts"] == 1
        for bad in [
            dict(descriptor="()X"),
            dict(pc="999999"),
            dict(target="-1"),
            dict(jar_sha256="0" * 64),
            dict(code_sha256="0" * 64),
            dict(status="PASS"),
            dict(evidence_sha256="0" * 64),
            dict(evidence_file="../note.txt"),
        ]:
            write(dict(row, source="should roll back"), dict(row, **bad))
            try:
                ingest(sheet, root, external)
            except (ValueError, OSError):
                pass
            else:
                raise AssertionError(bad)
        write()
        assert ingest(sheet, root, external)["unique_claims"] == 2
    print(
        "PASS synthetic identity, instruction, edge, status, digest, containment, dedup, conflict retention and batch rejection"
    )


if __name__ == "__main__":
    run_test()
