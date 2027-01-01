"""Use R1's unchanged landing, oxygen and mask assertions on the current run."""
from pathlib import Path

base = Path(__file__).resolve().parents[1]
checks = base.parent / 'dev-004-r1/check.py'
exec(compile(checks.read_text(), str(checks), 'exec'), {'__file__': str(base / 'check.py')})
