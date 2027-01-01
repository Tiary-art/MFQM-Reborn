# DEV-004-R6 复现与代码边界

参照 R4 与 R5 的离线 Forge 47.2.0 测试环境。只使用临时单人世界。夹具会清空背包、修改世界、传送玩家及自动退出，严禁装进日常实例。

## 构建与离线检查

```sh
cd forge-1.20.1
gradle --offline -I ../dev-004-r6/init.gradle clean test jar
gradle --offline -I ../dev-004-r6/init.gradle reobfR2aFixtureJar
gradle --offline -I ../dev-004-r6/init.gradle build runGameTestServer -x downloadAssets -Pphase7GameTestDir=/tmp/test6
gradle --offline -I ../dev-004-r6/init.gradle jar -PmfqmOriginalAssets="$RES"
cd ../dev-004-r6
javac -d /tmp/unit6 java/Rates.java ../dev-004-r2/java/Limit.java RateTest.java
java -ea -cp /tmp/unit6 dev004.RateTest
python packages.py mfqm-dev004r6-public-experimental.jar "$PRIVATE" "$RES/.mfqm-import-manifest.json"
python analyze.py
python speed.py
python lane.py
python check.py
python audit.py
sha256sum -c SHA256SUMS
```

Java 17、Gradle 8.1.1。预先保存第一步的公共包，避免同名私有产物覆盖。RES 指向本地私有资源目录。受工作盘空间限制，综合构建与私有验证另使用 Gradle 初始化脚本将 buildDir 指向 /dev/shm/g6build，GameTest 世界位于 /dev/shm/test6，已缓存资源，跳过下载。公共构建和测试夹具分别在原有 build 目录生成。所有公开客户端实验均加载实际重混淆公共包。公共包不包含夹具。

## 运动控制

仅在隔离构建中继承 R5 初始化脚本。客户端 MotionRuntime.prepare 计算原始 vy，保留原有入射公式，在控制器写入处记录实体、世界时间、目标和接触年龄。客户端 Entity.move 的 SELF 请求与记录匹配才允许改写。非匹配、正向外力、无接触、乘客、死亡、飞行、旁观和非单人本地玩家等排除。只换本次移动请求 Y，不重复设置速度，不写坐标。服务端继续使用原同步和落地检查。外部模组若早于 prepare 改写速度，仍受 R5 自身覆盖顺序影响，不能承诺识别同值外力。

- R5 当前 Limit.step 使用实际格深，0.5 至不足 1.5 格有助力。先走原有残余阻力、接近 1.5 的收尾及浅层交接，再对净正向结果乘一次 up。只沿用原有五种游泳介质与材料开关。
- 第四个有效接触准备刻起，若自主结果仍为负，按 down 缩放。前三刻入射不缩放。R6 持续下陷和贴壁依赖 SinkingMedium 接触，显式传 dev004.materials 会限制范围。多介质取既有 ContactSampler 选中的主材料，不叠加方块回调。
- 当前未舍入 HUD 深度为 clamp((主表面−脚底)/当前身体高度,0,1)。攀爬上限为 v×up×clamp((0.75−深度)/0.5,0,1)^p。由输入和偏航转世界方向，与碰撞盒实际侧面比对，容差 0.00001 格。排除介质、空气、可替换对象、流体主材料与普通水、岩浆状态。贴墙并按空格时取两项正向上限较大者。头顶新扫过空间受阻时本次攀爬不推进，持续推墙可保持原高度，松开恢复下沉。
- 仅在 Entity.collide 的 getStepHeight 取值处按本地非流体介质状态将本次步高归零。没有永久修改属性或全局禁用台阶。实际位移仍走原生碰撞。完全出界恢复步高。
- R5 的 Horizontal、Drag、气泡、氧气、画面等源码继续从既有阶段引入。N 状态显示的上限不等于实际位移。R5 输入临时系数 0.20 未修改。

## 客户端记录

每次将同一测试世界副本还原为 TrialFour，开启命令。使用 Xvfb 1024×768、视距 4、模拟距离 5，--quickPlaySingleplayer TrialFour 和 README 参数。R5 传相同参数，忽略新选项。

