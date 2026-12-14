"""Use B's pinned temporary runtime with the Stage F observer and server protocol."""

import sys
from pathlib import Path
import importlib.util

root = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location(
    "runner", root.parent / "ora-master-001-b/lab/run.py"
)
runner = importlib.util.module_from_spec(spec)
spec.loader.exec_module(runner)
runner.ROOT = root / "server"
parser = runner.argparse.ArgumentParser()
for name in ("java", "javac", "jar", "server", "runtime", "out"):
    parser.add_argument("--" + name, type=Path, required=True)
parser.add_argument("--accept-eula", action="store_true")
parser.set_defaults(mode="server", config=None, details=False)
parser.add_argument("--details", action="store_true")
parser.add_argument("--client", action="store_true")
parser.add_argument("--config", type=Path)
parser.add_argument("--first", action="store_true")
parser.add_argument("--bubble", action="store_true")
args = parser.parse_args()
if not args.client:
    parser.error("--client required")
if args.client:
    args.mode = "client"
    runner.ROOT = root / "first" if args.first else root
if args.bubble:
    runner.ROOT = root / "bubble"
runner.run(args)
