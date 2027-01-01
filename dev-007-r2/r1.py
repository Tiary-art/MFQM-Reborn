"""Validate private R1 text locally. Periodic rows never enter totals."""

import sys

rows = []
count = 0
for line in open(sys.argv[1], encoding="utf-8-sig"):
    if "stage=" not in line:
        continue
    row = dict(x.split("=", 1) for x in line.split() if "=" in x)
    count += 1
    assert int(row["fullVertexCalls"]) == 288 * int(
        row["vanillaPre/post"].split("/")[1]
    )
    if line.startswith(("END ", "EXIT ")) and int(row["windows"]):
        rows.append(row)
print("summaries_checked", count)
for r in rows:
    print(
        *(
            r[k]
            for k in (
                "stage",
                "windows",
                "ysmPre/post",
                "vanillaPre/post",
                "fullVertexCalls",
                "route",
            )
        )
    )
pure = [r for r in rows if r["route"] == "YSM_RENDERER"]
for k in (
    "windows",
    "bufferCalls",
    "ysmRequestStack",
    "fullVertexCalls",
    "finiteXYZUV",
    "ysmDrawStack",
):
    print(k, sum(int(r[k]) for r in pure))