1. 增加独立 R6 夹具和 -Dr6.wall=true。每段 36 服务端刻，第 0 刻铺设材料，第 0–15 刻双端定位，13 刻起提供按键，16 刻起不再定位。最后 escape 额外观察 150 刻。脚底基准 Y=151−指定格深，正前方墙面 Z=19，起点约 Z=18.70。只在测试准备期写坐标。屋顶底面 Y=152，初始脚底 Y=150.2。移动统计从段内第 20 刻起，只统计相邻玩家刻。speed.py 从解除定位起按场景和相同前一帧格深配对，并核对 R6 请求与最终位移，报告有效对，不把单点当作全轨迹复原。
2. 同一夹具单独启用 -Dr5.lane=true，按 R5 的三材料黑曜石通道协议复测，与 ../dev-004-r5/crossings.csv 比较。通道中心沿 +Z 前进，测距 1 格。未跨线保留位移。贴墙试验与沿通道试验独立，不能把攀出墙顶耗时作为穿过介质耗时。
3. 视觉回归换成 R4 的 EyeTrial，使用 -Dr4.eye=true 和 -Dr4.out=已有截图目录。见 ../dev-004-r4/REPRODUCE.zh-CN.md 的 view 组。原始客户端输出筛选 W6、R6、R5、R3、E4 及 D4 MOVE 行。路径及行末空白可归一化。

W6 C/S 依次是端、服务端场景序号、场景名、实体刻、XYZ、格深、HUD 比例、速度 Y、水平和垂直碰撞、疾跑、前进和横向输入以及脚底方块。W6 PROBE 为采样时的前墙与水状态。R6 MOVE 是实体刻、材料、格深、HUD 比例、准备 Y、请求 Y、R5 候选、攀爬上限、是否匹配、是否稳定期、空格、攀爬激活、输出 Y、非流体条件、向墙推进条件、偏航。早期 initial 日志没有末三列，不用于最终验收。

## 补测

首次墙面运行后发现客户端采样重复、部分材料无推进及屋顶下交替移动，保留 logs/initial5.log 与 initial6.log。第二次采用 WallKeys 每玩家刻去重、双端对齐、仅检查新增头顶体积。期间有一次重排代码遗漏局部变量导致编译失败，保留 intermediate-failure.log，已修复。第二次仍观察到准备期跨端位置差异。boundary.py 对普通流沙用 151 减去 move 入口深度还原移动起点，分别报告前一刻末、本次移动起点、本次请求及最终坐标。该计算只用于此固定表面场景。

另增独立 PointTrial 夹具，正常运行时不要加载。测试时仅加 -Dr6.point=true，不能同时开墙面、通道或眼位夹具。每个场景 25 个服务端刻，客户端 PlayerTick START 高优先级将玩家定位到指定起点，清初始速度并设置输入，END 读取真实 Y 差。第 10 刻起的样本用 point.py 按场景报告中位数、最小值及最大值。每次测量前独立重置，只能证明局部位移，不证明连续攀升。Depth 0% 在严格无浸入时不触发，曲线最大值见离线表。以实测接触深度为准。资源受限时曾主动停止补测夹具的 Gradle 进程，单独重试，不视为客户端失败。

额外统计命令在本目录执行。

```sh
python boundary.py
python point.py
```

## 微位移修订

前一实验包 SHA-256 为 `9c7b4e29a6739803dd406e3c08ca64c241b27bc23abac28a7dbea400dbf97c78`。logs 下无 final- 前缀的实机日志来自该轮、早期失败或 R5 对照。保留 r6.point6 和 retry-r6.point6 的原始记录。客户端实际在 70%、74% 贴墙时申请正向推进，裁剪后只剩垂直分量，实际位置未变。

复查 Minecraft 1.20.1 客户端 SRG 版。用 javap -p -c 检查 net.minecraft.world.entity.Entity.m_6478_。PC 136 调用长度平方，PC 142–148 比较局部槽 4 和 1e−7。低于阈值跳过坐标更新。70% 和 74% 的曲线分别约为 0.0000625 和 0.0000025 格/刻，平方均小于阈值。最终构建仅对本地有效攀爬请求同一 Vec3 对象，且原生裁剪后的 Y 仍为正且不大于请求时，在该处用零作为最小平方阈值。保留 PC 93 处的黏滞速度判断、碰撞解算及非攀爬移动。未改变向服务器发包的距离或时间阈值。微位移可能间隔多个客户端刻才同步，尚未验证长时间跨端误差。

final- 开头的日志为该修订后的重跑。重复上述定点、墙面与通道流程，用包含 PointTrial 的最终夹具逐组单独开关。固定点记录的 0 号用例在加载初期偶有空格请求未进入实际移动，须检查 R6 MOVE 的 jump 字段。active 表示选择了贴壁通道，不保证发生了实际位移。请比较 P6 的 END−START。运行以下命令分别输出前后两组统计。

```sh
python point.py
python point.py --final
python verify_points.py
python analyze.py --final
python boundary.py --final
python lane.py --final
python check.py --final
```
