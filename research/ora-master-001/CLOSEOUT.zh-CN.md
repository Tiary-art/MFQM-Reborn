# 阶段 A 正式交付　PASS

验收对象为本阶段的语义台账、可追溯证据、实验与公开交付。基线是 ora-001-original-audit 的 67b70eff18ec88f0f3e4aa9797d629b773d7df9d，第一笔阶段 A 提交为 e0d77e77f05bdc5fd300defd3bb1df9d468eda92。恢复时已存在同一研究分支的开放 PR #13。之前下载的 GitHub ZIP 含全部59份初次交付文件，解压副本的清单、台账校验通过。私有 JAR、starter、运行缓存、底层 JDI 字节和工作区两份既有 Forge 日志均留在提交范围外。[完整 PR 差异和提交](https://github.com/Tiary-art/MFQM-Reborn/pull/13/files)

## 验收对象与证据层级

|研究结论|取得的证据|结论边界|
|---|---|---|
|垂直碰撞状态|原版字段与 stable_12 名称对应，Spawn 的 PC 39、Handle 的 PC 44 都在该标志为真时退出；两轮专服设置猪的此标志，各64次直接调用均未产生触手。|field_70124_G 表示 isCollidedVertically，与 onGround 分属不同字段。对食物入口的这个分支有静态证据，未单列设置物品碰撞标志的动态测试。|
|食物筛选|A03 PC 21、37、63 依次要求 EntityItem、ItemFood、isWolfsFavoriteMeat。第64总刻分别试苹果、木棍、生猪排；两轮各64次生猪排有15个死亡并新增15个 LongStick；两种阴性对照均为0。|真实专服直接调用。维度、空间、总时间、世界及区块 RNG 还会筛选；本轮未遍历全部食物或验证自然掉落的发生率。|
|Jungle 四邻与上方空间|A01 跳转 PC 67、81、95、109、123、137 及 A04 扫描。收尾专项专服同一区块15组逐格读取实际方块，再调用 A01。|以 Jungle 为材料，四个水平邻块和正下方均须同种；四个对角分别缺失或全部缺失仍可通过。上方同种、直接上方石头、Y+15 石头均失败；Y+16 石头通过。|
|Sandy Blob 粉色粒子|松软流沙碰撞给再生 ID 10、5刻、放大器1；原版专服读取药效颜色。集成服生成实体后，真实客户端在其游戏更新栈捕获69次 mobSpell，均为 #CD5CAB。|证实该场景的粒子分发来源与 RGB。未进行屏幕逐像素比对，旧录像的场景与版本仍待核。|
|首轮与复测|四次初版运行保留输入和日志。复用 Jungle 所在位置后，有、无对角均得到假。修正后的两个独立开配置专服用分离的中心，回读13格后完成 Mud 几何复测，另有关闭配置对照。收尾专服将完整几何矩阵独立用于 Jungle。|早期未记录每格身份。Jungle 源块的原版回写路径可解释干扰，旧场地具体哪一格发生何种变化仍为 UNKNOWN。初版几何未计为通过。|

Wiki 的 9 条主张保留修订号及段落行号，逐项区分相符、范围较窄、冲突和缺少媒体。自然世界生成实验样本数为零；专服门控试验是原版运行时受控调用。客户端粒子来自实际实体更新，该实体由实验夹具生成。静态公式、Wiki 陈述和受控触发的频率均不代替自然出生率。[公开证据目录](ledger/evidence.tsv) · [Wiki 差异](ledger/claims.tsv) · [专服原始快照](logs/jungle-geometry/game.log)

## 同口径进度与未解决项

核对 16 个独立方法键、9 项文献主张、41 个跳转位置及其80个可能结果；JDI 实际为其中30条新增边提供了相邻 PC。收尾实验的15组结果单独记录，没有新增已跟踪边。

|指标|基线|阶段 A|
|---|---:|---:|
|静态理解或已验证|376 / 1,955|383 / 1,955|
|语义 VERIFIED|2 / 1,955|2 / 1,955|
|带直接动态证据|4 / 1,955|10 / 1,955|
|动态 PASS|2 / 1,955|2 / 1,955|
|已观察普通跳转结果|7 / 25,971|37 / 25,971|
|已观察条件与 switch 结果|5 / 23,182|34 / 23,182|

