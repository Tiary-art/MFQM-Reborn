# 构建与复现

基于 R6 合并分支。只运行一次性离线世界，路径末段必须为 TrialFour。夹具会修改地形、传送、清空背包并退出游戏，勿在日常实例安装。Java 17、Gradle 8.1.1、Forge 47.2.0。公共包只含实验 mod，走入工具位于单独 r2aFixture 源集。

```sh
cd forge-1.20.1
gradle --offline -I ../dev-005/init.gradle clean test build -x downloadAssets
cp build/libs/*experiment005.jar /tmp/public005.jar
gradle --offline -I ../dev-005/init.gradle jar -PmfqmOriginalAssets="$RES"
python ../dev-005/packages.py /tmp/public005.jar build/libs/*experiment005.jar "$RES/.mfqm-import-manifest.json"
gradle --offline -I ../dev-005/init.gradle runGameTestServer -x downloadAssets -Pphase7GameTestDir=/tmp/test005
cd ../dev-005
javac -d /tmp/testflow java/Flow.java FlowTest.java
java -ea -cp /tmp/testflow dev004.FlowTest
python summarize.py
python verify.py
python matrix.py
python nested.py mfqm-dev005-public-experimental.jar
python audit.py
sha256sum -c SHA256SUMS
```

本机使用缓存，正式验证额外通过 -I /tmp/ram6.gradle 将 buildDir 指向内存盘，内容为 `beforeProject { p -> p.buildDir = new File('/dev/shm/g6build') }`，GameTest 工作目录亦在内存盘。RES 为用户私有导入输出，见 build-local.cmd。先保存公共包，防止被同名私有文件覆盖。验收脚本按逻辑数据比较，独立打包产生的时间戳可能不同。audit.py 对比当前 Git 索引与固定基线，须在完整 Git 分支执行。资料库历史附件不在新增清单。

## 实机夹具

Forge 正式客户端以 Xvfb、1024×768、集成服、离线账号和公共包运行。复制干净的临时世界到 saves/TrialFour，安装同一次 build 的重混淆 fixture 与实验包。使用 README 的 JVM 参数，附加以下某一行。不同任务不可叠加，关闭其他自动实验开关。使用 --quickPlaySingleplayer TrialFour 直接进世界。保留标准输出，按原始行首筛选 W5、E5、R6 MOVE、R5、R3 CREATE、P6、W6、E4 后 gzip -n。日志是筛选后的真实记录。R6 的回放工具如需明文可 gzip -dc 解压至临时目录。

```
-Dwalk=true
-Dwalk=true -Dwalk.length=145 -Dwalk.ids=quicksand,soft_quicksand,bog -Ddev005.acceleration=A
-Dwalk=true -Dwalk.length=155 -Dwalk.ids=quicksand,soft_quicksand,mud,bog,morass,sinky_liquid
-Dwalk=true -Dwalk.length=135 -Dwalk.ids=dry_quicksand,jungle_quicksand,mire,wet_peat,brown_clay,sinking_clay,wax,soft_snow,soft_gravel
-Dwalk=true -Dwalk.length=135 -Dwalk.ids=tangle_root_moss,dense_webbing,larvae,corrupted_sand,swallowing_flesh,sinking_rug
-Dwalk=true -Dwalk.length=130 -Dwalk.ids=quicksand,soft_quicksand,mud,bog,morass,dry_quicksand,jungle_quicksand,mire,wet_peat,brown_clay,sinking_clay,wax,soft_snow,soft_gravel,tangle_root_moss,dense_webbing,larvae,corrupted_sand,swallowing_flesh,sinking_rug,liquid_mire,stable_liquid_mire,sinking_slime,mucus,tar,acid,slurry,honey,liquid_chocolate,sinky_liquid
-Dwalk=true -Dwalk.mix=true -Dwalk.run=true -Dwalk.length=150 -Dwalk.ids=quicksand,bog
-Dr6.point=true
-Dr6.wall=true
-Dr5.lane=true -Dr5.short=true
```

r6、A、A2、A3 为首行，fixed 为第二行但每组 180 刻，fixed3 为第二行。A4、B、C 依次为第三、四、五行。all 使用第六行但长度 125，final 使用 130。mix 的 Z≥25 为 Mud。point 每刻重置起点，用于局部位移，不证明连续行为。eye 使用独立 R4 夹具替换 Walk 夹具并按 R4 文档运行。W5 未对原生每个字段写入插桩，E5 记录新控制器出口。操作系统时间不作 TPS 固定假设。

Walk 沿 +Z，起点 (20.5,151,16.5)，Z=20 至不足 45 为两层介质，X=18 与 22 为黑曜石侧墙，Z=45 封堵。服务端场景刻 8 放人，32 起前进。无装备、清效果、生存。重新布场早期可能还在上一个场景，统计先找复位坐标，再按实际脚底材料、前进输入及连续客户端刻筛选。walk.csv 以首次满足条件的已接触相邻刻为首步，低表面并非同一初始高度。at5Tick 为玩家实体刻编号，zFromEdge5 是相对通道边缘的有符号距离，空白表示观察窗内未跨线。混合场景要直接查看 W5、E5 的实际材料，表格仅分析原起始材料。

- W5 依次为端、场景时钟、实体刻、目标材料、Z、Y、速度Z/Y、表面、格深、归一深度、接触数、前进、速度属性、接地、水平碰撞、实际材料、X、速度X、氧气、疾跑。
- E5 依次为端、实体刻、实际材料、归一深度、入射状态、入射年龄、加速度、权重、上一水平位移、原 X/Z、候选 X/Z、Y 请求、动态保留率、接触数。客户端与服务端的实体刻不能直接当作同一时刻。
- 其余字段见 R6 复现文档。flow.log 为离线速度比、加速度、姿态高度、达到 5% 所用步数、最后深度和最后步长。它不计入游戏实测。

每次开全新实例并只装一种夹具。eye 使用 -Dr4.eye=true -Dr4.out=已有截图目录。eye-timeout 为前次异常退出筛选日志，不用于帧统计。wall.csv 使用与 R6 相同的场景窗（场景时钟模 36 ≥20 或时钟 ≥972），保留异常位移。短程只和 dev-004-r6/logs/short6.log 比较。handoff.csv 中 offset 0 为首次跨线的实际出口刻。verify.py 的点位比较针对初版 D。
