# DEV-009-R2 测试记录

环境为 Java 17、Gradle 8.1.1、Forge 47.2.0。原版依据为历史字节码和 CFR 的交叉核对。未运行 1.7.10 原版、Windows CMD、客户端自由操作、YSM、女仆或联机。现代测试不计入原版动态覆盖。行为案例 77 → 79，原版回放通过数未增加。数据库校验 3510 行，未映射 2321，错误 0。

- 公开 clean test build 成功，JUnit XML 合计 54，失败、错误、跳过均为 0。公开包无 PNG、音频、内嵌 JAR、测试目录 trial 或 DEV-009 系列附加夹具。保留项目内置 GameTest。私有导入和复核各一次，原 JAR SHA-256 前后相同。Linux 等效私有构建成功，375 份文件逐字节匹配，包含 136 PNG。私有包未提交。
- 成品核查最初误将基线内置 GameTests 一并判为新增夹具，修正为识别三套额外夹具。二进制比较发现四个类变更。javap -p -c 确认 MoorBlocks 外类与 WetPeat 指令相同，实际逻辑差异仅在 Mire、MoorSurface。两种成品 214 类相同，重混淆入口 m_7892_ 仅调用一次 mireContact。R1 成品无此调用。
- 诊断开启的首轮 70/70。附加三项服务端 GameTest。MireMatrix 直接驱动猪的上一位置、速度和时钟，每次 nextInt 返回 0。每行按直接相邻、隔一格、隔两格排列。源 m=10，目标 variant=0。数字为作用后的目标状态。

|条件|刻|相邻|隔一格|隔两格|源湿度|
|---|---:|---:|---:|---:|---:|
|静止未到周期|127|0|0|0|10|
|静止到周期|128|9|0|0|11|
|行走 ΔX=0.125|16|9|0|0|11|
|跳起 ΔY=0.25|8|9|0|0|11|
|坠入 vy=−0.2|1|9|0|0|11|

MireTargets 验证 15 → 13、已损草面转湿度 10、正邻 6、对角 3、已有 8 保持。抽签上界序列在日志中为连续数字。受控测试不测自然概率。

MireCrossing 使用游戏世界随机源、猪和原生 move，非玩家自然行走。每次重置起点，令 ΔX=0.4、速度 Y=−0.4，至多 32 次。首轮 tick 141，entity 400，X 包围盒约 [159.45,160.35]，Y 来源 −55，Z 来源 137。第 4 次移动 X=159 的 changes=0，X=160 的 hits=120、changes=8，实际东侧 X=161 草面变 9，X=162 未变。四次移动均在同一测试刻内，不能用于推算自然通过时间或概率。见 [提取记录](logs/contact.txt)。

第二轮不设置诊断参数，71/71 通过。新增 Forge FakePlayer，ΔX=0.03125、周期 24。第 23 刻无抽签，第 24 刻来源湿度仍为 10，东侧草面 7 → 9。第 32 刻只转头不触发。原生 move 跨格测试本轮第一次命中。

日志保留平坦地图缺省 layers、离线更新与公钥请求失败、关服配置跟踪异常等信息。未把这些环境异常认定为游戏兼容测试通过。

## 复跑

从仓库根目录开始。云端用独立临时 buildDir 与已缓存依赖，下面可用本地默认 buildDir。测试夹具仅在测试命令加入，勿将该次输出装入游戏。
```bash
cd forge-1.20.1
args=(--offline --no-daemon --max-workers=2 -x downloadAssets -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle)
gradle "${args[@]}" clean test build
for trace in true false; do
  dir=$(mktemp -d)
  printf "level-type=minecraft:flat\nlevel-seed=1701\n" > "$dir/server.properties"
  JAVA_TOOL_OPTIONS="-Ddev009.mireTrace=$trace" gradle "${args[@]}" -I ../dev-009-r2/tests.gradle clean runGameTestServer -Pphase7GameTestDir="$dir"
done
cd ..
python dev-009-r2/check.py
PYTHONPATH=reconstruction/tooling python dev-009-r2/update.py
python reconstruction/tooling/validate_database.py --repo-root . --out-dir reconstruction --verify
python reconstruction/tooling/report_coverage.py --out-dir reconstruction
```
