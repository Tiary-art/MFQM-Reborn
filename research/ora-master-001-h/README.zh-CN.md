# ORA-H 总验收 · PARTIAL

基线 e7f18ff，#19–22 已并入研究分支。无新 1.7.10 动态实验。沿用 ORA-001 的 161 类、1955 方法、25971 普通跳转结果和 12282 条精确内部边。静态及以上 395/1955，动态归因 87/1955，VERIFIED 与完整动态 PASS 各 2/1955，已观察普通跳转 41/25971。增量均为零。现代回归不计入。

## 统一索引与复核

- ledger/methods.csv 以 owner#name+descriptor、Code SHA 定位。B 继承 A 及 ORA-001，C 更新语义和动态，D、E 只更新动态。attribution 后缀表示对应阶段 ledger/delta.csv 的 CSV 记录序号（表头为 1）。F、G 的局部行为报告仍单列。G 的 method-map 单独看只有 383 个静态及以上，漏算 C 的 12 个增量。逐条校验代码身份后得到 395。静态 UNKNOWN 1544（含 62 个有局部运行记录），PARTIAL 16，STATIC_UNDERSTOOD 393。P0 未验证项阻塞等价移植，其他 BACKLOG 也未授权启用。
- 用 systems 多值关联 ledger/systems.csv 的 24 个系统。条数不可相加。配置列为方法引用并集，执行依赖沿 B/ledger/internal-calls.csv 跟踪，读取点沿 config-read-sites.csv 回查。modern 是 forge-1.20.1/src/main/java/art/tiary/mfqm 下复核路径。KEEP 限身份或已有保护行为，包声明、注册与实际机制分开验收。EXTENSION 为现代设计。系统级决策不能证明每个方法行为等价。
- ledger/objects.csv 逐一回查 B 默认客户端及 D 49 个档案，key 由 legacy_block_catalog 与 r1_content 映射，流体用 B 记录的关联方块找源流体。49 方块、43 独立物品、49 同名物品键、13 源流体键均出现。同名键不足以证明 ItemBlock 类型和隐藏物品可用。16 实体与 5 蛋没有现代等价证据。所有工具仍需对照 G/ledger/items.csv、recipes.csv 逐一验收使用、耐久、合成。实体细项按 G/ledger/entities.csv 和 entity-methods.csv 拆 AI、掉落与 NBT。
- ledger/tab.csv 按 B 默认专栏 130、装饰 2、食物 7 顺序拼接，原栏位保留，139 个映射键与现代前 139 项一致，另 14 项单列。保留实际 NBT 与类型，未验证所有变体往返、显示名和旧存档迁移。五个杂项蛋独立计数。
- 从 forge-1.20.1 执行 gradle clean test build -Pphase7GameTestDir=run/dev004 runGameTestServer，再在本目录运行 python index.py 和 sha256sum -c SHA256SUMS。生成器接受其他运行快照路径。研究只写本目录。

## 制作顺序与退出条件

1. 先锁定注册、存档与流体保护回归。对 D 的每份档案按接触入口、覆盖和硬底区分，不以父类套公式。用同一输入比较深层连续位移、混合顺序、第二次 move、自然出界、船载与高速跨格。回调与 tick 各自比较，双端位置误差持续扩大即停止。
2. 依据 E 的 matrix、slots、paired，交叉水下呼吸、装备、创造、死亡、重连与清洗，记录双方气值、实际扣血与遮罩。依据 F 的 trigger-context 核对自然气泡入口、尝试/成功数、Morass.Breaking 和 MoorGrass 状态写入，模型与动画另验。原版自然概率 UNKNOWN。
3. 再验工具全路径，按 G 的 flow 对照请求、目标校验、扣耐久、施力、第二次移动、碰撞和同步。装备防护待逐槽核对。特殊生物先测注册开关，再测生成条件与目标选择，沿用 A 已证实的触手及粒子证据。后续再开放结构对照，见 WORLD.md。以上是制作顺序，无生产切换授权。

|外部能力|决策|准入要求|
|---|---|---|
|Hook|REPLACE 候选|核 Forge 47.2.0、Java 17、许可证、依赖和双方速度写入。普通牵引进入介质扫掠，逐段结算|
|Rope|ADAPT|服务端校验端点、长度、受力方向与重放序号。空气、浅深层和跨界逐次记录|
|Rescue|UNKNOWN|验证救援权限、目标同维度及区块加载。合法传送使用单独权限，拒绝未授权坐标改变|
|涉水靴等|UNKNOWN|装备保护与上覆层矩阵通过后才保留具体系数|

当前仅按系统和对象建立功能矩阵。方法级分支、所有可观察细节与现代对应代码仍未逐个证实，禁止按索引规模计算移植完成率。

## 本轮恢复点

index.log 使用同基线的 1.20.1 默认 GameTest 快照，非实验包。可与独立 DEV-004 PR #23 的 logs/default.log 互查。按 B 的优先级，418 个 P0 暂列 BLOCK_PORT，1535 个 BACKLOG，2 个已验证项仍需现代回归。此为保守的工程筛选规则，不能理解成 418 个已复现的缺陷。恢复时先从 ledger/methods.csv 筛系统 05、06、18，对照 D 材料入口和 DEV-004 的 S 1045–1047，补移动来源和时序。再按系统 07、08 处理装备与状态，最后推进 13、14、16。无新全量反编译，无新自然生成率结论。
