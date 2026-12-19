# ORA-G 原版工具、生物和世界生成

**PARTIAL**。基线 3f097af8ca8cabe58a45a0e7a8fdf7ab6b02d553。核对时 #19、#20 尚未合并。明确读取 #20 的 2e1f1236a13759cdfc4860c3156e7766d51dbfd9 中 phase-g.csv、bindings.csv，不需要合并任何前置分支。未修改 Forge 工程。以下 PC 在 ledger 下按完整 JVM 方法与 Code SHA 索引。行号指向 ORA-001 冻结 CFR，仅作辅助，代码未收录。

## 原版专服直接实验

Minecraft 1.7.10 / Forge 10.13.4.1614，Java 8u514，种子 42 的独立平坦临时世界。沿用 B 启动器，在主世界第一个结束事件中放置 5×5 单层、中心 (0,150,0)，核对读回身份，再反射调用原版判定。每个材料 7 个结果，依次为 ground、cave、falling、water、morass、sand(false)、sand(true)。

|原版方块|布尔向量|
|---|---|
|stone|0100100|
|dirt、grass、MFQM:Mud|1100110|
|sand、MFQM:Quicksand|1110111|
|water|0011000|
|air|0000000|
|MFQM:Morass|0000100|

关键差异是 validMorassMaterial 也接受石头，validSandMaterial 的严格开关区分泥土与沙。不能把函数名解释为只认可同名方块。63 个直接调用逐项见 predicates.csv。没有自然生成率结论。

同次专服对 Rope、Hook、Rescue 消息分别用 0、1.25、24、64 测试构造、写 ByteBuf、读入全新对象，12/12 保留浮点值，缓冲区各消耗 4 字节。没有发送网络包，也未调用真实玩家连接的 Handler。保留 logs/controlled 下完整启动日志、配置及 75 行逻辑记录。未作原版客户端新实验。

## 工具、装备和网络

items.csv 对 B 的 44 条 ITEM 对象候选按注册键、开关、历史观察和配方字段关联，不能等同于 44 个可用工具。recipes.csv 包含 55 个 addRecipe、31 个无序合成、8 个熔炼调用点，含联动与条件。字段匹配同时可能是输入或输出，空白不证明没有配方。tools.csv 索引 373 个相关方法，flow.csv 1084 个符号引用候选，保留 PC。无匹配仅代表该方法没有直接命中检索规则。

- **KEEP** 记录原版状态机。ItemRope 46、61 起和 ItemGrapplingHook 48、88 起将最大损伤设为 64。能力 field_75102_a 为真时清零并返回。偶数损伤走放出路径，服务端生成并加一；奇数回收，小于 24 清零，否则减一，同时检查快捷栏 0…8 同类未收回栈。损伤同时承载状态，不能按每次使用固定扣一点复原。两者均触发 random.bow，Hook 另触发 mob.irongolem.death。F 的 ClientProxy 67/69 对应 RenderFish2/3，LongStick 另有手持渲染。ItemRescue 60–78 持有时维持使用，另有清槽分支，掉落实体更新时清掉自身。完整断线及回收行为 UNKNOWN。
- **IMPROVE** 客户端 EntityRope、Hook、Rescue 约 174–175 行，仅本地 curPlayer 发送长度 float。三个 Handler 从连接取玩家，转交 handleCurLen 或 handleCurLenHook 后返回 null。继承 C 的 64 槽非空检查、名字引用比较 PC27、写 curLen PC40。三类 get/setWatcherLenMP 的长度同步槽为 25；Hook 另用 26…31 表示着地、命中、抓取类型和坐标。消息到达、Watcher 覆盖与实体更新顺序不能由编解码通过推断。现代须按 UUID、会话、实体归属和递增序号在服务端验证，限长、限速，断开清理。尚未验证真实双端权限及乱序。
- **REPLACE** 仅允许日后在授权合规下替换外围牵引实现。C 的 TOOLS.zh-CN.md、traction.csv 为运动依据。非空气按材料硬度及编码分流，Hook 系数 10，另两种 5，最终限制到 1；部分材料随机限制上行速度至 .01625。保留牵引者和目标各自采样、剩余路径重扫和碰撞裁剪，不允许无条件传送。真实发射、拖动、释放、跨维度全流程 PARTIAL。
- **装备** MFQM 1893–1895 的高筒皮靴、黏液中间态、熔炼涉水靴链受配置限制，注册另见 BootsID。ItemWadingBoots 27 设置最大损伤 0。antiHoldJumpScript 2326 起在 Stuck 与 QSBootsCalc 条件下检查脚槽，其他名称含 heavy 的靴子将 Kof 减半，Kof<1.3 会取消浮靴标记，落地与客户端受困逻辑继续分流。不能描述成永久免陷。
- ItemLifeJacket 48–92 只在客户端且未按潜行键时执行。采样 h=Y+眼高−.75 和上一格，采用较大系数，上一格有效时表面 S 抬高一格。查 EntityRope 材料序列和本类系数，其他液体回退 1。上层命中或 R(max(floor(clamp(S−h,0,1)×10),1)) 非零时增加 Y，R 为 nextInt。普通系数 d 的增量为 clamp((S−h)/10,0,.065)×d；原值>10 时先减 10，再用 clamp((S−h)/10,0,.065×d)。GasMask 图标与装备存在不能证明所有介质防护，联动、耐久、重生和多人组合保留 UNKNOWN。

## 默认 16 个实体

