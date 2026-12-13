"""Reuse Stage A observer and normalization. Keep live Code in private temporary storage."""

import tempfile, subprocess, pathlib, sys, time, shutil, socket
from pathlib import Path

root = Path(__file__).resolve().parents[1]
baseline = root.parent / "ora-master-001"
args = sys.argv[1:]


def arg(key):
    return Path(args[args.index("--" + key) + 1]).resolve()


out = arg("out")
jdk = arg("javac").parent
with tempfile.TemporaryDirectory() as d:
    tmp = Path(d)
    with socket.socket() as s:
        s.bind(("127.0.0.1", 0))
        port = str(s.getsockname()[1])
    src = (
        (baseline / "lab/Observe.java")
        .read_text()
        .replace(
            '"CanBeMudTentacles","SpawnMudTentacles","HandleMudTentacles"',
            '"isTrulySink","suctionWorldCheck","setStuckEffect"',
        )
    )
    (tmp / "Observe.java").write_text(src)
    subprocess.run([jdk / "javac", tmp / "Observe.java"], check=True)
    import shlex

    wrapper = tmp / "launcher"
    wrapper.write_text(
        "#!/bin/sh\nexec "
        + shlex.quote(str(arg("java")))
        + " -agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=127.0.0.1:"
        + port
        + ' "$@"\n'
    )
    wrapper.chmod(0o700)
    args[args.index("--java") + 1] = str(wrapper)
    server = subprocess.Popen([sys.executable, root / "lab/run.py", *args])
    try:
        for i in range(200):
            if server.poll() is not None:
                raise RuntimeError("early exit")
            if (out / "game.log").exists() and b"Listening for transport" in (
                out / "game.log"
            ).read_bytes():
                break
            time.sleep(0.1)
        with (tmp / "runtime-private.log").open("wb") as f:
            subprocess.run(
                [jdk / "java", "-cp", tmp, "Observe", port],
                stdout=f,
                timeout=100,
                check=True,
            )
    finally:
        if server.wait():
            raise RuntimeError("server failed")
    subprocess.run(
        [
            sys.executable,
            baseline / "tooling/trace.py",
            "--jar",
            arg("jar"),
            "--run",
            tmp,
        ],
        check=True,
    )
    for name in ["offsets.log", "edges.csv"]:
        shutil.copyfile(tmp / name, out / name)
