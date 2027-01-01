# 可复核入口

以下命令以仓库根目录为工作目录。研究基点 b171c9d，Gradle 8.1.1、Forge 47.2.0、Java 17。夹具会清空背包、改变世界和退出游戏，只能在专用临时副本启动。

## 原版截图对照

使用 ORA-001 预置且校验过的私有运行目录、本人提供的 1.1.1 原件、Java 8 和 X11 显示器。tests/original.py 使用 ORA-B 的外部启动器和 ORA-F 观察器，临时修改观察器内的石基、站位和朝向，未改原版类。执行命令如下。

```sh
python dev-004-r2/tests/original.py --mode client --java "$JAVA8" --javac "$JAVAC17" --runtime "$PREPARED" --jar "$ORIGINAL" --out "$OUT"
python dev-004-r2/tests/oldlog.py "$OUT/observation.json"
```

显示器为 1024×768，监测 game.log 中 F_STAGE 180 后以约 130 毫秒间隔外部截屏 12 次（另有抓取开销）。截图和原件均未上传。原版及新版随机值会变化，不能按本次具体抽值作确定性断言。

## 现代实机

```sh
cd forge-1.20.1
gradle --offline -I ../dev-004-r2/init.gradle jar
# 复制保存公共主包，切勿用下一条私有结果覆盖
gradle --offline -I ../dev-004-r2/init.gradle jar -PmfqmOriginalAssets="$PRIVATE_RESOURCES"
gradle --offline -I ../dev-004-r2/init.gradle reobfR2aFixtureJar
```

- 自由单人客户端只装主包，用 README 中全部开关。公开、私有各用一次，外部 X11 按 N 查看状态。创造模式在 (20,155,22) 放普通流沙、留空上方，周围石面，执行 `/tp @s 20.5 156 20.5 0 38`。外部发送实际 B 键按下约 50ms、释放约 30ms，六次为一组，组后约 0.38 秒截图，再等约 0.45 秒。公共 20 组、私有 4 组。虚拟音频设备，日志证明两种音效请求，未以人耳评价听感。
- 另以公共主包和 R2 专用夹具在一次性单人副本 TrialFour 中运行，加 `-Dr2.matrix=true -Dr2.lanes=true`。前 320 个服务端采样刻布置松软、Bog 和动态流面，夹具指定射线命中和按键队列，非自然生成率。LEVEL=3 是布置值，应看 CREATE 输出的实际 level。之后五介质及水各 6 次、空场 2 次，每组 55 刻。交替在 X=44.5 和 20.5，Z=18.5。玩家放置深度是目标值，跳跃、网络和硬底都能造成实际差异。每组 0–2 停，3–19 连续跳、20–28 每三刻一次、29–39 疾跑前进加跳、40–47 前进加跳、余下停。第 35 组水中先静止至 29 再疾跑。服务端标号与客户端实体刻不同；客户端标签为本刻末提交的下一步意图，不能按同一服务端编号断言双端同步。无 lanes 参数复核同池路径。首版失败日志保留在 pilot 下。
- R1 落地与清洗复测使用 R2 公共主包配 R1 的测试夹具（另从 R1 init.gradle 编译，勿同时装两份夹具）。全新 TrialFour，`-Ddev004.fixture=true -Ddev004.physics=reference -Ddev004.bubbles=true -Ddev004.coat=true -Ddev004.trace=true`。原版和现代测试分别启动，未运行生产专服或远程联机。

## 离线复核

```sh
cd dev-004-r2
bash tests/fixtures.sh
python tests/catalog.py
python analyze.py
python tests/verify.py
python tests/drop.py mfqm-dev004r2-public-experimental.jar
python tests/packages.py mfqm-dev004r2-public-experimental.jar "$LOCAL_JAR" "$PRIVATE_RESOURCES/.mfqm-import-manifest.json"
sha256sum -c SHA256SUMS
```

analyze.py 无参数复用过滤日志。重跑时请在独立副本传入控制台日志目录，名称分别为 lanes.log、matrix2.log、free-pubfinal.log、free-prifinal.log。drop.log 仅保留 D4、R2、R1 B 行。steps.csv 只差分同组同端相邻实体刻。matrix.csv 对 5–19 刻且上次输入为跳跃、材料标签连续的客户端样本统计，包含可能的服务端纠正。统计保留实际初深与最大上移，第 35 组刻意没有此区间跳跃样本。verify.py 将移动请求断言与实际位置异常计数分开。公开审计在对应提交或仅暂存本目录的索引上用 python audit.py 验证，SHA256SUMS 不含自身。
