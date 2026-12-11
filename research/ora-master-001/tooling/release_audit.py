"""Check Stage A Git blobs against a pinned original and private inputs, without extracting them."""
import argparse
from hashlib import sha256
from io import BytesIO
from pathlib import Path
import re
import subprocess
from zipfile import ZipFile, is_zipfile

ROOT = Path(__file__).resolve().parents[3]
BASE = "67b70eff18ec88f0f3e4aa9797d629b773d7df9d"
SCOPE = "research/ora-master-001/"
ORIGINAL_SHA = "2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b"
STARTER_SHA = "7ad76fe5af3a613af5c6445c5331a6a554463e4ea6dfbf8b277391f3fcdef750"
SAFE_TEXT = {".md", ".tsv", ".csv", ".json", ".log", ".driver", ".patch", ".py", ".java"}
MAGIC = (b"PK\x03\x04", b"\xca\xfe\xba\xbe", b"\x89PNG\r\n", b"OggS")
CFR = "research/ora-001/ledger/source-and-disassembly.zip"


def git(*args):
    return subprocess.check_output(["git", "-C", ROOT, *args])


def require(condition, message):
    if not condition:
        raise ValueError(message)


def fingerprints(data, known):
    known.add(sha256(data).digest())
    if is_zipfile(BytesIO(data)):
        with ZipFile(BytesIO(data)) as archive:
            for entry in archive.infolist():
                if not entry.is_dir() and entry.file_size:
                    fingerprints(archive.read(entry), known)


def main(tree, original, starter):
    protected = set()
    for path, expected in ((original, ORIGINAL_SHA), (starter, STARTER_SHA)):
        data = path.read_bytes()
        require(sha256(data).hexdigest() == expected, "Private source hash differs")
        fingerprints(data, protected)
    # Also catch verbatim copies of the inherited decompiler outputs under new names.
    fingerprints(git("show", BASE + ":" + CFR), protected)
    changes = git("diff", "--name-only", "--no-renames", "-z", BASE, tree)
    paths = [p.decode() for p in changes.split(b"\0") if p]
    require(paths and all(p.startswith(SCOPE) for p in paths), "Unexpected change outside Stage A")
    payload_hashes = {}
    for p in paths:
        name = Path(p)
        require("private" not in name.parts and name.name != "runtime-private.log", p)
        blob = git("show", tree + ":" + p)
        digest = sha256(blob)
        require(digest.digest() not in protected and not blob.startswith(MAGIC), p)
        if p != SCOPE + "SHA256SUMS":
            payload_hashes[p[len(SCOPE):]] = digest.hexdigest()
        if p == SCOPE + "ledger/stage-a.sqlite.gz":
            # progress.py separately compares its entire logical dump with the public tables.
            continue
        require(name.suffix in SAFE_TEXT or name.name in {".gitignore", ".gitattributes", "SHA256SUMS"}, p)
        text = blob.decode("utf-8")
        require(not re.search(r"^BYTES (?:CanBe|Spawn|Handle)MudTentacles", text, re.M), p)
        require(not re.search(r"^package MoreFunQuicksandMod\.", text, re.M), p)
        require(not re.search(r"gh[pousr]_[A-Za-z0-9]{20,}|-----BEGIN (?:OPENSSH |RSA |EC )?PRIVATE KEY-----", text), p)
    manifest = git("show", tree + ":" + SCOPE + "SHA256SUMS").decode()
    pairs = [line.split("  ", 1) for line in manifest.splitlines()]
    require(len(pairs) == len(payload_hashes) and {p: h for h, p in pairs} == payload_hashes, "Incomplete or stale manifest")
    print(f"PASS {len(paths)} Stage A Git files, {len(pairs)} SHA-256 entries. No private-input or inherited evidence file copied verbatim. No gameplay path in diff.")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--tree", default="HEAD", help="Git commit or staged tree object")
    parser.add_argument("--jar", type=Path, required=True)
    parser.add_argument("--starter", type=Path, required=True)
    args = parser.parse_args()
    main(args.tree, args.jar, args.starter)
