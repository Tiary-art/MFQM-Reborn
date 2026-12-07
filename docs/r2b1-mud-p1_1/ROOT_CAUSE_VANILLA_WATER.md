# 为什么普通水会替换材料

P1 基线运行实际 water FluidState.tick。对 18 类固态陷落材料的 49 个状态分别做侧面水源、侧面流水、顶部落水和两次直接尝试倒桶，196 项全部失去原状态。旧 728 项扩散测试已经记录了水洗掉泥浆并掉落一次，但它的 PROTECT 分支只对 MFQM 自有流体断言。[修复前原始记录](../../deliverables/r2b1-mud-p1_1/logs/baseline.log)

在 Forge 47.2.0 官方映射 JAR 用 javap -c -p 核实了两个入口。FlowingFluid.spread 的目标资格判断进入 canHoldFluid，遇到 LiquidBlockContainer 在偏移 24 回调 canPlaceLiquid，普通目标最终在偏移 119 读取 BlockState.blocksMotion。允许实体陷入的方块在基线落入可冲刷路径。被接受的普通目标进入 spreadTo，水的 beforeDestroyingBlock 可以掉落，然后写入流水并触发邻居更新。自有 SafeMaterialFluid.canEnter 无法拦截 WaterFluid。

BucketItem.emptyContents 另查 BlockState.canBeReplaced(fluid)。BlockBehaviour 的默认实现可因 isSolid 为 false 而接受。本轮在 SinkingBlock 同时实现拒绝容纳的 LiquidBlockContainer 和针对 Fluid 的 canBeReplaced。桶命中受保护材料时可在命中面相邻空格倒水。继承覆盖 MudBlock、CoreSinkingBlock、MaterialBlock 及带 variant 的子类。注册为 LiquidBlock 的 13 族液体仍走自己的逻辑，原版含水结构继续使用其容器回调。

原版 1.7.10 侧流水实测，18 类中 15 类在取样结束时仍保持。DenseWebbing 被冲走，TempVore、TempMeat 的水侧样本与屋顶对照均失去原方块，不能将消失唯一归因于水。现代按放置保护目标保留这三个固态状态；临时洞的完整生命周期仍待复原。普通、松软流沙邻接岩浆的随机更新属于另一条路径，现代实际分别生成 dry_quicksand 和原版沙子。有支撑时邻接水或 bog 保持原方块。[水冲刷明细](WATER_REPLACEMENT_MATRIX.csv)

无实体碰撞的夹具机器在普通水对照中仍会失去方块实体，修复前后记录一致。MFQM 自有流体仍保护该机器的 NBT。另用会阻水的原版木桶存七颗钻石，检验普通流水冲击前后的完整 NBT。[最终 GameTest 日志](../../deliverables/r2b1-mud-p1_1/logs/final.log)
