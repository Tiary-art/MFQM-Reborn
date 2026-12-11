"""Pin method locators in Mojang's 1.7.10 client using Forge's shipped SRG mapping."""

import argparse
import csv
import hashlib
import io
import json
import lzma
from pathlib import Path
from zipfile import ZipFile
from jawa.cf import ClassFile

ROOT = Path(__file__).resolve().parents[1]
targets = {
    "net/minecraft/world/chunk/Chunk/func_76617_a": "0-63",
    "net/minecraft/item/ItemFood/func_77845_h": "whole",
    "net/minecraft/entity/EntityLivingBase/func_70679_bo": "328-473",
    "net/minecraft/world/World/func_72869_a": "whole",
    "net/minecraft/client/renderer/RenderGlobal/func_72726_b": "593-636",
    "net/minecraft/client/particle/EntityFX/func_70538_b": "whole",
    "net/minecraft/block/material/Material/func_76218_k": "whole",
    "net/minecraft/potion/Potion/func_76401_j": "whole",
}


def main(forge, client):
    versions = json.loads(
        (ROOT.parent / "ora-001/ledger/provenance.json").read_bytes()
    )["lab"]
    for path, key in [(forge, "forge_sha256"), (client, "client_sha256")]:
        assert hashlib.sha256(path.read_bytes()).hexdigest() == versions[key]
    with ZipFile(forge) as f, ZipFile(client) as jar:
        lines = (
            lzma.decompress(f.read("deobfuscation_data-1.7.10.lzma"))
            .decode()
            .splitlines()
        )
        results = []
        for line in lines:
            bits = line.split()
            if bits[0] != "MD:" or bits[3] not in targets:
                continue
            _, notch, desc, srg, signature = bits
            owner, name = notch.rsplit("/", 1)
            class_bytes = jar.read(owner + ".class")
            cf = ClassFile(io.BytesIO(class_bytes))
            methods = [
                m
                for m in cf.methods
                if m.name.value == name and m.descriptor.value == desc
            ]
            assert len(methods) == 1
            code = methods[0].code
            pcs = {i.pos for i in code.disassemble()}
            scope = targets[srg]
            if scope != "whole":
                assert all(int(pc) in pcs for pc in scope.split("-"))
            results.append(
                (
                    srg,
                    signature,
                    notch,
                    desc,
                    scope,
                    hashlib.sha256(code._code).hexdigest(),
                    hashlib.sha256(class_bytes).hexdigest(),
                )
            )
    assert len(results) == len(targets)
    with (ROOT / "ledger/vanilla-methods.csv").open(
        "w", newline="", encoding="utf-8"
    ) as stream:
        w = csv.writer(stream, lineterminator="\n")
        w.writerow(
            [
                "srg",
                "descriptor",
                "notch",
                "notch_descriptor",
                "pc_scope",
                "code_sha256",
                "class_sha256",
            ]
        )
        w.writerows(sorted(results))
    print(
        "PASS",
        len(results),
        "original vanilla methods resolved with shipped Forge mappings.",
    )


if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("--forge", type=Path, required=True)
    p.add_argument("--client", type=Path, required=True)
    a = p.parse_args()
    main(a.forge, a.client)
