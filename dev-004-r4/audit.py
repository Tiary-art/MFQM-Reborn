from pathlib import Path
import hashlib, subprocess, re, sys, zipfile, csv

base = Path(__file__).resolve().parent
repo = base.parent


def git(*cmd):
    return subprocess.check_output(["git", *cmd], cwd=repo)


def sha(data):
    return hashlib.sha256(data).hexdigest()


pin = "3c587f9b66fc596ebcc7ffe1533936f232ce9bd4"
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
    rel = Path(path).relative_to("dev-004-r4")
    if str(rel) == "SHA256SUMS":
        continue
    if str(rel) == "mfqm-dev004r4-public-experimental.jar":
        candidate = repo / path
        data = git("show", ":" + path)
        assert (
            data == candidate.read_bytes()
            and sha(data)
            == "78a31f9b0c525ec5bf93ee1e8c7e6eb8a4dafa39185c7b91179415febc405314"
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
    if rel.suffix == ".png":
        # Only small public-build framebuffer captures from EyeTrial, no texture files.
        assert re.fullmatch(
            r"screens/r[34]/[01]-(shallow|deep)-(FIRST_PERSON|THIRD_PERSON_(FRONT|BACK))\.png",
            str(rel),
        )
        data = git("show", ":" + path)
        assert data[:8] == b"\x89PNG\r\n\x1a\n" and data[16:24] == bytes.fromhex(
            "0000010000000090"
        )
        assert sha(data) not in forbidden and (repo / path).read_bytes() == data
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
    assert git("show", ":dev-004-r4/SHA256SUMS").decode() == manifest
print("PASS", len(manifest.splitlines()), "files; historical archive unchanged")
