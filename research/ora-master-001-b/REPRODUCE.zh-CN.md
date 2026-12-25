# 阶段 B 复现

在本目录使用 Python 3.11+，保持断言启用。先按[原版环境说明](../ora-001/REPRODUCE.zh-CN.md)准备私有运行时。原始 JAR SHA-256 为 `2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b`。运行器核验依赖、服务端和输入，复制到新的临时目录，退出时复核 JAR。以下 PowerShell 命令对应本次九轮参数。专服参数仅在已接受 Minecraft EULA 时使用。输出目录必须不存在。客户端需要图形环境，本次使用 Xvfb。

```powershell
$common = @('--java','C:\Java\jre8\bin\java.exe','--javac','C:\Java\jdk-17\bin\javac.exe','--runtime','..\ora-001\private\runtime','--jar','C:\Research\MFQM.jar','--server','C:\Research\minecraft_server.1.7.10.jar')
$server = @('--mode','server','--accept-eula')
py -3 lab/run.py @common --mode client --out private/client-default
py -3 lab/run.py @common --mode client --out private/client-off --config lab/switches-off.cfg
py -3 lab/run.py @common @server --out private/server-default
py -3 lab/run.py @common @server --out private/server-off --config lab/switches-off.cfg
py -3 lab/run.py @common @server --out private/server-spawn-off --config lab/spawn-off.cfg
py -3 lab/run.py @common @server --out private/server-detail-default --details
py -3 lab/run.py @common @server --out private/server-detail-spawn-off --details --config lab/spawn-off.cfg
py -3 lab/run.py @common @server --out private/server-conflict --config lab/conflict.cfg
py -3 lab/run.py @common @server --out private/server-air-off --config lab/air-off.cfg
```

每轮对比 game.log 中的 ORA_B_COMPLETE、effective.cfg 和 observation.json。首批五轮之后探针增加可选明细，随后对探针排版，日志源行号随版本变化。日志含 FML 签名提示、空世界缺名单、客户端 Twitch 和音频初始化错误。客户端使用静音模式。测试仅依赖成功加载、采样和正常退出。实体行依次为注册名、类、局部 ID、跟踪范围、更新间隔、速度同步。fields 为最终静态基本类型字段。物品行末布尔值表示 ItemBlock。流体行为字段、名称、实例一致性、绑定方块。创造栏位置从 1 起算。

下列离线命令使用提交的 logs。复测时在单独工作副本内改用新采样。Python 生成器读取既有基线 SQLite 和历史证据压缩包，保留原始数据。

```bash
(cd ../ora-master-001 && sha256sum --check --quiet SHA256SUMS && python tooling/progress.py)
python tooling/config.py
python tooling/registry.py
python tooling/impacts.py
python tooling/methods.py
python tooling/verify.py
python tooling/test_import.py
sha256sum -c SHA256SUMS
```

仓库根目录另执行 `python reconstruction/tooling/validate_database.py --repo-root /workspace/r2a --out-dir /tmp/ora-r0-check --verify` 和 `python reconstruction/tooling/report_coverage.py --out-dir /tmp/ora-r0-check`。临时目录链接原 manifest 和 mapping，检查输出保留在临时 checks。现代运行时代码无变更，现代构建和 GameTest 未运行。

## 外部补充材料

复制 external/template.csv 到 private，UTF-8 编码。source 填写 A-001 至 A-014 或其他来源及修订号，release 固定 MFQM-1.1.1_MC-1.7.10。jar_sha256 见上。owner、name、descriptor、code_sha256 从 method-classification 原样复制。pc 是十进制指令开头，方法级留空。target 可填直接跳转目标。dimension 取 semantic、dynamic、decompile 或 port，status 取对应 ORA 枚举。topic 使用统一主题键，claim 保留原主张，evidence_file 填证据目录内相对路径，附 SHA-256 和 locator 页码或行号。

`python tooling/import_claims.py private/input.csv private/evidence private/review.sqlite`

整批校验后写入独立 SQLite。规范化整行 JSON 的 SHA-256 去重。相同方法、PC、目标、维度、主题的不同陈述或状态进入 conflicts 视图，可能只是措辞差异。来源及原文保留在 evidence.payload，统一 UNREVIEWED。与基线的语义冲突须人工复核。测试夹具在临时目录创建和清理。
