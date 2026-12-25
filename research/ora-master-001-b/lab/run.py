"""Run a fresh registry experiment with the byte-pinned ORA-001 runtime."""

import argparse
import csv
import hashlib
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import zipfile

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT.parent / "ora-001"


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def run(a):
    versions = json.loads((BASE / "ledger/provenance.json").read_bytes())
    assert sha(a.jar) == versions["input"]["sha256"]
    if a.mode == "server" and (
        not a.accept_eula
        or not a.server
        or sha(a.server) != versions["lab"]["server_sha256"]
    ):
        raise ValueError(
            "Dedicated run requires the pinned vanilla server and accepted Minecraft EULA"
        )
    rt = a.runtime.resolve()
    with (BASE / "lab/runtime-files.csv").open() as f:
        entries = list(csv.DictReader(f))
    libs = []
    for r in entries:
        file = rt / r["path"]
        assert sha(file) == r["sha256"], file
        libs.append(
            a.server.resolve()
            if a.mode == "server" and r["path"] == "vanilla.jar"
            else file
        )
    cp = os.pathsep.join(map(str, libs))
    a.out.mkdir(exist_ok=False, parents=True)
    with tempfile.TemporaryDirectory(prefix="orab-") as temp:
        w = Path(temp)
        for sub in ("mods", "classes", "config"):
            (w / sub).mkdir()
        shutil.copyfile(a.jar, w / "mods/MFQM.jar")
        if a.config:
            shutil.copyfile(a.config, w / "config/MFQM.cfg")
        subprocess.run(
            [
                a.javac,
                "--release",
                "8",
                "-cp",
                cp,
                "-d",
                w / "classes",
                ROOT / "lab/RegistryProbe.java",
            ],
            check=True,
        )
        with zipfile.ZipFile(w / "mods/observer.jar", "w") as z:
            for f in (w / "classes").rglob("*.class"):
                z.write(f, f.relative_to(w / "classes"))
        cmd = [
            a.java,
            "-Xmx640m",
            "-XX:ActiveProcessorCount=2",
            "-Djava.library.path=" + str(rt / "natives"),
            "-cp",
            cp,
            "net.minecraft.launchwrapper.Launch",
        ]
        if a.details:
            cmd.insert(1, "-Dora.details=true")
        if a.mode == "client":
            assets = (rt / "assets-path").read_text().strip()
            cmd += [
                "--version",
                "1.7.10",
                "--gameDir",
                str(w),
                "--assetsDir",
                assets,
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
        else:
            (w / "eula.txt").write_text("eula=true\n")
            (w / "server.properties").write_text(
                "server-ip=127.0.0.1\nserver-port=0\nlevel-seed=42\nlevel-type=FLAT\ngenerate-structures=false\nonline-mode=false\n"
            )
            cmd += [
                "--tweakClass",
                "cpw.mods.fml.common.launcher.FMLServerTweaker",
                "nogui",
            ]
        try:
            with (a.out / "game.log").open("wb") as stream:
                subprocess.run(
                    cmd,
                    cwd=w,
                    stdout=stream,
                    stderr=subprocess.STDOUT,
                    timeout=180,
                    check=True,
                )
            if "ORA_B_COMPLETE " + a.mode not in (a.out / "game.log").read_text(
                errors="replace"
            ):
                raise RuntimeError("Missing completion marker")
            shutil.copyfile(w / "observation.json", a.out / "observation.json")
            shutil.copyfile(w / "config/MFQM.cfg", a.out / "effective.cfg")
        finally:
            assert sha(a.jar) == sha(w / "mods/MFQM.jar") == versions["input"]["sha256"]
    print("PASS", a.mode, "original SHA-256", sha(a.jar))


if __name__ == "__main__":
    p = argparse.ArgumentParser()
    for key in ("java", "javac", "runtime", "jar", "out"):
        p.add_argument("--" + key, type=Path, required=True)
    p.add_argument("--mode", choices=["server", "client"], required=True)
    p.add_argument("--server", type=Path)
    p.add_argument("--config", type=Path)
    p.add_argument("--accept-eula", action="store_true")
    p.add_argument("--details", action="store_true")
    run(p.parse_args())