当前 381 个方法静态理解，2 个已验证，16 个部分理解，1,556 个语义未知。AoA/Gardencia 实际联动、自然触发概率、各材料的落物音画、完整抓取/逃逸过程及多人同步均未闭环。Windows 实机为 NOT_RUN。缺少原件的作者录像、私人截图和正式中文图鉴维持 BLOCKED。[完整指标](ledger/coverage.json)

## 复核与公开边界

恢复时在下载副本运行 sha256sum -c --quiet SHA256SUMS 和 python tooling/progress.py，均通过。新增专服使用 lab/run.py 的 --jungle-only --tentacles true --accept-eula 参数，运行结束后原始 JAR 与临时副本哈希一致。tooling/results.py 从九组游戏日志重算结果；tooling/progress.py 从 ORA-001 的内存副本校验方法主键、Wiki、跳转、覆盖率和增量 SQLite。完整本地启动参数见[复现说明](REPRODUCE.zh-CN.md)，结果见[专服驱动输出](logs/jungle-geometry.driver)及[台账校验日志](logs/validation.log)。

公开检查面向 PR 相对冻结基线的新增和修改。tooling/release_audit.py 从 Git 对象读取交付文件及 SHA256SUMS，核对扩展名、文件头、已知敏感日志格式，并与原版 JAR、starter（含嵌套归档）、历史反编译文本的成员哈希比较。增量 SQLite 的所有逻辑行另由 progress.py 与公开表逐项核对。基线自身已有 research/ora-001/ledger/source-and-disassembly.zip；它不在本 PR 差异中，整个仓库 ZIP 仍会继承该文件。此项检查不为历史文件的第三方授权作判断。

## 外部补充研究台账怎样衔接

可以用冻结基线和阶段增量合并查询。因为尚未收到外部台账，本次只验证了内部连接，外部数据匹配率为 UNKNOWN。提交外部材料时可按以下最小输入组织：

|输入|必需内容或用途|
|---|---|
|方法表，CSV/TSV 或附 schema 的 SQLite|版本、原始 JAR SHA-256、JVM 内部 owner、name、完整 descriptor；可附原始 Code SHA-256、R0 ID、方法解释与独立状态。后两项可由本库补查。|
|证据表|每项主张的证据 ID、类别、来源、版本及可查位置；字节码用方法键和 PC，Wiki 用 page ID、revision ID 和段落行号。私人原文可以保留在本地，给出哈希和定位。|
|动态记录（若主张实际运行或分支覆盖）|原始日志、运行 ID、游戏/Forge/Java 版本、侧别、世界种子、布局、配置、输入及期望与实际值。指令覆盖还需方法代码身份和实际 PC→目标 PC 轨迹。标明直接调用或自然观察。|
|资料字典（若命名或分母不同）|外部状态含义、命名映射、统计单位、去重和分母规则；百科原稿或录像只在需要核对其具体表述时提供。|

使用 methods-delta.csv 或 ORA-001 的 method.id 连接，原始 code_sha256 复核版本。相同名字但 descriptor 不同、代码哈希不符、仅有 Wiki 定性值或只有一次出现的结果应单列待核。相同方法/PC/结果去重，冲突保留两份来源。建议下一阶段先做已列入 B 的注册和配置链；兼容维度、连续自然接触与实际音画作为独立待验问题排期。本次交付止于 A。

## 本次实际文件与命令

收尾新增本报告、lab/JungleGeometry.java、tooling/release_audit.py、logs/jungle-geometry/game.log、logs/jungle-geometry.driver、logs/closeout-verification.log。更新 README、EXPERIMENTS、REPRODUCE、SHA256SUMS，lab/run.py，tooling/results.py、tooling/progress.py，ledger/evidence.tsv、ledger/runtime.json、ledger/stage-a.sqlite.gz 及 logs/validation.log。原先的首版和两轮修正实测日志沿用原始字节。整个阶段相对 ORA-001 基线的逐文件列表见 [PR 文件视图](https://github.com/Tiary-art/MFQM-Reborn/pull/13/files)。每项新增文件的 SHA-256 均能在[清单](SHA256SUMS)中查到，清单自身由 Git 跟踪。

恢复后执行的只读对照包括：原下载副本与最终交付的清单检查、基线覆盖率重算、R0 关系库验证、运行日志重算、增量库逻辑行比对，以及 Git 发布对象审计。结果见[收尾验证日志](logs/closeout-verification.log)。公开校验以冻结基线和 Git 对象为准，个人缓存和历史工作区日志不作为本阶段新文件。
