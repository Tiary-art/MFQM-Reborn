"""Launch a fresh original Forge instance, sample it and check the trace. Stdlib only."""
import argparse
import csv
import hashlib
import itertools
import math
import os
from pathlib import Path
import re
import shutil
import subprocess
import tempfile
import socket
import time
import zipfile

HERE = Path(__file__).resolve().parent
JAR_HASH = "2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b"
COLS = "tick material requested_meta cell_x cell_y cell_z block meta x y z vx vy vz grounded dead".split()
def digest(p):
    return hashlib.sha256(p.read_bytes()).hexdigest()

def run(a):
    original=a.jar.resolve()
    if digest(original)!=JAR_HASH: raise ValueError("Wrong input JAR")
    rt=a.runtime.resolve()
    assets=(Path((rt/"assets-path").read_text(encoding="utf-8").strip()) if (rt/"assets-path").exists() else rt/"assets")
    entries=re.split(r"[:;\n]",(rt/"classpath").read_text().strip())
    # The manifest contains relative entries only, and is portable across platforms.
    libraries=[rt/name for name in entries if name]
    if a.mode=="server":
        if not a.accept_eula: raise ValueError("Dedicated server requires explicit Minecraft EULA acceptance")
        if not a.server_jar or hashlib.sha1(a.server_jar.read_bytes()).hexdigest()!="952438ac4e01b4d115c5fc38f891710c4941df29": raise ValueError("Expected vanilla 1.7.10 server JAR")
        libraries=[a.server_jar.resolve() if f.name=="vanilla.jar" else f for f in libraries]
    for lib in libraries:
        if not lib.is_file(): raise FileNotFoundError(lib)
    cp=os.pathsep.join(map(str,libraries))
    out=a.out.resolve()
    out.mkdir(parents=True,exist_ok=False)
    with tempfile.TemporaryDirectory(prefix="ora-") as tmp:
        w=Path(tmp)
        (w/"mods").mkdir();(w/"classes").mkdir()
        shutil.copyfile(original,w/"mods/MFQM.jar")
        subprocess.run([str(a.javac),"--release","8","-cp",cp,"-d",str(w/"classes"),str(HERE/"OraProbe.java")],check=True)
        with zipfile.ZipFile(w/"mods/ora-probe.jar","w",zipfile.ZIP_DEFLATED) as z:
            for f in (w/"classes").rglob("*.class"):z.write(f,f.relative_to(w/"classes"))
        cmd=[str(a.java),"-Xmx768m","-XX:ActiveProcessorCount=2"]
        if a.mode=="client":
            (w/"options.txt").write_text("pauseOnLostFocus:false\nrenderDistance:4\n")
            if a.template:
                shutil.copytree(a.template,w/"saves/ora-lab")
            cmd+=["-Djava.library.path="+str(rt/"natives"),"-cp",cp,"net.minecraft.launchwrapper.Launch","--version","1.7.10","--gameDir",str(w),"--assetsDir",str(assets),"--assetIndex","1.7.10","--userProperties","{}","--uuid","df297916d3823c9a95fa6413cbc6999d","--username","OraLab","--accessToken","0","--tweakClass","cpw.mods.fml.common.launcher.FMLTweaker"]
        else:
            (w/"eula.txt").write_text("eula=true\n")
            (w/"server.properties").write_text("server-ip=127.0.0.1\nserver-port=0\nlevel-name=ora-lab\nlevel-seed=42\nlevel-type=FLAT\ngenerate-structures=false\nonline-mode=false\n")
            cmd+=["-Dora.dedicated=true","-cp",cp,"net.minecraft.launchwrapper.Launch","--tweakClass","cpw.mods.fml.common.launcher.FMLServerTweaker","nogui"]
        if a.input_smoke:
            if a.mode!="client": raise ValueError("Input smoke test needs a client")
            cmd.insert(1,"-Dora.input=true")
        if a.trace:
            subprocess.run([str(a.javac),"-d",str(w/"classes"),str(HERE/"BranchWatch.java")],check=True)
            with socket.socket() as sock:
                sock.bind(("127.0.0.1",0));port=sock.getsockname()[1]
            cmd.insert(1,f"-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=127.0.0.1:{port}")
        try:
            with (out/"game.log").open("wb") as log:
                with subprocess.Popen(cmd,cwd=w,stdout=log,stderr=subprocess.STDOUT) as game:
                    try:
                        if a.trace:
                            for _ in range(100):
                                if "Listening for transport" in (out/"game.log").read_text(errors="replace"):break
                                if game.poll() is not None: raise RuntimeError("Game exited before debugger connected")
                                time.sleep(.1)
                            with (out/"branch.trace").open("wb") as trace:
                                subprocess.run([str(a.javac.with_name("java"+a.javac.suffix)),"--add-modules","jdk.jdi",
                                    "-cp",str(w/"classes"),"BranchWatch",str(port)],stdout=trace,stderr=subprocess.STDOUT,timeout=a.timeout,check=True)
                        if game.wait(timeout=a.timeout):raise RuntimeError("Game exited unsuccessfully")
                    finally:
                        if game.poll() is None:game.kill()
        finally:
            assert digest(original)==digest(w/"mods/MFQM.jar")==JAR_HASH
        if a.save_template:
            if a.mode!="server":raise ValueError("Use a dedicated run to produce the template")
            if "ORA_COMPLETE" not in (out/"game.log").read_text(errors="replace"):raise ValueError("Incomplete run")
            shutil.copytree(w/"ora-lab",a.save_template)
    log=(out/"game.log").read_text(errors="replace")
    rows=[m.split("\t") for m in re.findall(r"ORA_ROW\t([^\r\n]+)",log)]
    with (out/"ticks.csv").open("w",newline="") as f:
        writer=csv.writer(f);writer.writerow(COLS);writer.writerows(rows)
    boxes=[m.split("\t") for m in re.findall(r"ORA_BOX\t([^\r\n]+)",log)]
    with (out/"shapes.csv").open("w",newline="") as f:
        writer=csv.writer(f);writer.writerow(["material","method","declaring_class","aabb"]);writer.writerows(boxes)
    assert "ORA_COMPLETE" in log and "ORA_WORLD\t42\t" in log
    names={"Mud","SoftQuicksand","Bog","Morass","Moor"}
    assert len(rows)==320 and {(int(row[0]),row[1]) for row in rows}==set(itertools.product(range(1,65),names))
    assert all(len(row)==len(COLS) and all(math.isfinite(float(v)) for v in row[8:14]) for row in rows)
    for row in rows[:5]:assert row[6]=="MFQM:"+row[1] and row[2]==row[7],row
    assert len(boxes)==10 and any(b[3] not in ("SIDE_ONLY","EMPTY") for b in boxes)
    if a.input_smoke:
        samples=re.findall(r"ORA_INPUT (\d+) ([^ ]+) ([^\r\n]+)",log)
        assert [s[0] for s in samples]==["1","11"] and samples[0][1:]!=samples[1][1:],samples
    print("PASS",a.mode,"seed 42, 320 original world-end samples, 10 shape queries; original SHA-256 unchanged.")

if __name__=="__main__":
    p=argparse.ArgumentParser()
    for key in ("jar","runtime","java","javac","out"):p.add_argument("--"+key,type=Path,required=True)
    p.add_argument("--mode",choices=["server","client"],required=True)
    p.add_argument("--server-jar",type=Path);p.add_argument("--accept-eula",action="store_true");p.add_argument("--timeout",type=int,default=300)
    p.add_argument("--save-template",type=Path,help="Export the disposable server world to a new local path")
    p.add_argument("--template",type=Path,help="Optional known seed-42 world, copied into disposable integrated client")
    p.add_argument("--input-smoke",action="store_true")
    p.add_argument("--trace",action="store_true")
    run(p.parse_args())
