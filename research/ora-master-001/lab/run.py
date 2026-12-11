"""Run one controlled Stage A protocol using the pinned ORA-001 server runtime."""

import argparse
import hashlib
import os
from pathlib import Path
import socket
import time
import shutil
import subprocess
import tempfile
import zipfile

HERE = Path(__file__).resolve().parent
BASE = HERE.parents[1] / "ora-001"


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def run(a):
    import json

    versions = json.loads((BASE / "ledger/provenance.json").read_text(encoding="utf-8"))
    if not a.template and not a.accept_eula:
        raise ValueError(
            "Read and accept the Minecraft EULA before starting a dedicated server."
        )
    if a.jungle_only and (a.template or a.trace):
        raise ValueError("The Jungle geometry protocol requires a standalone dedicated server")
    probe = "ClientA.java" if a.template else "StageA.java"
    if a.jungle_only:
        probe = "JungleGeometry.java"
    original = a.jar.resolve()
    rt = a.runtime.resolve()
    if sha(original) != versions["input"]["sha256"]:
        raise ValueError("Original input digest differs")
    if not a.template and (
        a.server is None or sha(a.server) != versions["lab"]["server_sha256"]
    ):
        raise ValueError(
            "Supply the pinned vanilla 1.7.10 server JAR for a dedicated run"
        )
    import csv

    with (BASE / "lab/runtime-files.csv").open() as stream:
        libs = list(csv.DictReader(stream))
    for row in libs:
        if sha(rt / row["path"]) != row["sha256"]:
            raise ValueError(row["path"])
    cp = os.pathsep.join(
        str(
            a.server.resolve()
            if not a.template and r["path"] == "vanilla.jar"
            else rt / r["path"]
        )
        for r in libs
    )
    dest = a.out.resolve()
    dest.mkdir(parents=True, exist_ok=False)
    with tempfile.TemporaryDirectory(prefix="mfqm-a-") as tmp:
        w = Path(tmp)
        for name in ("mods", "config", "classes"):
            (w / name).mkdir()
        shutil.copyfile(original, w / "mods/MFQM.jar")
        subprocess.run(
            [
                a.javac,
                "--release",
                "8",
                "-cp",
                cp,
                "-d",
                w / "classes",
                HERE / probe,
            ],
            check=True,
        )
        with zipfile.ZipFile(w / "mods/lab.jar", "w") as z:
            for f in (w / "classes").rglob("*.class"):
                z.write(f, f.relative_to(w / "classes"))
        if not a.template:
            (w / "eula.txt").write_text("eula=true\n")
        (w / "server.properties").write_text(
            "server-ip=127.0.0.1\nserver-port=0\nlevel-seed=42\nlevel-type=FLAT\ngenerate-structures=false\nonline-mode=false\n"
        )
        config = (
            'options {\n B:"Add tentacles in mud and quicksand pits"='
            + a.tentacles
            + "\n}\n"
        )
        (w / "config/MFQM.cfg").write_text(config)
        try:
            with (dest / "game.log").open("wb") as log:
                cmd = [
                    a.java,
                    "-Xmx700m",
                    "-XX:ActiveProcessorCount=2",
                    "-cp",
                    cp,
                    "net.minecraft.launchwrapper.Launch",
                    "--tweakClass",
                    "cpw.mods.fml.common.launcher.FMLServerTweaker",
                    "nogui",
                ]
                if a.template:
                    if a.trace:
                        raise ValueError(
                            "Offset tracing is a dedicated-server protocol"
                        )
                    shutil.copytree(a.template, w / "saves/ora-lab")
                    (w / "options.txt").write_text(
                        "pauseOnLostFocus:false\nrenderDistance:4\n"
                    )
                    assets = Path(
                        (rt / "assets-path").read_text(encoding="utf-8").strip()
                    )
                    cmd = [
                        a.java,
                        "-Xmx768m",
                        "-XX:ActiveProcessorCount=2",
                        "-Djava.library.path=" + str(rt / "natives"),
                        "-cp",
                        cp,
                        "net.minecraft.launchwrapper.Launch",
                        "--version",
                        "1.7.10",
                        "--gameDir",
                        str(w),
                        "--assetsDir",
                        str(assets),
                        "--assetIndex",
                        "1.7.10",
                        "--userProperties",
                        "{}",
                        "--uuid",
                        "df297916d3823c9a95fa6413cbc6999d",
                        "--username",
                        "OraLab",
                        "--accessToken",
                        "0",
                        "--tweakClass",
                        "cpw.mods.fml.common.launcher.FMLTweaker",
                    ]
                if a.trace:
                    subprocess.run(
                        [a.javac, "-d", w / "classes", HERE / "Observe.java"],
                        check=True,
                    )
                    with socket.socket() as sock:
                        sock.bind(("127.0.0.1", 0))
                        port = sock.getsockname()[1]
                    cmd.insert(
                        1,
                        f"-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=127.0.0.1:{port}",
                    )
                with subprocess.Popen(
                    cmd, stdout=log, stderr=subprocess.STDOUT, cwd=w
                ) as game:
                    try:
                        if a.trace:
                            for _ in range(100):
                                if "Listening for transport" in (
                                    dest / "game.log"
                                ).read_text(errors="replace"):
                                    break
                                time.sleep(0.1)
                            with (dest / "runtime-private.log").open("wb") as trace:
                                subprocess.run(
                                    [
                                        a.javac.with_name("java" + a.javac.suffix),
                                        "--add-modules",
                                        "jdk.jdi",
                                        "-cp",
                                        w / "classes",
                                        "Observe",
                                        str(port),
                                    ],
                                    stdout=trace,
                                    stderr=subprocess.STDOUT,
                                    timeout=150,
                                    check=True,
                                )
                        if game.wait(timeout=180):
                            raise RuntimeError("Game exited unsuccessfully")
                    finally:
                        if game.poll() is None:
                            game.kill()
        finally:
            if (
                sha(w / "mods/MFQM.jar") != sha(original)
                or sha(original) != versions["input"]["sha256"]
            ):
                raise ValueError("Input digest changed")
        log = (dest / "game.log").read_text(encoding="utf-8", errors="replace")
        if (
            "CLIENT_A_COMPLETE " if a.template else "STAGE_A_COMPLETE " + a.tentacles
        ) not in log:
            raise ValueError("Missing expected completion marker; see game.log")
    print("Completed original game run. Input SHA-256:", sha(original))


if __name__ == "__main__":
    p = argparse.ArgumentParser()
    for name in ("java", "javac", "jar", "runtime", "out"):
        p.add_argument("--" + name, required=True, type=Path)
    p.add_argument(
        "--server", type=Path, help="Pinned vanilla JAR for dedicated-server runs"
    )
    p.add_argument("--tentacles", choices=["true", "false"], required=True)
    p.add_argument(
        "--template",
        type=Path,
        help="Use a disposable copy of an ORA-001 seed-42 world in a real client",
    )
    p.add_argument("--jungle-only", action="store_true", help="Run only the isolated Jungle geometry acceptance matrix")
    p.add_argument("--trace", action="store_true")
    p.add_argument("--accept-eula", action="store_true")
    run(p.parse_args())
