# ORA-MASTER-001 E · 玩家状态与介质

**ORA-E_STATUS = PARTIAL**

独立基点 [PR #16](https://github.com/Tiary-art/MFQM-Reborn/pull/16) 合并提交 44f4c5bbc9b0598b5f8a2931058f80612e4de77c。未合入 DEV-001。仅原始 1.7.10 JAR、基线字节码、资源与本批原版运行用于原版判断。没有现代工程功能改动。

[研究结论](STATE.md) · [真实实验](EXPERIMENTS.md) · [现代设计](MODERN.md) · [复现与恢复](REPRODUCE.md) · [检验输出](logs/verification.log) · [公开审计](AUDIT.md)

## 索引与证据级别

- [方法](ledger/methods.csv) 从 B 全量方法和 ORA-001 引用表筛出 404 个候选。按完整签名、原始 Code SHA、javap/CFR 行回查。[调用与字段](ledger/sites.csv) 包含候选方法内部的原始 PC、符号与入向精确引用，[配置](ledger/config.csv) 沿用 B 字段与读取位置。正则候选允许误报，不代表 404 项已经理解。
- [49 个材料](ledger/materials.csv) 按类检索到 25 个调用 checkPlayerMuddy、26 个调用 isDrowning、30 个直接伤害引用、16 个药水应用引用、5 个 WadingBoots 字段引用。空白仅表示未检出该直接符号。包括非碰撞方法。原版的 [33 个槽](ledger/slots.csv) 与注册数、可污染数不能互换。另有 [20 张遮罩的统计](ledger/masks.csv)，未提交图像。
- [专服对照](ledger/matrix.csv) 和 [集成双端](ledger/paired.csv) 均对应 [原始日志](logs)。专服直接调用、集成游戏世界、手工事件和资源统计分开验收。没有真人远程联机测试。

## 冻结进度

161 类、1,955 方法、25,971 普通跳转结果、12,282 精确内部调用边不变。[归因台账](ledger/delta.csv) 只将本批显式调用且有结果的 27 个方法标记 PARTIAL，以入口 PC 0 记方法身份，不等同逐指令跟踪。含 11 种 checkPlayerMuddy、空气与清洗处理器、死亡处理器、属性和 NBT 调用。其余游戏运行不自动归因。不计任何 DEV 测试。

|指标|D|E|
|---|---:|---:|
|静态理解及以上|395|395|
|VERIFIED|2|2|
|动态归因|60|87|
|完整动态 PASS|2|2|
|普通跳转结果已观察|41|41|

[机器可读覆盖](ledger/coverage.json)。未对历史方法整体语义评级做自动升级。状态机局部有强证据，未完成端到端等价。

## 交接

可继续独立的氧气计数器、状态编码测试、介质差异夹具、遮罩坐标验证。尚不能正式启用生产替换。优先补原版死亡至新玩家实例、重登与跨维度恢复，远程旁观者同步，水下呼吸实际生效时长、护甲与附魔、特殊实体、第三方联动、药水和所有换材条件。原版摄像机和渲染相关 [阶段 F 候选](ledger/phase-f.csv) 仅为 5,049 个静态引用位置，检索入口包括 CustomRenderOverlayEvent、MudModelRenderer、各材质 getIcon、气泡生成、粒子和声音调用。后续需分开核实第一人称与第三人称、动态表面、特效、模型及观察者覆盖。第三人称可能依赖 Minecraft 本体，未见符号不能推断不存在。未启动 F。
