from pathlib import Path
import csv
import json
import sys
import zipfile
from functools import lru_cache

B = Path(__file__).resolve().parents[1]
REPO = B.parents[1]
BASE = B.parent / "ora-001"
A = B.parent / "ora-master-001"
OUT = B / "ledger"
PIN = "2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b"
MFQM = "MoreFunQuicksandMod/main/MFQM"
sys.path.insert(0, str(BASE / "tooling"))
from coverage import database


def rows(path):
    with path.open(encoding="utf-8", newline="") as f:
        return list(csv.DictReader(f))


def table(name, headers, data):
    with (OUT / (name + ".csv")).open("w", encoding="utf-8", newline="") as f:
        w = csv.writer(f, lineterminator="\n")
        w.writerow(headers.split())
        w.writerows(data)


def load(path):
    return json.loads(path.read_bytes())


@lru_cache(maxsize=180)
def evidence(member):
    with zipfile.ZipFile(BASE / "ledger/source-and-disassembly.zip") as z:
        return z.read(member).decode().splitlines()


def manifest(name):
    return rows(REPO / "reconstruction/manifest" / (name + ".csv"))
