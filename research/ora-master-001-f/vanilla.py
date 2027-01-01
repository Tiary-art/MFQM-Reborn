"""Select vanilla movement references and numeric constants, using Forge's SRG mappings."""

from pathlib import Path
import lzma, zipfile, io, sys, hashlib, csv, json
from jawa.cf import ClassFile

root = Path(__file__).resolve().parent
rt = Path(sys.argv[1])
versions = json.loads((root.parent / "ora-001/ledger/provenance.json").read_bytes())[
    "lab"
]
for f, k in [("forge", "forge"), ("vanilla", "client")]:
    assert (
        hashlib.sha256((rt / (f + ".jar")).read_bytes()).hexdigest()
        == versions[k + "_sha256"]
    )
with zipfile.ZipFile(rt / "forge.jar") as z:
    lines = [
        x.split()
        for x in lzma.decompress(z.read("deobfuscation_data-1.7.10.lzma"))
        .decode()
        .splitlines()
    ]
mapping = {r[1]: r[2] for r in lines if r[0] == "FD:"}
mapping.update({r[1] + r[2]: r[3] for r in lines if r[0] == "MD:"})
targets = {
    "EntityRenderer": ["func_78467_g", "func_78471_a"],
    "World": ["func_72933_a", "func_147447_a"],
    "Block": ["func_149733_h", "func_149731_a", "func_149678_a", "func_149688_o"],
    "Entity": ["func_70091_d", "func_70064_a"],
    "BlockLiquid": ["func_149678_a"],
}
with zipfile.ZipFile(rt / "vanilla.jar") as z, (root / "ledger/vanilla.csv").open(
    "w"
) as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow(["srg", "signature", "code_sha256", "pc", "op", "selected_operand"])
    for r in lines:
        if r[0] != "MD:":
            continue
        _, obj, name = r[3].rsplit("/", 2)
        if name not in targets.get(obj, []):
            continue
        owner, n = r[1].rsplit("/", 1)
        cf = ClassFile(io.BytesIO(z.read(owner + ".class")))
        m = next(
            m for m in cf.methods if m.name.value == n and m.descriptor.value == r[2]
        )
        if not m.code:
            continue
        print(obj, name, len(m.code._code))
        for ins in m.code.disassemble():
            if name in ("func_149733_h", "func_72933_a", "func_78467_g") and (
                ins.mnemonic == "bipush"
                or ins.mnemonic == "iconst_0"
                or ins.mnemonic == "if_icmpge"
            ):
                w.writerow(
                    [
                        r[3],
                        r[4],
                        hashlib.sha256(m.code._code).hexdigest(),
                        ins.pos,
                        ins.mnemonic,
                        ins.operands[0].value if ins.operands else 0,
                    ]
                )
            if ins.mnemonic not in (
                "getfield",
                "putfield",
                "invokevirtual",
                "invokespecial",
                "ldc2_w",
                "ldc",
                "ldc_w",
            ):
                continue
            ref = cf.constants.get(ins.operands[0].value)
            if hasattr(ref, "name_and_type"):
                k = ref.class_.name.value + "/" + ref.name_and_type.name.value
                v = mapping.get(
                    k
                    + (
                        ref.name_and_type.descriptor.value
                        if ins.mnemonic.startswith("invoke")
                        else ""
                    ),
                    "",
                )
                if not v and ins.mnemonic.startswith("invoke"):
                    # Resolve inherited invocations against the vanilla class hierarchy.
                    parent = ref.class_.name.value
                    while parent + ".class" in z.namelist() and not v:
                        parent = ClassFile(
                            io.BytesIO(z.read(parent + ".class"))
                        ).super_.name.value
                        v = mapping.get(
                            parent
                            + "/"
                            + ref.name_and_type.name.value
                            + ref.name_and_type.descriptor.value,
                            "",
                        )
                if not v:
                    continue
            elif hasattr(ref, "value"):
                v = ref.value
            else:
                continue
            w.writerow(
                [
                    r[3],
                    r[4],
                    hashlib.sha256(m.code._code).hexdigest(),
                    ins.pos,
                    ins.mnemonic,
                    v,
                ]
            )
