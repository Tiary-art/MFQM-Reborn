"""Use B's pinned temporary runtime with the Stage D observer and server protocol."""

import sys
from pathlib import Path
import importlib.util

root = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location(
    "runner", root.parent / "research/ora-master-001-b/lab/run.py"
)
runner = importlib.util.module_from_spec(spec)
spec.loader.exec_module(runner)
runner.ROOT = root
parser = runner.argparse.ArgumentParser()
for name in ("java", "javac", "jar", "server", "runtime", "out"):
    parser.add_argument("--" + name, type=Path, required=True)
parser.add_argument("--accept-eula", action="store_true")
parser.set_defaults(mode="server", config=None, details=False)
parser.add_argument("--details", action="store_true")
parser.add_argument("--client", action="store_true")
args = parser.parse_args()
if args.client:
    args.mode = "client"
    runner.ROOT = root / "legacy"
# Leave the B runner and gameplay intact. Only extend the local process watchdog.
import subprocess
from types import SimpleNamespace


def launch(*pos, **kw):
    if kw.get("timeout") == 180:
        kw["timeout"] = 420
    return subprocess.run(*pos, **kw)


runner.subprocess = SimpleNamespace(run=launch, STDOUT=subprocess.STDOUT)
runner.run(args)
