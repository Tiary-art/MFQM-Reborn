# DEV-001 · 隔离核心与回放

DEV-001_STATUS = PASS（仅本轮隔离范围）。PRODUCTION_SWITCH_READINESS = NOT_READY。

从 [#16](https://github.com/Tiary-art/MFQM-Reborn/pull/16) 合并点 44f4c5bbc9b0598b5f8a2931058f80612e4de77c 分支。#16 头 01424fff0458ad12a591abcc6cd976895499e116 与合并树相同。D 的 121 项清单和 49 份档案核对通过。[公式](../research/ora-master-001-d/FORMULAS.md)、[实验](../research/ora-master-001-d/EXPERIMENTS.md)、[架构](../research/ora-master-001-d/ARCHITECTURE.md) 是边界依据。

## 隔离与可用范围

独立 Gradle 根，生产 settings.gradle、源码、资源、注册、配置、网络、重建数据库与存档路径零改动。不安装、不发布实验 JAR。src/main/java/dev001/Contracts.java 提供不可变材料、输入状态、AABB、带侧别及维度的移动身份、有序多格接触与每次写入记录。Trace 由观察者单线程按批持有，移动序号由调用方分配。相同坐标与重复写入不折叠，重复移动身份拒收。Strategy 无默认物理。bind.py 结合现代 legacy_block_catalog 和 D 生成 [目录](catalog.tsv)，现代键只作目录身份。legacyStates 是 D 放置请求到实际 meta 的样本，不能当存档转换表。形状与配置为引用，非固定常数。四种策略名仅指已实现的局部函数，其他保留 UNKNOWN，49 行均 PARTIAL。

外力契约区分普通运动与特权操作。服务端持有授权、序号、方向及限幅校验、扫掠、落点及逐段阻力实现，必须使用可信状态。普通请求缺完整扫掠或含 UNKNOWN 状态即拒绝，其他交由 constrained 裁决，未得到结果不得移动。PARTIAL 仅允许离线评估。合法传送另查权限和落点。测试替身只证明路由及拒绝行为，未提供生产引擎、真实网络鉴权或第三方实现。禁止用末尾减速覆盖运动。

## 回放与测试

- [原版函数绑定](evidence.tsv) 给出方法、Code SHA、PC 与适用域。Original.java 为 C、D 局部路径，调用方负责满足前置条件。pig 仅适用冻结样本、表层无旋转的猪，水平参数是已判定移动后的单轴距离，不应推断其他随机分支。traction 使用原 hardness 表和编码，未移植完整牵引。
- ReplayTest 读取 C 的 1,680 条直接调用，逐项核验 56 条确定性 Y，其他 1,624 条仅检查结构及有限性。另核 216 条工具因子、D 的 6 次 web 后移动、6 次位置修正、2 个 Morass 非活体输出和接口边界。容差见测试。差异报告含输入案例及 K、时间。首次离线依赖解析失败，改为可选本地同版本缓存。首次差分暴露 Morass 常量错误和 Mud meta3 被误拒，修正后通过，失败记录保留。未改原始 CSV。
- trace.py 合并两轮 D 的 JDI 和运动前后数据，生成 logs/jdi.jsonl、shift.jsonl 共 24 次移动、68 个接触入口。中间速度取下一入口或整次移动出口，不是每个 putfield 的实测。原始数据缺完整 AABB，仅记 minY、请求 meta 与实测格，未知不补值。没有接入生产 tick。回调出口、移动位移、完整 tick 与自然输入不能互换。本轮未模拟完整世界或真人联机。
- 实际运行 Java 17、Gradle 8.1.1。forge-1.20.1 下 gradle --offline clean test build，保留公共 JAR，再 gradle --offline runGameTestServer -Pphase7GameTestDir=run/dev001。根目录 python deliverables/r2a/tools/build_private.py --jar 本地原版路径 --offline。最后重复公共 clean test build。53 个生产单测及 62 个必需 GameTest 通过。日志保留离线公钥请求、初始 server.properties 与停服配置监视警告。[私有校验](logs/private.log) 377 项通过。[隔离检查](logs/isolation.log) 三份产物 159 个类字节一致，公共前后 JAR 哈希一致，私有版 136 PNG，公共 0。本次没有验证现代客户端、独立联机服、旧存档迁移与真实第三方运动。原工作区两份未跟踪 Forge 日志不提交。

本目录复现与恢复，使用现有 JDK17 和 Gradle 缓存，普通在线构建省略 --offline -PcachedJunit。校验清单针对提交快照，重新跑的日志耗时可能不同。

```bash
sha256sum -c SHA256SUMS
python bind.py
python trace.py
gradle --offline -PcachedJunit --no-daemon --max-workers=2 clean test
python isolation.py /tmp/devbefore.jar
```

## 迁移计划

|决定|对象|下一门槛|
|---|---|---|
|KEEP|ModBlocks、ModItems、ModTabs、区块保护、有限数检查、开关和私有导入|冻结 ID、旧状态与资源切换回归|
|ADAPT|OriginalContactBridge、StuckAdapter、MudGeometry|增加只读观测，分端核实坐标与上覆组合|
|REWRITE|ContactSampler 单主材物理输入|先验证高速扫掠、边界回拨和自然出界，HUD 可保留主材|
|ADAPT|MotionRuntime、SinkEngine|追踪准备、跳跃与结算写入，确保每阶段唯一写入者|
|ADAPT|SinkNetwork、SinkState、SinkLifecycle、ClientMotionPrediction|移动序号、远端纠偏、重复包与重登|
|EXTENSION|BoatMotion、MaterialView、CoatingLayer、MaterialCameraShape|浮力、视角、污渍改进独立开关，保留现有流体安全与 EnclosedMining|
|UNKNOWN|NativeAir、救援、装备、外部能力|跟进 ORA-E、抓钩消息、特殊实体、随机分支、材料迁移和骑乘实验|

下次从只读观察者与断言反例继续，未经批准不切换生产路径。现代测试不写 ORA 覆盖。
