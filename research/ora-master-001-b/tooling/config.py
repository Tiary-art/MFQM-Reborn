"""Bind Configuration.get overloads to CFR literals and javap PCs, never executing the mod."""

import re
from collections import defaultdict
from common import *


def scan(c):
    member = c.execute(
        "select * from method where owner=? and name='preInit'", (MFQM,)
    ).fetchone()
    mid = member["id"]
    src = evidence("private/cfr/" + MFQM + ".java")
    dump = evidence("private/javap/" + MFQM + ".txt")
    instructions = []
    for line in dump[member["javap_line"] :]:
        if instructions and not line.strip():
            break
        if m := re.match(r"\s*(\d+): (\w+)\s*(.*)", line):
            instructions.append((int(m[1]), m[2], m[3]))
    sites = [
        i
        for i, x in enumerate(instructions)
        if "common/config/Configuration.get:" in x[2]
    ]
    pattern = re.compile(
        r'(\w+)(?:\[(\d+)\])? = (?:\(float\))?config2?\.get\("([^"]+)", "([^"]+)", ([^,)]+).*?\.get(Boolean|Int|Double)\((.*?)\)'
    )
    found = []
    gates = {}
    for n, line in enumerate(src, 1):
        indent = len(line) - len(line.lstrip())
        gates = {k: v for k, v in gates.items() if k < indent}
        if match := re.search(r"if \((.*)\) \{", line):
            gates[indent] = match[1]
        if match := re.search(r'new Configuration.*\+ "/([^"]+)', line):
            file = match[1]
        if not (match := pattern.search(line)):
            continue
        field, index, cat, key, default, typ, fallback = match.groups()
        i = sites[len(found)]
        pc, _, sig = instructions[i]
        before = instructions[max(0, i - 8) : i]
        after = instructions[i + 1 : i + 6]
        literals = [
            s.split("// String ", 1)[1] for _, _, s in before if "// String " in s
        ]
        literals = [value.replace(chr(92) + "'", "'") for value in literals]
        assert cat in literals and key in literals, (pc, key)
        key_pos = max(
            j
            for j, (_, _, s) in enumerate(before)
            if s.replace(chr(92) + "'", "'").endswith("// String " + key)
        )
        _, opcode, operand = before[key_pos + 1]
        constant = (
            opcode.split("_")[-1].replace("m1", "-1")
            if "const_" in opcode
            else operand.split()[-1]
        )
        assert float(constant) == float(
            {"true": "1", "false": "0"}.get(default, default)
        ), (pc, default, constant)
        assert any("Property.get" + typ + ":" in s for _, _, s in after), (pc, key)
        if index is None:
            assert any(
                op == "putstatic" and " " + field + ":" in s for _, op, s in after
            ), (pc, key, after)
        else:
            assert any(" " + field + ":[" in s for _, _, s in before) and any(
                op == "iastore" for _, op, _ in after
            ), (pc, key)
        ident = file + "|" + cat + "|" + key
        found.append(
            (
                ident,
                file,
                cat,
                key,
                typ,
                default,
                fallback,
                field,
                index or "",
                mid,
                pc,
                n,
                " AND ".join(gates.values()) or "unconditional",
                sig.split("// Method ")[1],
            )
        )
    assert (
        len(found)
        == len(sites)
        == c.execute(
            "select count(*) from calls where target_owner='net/minecraftforge/common/config/Configuration' and target_name='get'"
        ).fetchone()[0]
    )
    table(
        "config-read-sites",
        "key_id file category original_name property_type default getter_fallback field index method pc cfr_line source_guard get_overload",
        found,
    )
    grouped = defaultdict(list)
    for r in found:
        grouped[r[0]].append(r)
    access = defaultdict(list)
    for r in c.execute(
        "select * from reference where target_owner=? and opcode in ('getstatic','putstatic') order by caller,pc",
        (MFQM,),
    ):
        access[r["target_name"]].append(r)
    methods = dict(
        c.execute(
            "select method_id,group_concat(system_id) from membership group by method_id"
        )
    )
    inventory = []
    links = []
    snapshots = {
        mode: dict(load(B / "logs" / mode / "observation.json")["fields"])
        for mode in ("client-default", "client-off", "server-default", "server-off")
    }
    for key, sites_for_key in sorted(grouped.items()):
        _, file, cat, name, typ, default, fallback, field, index, _, _, _, gate, _ = (
            sites_for_key[0]
        )
        fields = sorted({s[7] for s in sites_for_key})
        for f in fields:
            for r in access[f]:
                links.append(
                    (
                        key,
                        r["caller"],
                        r["pc"],
                        f,
                        r["opcode"],
                        (
                            "ARRAY_FIELD_SHARED"
                            if any(s[8] for s in sites_for_key)
                            else "DIRECT_FIELD"
                        ),
                        methods[r["caller"]],
                    )
                )
        field_values = [
            values.get(field, "UNOBSERVED") for values in snapshots.values()
        ]
        inventory.append(
            (
                key,
                file,
                cat,
                name,
                typ,
                default,
                fallback,
                gate,
                ",".join(fields),
                len(sites_for_key),
                *field_values,
            )
        )
    table(
        "config-options",
        "key_id file category original_name property_type declared_default getter_fallback read_guard fields sites client_default client_off server_default server_off",
        inventory,
    )
    cols = "key_id method pc field access precision inherited_systems"
    table("config-to-method", cols, sorted(links))
    table("method-to-config", cols, sorted(links, key=lambda r: (r[1], r[2], r[0])))
    return set(access).intersection(r[7] for r in found)


if __name__ == "__main__":
    scan(database())
