"""Collect filtered traces; input is a directory of locally run lab logs."""

import sys, re, shutil
from pathlib import Path

D = Path(__file__).resolve().parent / "logs"
src = Path(sys.argv[1])
for label in ["public", "private", "C"]:
    p = src / (
        {"public": "r1-finalpub.log", "private": "r1-finalpriv.log", "C": "r1-C.log"}[
            label
        ]
    )
    if p.exists():
        with (D / f"{label}-free.log").open("w") as out:
            for line in p.read_text().splitlines():
                if (
                    line.startswith(("D4 MOVE", "R1 B "))
                    or "[CHAT]" in line
                    and any(
                        v in line
                        for v in [
                            "Successfully filled",
                            "Changed the block",
                            "Teleported",
                            "Set own game mode",
                            "Incorrect argument",
                            "<--[HERE]",
                            "No blocks were filled",
                        ]
                    )
                ):
                    print(line.rstrip(), file=out)
for name, file in [("C", "mt-C"), ("R", "mt-final"), ("drop", "finaldrop")]:
    p = src / (file + ".log")
    if p.exists():
        with (D / (name + ".log")).open("w") as out:
            for line in p.read_text().splitlines():
                if line.startswith(("R1 T ", "D4 ", "R1 B ")):
                    print(line.rstrip(), file=out)
for label, file in [("A", "r1original"), ("A2", "r1original2")]:
    p = src / file / "observation.json"
    if p.is_file():
        shutil.copyfile(p, D / (label + ".json"))
