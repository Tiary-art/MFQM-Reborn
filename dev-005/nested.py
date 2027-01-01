"""Compare javap output without line tables; constant pool indices may vary."""

from pathlib import Path
import subprocess, re, difflib, sys

base = Path(__file__).resolve().parent


def instructions(jar, cls):
    out = subprocess.check_output(
        [
            "javap",
            "-classpath",
            str(jar),
            "-p",
            "-c",
            f"art.tiary.mfqm.content.LegacyBlocks$" + cls,
        ],
        text=True,
    )
    return [re.sub(r"#\d+\s*//", "//", s) for s in out.splitlines()]


for n in ["Plant", "Solid", "Thin", "Trap", "MaterialBlock"]:
    diff = list(
        difflib.unified_diff(
            instructions(next((base.parent / "dev-004-r6").glob("*.jar")), n),
            instructions(sys.argv[1], n),
        )
    )
    print(n, len(diff), *diff[:14], flush=True)
    assert not diff
