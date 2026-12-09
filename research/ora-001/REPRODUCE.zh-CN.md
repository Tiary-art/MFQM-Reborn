# Windows 本地复现

## 只读查询与覆盖率

需要 Python 3.11+（含 sqlite3.deserialize）。在仓库根目录打开 PowerShell：

```powershell
Set-Location research/ora-001
py -3 tooling/coverage.py --check
py -3 tooling/validate.py --release
```

两个命令只用标准库，已交付的 ledger 和日志足以复核。解开 ledger/source-and-disassembly.zip 即可按台账路径查文本。要查看 SQLite 数据库，可执行：

```powershell
py -3 -c "import gzip,pathlib; pathlib.Path('ora.sqlite').write_bytes(gzip.decompress(pathlib.Path('ledger/audit.sqlite.gz').read_bytes()))"
```

## 准备游戏环境

需要 Java 8 运行游戏、JDK 17 编译独立夹具、原始 MFQM 1.1.1 JAR。先用 Minecraft 官方启动器安装并启动原版 1.7.10，再安装 Forge 10.13.4.1614 客户端及其依赖。准备 Forge universal JAR、1.7.10 客户端 JAR，以及 Mojang 发布的 1.7.10 服务端 JAR。后者 SHA-1 为 `952438ac4e01b4d115c5fc38f891710c4941df29`。准备脚本按 lab/runtime-files.csv 校验 47 份 Java 运行文件；缺少依赖时会给出具体路径。脚本从 vanilla version JSON 核对当前操作系统的 native 分类包并解压。也可用 `--natives` 指定已准备的本机 native 目录。

在 research/ora-001 下执行，Java、Forge 和 MFQM 路径换成本机实际文件：

```powershell
$mc = "$env:APPDATA\.minecraft"
$jdk = 'C:\Java\jdk-17'
$java8 = 'C:\Java\jre8\bin\java.exe'
$mfqm = 'C:\Mods\MoreFunQuicksandMod-1.1.1-1.7.10.jar'
$forge = 'C:\Mods\forge-1.7.10-10.13.4.1614-1.7.10-universal.jar'
$server = 'C:\Mods\minecraft_server.1.7.10.jar'
py -3 lab/prepare_runtime.py --forge "$forge" --vanilla "$mc\versions\1.7.10\1.7.10.jar" --libraries "$mc\libraries" --assets "$mc\assets" --version-json "$mc\versions\1.7.10\1.7.10.json" --output private/runtime
if ($LASTEXITCODE) { throw 'Runtime verification failed' }
$common = @('--jar', $mfqm, '--java', $java8, '--javac', "$jdk\bin\javac.exe", '--runtime', 'private/runtime')
```

运行专服即表示需先阅读并同意 Minecraft EULA；同意后才传入 `--accept-eula`。每个输出目录须为新目录。专服只监听回环接口。下例先创建固定种子实验世界、保存副本，再用该副本启动集成客户端：

```powershell
py -3 lab/run.py @common --mode server --server-jar "$server" --accept-eula --out private/run-server-a --save-template private/seed42
if ($LASTEXITCODE) { throw 'Server experiment failed; see game.log' }
py -3 lab/run.py @common --mode server --server-jar "$server" --accept-eula --out private/run-server-b
py -3 lab/compare.py private/run-server-a private/run-server-b
py -3 lab/run.py @common --mode client --template private/seed42 --input-smoke --out private/run-client
py -3 lab/run.py @common --mode server --server-jar "$server" --accept-eula --trace --out private/run-jdi
```

成功运行保留 game.log、ticks.csv、shapes.csv；调试运行另有 branch.trace。若启动失败，先检查原始 SHA、Java 版本及 native。空白客户端首次启动曾超时，使用专服生成的副本已在 Linux 复测。用户世界及原始 JAR 不参与清理。

## 从原 JAR 再生成全量审计

使用 JDK 17、Python 3.11+、仓库固定的 jawa 2.2.0，以及 ledger/provenance.json 中按 SHA-256 指定的工具包。CFR 为 org.benf:cfr:0.152，Vineflower 为 org.vineflower:vineflower:1.11.2，Procyon 为 org.bitbucket.mstrobel 的 procyon-core 和 procyon-compilertools 0.6.0；MCP 别名表取自 Forge Maven 的 de.oceanlabs.mcp:mcp_stable:12-1.7.10。原始符号始终保留。下载工具后校验哈希，本地工具目录可自行命名，下例假定为 C:\ora-tools。

```powershell
py -3 -m venv private/venv
$py = 'private\venv\Scripts\python.exe'
& $py -m pip install -r ../../reconstruction/tooling/requirements.txt
$t = 'C:\ora-tools'
& $py tooling/disassemble.py --jar "$mfqm" --jdk "$jdk" --cfr "$t\cfr.jar" --vineflower "$t\vineflower.jar"
if ($LASTEXITCODE) { throw 'Disassembly failed' }
& "$jdk\bin\javac.exe" -cp "$t\*" -d private/tool tooling/ProcyonCheck.java
& "$jdk\bin\java.exe" -Xmx1300m -cp "$t\*;private/tool" ProcyonCheck "$mfqm" private/procyon MoreFunQuicksandMod/main/blocks/BlockMoor MoreFunQuicksandMod/main/blocks/BlockMorass MoreFunQuicksandMod/main/blocks/BlockMud MoreFunQuicksandMod/main/blocks/BlockSoftQuicksand MoreFunQuicksandMod/main/liquids/BlockBog MoreFunQuicksandMod/main/CustomWorldGen
& $py tooling/audit.py --jar "$mfqm" --mapping "$t\mcp.zip"
if ($LASTEXITCODE) { throw 'Audit failed' }
& $py tooling/reports.py
& $py tooling/coverage.py
& $py tooling/validate.py
```

重建脚本会更新当前研究目录中的输出，请在工作副本中运行。静态生成器读取随交付保留的 logs 目录以关联已执行的实验。自行追加样本时，应同时保留完整成功/失败日志和实验参数，覆盖率只按去重的方法或边计数。Windows 命令已提供；本次实际构建、游戏启动、调试和阶段复验均在 Linux 完成。
