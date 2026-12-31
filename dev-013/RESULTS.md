# DEV-013 验证记录

玩家短测、JVM 参数和清场见 [README.zh-CN.md](README.zh-CN.md)，原版方法、适配差异与未复原项见 [EVIDENCE.md](EVIDENCE.md)。仅为实验包，不需要旧版模组作为运行依赖。

## 构建与复跑

基线 #57 合并 ce8daa161473895e0ebf04c68a6c10f7cd59c6d4。Linux、Java 17.0.21、Forge 47.2.0，Gradle 8.1.1。公开 clean test build 通过，54 个测试，无失败、错误或跳过。私有导入及二次 verify 通过，原件哈希不变，387 项逐字节匹配。私有包和旧件不入库。脚本沿用 --dev012 导入配置以保留蜡的资源，并非使用旧运行代码。

~~~bash
cd forge-1.20.1
flags=(-I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009-r5/init.gradle)
gradle --offline --no-daemon --max-workers=2 -x downloadAssets "${flags[@]}" clean test build
gradle --offline --no-daemon --max-workers=2 -x downloadAssets "${flags[@]}" -I ../dev-013/tests.gradle runGameTestServer -Pphase7GameTestDir=/tmp/mfqm-gt13-fresh
gradle --offline --no-daemon --max-workers=2 -x downloadAssets "${flags[@]}" -I ../dev-013/client.gradle reobfR2aFixtureJar
cd ..
python dev-013/check.py local-original-assets/dev013/mfqm-dev013-private-local.jar
python dev-013/verify_runs.py
PYTHONPATH=reconstruction/tooling python dev-013/update.py
python reconstruction/tooling/validate_database.py --repo-root . --out-dir reconstruction --verify
python reconstruction/tooling/report_coverage.py --out-dir reconstruction
~~~

云端为减少磁盘占用，GameTest 和私有构建额外重定向 buildDir 到独立临时目录，GameTest 临时世界 flat、seed 1701，开启 dev009.mireTrace。只在全新隔离目录运行测试，夹具会写世界。跑完含 tests.gradle 的任务必须 clean 后再打包。集成客户端使用独立 reobf 夹具和实际 JAR，在临时世界 TrialFour 快速进入，沿用历史夹具参数 -Dtrial12=true，重开追加 -Dread12=true。脚本读取 MUD_LOG 作为截图路径前缀。夹具并未包含在公开包内。1.7.10 Forge 10.13.4.1614 用 Java 8 独立观察模组，日志只摘取 DEV13 输出。

## 测试边界

- 原版在放置时检查四邻，8/8 方向命中，t=20 撤墙，t=150 检查无残格。旧蜂行为另复用 #57 记录，未将现代测量计入旧版覆盖率。
- 现代首轮集成世界先手种六类花草，再由夹具将虞美人换成沼泽草并设置墙状态。重开同存档后 8/8 作用格、沼泽草、普通草和花都还在。该轮之后补了隐藏作用格与植物洞脚步音，重载测试对应修改前包。采集使用集成服务端 ServerPlayer.gameMode.destroyBlock，手种走客户端射线和 useItemOn。没有硬编码成功次数。
- 第一轮 GameTest 91/92。sealedRoofAndWall 将无宿主作用格放入光路，复核清理后误测空气。现用正南方 6 号宿主替代旁边的石头，两路光源、透光值和期望均未改。失败保留 gt-first。额外加入下界结构正反例与保护拒绝、液体、替换测试。
- 数据库校验零错误，3510 行，2320 未映射。只记录局部对应。日志中的离线身份验证、Forge 更新站及音频设备告警不作为联机或声音验收。
- NOT_RUN 包括 Windows 直接运行批处理、真人操作、爆炸和第三方领地拦截实测、全角度手持及掉落物、旧存档迁移、远程联机、YSM、女仆和大型资源包。未修改核心运动、污渍、自然页随机旋转规则或装备系统，未声称所有旧机制已复原。

成品检查确认两包 230 个类相同，40 种方块、117 个状态键的原有随机旋转仍在。公私两种模型在 16、32、64 标行数组上按 11/16 取样，未安装测试资源包。公开包没有 PNG、OGG、嵌套 JAR 或本轮独立试验夹具，保留基线已有的诊断与 GameTest 类。

公开包 SHA-256 为 `557a9419a6fc0044ef64603581fa65e50ac9d7de12b6de031d207116164010a7`。校验本次提交内制品用 `cd dev-013 && sha256sum -c SHA256SUMS`。自行重建可能受归档时间戳影响。

## 实际客户端与回归

|成品|普通斧出蜂/32|精准斧出蜂/32|创造出蜂/32|六种手种|墙方向|
|---|---:|---:|---:|---:|---:|
|初次公开|21|16|0|6/6|8/8|
|最终公开|19|17|0|6/6|8/8|
|最终私有|19|17|0|6/6|8/8|

两次最终跑使用相同测试世界副本，不把相同计数当作独立统计样本。日志确认 minecraft:bee，空满巢三种模式均为零，满巢普通斧留下 honey level 0。两版实拍均能看到准星内草叶较左侧普通草短、贴地，右侧蒲公英正常，背景墙前无多余实心方块。仅在云端查看图像，未将私有贴图或画面打包。DEV13 日志归档以 verify_runs.py 核对。完整客户端过程有负载掉刻，不能推算实时性能。

第二轮 gt-second 共 93 项，92 通过。光照、新增墙体、下界腺体、受控蜂抽签均过。原有 operatorDisableIsImmediateAndPreservesForeignUUID 在 worldTick=3 报 enabled=false，未进入回滚前激活态。该轮限制 JVM 可见 CPU 数为 2，具体失败原因 UNKNOWN。未修改该测试或其生产路径。

第三轮 gt-final 在新世界使用与第一轮一致的 Gradle 参数，93/93 通过。回滚夹具记录 enabled=true。保留前两轮失败及第二轮偶发现象，不能由复跑推断失败根因。
