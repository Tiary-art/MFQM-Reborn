# DEV-008 复测说明

仓库根目录，JDK 17，Gradle 8.1.1，Forge 47.2.0。以下为复现命令。云端有离线缓存，另使用 --offline --no-daemon --max-workers=3 -x downloadAssets 和独立临时 buildDir，私有构建使用 2 workers。各阶段复用同一套 dev-006 与 dev-007-pair 源码拼装。内存盘路径仅为云端运行目录。

```sh
cd forge-1.20.1
gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-008/reload.gradle clean test build
# 先保存上述输出的主包和独立 r2a-fixture。下面的命令只用于 GameTest，禁用其产物进行分发。
gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-008/tests.gradle clean runGameTestServer -Pphase7GameTestDir=/dev/shm/gt008
cd ..
python dev-008/audit.py
python dev-008/results.py
python reconstruction/tooling/validate_database.py --repo-root . --out-dir reconstruction --verify
python reconstruction/tooling/report_coverage.py --out-dir reconstruction
```

## 如何看日志

* logs 下 gzip 为控制台记录，压缩前对工作路径、UUID、登录参数脱敏。baseline 是修改前的测量，首轮点击箱顶实际指向上方空格，导致 bog_bucket 断言失败。后来改为从箱体侧边缝隙向下瞄准，放入目标正是箱子所在格。intermediate 为首次 64 项通过，grass-failure 是额外加入支撑负例后的失败，gametest 为最终结果。保留了 display-failure 这次旧客户端读档时的显示连接错误。intermediate-maid 来自带女仆的中间包，不作为最终版 YSM 或女仆验收。
* DEV008 依次记录栈键、支撑、创造标记、箱子占位、yaw、放置后方块、手中余物、空手和剪刀的掉落表采样、撤底即时状态。137×3 加上 6 次转向、9 次睡莲、27 次额外支撑，合计 453 条。物品栈来自实际注册物品和泥浆 BlockStateTag。普通块走 ServerPlayerGameMode.useItemOn，桶与睡莲走 ItemStack.use 原生射线。FakePlayer 不经过客户端网络点击。用箱子方块状态及原方块实体对象校验拒绝路径。可替换目标、机器、撤销和内部射线还有原有 BehaviorTests、SpreadParity、FluidAndAirGameTests 覆盖。未主张每一栈都做过每一种组合。
* SUPPORT008 为三个附着物各 15 项侧放。睡莲另检查 canSurvive。GRASS008 为 6 种状态，用 BlockStateTag 实放、取形状、剪取掉落表，强制调用随机刻至成熟。ENV008 为 36 栈 × 7 场景 × 2 个入口，场景包括侧放悬空、撤底、堆叠、邻水、邻岩浆、先水后岩浆、先岩浆后水。实放后直接驱动计划刻或随机刻，种子 8，每格最多 64 次。测试终态，不据此测概率、自然间隔或声音。
* 另用 Forge 客户端、Xvfb 和成品主包及独立 r2a-fixture 包。仅在隔离测试实例使用两个夹具开关，禁止用于常用存档。用存在地面的临时超平坦存档副本 TrialFour，在游戏目录 keys008.txt 按 inputs.csv 第三列顺序每行放一个栈键，不带表头。两次用 --quickPlaySingleplayer TrialFour 启动。第一次加 JVM 参数 `-Dtrial7=true -Dtrial008=write -Ddev004.coat=true -Ddev004.swim=true -Ddev004.physics=legacy`，等自动退出后第二次只将 write 换成 read。不要重建或替换存档。夹具在玩家附近 Y=250 每隔三格设置有硬底、四周封闭的试位，首轮由集成服 FakePlayer 放置，第二轮取回相同位置的方块状态、采样精准掉落表并空手执行 destroyBlock。RELOAD008 两份记录按坐标和栈键核对。真实客户端加载与存盘、服务端自动交互分开认定。手动玩家操作和实际入背包数量不从这些记录推断。
* 私有版使用 asset_pipeline.py --jar 本地原版 --output 资源目录 --r2a --verify 校验已有原版导入，再用上述两个组合初始化脚本 clean jar -PmfqmOriginalAssets=资源目录。377 份资源参与比对，隐藏的 .mfqm-import-manifest.json 只做导入记录，Gradle 排除它。首轮对照误将隐藏清单计入文件总数，本轮按构建规则排除，未改动原始素材。Windows 脚本调用同一流程。
* 已知环境消息包括离线认证/更新请求失败，GameTest 超平坦缺少显式 layers、结束时 Forge 卸载配置警告。中间女仆包另有联网下载失败、缺少 Patchouli 指南物品提示。成功以测试汇总、实际客户端记录及正常保存为准。
