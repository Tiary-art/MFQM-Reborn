# 复现与日志字段

基线为 #29 合并提交 ab9b3146d066dcf37f5565268d71afc8295b1ebe。R4 清单已校验。测试只对临时本地副本运行。下列夹具会清空背包、替换地形、移动玩家并自动退出。

## 原版

使用已有 ORA-B 离线运行库和 ORA-D 客户端夹具。环境需兼容 JRE 8、JDK 17 编译器、Python 3 和显示器。Linux Xvfb 1024×768，ALSOFT_DRIVERS=null。原件 SHA-256 为 2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b，仅本地读取。每次用独立输出目录。三组依次不设置环境变量、设置 R5_RESET=1、同时设置 R5_RESET=1 和 R5_SHORT=1。

```sh
python dev-004-r5/original.py --mode client --java "$JRE8/bin/java" --javac "$JAVA_HOME/bin/javac" --runtime "$PWD/research/ora-001/private/prepared" --jar "$ORIGINAL" --out "$OUT"
```

保存 observation.json 为 logs/old.json、reset.json、shortold.json。每行从零起依次为端、服务端序号 n、客户端计数、世界时间、XYZ、速度 XYZ、落地、跌落距离、潜行、AABB 脚底、起点底格类、纳秒时间、指令、偏航、骑乘、死亡。采样点为 END，输入指令控制下一刻。客户端与服务端读共享序号，无法等同于一一配对的网络包。底格类型不能证明整条通道同一材质。原版没有逐帧渲染液面数据，铺设顶界只能用作名义深度参考。

## 现代

Java 17、Gradle 8.1.1、Forge 47.2.0。需要已经缓存依赖。保留公共产物副本后再构建私有版，二者输出路径相同。

```sh
cd forge-1.20.1
gradle --offline -I ../dev-004-r5/init.gradle clean test build reobfR2aFixtureJar
gradle --offline -I ../dev-004-r5/init.gradle test build runGameTestServer -x downloadAssets -Pphase7GameTestDir=/tmp/r5gtest
gradle --offline -I ../dev-004-r5/init.gradle jar -PmfqmOriginalAssets="$RES"
cd ..
python dev-004-r5/packages.py dev-004-r5/*.jar "$PRIVATE" "$RES/.mfqm-import-manifest.json"
javac -d /tmp/r5unit dev-004-r5/java/Drag.java dev-004-r5/DragTest.java dev-004-r2/java/Limit.java
java -ea -cp /tmp/r5unit dev004.DragTest
python dev-004-r5/analyze.py
python dev-004-r5/audit.py
(cd dev-004-r5 && sha256sum -c SHA256SUMS)
```

R4、R5 各用公共 JAR 和额外的 build/libs/*r2a-fixture.jar。每次从同一份开启命令的测试世界还原到 TrialFour，视距 4、模拟距离 5，游戏参数 --quickPlaySingleplayer TrialFour。使用 README 的 JVM 参数，另加 -Dr5.lane=true。短程另加 -Dr5.short=true。R4 忽略新策略参数。首轮结束后只增加夹具短程开关并重新运行 reobfR2aFixtureJar，未更换公共包。保留 stdout 中以 R5、R3、D4 MOVE 起始的行至 logs/modern4.log、modern5.log、short4.log、short5.log。

R5 C/S 逐刻列依次为端、服务端编号、实体刻、纳秒、XYZ、速度 XYZ、采样表面、深度、水平/垂直碰撞、前进输入字段、疾跑、生命、姿态、脚底状态。R5 INPUT 记录新增输入写入，非所有原生速度写入。服务端看到的前进字段不代表客户端物理按键。R3 记录为保留的气泡诊断。GameTest 日志将本机路径替换为占位并修剪行尾空白。

## 场地与计时

复用一个黑曜石封闭测试槽，内部宽 3、长 7，底板 Y=149。相对坐标 X 从 −1 到 1，Z 从 −1 到 5，材料在 Y=150 或 150、151，默认状态。起始位置为中心列第二格中心，朝 +Z。原版以出生格为原点，现代为 (20,18)。生存、空手无装备，无主动药水，不按跳跃、潜行、疾跑。游戏内产生的效果正常生效。各轮不强制清除内部受困记录，不锁速度，不锁 Y。

- 常规组每段 180 服务端刻，第 10 刻传送到 Y=150.01，第 30 刻起前进，目标 1 格。普通、Bog、干流沙各一层、两层，循环两遍。原版 reset 组改为先清空，第 3 刻重铺并从 Y=150 开始。
- 短程组单独测普通流沙，一层、两层各两轮。先清空，第 3 刻重铺，第 10 刻传送到 Y=150，第 60 刻开始前进，每段 300 刻，目标 0.25 格。选择短程是因常规组多数未通过，不能与 1 格成绩混用。
- 从客户端首次到达输入窗口的采样到首次跨线，按本地刻计数与单调时钟分别记录。TIMEOUT 仅给出观察时长及净位移。START 表示起点偏移超过 0.01 格或采样晚于窗口起点 4 刻，HEIGHT 表示短程起始高度偏差超过 0.01，MATERIAL 表示材料不符。serverCrossTicks 以服务端窗口为基准，OFFSET 排除服务端起点偏差。serverTPS 是窗口内测得的有效速率，追帧可短时高于 20。tenthTicks 是辅助观察 0.1 格的计数。未测真实用户赛道或远程联机。

运行 python dev-004-r5/check_sites.py 核对历史库内 14 项水平字段写入。运行 python dev-004-r5/regression.py 检查输入、气泡事件与 R4 夹具结果。额外的 eye 回归改用 R4 的 EyeTrial 独立夹具、R5 公共包、temporary 模式及 R4 的 view 参数，详见 ../dev-004-r4/REPRODUCE.zh-CN.md。过滤规则沿用 R4 并额外保留 R5 INPUT。测试夹具绝不放入用户包。
