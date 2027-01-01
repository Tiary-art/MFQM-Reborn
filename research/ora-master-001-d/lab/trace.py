"""Trace original callback entry arguments and state using loopback JDI."""

import tempfile, subprocess, sys, time, socket
from pathlib import Path

root = Path(__file__).resolve().parents[1]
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
    src = (root / "lab/Observe.java").read_text()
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
        with (out / "callbacks.csv").open("wb") as f:
            subprocess.run(
                [jdk / "java", "-cp", tmp, "Observe", port],
                stdout=f,
                timeout=100,
                check=True,
            )
    finally:
        if server.wait():
            raise RuntimeError("server failed")
