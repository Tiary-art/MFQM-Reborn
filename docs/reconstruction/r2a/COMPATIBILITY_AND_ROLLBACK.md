# 存档兼容与回滚

升级前退出客户端、停止专服，复制整个存档（含所有维度、playerdata、data、serverconfig）并保存原有模组清单与 JAR。在副本上安装单个 R2-A 版本。Forge 仍使用 1.20.1 / 47.2.0，所有已有 mfqm 注册 ID 沿用。首次加载旧块时，缺少 variant 属性的状态使用该方块的默认值 0。旧物品保留独立 ID 和自定义 NBT；放置时才把旧物品身份编码为方块状态。既有泥浆 depth 标签、流体 level 和桶 ID 均继续读取。

测试使用 R1 保存、R1.1 再保存的世界副本，箱中保留 3 个带 depth 标签的泥浆、2 个带自定义标签的 blossom_7 和 bog_bucket。对照日志位于 deliverables/r2a/logs/r11-baseline.log 和 release-dedicated.log。10 家族中新增的 variant 在 R1.1 没有相应属性。要回滚，请停止游戏，恢复升级前整份备份及对应 JAR。直接降级已经保存的新世界会丢失变体身份。

## MODERN_SAFETY_DEVIATION

13 个流体仅写入已加载、界内的原版空气或同族非源液块。非满碰撞体、replaceable 属性和流体标签均不足以授权写入。发出 Forge FluidPlaceBlockEvent 后再次核对目标；取消或替换建议状态均拒绝。桶另外检查玩家权限及 Forge 桶事件。衰减只允许改写确属自身的液块。普通水与岩浆仍走各自的 Minecraft 逻辑。独立模组直接写世界、管理员命令、模组的主动爆炸及其他流体反向入侵不在 MFQM 写入策略的控制范围。危险侵蚀开关未提供；若以后增加，需另行提供逐对象旧版证据和明确启用方式。

## MODERN_INTENTIONAL_FIX

以 Fluid.ANY 命中同族流动态，服务端确认写入源后结算容器。面对相同源保留满桶；不同流体或方块实体保留原状态。R1.1 的水平瞄准复现见 old-refill.log。原始 1.7.10 各流体的逐格右键行为仍待实机比对。自然流体的 20 tick、坡距 2、每格衰减 2 沿用前版 Forge 参数。蜂巢破坏生成蜜、泥沼破坏留下液体及第三方可选掉落仍未恢复。

其余世界写入入口包括 CoreSinkingBlock 的熔岩反应与仅向空气的一格搬移、LegacyBlocks.Trap 的同种陷阱转换。MudBlock 只求几何。DryWorldAdapter 属于受控生成测试，SinkCommands/MotionTrials 属于显式管理员诊断，R11WorldProbe 属于主动启用的测试探针。日常 LiquidBlock.entityInside 只处理接触，FluidType 提供属性与客户端渲染。R2-A 范围没有更改 B1 运动方程。

## 旧放置与现代行为差异

| 入口 | R1.1 可观察行为 | R2-A 行为 | 复核 |
|---|---|---|---|
| 55 个普通 Item 样本 | 库存保留 ID，右键没有方块放置 | 映射到旧家族对应的世界状态；原基础方块仍拥有规范 BlockItem | R2A_VARIANT_MAPPING.csv |
| 向薄线路扩散 | 液态沼泽替换红石粉并留掉落物 | MFQM 材料拒绝写入受保护格，没有应补发的掉落 | r11-baseline.log、final-gametests.log |
| 对已有本族流动态用桶 | 水平瞄准时收到成功显示，原目标仍 level=2 | 感知实际流态、复核目标和权限，成功时服务端写入 level=0 源 | old-refill.log、public-single.log |
| 核心流沙下移 | 旧逻辑以 canBeReplaced 和无碰撞为条件 | 目标需为真正空气并通过保护事件；复制成功后才移除原格 | CoreSinkingBlock.randomTick；既有运动回归 |
| 地面松软流沙 | 物品模型继承自未声明 ground 的自定义方块模型 | 单个物品声明原版方块 ground 变换；游戏中的掉落生成仍走原 loot table | drop-comparison 与 R2A_DROP_RENDER |

掉落规则的参考位于 research/task-001/evidence/ 下各方块的 func_149636_a、func_149650_a、func_149692_a 等方法。羊毛沿用 BlockColored 的颜色语义，软灰的普通掉落为空；软砾石含原版砂砾/泥土/沙子的加权分支与黏土球附加掉落。带可选 BoP 集成、破坏后的二次世界改写、蜂及专用挖掘限制仍为 PARTIAL。没有给这些差异新增后台修复存档的逻辑。