entities.csv 对照 B 注册实验与 F 渲染绑定，entity-methods.csv 逐 395 方法列攻击、防御、AI 目标、环境、掉落、持久化和视听引用。无名字段、继承和反射会漏检，不把空列读作不存在。每个实体的 spawn 条件与 egg 需单独核对。

- 默认 16，client-off 10，server-spawn-off 仍注册 16。关掉两类触手和 InitMobs 的四类生物解释前一个差额。五个生物蛋的数字是当次运行 ID，不宜硬编码。
- VoreSlime、MuddyBlob、SandBlob、TarSlime 在 B 生成池分别有 63/3/11/63 行，权重 2/2/2/12。前三者有主世界限制，SandBlob 另见严格 50<Y<70、难度等检查；TarSlime 允许主世界和下界。掉落入口 func_70628_a 中 SandBlob 有 SoftQuicksand 分支，MuddyBlob 有 MudBallID 条件，不能按共用模型合并掉落表。NBT 入口 func_70014_b、func_70037_a 另追父类。A 的食物、触手与粉色粒子实测继续有效，不在本轮重复。
- Bee 在该生成池表无行，但有蛋。EntityBee 125–158 目标失效后清除，查找范围 16，找到后冷却设 20；可见目标攻击后保留目标旧速度并将三轴增量缩至 .25。防御、群体刷新及掉落概率尚未动态验证。
- SlimeHole、Tentacles、MudTentacles 的状态和特殊交互独立追踪；LongStick、Rope、Hook、Rescue、LiqBall、SPotion 归入工具及投射；Bubble 和 TarTreads 为特殊视觉实体。继承 F 的气泡直接调用，不能计作此次实测。缺少直接渲染器绑定的三类只标 UNKNOWN。

## 世界生成和特殊结构

逐项核验 F 的 201 个方法与冻结 Code SHA。world.csv 包含 CustomWorldGen 188、GenerateDesertTombs 9、CustomWorldGenLakes 3、GenerateMucusBlossom 1；索引直接配置、群系、地形检查、随机与写入位置。反编译质量 189 READABLE、6 BYTECODE_CROSSCHECKED、6 PARTIAL。generate、generateAOADimGardencia、generateWLD、generateABC2、generateNether、generateSurface 要按字节码继续核对。以下涉及未结构化方法的局部条件只作静态候选。

1. CustomWorldGen 88 起，区块 X/Z 乘 16，−1 路由 Nether，0 依 CWG 在 generateSurface 和 generateCustom 间分流，传 AltitudeShift；1 调 generateEnd（432 空体），TFDim 使用高度 32。LiqFixer 在 finally 清理。区分 TBL、AOA、ABC、WLD 等外部维度；未安装这些联动，不能推定实测兼容。
2. generateSurface 9123 起，高度偏移 height−62，取区块内随机 X/Z 选群系。沙漠墓穴局部分支受 GenDesertTombs、blockGen 和群系条件控制。候选阈值 U×750>749，U 为 nextFloat；另抽 X/Z，自 70+偏移 向下至 61+偏移查 validSolidMaterial，找到后再下移 8+nextInt(9) 调结构。阈值不能当作每区块成功率。GenerateDesertTombs 的 spawner、chest 和结构入口分开；未来结构模板、处理器及战利品表应分离。
3. generateMud 1322 起有多次独立半径随机判断，1347 起按距离、方向差、随机扰动筛选，检查上方三格植物再受 GenDeep 和相对半径影响。不得把后续覆盖赋值简化成互斥区间。另有 ForcedMud、FlatMud、Mud2、Morass、Bog 等检查或生成路径。MucusBlossom 29 起依 dirt 参数排除空气、液体等并检查已有 Blossom。完整坑形、替换次序、跨区块副作用与自然频率 UNKNOWN。
4. **现代建议** 以维度和群系标签、可配置高度、候选权重、空间谓词、替换白名单、模板与处理器 ID 为独立字段。预留遗迹池及石砖调色板，先记录种子、区块、尝试、拒绝原因和最终写入，再比较原版。不新增遗迹。

## 复原决策及复现

decisions.csv 按 B 全部 24 个系统给出优先级、资源、验证和缺口，路径相对现代 Java 包。method-map.csv 将 1955 个 method ID 与 R0 身份、分类、直接配置和调用数连接，完整依赖仍查 B/internal-calls.csv 的 12282 条边。决策仅指定复核起点，KEEP 只保留指定职责。RestoredItems 既有普通 Item 和 DisplaySample 路径，注册不能证明工具已实现。rescue、worldgen 目录只有 package-info，不能作为已实现证据。

在本目录运行，需取得 #20 对应提交。命令中 OUT 使用新空路径。专服仅在已接受 EULA 的环境运行。

```sh
python lab/run.py --java "$JAVA8" --javac "$JAVAC17" --server "$MC1710_SERVER" --runtime "$RUNTIME" --jar "$ORIGINAL_JAR" --accept-eula --out "$OUT"
python index.py
python audit.py
sha256sum -c SHA256SUMS
```

index.py 校验归档样本；新结果在独立副本替换 logs/controlled 再比较。旧版原件启动前后摘要一致。覆盖率冻结 161 类、1955 方法、25971 普通结果、12282 调用边；静态 395、动态归因 87、VERIFIED 2、完整 PASS 2、已观察 41。新增 75 个受控结果另列，未提升方法和分支台账。

审核范围仅此目录文本，历史 source-and-disassembly.zip 含 168 个 Java、161 个文本和 161 个映射，存在再分发风险，应限制历史访问，未重打包或删除。下一次从 flow.csv 双端长度消息时序、world.csv 六项 PARTIAL、自然多种子对照和装备组合继续。未启动 H。
