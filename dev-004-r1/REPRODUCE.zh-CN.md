# 复核方法与失败记录

## 版本与边界

基线 94563b2，已核对 #23、#24 合并状态。A 为 ORA-001 的 1.1.1 原件（2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b）。B 的确切用户构建 UNKNOWN，候选为 r2-arch-p6 本地私有版，不能用本轮 legacy 或任一留存包冒认。C 使用 #23 的公开包 195a371a3d03c857e229b8f6e7b7060c1e68a9de00db0a0c055879d007caffc7。R 为本轮 reference。Windows 私有构建与用户实际按键环境未取得，不作相同画面或手感结论。

## 原版与现代对照

1. 在本目录复用 ORA-D 说明的原版客户端、Forge 10.13.4.1614、JRE 8 与 JDK 17 和隔离 X 显示器。将原命令的 lab/run.py 换成 legacy/run.py，传入同一组绝对路径、--client、独立 --out 路径。仅在本人同意 EULA 后使用 --accept-eula。脚本以 B 的 runner 编译本目录 legacy/lab/RegistryProbe.java。两次分别输出 r1original、r1original2 子目录。原 JAR 只读，夹具仅驻留临时目录。
2. 在 forge-1.20.1 用 gradle --offline -I ../dev-004-r1/init.gradle jar reobfR2aFixtureJar。另开一次性集成客户端，单人世界目录名 TrialFour，装实验主包和单独 r2a-fixture 包。只在此副本加 -Dr1.matrix=true -Ddev004.trace=true -Ddev004.coat=true，R 设 -Ddev004.physics=reference，C 改用上一版主包并加 -Ddev004.motion=true。输出 mt-final.log、mt-C.log。落地对照另用新副本，删除 -Dr1.matrix=true，改用 -Ddev004.fixture=true（finaldrop.log）。夹具会重置位置、改方块和按键、退出进程，严禁加入用户实例。初版矩阵独立编译 Compare，后将 #23 Drop 加入夹具目录，互斥运行。
3. A 的中心 (1024,150,736)，现代 (20,150,18)。脚底初始高 154，中心偏移均为 0.5，介质顶格 Y=150，下方石基，四面石壁。试验用定位开始，非自然跳入。单层、三层、六层各按普通、松软、泥、Morass、Bog 顺序。每段 100 个服务端 tick，局部时标 0–34 静止、35–49 前进、50–74 长按跳跃、75–84 潜行、88 和 94 短跳。重定位不保证初速、随机状态或跨段残余效果一致。记录输入是客户端采样后提交的意图，服务端行读取共享标签，并非网络确认。
4. 原版 JSON 每行依次为侧、服务端计数、客户端帧、世界时间、XYZ、三轴速度、着地、fallDistance、潜行、包围盒 minY、中心格类、纳秒、输入、yaw、骑乘、死亡。现代 R1 T 为侧、计数、实体 tick、XYZ、速度 Y、minY、输入、中心状态、着地、纵横碰撞。MOVE 额外记录请求和出口。旧客户端站姿 posY 比 minY 高约 1.62，旧服务端与现代通常等于脚底。只比较 minY。中心格并非每次实际碰到的格，151−minY 是有符号几何深度，不代替原始 K，亦未扣流体或松软表面高度。原版逐步裁剪和 metadata 未全部跟踪。
5. 每端每段只从首次 minY≈154 的样本开始。客户端使用本地帧/实体 tick，服务端用计数。未观察起点、漏帧或跨段不补值。errors.csv 保留输入不一致的行，early.csv 仅汇总两端同标签、12–34 tick 的绝对脚底差。各曲线是描述性比较，未将时间对齐视为因果证明。不能用一次观测移植随机分支。

## 自由客户端

使用 Xvfb、打包 Forge 47.2.0 客户端及虚拟音频设备。FreePlay 是一次性存档副本，仅装主包，允许指令。键鼠由外部 X11 事件驱动，未调用气泡构造器或内部触发函数。三组使用相同池壁、顶面和视角，C 与 R 公共用公共材质，另一组用本地私有材质和 modernized。日志为 r1-C.log、r1-finalpub.log、r1-finalpriv.log。开关详见 README。X11 操作流程如下。

- 创造模式填石 16 152 14 至 24 157 26，挖空 17 153 15 至 23 157 25，再填 mfqm:bog 到 23 155 25。/tp @s 20.5 153 20.5 0 45 后生存，等 2 秒再连续空格 5 秒。
- 同池换 water，重置同一位置后连续空格 4 秒。输出中 air 表示没有选中 MFQM，不意味着水被当作空气。比较换池指令间 C 端 MOVE END 的高度范围，包含前后静止段，不以按键秒数折算精确刻数。
- 切创造，池换石，/tp @s 20.5 156 20.5 0 38，/setblock 20 155 22 mfqm:quicksand。按 B 约 160 ms，观察前后画面、日志、状态及破裂。客户端未验证的材质包、光影和键冲突保持 UNKNOWN。原图不公开分发。
- 首次 C 使用少了 @s 的带旋转 tp，指令失败，保留日志，采用随后完整成功的重试。私有客户端首次启动负载较高，外部输入误入物品栏，退出界面后放慢输入重试。启动时验证服务离线，不计作本地功能通过证据。

## 重放与发布检查

从原始输出目录提取时使用 python capture.py 路径。已提交的过滤日志可直接运行 python report.py 与 python curves.py。用 javac -d 临时目录 java/Reference.java tests/Gates.java 和 java -cp 临时目录 Gates 验证临界值。python tests/packages.py 公共包 私有包 本地资源目录/.mfqm-import-manifest.json 检查类别、资源与字节一致性。生产在 forge-1.20.1 执行 gradle --offline clean test build -Pphase7GameTestDir=run/dev004r1 runGameTestServer，另执行既有 build_private.py --verify-only 及 dev-001/isolation.py。审计只允许本目录、指定公共包摘要、文本后缀，排查原件和历史归档成员摘要、嵌套包与凭据。历史 source-and-disassembly.zip 风险仍在，未改动。合并分支请只取所需构建文件，勿再分发整仓研究包。

### 离线验收顺序

在本目录运行以下命令，Python 3.12、Java 17。采集工具只在重新做实验时运行，避免以不完整的新输出覆盖现有证据。

```sh
python report.py
python paired.py
python idle.py
python curves.py
javac -d /tmp/r1tests java/Reference.java java/Still.java tests/Gates.java tests/Replay.java
java -cp /tmp/r1tests Gates
java -cp /tmp/r1tests Replay
python check.py mfqm-dev004r1-public-experimental.jar
sha256sum -c SHA256SUMS
```

audit.py 在以 94563b2 为基点、仅暂存本目录的索引或对应提交上运行。重生成摘要前需人工核对包身份。A2 首轮超时见 logs/retry.log，延长外部启动器超时至 420 秒后通过，未更改游戏逻辑。首轮 R1 的 logs/first 保存移至移动出口之前的失败结果，未用来生成最终曲线。
