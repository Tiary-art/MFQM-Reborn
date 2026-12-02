# 复测方式

在完整工程 forge-1.20.1 下使用 Java 17 执行：

```sh
./gradlew clean test build runGameTestServer --console=plain
./gradlew reobfR2aFixtureJar
```

GameTest 的主模组是 mfqm，第二个模组是只存在于 r2aFixture source set 的 r2afixture。它包含可替换无碰撞线路、方向设备、结构部件和具持久化 marker 的机械。测试直接触发已加载服务器液态方块的 100 次流体 tick，然后检查目标状态、方块实体的完整序列化 NBT、附近的 ItemEntity 和拒绝事件。它测的是一个结构部件，未模拟商业机械模组的完整多方块控制器。桶测试用 Forge FakePlayer.use 交互，普通与精准采集通过实际 loot 引擎取样。T-PLACE 调用 ItemStack.useOn，校验数量、方块状态和 NBT 编解码。T-SAVE 另用正常专服关服/开服验证测试场 107 个格位和 R1.1 箱子。

正式运行时测试使用 Forge 安装器运行环境与重混淆后的 JAR。开发者若要重放客户端操作，可在隔离的 R11Test 测试世界和独立测试账号下同时装好主模组及 build/libs 中的 r2a-fixture.jar。仅在这个副本的两端添加 JVM 参数 `-Dr2afixture.releaseScenario=true`，客户端离线测试用户名使用 R2Audit。该测试明确会改写主世界 (8,94,8) 附近的试验槽，并切换测试玩家的模式和物品。运行客户端后查看 R2A_RELEASE BEFORE/AFTER 及 R2A_CLIENT FINAL。这是开发者运行程序；玩家日常试用按 USER_TEST_GUIDE 操作。

前期探针记录保留在 fixture-default-state-failed.log、fixture-client-race.log 等文件。前者向流体 tick 传了流体类型的默认状态，随后改成场内液块真实的非下落源状态，并增加输入状态断言。后者在服务器准备完游戏场景前使用了存档中残留的桶。最终结果只从最终运行日志取值。离线测试环境的 Yggdrasil 公钥连接和缺少 ALSA 声卡会记录警告，不是在线账户或声音验证。

## 0.2.1 自然扩散对照

在上述命令的游戏测试日志中检索 `SPREAD_COMPARE`。同一封闭槽位先运行原版水，再运行 13 种材料。每个方向、每个受测目标分别重置方块和掉落实体并实际调用源流体的 tick 100 次。横向、向下、取消事件、干湿状态和容器回调均单独记录。通过后在仓库根运行 `python reconstruction/tooling/r2a/audit.py` 可从已提交日志重建逐格 CSV。正式专服对照使用独立测试世界，将随附脚本的命令逐行输进控制台，WAIT 行表示等待秒数；每版单独启服。命令会改动测试世界指定坐标。[专服对照命令](../../../deliverables/r2a/logs/water-spread/dedicated-commands.txt)

## 扩展场景

- FlowStress 用 2 个源和 1 格落差分别运行 10 与 100 轮，每轮直接 tick 四个位置；检查下层出现同族流体、总源数仍为 2、服务器待执行流体 tick 的增量有界。它不测长期 JVM 堆占用。
- 真实磁盘往返使用测试夹具的 `-Dr2afixture.diskProbe=true` 选项，仅在已加载的 r2a:lab 展位内有效。建场后，在清单列出的变体格位运行 `execute in r2a:lab positioned X 101 Z run r2a_disk_plant ITEM`。正常保存并关服，重开后把 plant 换成 read。对流体源的格位执行 `r2a_disk_refill FAMILY` 会用生存假玩家实点相邻的旧流动态。使用独立存档；这些操作会改动展位。
- 地面物品比较使用公开 R1.1 和 R2-A，各自加载独立测试世界副本，在夹具下启用 `-Dr2afixture.dropScene=true` 并用 `-Dr2afixture.publicScreenshot=绝对输出路径.png` 指定截图。相同坐标破坏方块产生实际掉落实体，核对数量与碰撞盒，并读取客户端烘焙模型的 ground、GUI、fixed 与手持变换。1.7.10 的实体渲染管线不直接使用现代 JSON，此比较针对用户报告的 R1.1 现象。

持久化探针首次在重混淆后的夹具中经 LegacyVariants.Sample 调用继承的 getBlock，触发 NoSuchMethodError。已改为通过声明该方法的 BlockItem 调用。该问题出现在独立夹具，发布 JAR 未包含此类探针。修复前的 fixture-disk-remap-failed.log 与修复后的 disk-plant.log、disk-read.log 均已保留。
