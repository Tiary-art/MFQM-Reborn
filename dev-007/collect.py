from pathlib import Path
import statistics, sys

for run in sys.argv[1:]:
    raw = Path("/tmp/" + run + ".log").read_text(errors="replace").splitlines()
    dest = Path("logs/" + run + ".log")
    rows = [l for l in raw if l.startswith(("T7 ", "M7 ", "HIT7 ", "CLEAR7 "))]
    dest.write_text(
        "\n".join(rows)
        + "\nPLAYER_TOUCHES "
        + str(sum("PIXEL_HIT " in l for l in raw))
        + "\n"
    )
    print(run, len(rows), dest.stat().st_size)
    for u in [l.split()[-1] for l in rows if l.startswith("T7 spawn")]:
        data = [l.split() for l in rows if l.startswith("M7 " + u)]
        if data:
            times = sorted(int(r[8]) / 1e6 for r in data)
            print(
                u[:5],
                len(data),
                "max",
                max(int(r[5]) for r in data),
                "last",
                data[-1][5],
                "wash",
                sum(int(r[6]) for r in data),
                "ms",
                statistics.median(times),
                times[int(len(times) * 0.95)],
            )
