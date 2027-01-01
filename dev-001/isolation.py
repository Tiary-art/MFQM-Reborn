"""Run from dev-001 after both builds. Pass retained public JAR as argv[1]."""

from pathlib import Path
import sys, zipfile, hashlib, subprocess, xml.etree.ElementTree as ET

base = "44f4c5bbc9b0598b5f8a2931058f80612e4de77c"
subprocess.run(
    ["git", "diff", "--exit-code", base, "--", "../forge-1.20.1", "../reconstruction"],
    check=True,
)
tests = [
    ET.parse(f).getroot()
    for f in Path("../forge-1.20.1/build/test-results/test").glob("TEST*.xml")
]
assert tests and all(
    int(t.get("errors")) == int(t.get("failures")) == int(t.get("skipped")) == 0
    for t in tests
)
print(len(tests), "production suites", sum(int(t.get("tests")) for t in tests), "tests")


def inspect(p, private):
    z = zipfile.ZipFile(p)
    assert z.testzip() is None and not any(
        "dev001/" in k or "r2afixture/" in k for k in z.namelist()
    )
    png = sum(k.endswith(".png") for k in z.namelist())
    assert (png > 0) == private
    code = {
        k: hashlib.sha256(z.read(k)).hexdigest()
        for k in z.namelist()
        if k.endswith(".class")
    }
    assert code
    print(
        hashlib.sha256(p.read_bytes()).hexdigest(),
        len(code),
        "class entries",
        png,
        "PNG",
    )
    return code


before = inspect(Path(sys.argv[1]), False)
after = inspect(next(Path("../forge-1.20.1/build/libs").glob("*p6.jar")), False)
private = inspect(next(Path("../local-original-assets/r2-arch-p6").glob("*.jar")), True)
assert before == after == private
print(
    "PASS public/private/restored class bytes identical; tracked production trees unchanged"
)
