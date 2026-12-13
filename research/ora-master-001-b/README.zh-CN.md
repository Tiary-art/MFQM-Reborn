# ORA-MASTER-001 阶段 B ｜ PARTIAL

[PR #13](https://github.com/Tiary-art/MFQM-Reborn/pull/13) 已合入研究分支 `ora-001-original-audit`，基线为 `54cdf8bfa25b55319bc794391655b6876e42d80d`。阶段 A 的 SHA 清单及进度复核通过，保留 16 个方法、9 项文献主张和 30 条新增跳转记录。[复核日志](logs/stage-a.log) · [复现步骤](REPRODUCE.zh-CN.md) · [公开边界](AUDIT.zh-CN.md)

## L3 实机结论

Minecraft 1.7.10、Forge 10.13.4.1614、Java 8u514、MFQM 1.1.1。两个独立客户端和七个独立专服进程在隔离目录加载原版 JAR。客户端第 40 个 END tick 枚举各创造栏的实际输出，专服在 ServerStarted 采样。下表按每次运行计，联动模组均未加载。[原始日志](logs) · [逐轮计数](ledger/run-counts.json) · [校验输出](logs/verify.log)

|配置|方块|物品表|流体|模组实体|蛋|MFQM 合成输出记录|客户端所选栈|
|---|---:|---:|---:|---:|---:|---:|---:|
|默认，两端|49|92|13|16|5|198|144|
|组合关闭 17 项，两端|49|92|13|10|1|180|140|
|仅关四个生成项，专服|49|92|13|16|5|198|未测|

- 物品表包含 49 个 ItemBlock 和 43 个独立物品。13 个流体字段都与 Forge 同名对象身份一致，绑定的方块见 observation.json 的 fluids。物品表、方块表和流体表有不同命名空间和关联，分别计数。
- 默认 139 个 MFQM 栈的注册名、damage、栏、位置和显示名与 R1.1 客户端逐行一致。专栏 130、食物 7、装饰 2。另有杂项栏 5 个原版 spawn_egg 栈。组合关闭后保留全部 139 个 MFQM 栈与蜜蜂蛋。蜜蜂显示为 `Spawn entity.MFQM.Bee.name`，保留本次英文环境的实际输出。未实测搜索页、俄文环境或多人联机。
- 174 个历史候选注册名与 damage 对中，35 个未在默认栏观察到。含 Morass 的 1–9、BrownClay 的 1–3 和 5–7 等。SandstoneTrapBlock、LiquidMire0、SinkyLiquid、TempVore、TempMeat、Rescuing 整个键未在栏中出现。候选集仅覆盖已列出的物品变体，世界状态另见[历史 metadata 索引](../original-phase3/evidence/indexes/metadata-domain-coverage.csv)。
- 客户端的 TileEntity 表有 Larvae、Meat、Blossom、Lure 四项，专服仅有 tileEntityLure。前三项关联 ClientProxy 的 ClientRegistry 注册。世界读档、方块实体保存和跨端同步影响 UNKNOWN。
- [组合开关](lab/switches-off.cfg)移除两种触手与四种自定义史莱姆实体注册。Bubble 和 TarTreads 仍注册。合成输出行数减少 18，含重复配方，统计仅覆盖 CraftingManager 内有 MFQM 输出的配方。熔炼、无输出配方、每个开关的独立因果效应未逐项实测。
- [群系列表](ledger/spawn-pools.csv)中 VoreSlime、MuddyBlob、SandBlob、TarSlime 依次占 63、3、11、63 行。只关 SpawnVS、SpawnMB、SpawnSB、SpawnTS 后得到空列表，注册实体和蛋仍齐全。两次明细采样见 server-detail-default 和 server-detail-spawn-off。自然生成次数及概率 UNKNOWN。
- [冲突实验](logs/server-conflict)输入 MuddyLevel、MuddyAir、MuddyMobsAir 依次为 22、22、33，磁盘仍为这些值，运行时回到 25、29、29。日志有冲突和越界两条纠正提示。[关闭玩家窒息](logs/server-air-off)且配置保留 HUD=true 时，专服的 QSAir 和 QSCAir 都为 false。客户端实际 HUD 显示未测。

## 注册链与资源

[注册对象](ledger/registry-objects.csv)沿用 132 个 R0 记录 ID。125 行对应上述方块、独立物品、实体、流体和客户端方块实体。2 行是 CustomRegister 参数化辅助调用。余下 5 行是三个消息绑定、世界生成器和创造栏的历史静态条目。创造栏有运行输出，消息和生成器未做触发验证。辅助调用不增加实例数。[原版字段快照](ledger/object-fields.csv)的 116 个静态方块和物品字段中 24 个为 null，含联动占位及 CustFishRod、MudBall。跨全部配置仅存在于代码的对象总数 UNKNOWN。[类继承表](ledger/object-classes.csv)的实例判断只看方块、物品、实体和方块实体，流体另看 fluids。

[248 个注册及相关调用点](ledger/registry-sites.csv)给出方法、PC、目标、CFR 行号、外围条件、类型和选取的操作数。以同方法同调用名的指令顺序关联源码，外围条件仅为词法归属，提前返回与间接数据流仍须查字节码。下列行号指基线 CFR 的 main/MFQM.java。

1. preInit 第 605–608 行创建 MFQM_REC，将 Rope、Hook、Rescue 消息按 0、1、2 绑定到 SERVER。第 612–695 行读取主配置，先保存再做范围及冲突校正。随后按开关和 Loader 检测读取外部文件。第 958 行开始登记流体，再进行方块、物品、实体、配方等注册。
2. 第 1076–1081 行由 QSTentacles、QSMudTentacles 控制两种触手。第 1428–1459 行 InitMobs 控制四组全局 ID、蛋色与模组实体，内层四个 Spawn 开关控制 addSpawn。权重依次 2、2、2、12，组大小均为 1。第 1463–1480 行蜜蜂使用独立计数器递增、跳过已占用 ID 后写入两个映射。本次全局蛋号 3–6 和 301 仅代表当前环境。[蛋色与编号](ledger/spawn-eggs.csv)
3. postInit 第 1839–1871 行 BoP 为假时注册空、满蜂巢物品，BootsID 等于 1 时创建涉水靴，两级前置靴分别注册。TurnBoots 控制第 1892 行后的合成与熔炼。Init 方法实参也是 FMLPostInitializationEvent，登记 CustomWorldGen，权重 9999999。两个回调的相对执行次序未单独跟踪。
4. [创造栏排序](ledger/creative-order.csv)与[变体和图标](ledger/metadata-stacks.csv)按 registry、damage 关联。后者的候选名、键、面和图标继承 R1.1 legacy-candidates.json。另见[双语来源](../../reconstruction/mapping/R1_1_NAME_PROVENANCE.csv)及[资源引用](../../reconstruction/mapping/R1_1_RENDER_ASSET_PARITY.csv)。实体渲染器和模型构造见 registry-sites 的 ClientProxy 行。工具、装备、破损钩、前置靴、药剂及食物均按原始键记录。历史 R1 的“收藏样本”是现代适配状态，原版单独收藏分类 UNKNOWN。未新增贴图或验证全部模型绘制。

## 配置与方法

[209 项配置](ledger/config-options.csv)按文件、类别、原始键区分。主文件 82 项含地形 39、选项 21、联动 9、配方 8、生成 5。另有 7 个外部文件的 127 项、134 次读取。BoP 四个键和 AbyssalCraft 三个键复用，保留全部[216 次读取](ledger/config-read-sites.csv)。每次核对字节码键名、常量、getter 类型与字段或数组写入。声明默认值和 Property getter 兜底单列，DmgMul 由 double 转 float。启用检测的七个联动开关在缺少对应模组时最终均为 false。外部字段初始值不能证明执行了外部读取。

[配置到方法](ledger/config-to-method.csv)与[反向索引](ledger/method-to-config.csv)各 4,519 行，包含写入、初始化和读取。[影响范围](ledger/config-impact.csv)给出直接读取者、客户端包计数、注册条件和系统候选。共享数组按字段展开，单槽消费者、缓存副本传播、间接控制依赖及全部逻辑端分支为 PARTIAL。客户端包名只作检索提示。第三方文件与外部模组行为未实测。

## L1 与阶段 C 待办

[分类表](ledger/method-classification.csv)涵盖 161 类全部 1,955 个方法。[系统代码](ledger/systems.csv)沿用 ORA-001 并补充装备、交互、辅助操作。原有 membership.basis 可按方法查阅。P0 注册、配置或运动 418 项，P1 形状、更新、生成、保存、网络、联动或交互 432 项，P2 其余已归类 1,104 项，P3 待归类 1 项为 MFQM 构造器。标签含调用者和类型线索，L2 仍按原状态。[内部调用](ledger/internal-calls.csv)保留 12,282 个精确符号边，全部 29,276 次调用见冻结库 calls，虚派发和事件调度未展开。

[物理入口与主题](ledger/physics-sites.csv)按签名、类型、字段和 MCP 别名筛选。[方法索引](ledger/physics-methods.csv)含 311 个种子和 190 个沿调用边正向或反向可达的候选，另有[字段访问](ledger/physics-field-access.csv)。后续可先按材料分组核对 func_149670_a、位置和深度，再逐 PC 核对 motionY、水平分量、跳跃与挣扎，最后分玩家模式、生物、骑乘对照。type_use 未发现 EntityBoat 显式类型引用，船只行为 UNKNOWN。索引可能包含渲染等非物理读取，也可能漏掉反射或间接回调。阶段 C 尚未执行。

[覆盖率](ledger/coverage.json)继承阶段 A。静态理解或更高 383/1,955、VERIFIED 2/1,955、动态归因 10/1,955、普通跳转结果 37/25,971，增量均为 0。本轮实测针对注册快照，没有逐方法执行轨迹。外部研究尚未收到，仅完成[模板](external/template.csv)、隔离导入器和合成测试。
