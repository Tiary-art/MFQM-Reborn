# R2-A 0.2.1 自然扩散修正

Minecraft 1.20.1 · Forge 47.2.0 · Java 17。公开 JAR 的源码提交为 `060f54394c9ecb39635d41e19c4005fc96fc2c10`。0.2.0 把手持桶的“空气或同族非源”限制也用于自然扩散，导致红石粉和火把留在原地。0.2.1 恢复了自然扩散时由 Minecraft 和 Forge 决定能否进入目标、容器如何接收以及如何掉落物品的流程。[源码](../../../forge-1.20.1/src/main/java/art/tiary/mfqm/content/SafeMaterialFluid.java) · [初版与修正版的专服记录](../../../deliverables/r2a/logs/water-spread/)

## 采用的规则

- 逐一核对了 1.7.10 的 13 个流体类。每个类的 `canDisplace` 和 `displaceIfPossible` 均先拒绝已有液体，再对其他目标调用父类。个别材料的放置、融合和密度反应有单独入口，本次仅处理自然扩散。旧模组的依据为静态逆向，本轮没有运行 1.7.10 对局。[26 个原方法与证据位置](R2A_ORIGINAL_SPREAD_EVIDENCE.csv)
- 自然扩散调用继承的 `canSpreadTo` 和 `spreadTo`。Minecraft 检查目标流体的替换规则、两格之间的面和目标能否容纳传入流体。可接收的容器由自己的 `canPlaceLiquid` 与 `placeLiquid` 处理。普通可冲毁目标通过 Forge 的掉落和原版方块更新路径处理。保护事件取消、修改拟写状态或同步改变目标都会中止该次写入。
- 结构保护涵盖正常阻流方块、可穿行的 MFQM 陷落材料、已有源和异种液体，以及可能持有数据的方块实体。只有容器自己同意接收时，才会调用容器写入接口。数据包可将本身按原版规则会被水冲掉、但在整合包中必须保持的特殊结构加入 `data/mfqm/tags/blocks/resists_fluid_spread.json`。例如 `{"replace":false,"values":["example:assembly_part"]}`。普通栅栏等按照本身的方块规则处理，不需要该标签。
- 手持桶和创造方块物品保留原有权限及目标检查。自然扩散修正仅在 MFQM 的流体子类内生效。原版水和岩浆、第三方流体、陷落物理以及存档字段均沿用原有实现。

## 对照测试结果

同一测试槽中运行原版水及 13 种 MFQM 流体，分别从侧面和上方流入。每个方向含 26 个目标或事件组合，各触发 100 次源流体 tick，共 **728 条实测记录**，包括 52 条原版水对照。CSV 中保存前后完整方块状态、掉落数量及适用的方块实体 NBT 比较结果。[逐格结果](R2A_WORLD_SAFETY_RESULTS.csv) · [测试实现](../../../forge-1.20.1/src/r2aFixture/java/art/tiary/r2afixture/SpreadParity.java)

| 目标 | 13 种 MFQM 流体的实测结果 |
|---|---|
| 普通石头、草径、橡木栅栏、下半石台阶 | 两个方向均保留方块与状态，零掉落。 |
| 可含水橡木楼梯 | 干楼梯保持干燥，已含水楼梯保留水，朝向、形状均保持。在相同的自然扩散布置中，原版水也得到相同结果。 |
| 红石粉、火把、蒲公英、橡树树苗、测试模组细线路 | 目标被冲走，各掉落一份正确物品，与水对照一致。保护事件否决时，火把保留且无掉落。 |
| 中继器、铁轨、按钮、压力板、地毯和梯子 | 逐项与同方向的水对照核对，是否替换及掉落数量均一致。 |
| MFQM 普通流沙、泥浆 | 完整状态保留、零掉落。原版水在同槽会冲走这两个可穿行的材料。 |
| 第三方栅栏结构、显式标记的可穿透装配件 | 两者均保留、零掉落。前者依照自身结构，后者使用结构保护标签。测试模组中另有一个方向性薄件，其自身允许水冲走，MFQM 与水结果一致。 |
| 第三方机器、原版比较器 | 均保留同一个方块实体，含坐标与类型的完整序列化 NBT 在扩散前后相等；机器另设有非默认 marker。原版水在该对照中冲走了两者，MFQM 的数据保护优先。 |
| 声明接受 MFQM 流体的第三方容器 | 两个方向均进入容器回调，接收状态改变，容器本体留存且零掉落。 |

**发布包与回归。** 同一套控制台命令分别在安装 0.2.0 和 0.2.1 公开 JAR 的专服运行，使用真实调度 tick。旧版的红石粉和火把留存，新版两格均为 `mfqm:bog[level=2]`，草径、干楼梯、流沙、石头均留存。生存与创造桶、同族流动格升级、拒绝重复源、收回与重放置覆盖 13/13 家族。另以打包后的客户端连接独立 Forge 专服，对准液态沼泽流动格用桶，服务端记录从 level=2 升至 level=0，客户端也确认源已形成。首次图形启动未找到显示服务；启用虚拟显示后完成了这次联机复测。[旧专服](../../../deliverables/r2a/logs/water-spread/pre-fix-dedicated.log) · [新专服](../../../deliverables/r2a/logs/water-spread/final-dedicated.log) · [客户端](../../../deliverables/r2a/logs/water-spread/online.log) · [联机专服](../../../deliverables/r2a/logs/water-spread/dedicated-network.log)

**构建与交付。** Gradle clean/test/build 与游戏测试通过，46 项 JUnit、49 项必需 Forge GameTest 均通过。运行时注册表逐项比较相同，50 个方块、154 个物品、26 个流体、13 个流体类型和 1 个创造页，153 个创造栈的顺序与清单相符。公开与本地私有版的 125 个 class 逐文件哈希一致，公开包不含 PNG、OGG 和测试模组。私有版只在本地从用户持有的原 JAR 构建；私有构建后再次 clean 构建公开包并逐字节比对成功。原始 JAR 校验保持不变。[构建日志](../../../deliverables/r2a/logs/water-spread/build-gametests.log) · [本地产物核验](../../../deliverables/r2a/logs/water-spread/artifact-verification.log) · [公开包与校验和](../../../deliverables/r2a/SHA256SUMS)

公开包 SHA-256 为 `9a7df8508e21e1b89baa40a7648e9b97166246ee99ad0a2a6965df8c4457b17e`。将公开 JAR 放入 Forge 实例的 `mods` 目录并替换旧版。私有版在仓库根执行 `python deliverables/r2a/tools/build_private.py --jar "/path/to/original.jar"`，可在已有完整 Gradle 缓存时加 `--offline`。[公开 JAR](../../../deliverables/r2a/mfqm-reborn-r2a-public.jar) · [私有构建入口](../../../deliverables/r2a/tools/build_private.py)

**未验证范围。** 第三方对照使用独立的 Forge 测试模组。未在实际大型整合包、Windows 启动器或长时运行世界复测。联机准星操作复核了液态沼泽一族；其余 12 族的重新放置来自服务器 GameTest。旧版存档重启、私有版客户端美术等初版测试保留为历史记录，本次没有重跑这些项目。
