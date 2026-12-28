# DEV-009-R1 测试记录

范围 PARTIAL。Java 17、Forge 47.2.0，公开与私有实验包。未合并。安装见 [QUICKTEST](QUICKTEST.zh-CN.md)，代码对照与限制见 [说明](README.zh-CN.md)。

## 复跑

仓库根目录先读 AGENTS.md。以下 Linux 命令使用已有离线缓存与 Gradle 8.1.1。测试用独立工作目录。请勿用重要世界。

```bash
cd forge-1.20.1
base=(--offline --no-daemon --max-workers=2 -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle)
gradle "${base[@]}" -I ../dev-009-r1/client.gradle clean test build reobfR2aFixtureJar
# 先保存 build/libs/*experiment007pair.jar。另一个 fixture 仅供隔离测试。
for mode in absent true false; do
  dir=$(mktemp -d)
  printf 'level-type=minecraft:flat\nlevel-seed=1701\n' > "$dir/server.properties"
  (unset JAVA_TOOL_OPTIONS
   if [ "$mode" != absent ]; then export JAVA_TOOL_OPTIONS="-Ddev009.originalSurface=$mode"; fi
   gradle "${base[@]}" -x downloadAssets -I ../dev-009-r1/tests.gradle runGameTestServer -Pphase7GameTestDir="$dir")
done
cd ..
python dev-009-r1/check.py
PYTHONPATH=reconstruction/tooling python dev-009-r1/update.py
python reconstruction/tooling/validate_database.py --repo-root . --out-dir reconstruction --verify
python reconstruction/tooling/report_coverage.py --out-dir reconstruction
```

云端另用临时 init 脚本将部分 buildDir 移至内存盘，三个最终测试目录分别以 absent/true/false 命名。tests.gradle 仅用于 GameTest，严禁分发其构建物。client.gradle 的 trial 代码只在独立测试模组中。打包验证用实际 JAR 解压、CRC 和内容比对。Linux 私有构建按 CMD 的 python 导入、--verify 和 Gradle clean jar -PmfqmOriginalAssets 路径验证，375 文件逐字节匹配，原始 JAR 导入前后 SHA-256 一致。Windows CMD 本身未运行。

## 失败记录与证据边界

- logs/r91a 中 65 项有 1 项失败。下层边缘 0.51 对应上层相对高度 −0.49，测试先前漏算。明确布置下层侧空并按上下层分别断言。
- r91b 有 2 项失败。湿泥炭放置后 0→1–4 在加水之前发生，改为先断言初始化，再严格比较冲水前后状态与掉落。泥潭湿度不属于贴图身份，保留所有世界状态验证，仅对纹理往返剔除非视觉属性。未修改旧网络槽位。
- r91c 的 ecology 2 未转 9，未记录当时亮度，不能确认原因。增加光源、等待 12 刻并断言实测亮度。正式复测保留上方石头对照。ECO91 使用受控更新、HARVEST91 调用战利品表和采集回调，不是人工持续挖掘。
- 最初临时内存盘的测试夹具跨进程不可见，改在本地 build 目录重新生成。公开客户端首轮用提交 96d5ba6 的夹具。玩家在测试台继续前进后跌落死亡，重生后清零不能证明水洗。私有复测夹具增加防护、独立泥浆单格和停止输入条件。只对 TrialFour 临时副本启用 -Dtrial91=true、短测参数和配套 r2a-fixture。每段开头传送到测试点，攀爬期间只输入前进。CLIENT91 字段依次是集成服计时、脚底 Y、Z、泥浆 0 档像素数和总脏像素数，可能重复或跳号。SERVER91 是每 10 刻脚底 Y 和相对 Z。离线认证和 Forge 版本查询警告见脱敏日志。
- 原版 1.7.10 重放、Windows 手动验证、女仆/YSM、多人、旧 P6 实际退出重进与卸载区块、全套自然天气和种花概率均 NOT_RUN。旧任务验证为序列化往返与计划刻结算。现代测试不计入原版动态覆盖。矩阵 3510 行、2321 未映射，案例 73→77，未提高原版验证计数。

## 已执行

- clean test build 和独立 reobfR2aFixtureJar 成功。54 项单元测试，0 失败、0 错误、0 跳过。公开成品 642 条目、214 个类，未发现第三方包、PNG、OGG、嵌套 JAR、trial、EcologyTests 或独立夹具命名空间。与私有成品 214 个类逐字节一致。保留项目原有内置 GameTest 类。
- absent、true、false 各 67/67 通过。同种子超平坦布场的 108 条泥浆、9 条草面、20 条采集记录在去除测试启动刻后逐组相同。11 项生态断言含干燥、上水、邻草、岩浆、遮挡与恢复、湿泥炭下落、Moor 成熟与下层、草成熟和立即判定。强制随机仅验证对应分支。
- 公开实验 JAR 的 Forge 客户端＋集成服，客户侧采样 395 条、49 次无跳跃主动攀升记录。沿正 Z 前进，服务端第 110、120 刻分别为 Y=220.46685、220.50，第 170、180、190、200、210 刻为 220.50、220.56604、220.62866、220.69129、220.70，越过第二道边。首轮死亡后数据不计入清洗验收。
- 首轮私有包安全复测（夹具 59db755），独立第一泥浆、石岸，Y=220.70，depth=0 脏像素 0→192。换到中心后合计 552，入水依次 552、504、456、408、360、312、264、216、168、120、72、24、0。取自客户端 PixelSkin.mask，不代表肉眼或 YSM 验收。第一道边前传送后曾短暂高于 220.50，尚未触及第二道边就停止输入，故这一趟未激活攀爬。尝试下雨时 Y=220 实际 isRainingAt 为 false，不能算雨天通过。
- 最终私有包复测（private-wall，成品不变），夹具延长稳定时间，沿正 Z 前进通过两级边界。无跳跃攀升 82 条，服务端 Y 第 270、320、340、380 刻分别为 220.30961、220.50、220.50、220.70。相对 Z 从 0.70 到 2.1644，停止后至 420 刻保持 220.70。Y=−55 露天点实测下雨、晴天各直接调用一次随机更新，湿度 0→8→6。未将受控调用当作自然频率。测试点传送后的短暂位置调整没有作为稳定攀升证据。
