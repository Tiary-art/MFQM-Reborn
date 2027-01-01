"""Negative gate. Scene resets are discontinuities; flag accumulated client fall distance."""

from pathlib import Path
import sys

lines = (Path(__file__).parent / "logs/player.log").read_text().splitlines()
large = [
    line
    for line in lines
    if line.startswith("D3 C ")
    and " SOUND " in line
    and "player.big_fall" in line
    and float(line.split()[-1]) > 5
]
for line in large:
    print("FAIL unexpected accumulated fall distance", line)
if large:
    sys.exit(1)
print("No large fall in this fixture. Other admission criteria still apply.")
