from index import b, root, materials, db
from observations import raw
import json

C = root.parent / "ora-master-001-c/ledger"
old = {r["method"]: r for r in b.rows(C / "candidates.csv")}
assert len(old) == 503
delta = {a["method"]: a["dynamic"] for a in b.rows(C / "delta.csv")}
rows = []


def attribute(c, path, keys):
    r = old[c]
    sha, _ = db.execute(
        "select code_sha256,code_bytes from method where id=?", (c,)
    ).fetchone()
    assert sha == r["code_sha256"] and len(keys) > 0
    prev = delta.get(c, r["inherited_dynamic"])
    assert prev in ("NOT_RUN", "PARTIAL")
    rows.append([c, sha, 0, prev, "PARTIAL", path, len(keys), "|".join(keys)])


for m in materials:
    if "#" not in m["contact"]:
        continue
    ids = [
        r[0]
        for r in raw("depth")
        if r[3] == "post"
        and r[4] == m["registry"]
        and r[0].startswith(m["registry"] + "/")
    ]
    assert len(set(ids)) == 18
    attribute(m["contact"], "logs/depth/observation.json", ids)
for tool in ("Hook", "Rescue", "Rope"):
    ids = [
        r[0] + "/" + r[3]
        for r in raw("matrix")
        if r[0].startswith(tool + "/") and r[3].startswith("pull")
    ]
    assert len(set(ids)) == 16
    attribute(
        "MoreFunQuicksandMod/main/entity/Entity" + tool + "#livingGrab()V",
        "logs/matrix/observation.json",
        ids,
    )
assert len(rows) == 42
b.table(
    "delta", "method codeSHA entryPC prior dynamic evidence samples casePhase", rows
)
coverage = {}
for k, v in b.load(C / "coverage.json").items():
    n = sum(r[3] == "NOT_RUN" for r in rows) if k == "dynamic_attributed" else 0
    coverage[k] = dict(
        before=v["after"], delta=n, after=v["after"] + n, denominator=v["denominator"]
    )
assert coverage["dynamic_attributed"]["after"] == 60
(b.OUT / "coverage.json").write_text(json.dumps(coverage, indent=2) + "\n")
print(coverage)
