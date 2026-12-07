# 原版行为审计

本表行号指 research/task-001/evidence 下对应类的 analysis.txt。本轮另外对本地只读 1.1.1 JAR 运行 javap -p -c -s。下表描述旧行为及计划的验证边界。[方法签名与指令末偏移](ORIGINAL_METHODS.csv)

|旧类与证据|条件、状态与结果|现代入口和验收|
|---|---|---|
|BlockMud.getMudDepth、getMudSafe、func_149668_a，76–198；实体回调 218–228、419、440、529–542|metadata 0–3 与水顶、池宽、开放边共同决定有效深度，支撑顶面依次为 .7、.5、.25、无底。碰撞支撑与跳起后的吸附/速度约束分别运行。|MudGeometry、MudBlock、MotionRuntime；逐深度测地板与跳跃，出格后恢复普通行为。随机吸附与整条旧轨迹 PARTIAL。|
|BlockSoftQuicksand 构造、边界、func_149674_a；约 68–88、405–429|自由表面 .85，上方同材时填满；有条件向下搬移，与水/岩浆分支分开。原版有条件调用污渍。|CoreSinkingBlock、P1 像素采样；保留 filled 及原 GameTest。|
|BlockSoftSnow 实体回调 88–275、掉落 357–361；MFQM 980|Soft Ash 是 Soft Snow 的物品伤害值 1，现代放下后为 soft_snow[variant=1]。旧活实体分支在 151–152 清零水平速度，两种变体仍有独立外观/掉落。|按真实世界状态查定义；保留 soft_ash 物品，不另注册同名流体或方块。|
|BlockBog 53–57、93–99、404–455|旧 Forge BlockFluidClassic，2 quanta，显示量分母 1.75；只选 meta 0，生存破坏进度 -1。源下有同族流动格时源可下移，另有条件融合/补液。|LegacyFluids + SafeMaterialFluid；平地量距离，落差量纵向格，存量安全保护优先。旧全部融合/源下移尚未等价。|
|BlockMoor 82–169、213–246|Moor 本身只有 Moor0 图标，碰撞盒空，触碰施加 web；正常低 metadata 定时变为 Morass 0–8 或在有覆盖时转 Mire 10。邻接 Morass 影响抽签，原循环末尾重复读取南方。旧 meta 10 是大范围地形生成器。|独立演化组件；只在加载区域处理材料，不移植大范围改写。|
|BlockMorass 91–101、184–225、282–319、402–465|草顶属于另一个注册 ID。0–8 是完整草顶，Breaking 先到 9，再到 Mire 10。中心有条件破裂后，周围八方和中心按确定次序独立抽签。旧 meta<9 在开放边有 .51 支撑，9 失去支撑。|分状态形状、接触和有限传播；中间态不新增物品，检查存盘以及客户端模型。|
|BlockMire 89–103、183–203、637 起|Mire 10 是破裂后的落点，Mire 自身还有其他恢复与纹理分支。|区别于 Moor/Morass 的内部状态。其余 0–15 的固有演化单列缺口。|

1.7.10 集成服的可重复探针在平地第 0、1、2 格分别读到 Bog:0、Bog:1 和空气。第 3 格为场景中的 LiquidMire0，并非 Bog。立柱稳定后只在底格保留 Bog。单独调用原版 Breaking 两次得到 Morass:9 和 Mire:10；该探针验证状态转移，不测自然站立时长。见 deliverables/r2-arch/logs/original-materials.log。

独立运行的 1.7.10 几何探针在四面由石头围住的 Mud 上逐个设置 metadata。世界查询所得硬底局部 Y 为 0.6999969482421875、0.5、0.25、无碰撞盒。在同一位置读取 Soft Quicksand 的选取盒，裸露时为 0.8500000238418579，上方同材时为 1.0。旧版在世界 Y 154 使用浮点坐标，现代比较使用高度容差。运行日志为 deliverables/r2-arch/logs/original-geometry.log。
