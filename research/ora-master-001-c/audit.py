"""Review only the staged Stage C delta. Read the inherited archive in place."""

from collections import Counter
import hashlib
import re
import subprocess
import sys
from pathlib import Path

sys.path.insert(
    0, str(Path(__file__).resolve().parent.parent / "ora-master-001-b/tooling")
)
from common import *

B = Path(__file__).resolve().parent

BASE_COMMIT = "ce829111a651e0cceffedaa815831fbd52859d36"


def git(*args):
    return subprocess.check_output(["git", *args], cwd=REPO)


def review():
    archive = BASE / "ledger/source-and-disassembly.zip"
    assert (
        hashlib.sha256(archive.read_bytes()).hexdigest()
        == "4627ff33534e895169837fe0ffed037a65d0eb488e0b6a364c52ac0ef8116a15"
    )
    prohibited = {PIN} | {r["sha256"] for r in rows(BASE / "ledger/files.csv")}
    with zipfile.ZipFile(archive) as z:
        assert len(z.infolist()) == 490 and z.testzip() is None
        print("Inherited archive:", Counter(Path(p).suffix for p in z.namelist()))
        prohibited.update(hashlib.sha256(z.read(p)).hexdigest() for p in z.namelist())
    delta = git("diff", "--cached", "--name-only", BASE_COMMIT).decode().splitlines()
    assert delta
    manifest = []
    for path in sorted(delta):
        rel = Path(path).relative_to(B.relative_to(REPO))
        assert "private" not in rel.parts and "__pycache__" not in rel.parts
        assert rel.suffix in {".md", ".csv", ".py", ".json", ".cfg", ".log"} or str(
            rel
        ) in (
            ".gitignore",
            ".gitattributes",
            "SHA256SUMS",
            "lab/RegistryProbe.java",
            "client/lab/RegistryProbe.java",
            "logs/pilot/replay.patch",
            "logs/tools/replay.patch",
        )
        data = git("show", ":" + path)
        assert (B / rel).read_bytes() == data and not (B / rel).is_symlink(), rel
        digest = hashlib.sha256(data).hexdigest()
        assert digest not in prohibited, rel
        content = data.decode("utf-8")
        assert "\x00" not in content and not re.search(
            r"(?m)^package MoreFunQuicksandMod|gh[pousr]_[a-zA-Z0-9]{30,}|github_pat_[A-Za-z0-9_]{40,}|-----BEGIN [A-Z ]*PRIVATE KEY-----",
            content,
        ), rel
        if str(rel) != "SHA256SUMS":
            manifest.append(f"{digest}  {rel.as_posix()}\n")
    expected = "".join(manifest)
    checksum = B / "SHA256SUMS"
    if "--write" in sys.argv:
        checksum.write_bytes(expected.encode())
    else:
        assert str(checksum.relative_to(REPO)) in delta
        assert expected == checksum.read_text()
    print(
        "PASS",
        len(manifest),
        "Stage C text files plus checksum manifest. Historical archive unmodified.",
    )


if __name__ == "__main__":
    review()
