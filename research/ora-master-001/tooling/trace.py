"""Relate live JDI PCs to disk Code bytes without publishing raw executable method bodies."""

import argparse
import base64
from collections import defaultdict
import csv
from hashlib import sha256
import io
from pathlib import Path
import re
import sys
from zipfile import ZipFile

from jawa.cf import ClassFile

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT.parent / "ora-001/tooling"))
from coverage import database


def analyze(jar, run):
    original = jar.read_bytes()
    if (
        sha256(original).hexdigest()
        != "2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b"
    ):
        raise ValueError("Wrong original JAR")
    text = (run / "runtime-private.log").read_text()
    if "TRACE_COMPLETE" not in text:
        raise ValueError("Incomplete JDI trace")
    pc_sets = defaultdict(list)
    runtime = {}
    for l in text.splitlines():
        if l.startswith("BYTES "):
            _, key, raw = l.split()
            runtime[key] = base64.b64decode(raw, validate=True)
        if l.startswith("PC "):
            _, name, pc = l.split()
            pc_sets[name].append(int(pc))
    if len(pc_sets) != 3 or len(runtime) != 3:
        raise ValueError("Incomplete method set")
    owner = "MoreFunQuicksandMod/main/MFQM"
    with ZipFile(io.BytesIO(original)) as z:
        cf = ClassFile(io.BytesIO(z.read(owner + ".class")))
    db = database()
    edges = []
    proof = []
    for m in cf.methods:
        name = m.name.value
        key = name + m.descriptor.value
        if key not in runtime:
            continue
        disk = m.code._code
        live = runtime[key]
        a, b = bytearray(disk), bytearray(live)
        assert len(a) == len(b)
        ops = {}
        for ins in m.code.disassemble():
            ops[ins.pos] = ins.mnemonic
            if any(
                getattr(getattr(arg, "op_type", None), "name", "") == "CONSTANT_INDEX"
                for arg in ins.operands
            ):
                length = 1 if ins.mnemonic == "ldc" else 2
                for i in range(ins.pos + 1, ins.pos + length + 1):
                    a[i] = b[i] = 0
        assert a == b
        pcs = pc_sets[name]
        assert (
            pcs[0] == 0
            and ops[pcs[-1]].endswith("return")
            and all(pc in ops for pc in pcs)
        )
        proof.append(
            "METHOD "
            + key
            + " disk="
            + sha256(disk).hexdigest()
            + " live="
            + sha256(live).hexdigest()
            + " masked="
            + sha256(a).hexdigest()
        )
        proof.append("PCS " + key + " " + " ".join(map(str, pcs)))
        method = owner + "#" + key
        seen = set(zip(pcs, pcs[1:]))
        for pc, target in seen:
            options = db.execute(
                "SELECT pc,opcode,outcome,target FROM branch WHERE method_id=? AND pc=? AND target=?",
                (method, pc, target),
            ).fetchall()
            if len(options) == 1:
                edges.append((method, *tuple(options[0])))
    assert len(proof) == 6
    (run / "offsets.log").write_text(
        "\n".join(proof) + "\nTRACE_COMPLETE\n", encoding="utf-8"
    )
    with (run / "edges.csv").open("w", encoding="utf-8", newline="") as out:
        w = csv.writer(out, lineterminator="\n")
        w.writerow(["method_id", "pc", "opcode", "outcome", "target"])
        w.writerows(sorted(edges))
    print(
        "Matched normalized disk/live bytes for 3 methods;",
        len(edges),
        "distinct directed edges.",
    )


if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("--jar", required=True, type=Path)
    p.add_argument("--run", required=True, type=Path)
    a = p.parse_args()
    analyze(a.jar, a.run)
