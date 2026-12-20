"""Audit staged files against the DEV-005-R1 merge. Never unpack private source to the work tree."""

import hashlib, subprocess, sys, gzip, re, zipfile, csv, io
from pathlib import Path

root = Path(__file__).resolve().parent.parent


def git(*args):
    return subprocess.check_output(["git", *args], cwd=root)


def digest(b):
    return hashlib.sha256(b).hexdigest()


ledger = root / "research/ora-001/ledger"
archive = ledger / "source-and-disassembly.zip"
assert (
    digest(archive.read_bytes())
    == "4627ff33534e895169837fe0ffed037a65d0eb488e0b6a364c52ac0ef8116a15"
)
with zipfile.ZipFile(archive) as z:
    private = {digest(z.read(n)) for n in z.namelist()}
private.update(r["sha256"] for r in csv.DictReader((ledger / "files.csv").open()))
manifest = ""
for f in sorted(
    git("diff", "--cached", "--name-only", "d4d4b1a0bee34406eea12a64ccfbc04f18db2e40")
    .decode()
    .splitlines()
):
    p = Path(f).relative_to("dev-006")
    if str(p) == "SHA256SUMS":
        continue
    b = git("show", ":" + f)
    assert b == (root / f).read_bytes() and digest(b) not in private
    if str(p) == "mfqm-dev006-public.jar":
        with zipfile.ZipFile(io.BytesIO(b)) as z:
            assert z.testzip() is None and "dev004/Transition.class" in z.namelist()
            for n in z.namelist():
                assert not n.endswith(
                    (".png", ".ogg", ".jar", ".zip", ".java")
                ) and not n.startswith(
                    ("MoreFunQuicksandMod/", "trial/", "field/", "r2afixture/")
                )
                if z.getinfo(n).file_size:
                    assert digest(z.read(n)) not in private
    else:
        assert p.suffix in {
            ".md",
            ".gradle",
            ".java",
            ".py",
            ".log",
            ".gz",
            ".csv",
            ".cmd",
            ".js",
            ".json",
        }
        data = gzip.decompress(b) if p.suffix == ".gz" else b
        assert not re.search(
            r"(?im)^package MoreFunQuicksandMod|ghp_[a-z0-9]{30,}|github_pa[t]_|BEGIN[ ]PRIVATE KEY|--access[T]oken|\x00",
            data.decode(),
        ), p
    manifest += digest(b) + "  " + str(p) + "\n"
assert manifest
if "--write" in sys.argv:
    (root / "dev-006/SHA256SUMS").write_text(manifest)
else:
    assert manifest == git("show", ":dev-006/SHA256SUMS").decode()
print("PASS", len(manifest.splitlines()), "public files, source archive unchanged")
