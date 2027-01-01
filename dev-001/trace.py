"""Join real D JDI entries with per-move endpoints. No velocity interpolation."""

from pathlib import Path
import csv, json

D = Path("../research/ora-master-001-d/logs")
for run in ("jdi", "shift"):
    rows = json.loads((D / run / "observation.json").read_bytes())
    entries = list(csv.DictReader((D / run / "callbacks.csv").open()))
    assert len(entries) == 34
    with open("logs/" + run + ".jsonl", "w") as f:
        for i in range(12):
            pre, post = rows[i * 2 : i * 2 + 2]
            assert pre[0] == post[0] == "case" + str(i // 2) and pre[1:3] == post[1:3]
            assert pre[3] == "in" + str(i % 2) and post[3] == "out" + str(i % 2)
            hits = [r for r in entries if int(r["move"]) == i + 1]
            assert len(hits) == [2, 2, 2, 2, 1, 8][i // 2]
            coords = [tuple(int(r[k]) for k in "xyz") for r in hits]
            assert coords == sorted(set(coords))

            def endpoint(a):
                return dict(pos=a[8:11], velocity=a[11:14], minY=a[17], onGround=a[14])

            for j, h in enumerate(hits):
                h["ordinal"] = j
                h["cellTopMinusY"] = 1 + int(h["y"]) - float(h["posY"])
                h["nextEntryOrExitVelocity"] = (
                    [float(hits[j + 1][k]) for k in ("vx", "vy", "vz")]
                    if j + 1 < len(hits)
                    else post[11:14]
                )
            print(
                json.dumps(
                    dict(
                        run=run,
                        side="SERVER",
                        entityFixture=pre[0],
                        worldTime=pre[2],
                        move=i % 2,
                        kind="FIXTURE_MOVE",
                        requestedMeta=0,
                        pre=endpoint(pre),
                        entries=hits,
                        post=endpoint(post),
                    )
                ),
                file=f,
            )
    print(run, "PASS: 12 moves, 34 ordered contacts")
