# DEV-006 复现

基线为 #33 合并提交 d4d4b1a0bee34406eea12a64ccfbc04f18db2e40。先校验 dev-005-r1/SHA256SUMS。使用 Java 17、Forge 47.2.0、Gradle 8.1.1。实际环境已有离线依赖和资产，另用临时 init 文件将 buildDir 指向 /dev/shm/g6build，未修改仓库 Gradle 工程。stage004 生成的源码在 forge-1.20.1/build/dev005src。每次保存输出再执行下一条覆盖同名包的任务。

```sh
cd forge-1.20.1
gradle --offline -I ../dev-006/init.gradle clean test build -x downloadAssets
cp build/libs/*experiment006.jar /tmp/public.jar
gradle --offline -I ../dev-006/init.gradle jar -PmfqmOriginalAssets="$RES"
python ../dev-006/packages.py /tmp/public.jar build/libs/*experiment006.jar "$RES/.mfqm-import-manifest.json"
gradle --offline -I ../dev-006/init.gradle runGameTestServer -x downloadAssets -Pphase7GameTestDir=/tmp/t006
gradle --offline -I ../dev-006/lab.gradle reobfR2aFixtureJar -x downloadAssets
gradle --offline -I ../dev-006/extra.gradle reobfR2aFixtureJar -x downloadAssets
cd ../dev-006
python verify.py
python scan.py
python audit.py
sha256sum -c SHA256SUMS
```

RES 指向已本地导入的私有资源。audit 读取 Git 索引相对基线的新增内容，须在本分支干净检出下运行。verify 汇总已有记录，缺文件时跳过对应组，必须同时核对清单及结果表。

## 客户端研究夹具

仅在独立研究实例使用。每次复制一份同种子临时平坦世界为 TrialFour，quickPlaySingleplayer 启动，Xvfb，1024×768，渲染距离 4，模拟 5，GUI 2，暂停失焦关闭。夹具会改变地形、规则、物品和位置。仅安装对应一个 fixture 和一个待测包，Forge 对照不装 MFQM。下列是相互独立的运行参数，公共测试附加 -Ddev006.bats=true -Ddev004.horizontal=temporary -Ddev004.natural=true -Ddev004.bubbles=true -Ddev004.swim=true -Ddev004.trace=true -Ddev004.coat=true，其余使用默认值。保存控制台以 TAB6、W5、H1、E5、F1、R6 MOVE、E4、BAT6、FIELD、DENY6 或 SAVE6 开头的行，gzip 压缩。日志不包含启动凭据。

- init.gradle 构建的独立 fixture。-Dtabs006=true 打开和重开创造界面。-DcolorTrial=true 依次跑普通流沙、白、红、黑，每种 8 场，每场 95 刻。0 石地疾跑、1 静止、2 前进、3 空格、4 贴壁、5 前进及空格、6 同时前进及空格并每 19 刻切换 7/6/5/6/7、7 创造。F1 给出材料、场、相对刻、服务端玩家刻、食物、消耗、Z、Y、疾跑。26 刻起计算位移。按服务端刻关联 H1。
- 同一 fixture 的 -Dwalk=true -Dwalk.length=155 -Dwalk.ids=列表，列表按 colors.csv 的 id 逗号拼接。疾跑改用 140 刻及 -Dwalk.run=true，顺序白红黑普通流沙白。W5 C 取时钟余数至少 32、Z 至少 19.69 的首个目标接触到首次深度至少 5%。使用客户端玩家刻，不用服务器时钟代替。
- extra.gradle 单独构建的 fixture。-Dwalk=true -Dwalk.ids=quicksand -Dwalk.mix=true -Dwalk.length=150 在 Z22 和 24 切色。-Dr4.eye=true -Dr4.out=空目录 使用 R4 眼部夹具。
- lab.gradle 单独构建的 fixture。-Dsave006=write 后使用同一世界 -Dsave006=read。蝙蝠使用 -Dbatlab=true -Dbatlab.material=true 或 false，Forge 和 R1 另加 -DlabWatch=true 加载同一探针。DEV-006 使用内部诊断，避免双计。不要在真实存档运行。

数据库工具从仓库根执行。先将 reconstruction 下的 manifest、mapping、checks 复制到独立临时目录，再运行以下命令。结果见 logs/database.log。

```sh
python reconstruction/tooling/validate_database.py --repo-root "$PWD" --out-dir /dev/shm/db
python reconstruction/tooling/report_coverage.py --out-dir /dev/shm/db
```

初版 extra 单独编译遗漏 @Mod 入口，cross 超时、mixed 停止，均无有效行。复测使用 init 的完整 fixture 保留入口及资源，将 extra 重混淆产物中 trial/Walk 和 trial/EyeTrial 及内部类覆盖到测试包。extra.gradle 已改为一起编译 src/r2aFixture/java。此变更后的独立构建命令尚未另跑。实验夹具从未写入 MFQM 成品。
