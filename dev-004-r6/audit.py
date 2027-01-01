from pathlib import Path
import hashlib, subprocess, re, sys, zipfile, csv

base = Path(__file__).resolve().parent
repo = base.parent


def git(*cmd):
    return subprocess.check_output(["git", *cmd], cwd=repo)


def sha(data):
    return hashlib.sha256(data).hexdigest()


pin = "bbb071fdba14f86a821293738726175e6cfe27a0"
archive = repo / "research/ora-001/ledger/source-and-disassembly.zip"
assert (
    sha(archive.read_bytes())
    == "4627ff33534e895169837fe0ffed037a65d0eb488e0b6a364c52ac0ef8116a15"
)
with zipfile.ZipFile(archive) as z:
    forbidden = {sha(z.read(p)) for p in z.namelist()}
forbidden.update(
    r["sha256"] for r in csv.DictReader((archive.parent / "files.csv").open())
)
manifest = ""
for path in sorted(git("diff", "--name-only", "--cached", pin).decode().splitlines()):
    rel = Path(path).relative_to("dev-004-r6")
    if str(rel) == "SHA256SUMS":
        continue
    if str(rel) == "mfqm-dev004r6-public-experimental.jar":
        candidate = repo / path
        data = git("show", ":" + path)
        assert (
            data == candidate.read_bytes()
            and sha(data)
            == "601c4ef7c563aaa3be2daa8bcd3847c4ed72292511ac03cdc857957301d63112"
        )
        with zipfile.ZipFile(candidate) as z:
            assert z.testzip() is None
            for k in z.namelist():
                assert not k.endswith(
                    (".jar", ".png", ".ogg", ".java", ".zip")
                ) and not k.startswith(("trial/", "dev003/", "MoreFunQuicksandMod/"))
                if not k.endswith("/") and z.getinfo(k).file_size:
                    assert sha(z.read(k)) not in forbidden, k
        manifest += sha(data) + "  " + str(rel) + "\n"
        continue
    assert rel.suffix in (
        ".java",
        ".cmd",
        ".gradle",
        ".md",
        ".js",
        ".py",
        ".csv",
        ".log",
        ".sh",
        ".json",
        ".html",
    )
    data = git("show", ":" + path)
    assert sha(data) not in forbidden and (repo / path).read_bytes() == data
    assert not re.search(
        r"(?m)^package MoreFunQuicksandMod|github[_]pat_|ghp_[a-zA-Z0-9]{30,}|BEGIN[ ]PRIVATE KEY|\x00",
        data.decode(),
    )
    manifest += sha(data) + "  " + str(rel) + "\n"
assert manifest
out = base / "SHA256SUMS"
if "--write" in sys.argv:
    out.write_text(manifest)
else:
    assert git("show", ":dev-004-r6/SHA256SUMS").decode() == manifest
print("PASS", len(manifest.splitlines()), "files; historical archive unchanged")
