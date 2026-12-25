"""Necessary normal-flow edges. Exception edges excluded, cycles allowed."""

from index import b, db, materials, root, re, collections


def guards(m):
    c = m["contact"]
    lines = b.evidence("private/javap/" + m["owner"] + ".txt")
    start = next(i for i, l in enumerate(lines) if "void func_149670_a(" in l)
    ops = {}
    for line in lines[start + 3 :]:
        if not line.strip():
            break
        match = re.match(r"^\s+(\d+):\s+([a-z]\w*)", line)
        if match:
            ops[int(match[1])] = match[2]
    assert (
        len(ops)
        == db.execute("select instructions from method where id=?", (c,)).fetchone()[0]
    )
    jumps = collections.defaultdict(list)
    for pc, opcode, out, dest in db.execute(
        "select pc,opcode,outcome,target from branch where method_id=?", (c,)
    ):
        assert ops[pc] == opcode and dest in ops
        jumps[pc].append((dest, f"{pc}:{opcode}:{out}"))
    edges = {}
    for pc, nxt in zip(ops, list(ops)[1:] + [None]):
        if ops[pc] in ("return", "athrow"):
            edges[pc] = []
        elif pc in jumps:
            edges[pc] = jumps[pc]
        else:
            assert not ops[pc].startswith(("if", "goto")) and nxt is not None
            edges[pc] = [(nxt, None)]
    result = {0: set()}
    todo = collections.deque([0])
    while todo:
        pc = todo.popleft()
        for dest, label in edges[pc]:
            v = result[pc] | ({label} if label and len(edges[pc]) > 1 else set())
            if dest in result:
                v = v & result[dest]
            if v != result.get(dest):
                result[dest] = v
                todo.append(dest)
    for pc, op, name in db.execute(
        "select pc,opcode,target_name from reference where caller=? order by pc", (c,)
    ):
        if (
            name
            in (
                "func_70110_aj",
                "func_70107_b",
                "suctionWorldCheck",
                "setStuckEffect",
                "antiHoldJumpScript",
            )
            or op == "putfield"
            and name
            in (
                "field_70181_x",
                "field_70159_w",
                "field_70179_y",
                "field_70122_E",
                "field_70143_R",
            )
        ):
            yield [
                m["registry"],
                c,
                pc,
                name,
                (
                    "|".join(sorted(result[pc], key=lambda e: int(e.partition(":")[0])))
                    if pc in result
                    else "UNKNOWN"
                ),
            ]


if __name__ == "__main__":
    g = [a for m in materials if "#" in m["contact"] for a in guards(m)]
    b.table("guards", "registry method pc target requiredNormalEdges", g)
    print("normal flow", len(g), collections.Counter(r[3] for r in g))
