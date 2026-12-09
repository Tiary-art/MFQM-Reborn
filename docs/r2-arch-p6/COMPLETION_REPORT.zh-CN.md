# R2-ARCH P6 收尾报告

目标为 Minecraft 1.20.1、Forge 47.2.0、Java 17。基线是已合并 PR #10 的 `e59ee0dea933707c74e2728ecf2cea9ff8b743b6`。玩法源码提交为 `2c310dd`。P6 改动集中在流体挖掘、Morass 支撑与破裂、旧版污渍渲染清理。下载与构建见 [安装手册](PLAYTEST.zh-CN.md)。记录在 [测试日志](../../deliverables/r2-arch-p6/logs/)。

## 证据及实现边界

|对象|原版证据|本次决策与评级|
|---|---|---|
|Bog 挖掘|1.1.1 BlockBog 的 func_149737_a 返回 -1，见反编译文件第 97–98 行。ORIGINAL|DESIGN_OVERRIDE。13 个 MFQM 流体家族的全部 LEVEL 使用流面高度作为选取框，硬度 .5，走现代玩家挖掘进度、手持工具和水下修正。源和流都能被挖除；专用挖掘回调移除该格流体。不给方块物品，保留统计、消耗及已有桶路径。|
|独立 Moor 和 Morass|BlockMoor 第 227 行返回空碰撞。BlockMorass 第 184 行起的碰撞与邻接相关，第 631 行起列出 1–8。旧游戏探针分别组合开放/封闭与有底/无底，记录 40 种场景的第 1、10、40 tick。ORIGINAL，仅覆盖所测分支|DESIGN_OVERRIDE。有效硬底按创造栏名称与实际放置结果分档；原有阻力参数独立。运动及不同实体长期轨迹仍为 PARTIAL。|
|破裂概率和时序|旧 BlockMorass.Breaking 第 91 行起；旧版的接触、相邻取样和随机条件不等同于 P6。ORIGINAL 限于有证据的路径|DESIGN_OVERRIDE。仅服务器抽签。30% 保留并冷却 40 刻，50% 在第 20 刻进入 9、第 40 刻进入 ruptured Mire，20% 在第 40 刻直接进入 ruptured Mire。墙钟耗时随服务器 TPS 变化。|
|传播与持久化|旧版存在相邻传播；全局频率和相同种子的所有轨迹均为 UNKNOWN|现代适配。中心为 1–8 且有实体接触才触发；成功后本层正交各 1/4、对角各 1/6 获得候选资格，各候选再独立抽签。0 可被邻接传播；9 只续跑终态，不继续传播。检查边界、已加载区块、旧状态、方块实体和 Forge 保护事件。结算绑定维度、位置、期望状态、截止游戏刻及来源。|
|污渍|旧模组存在材料沾染；完整逐像素算法对照为 PARTIAL|现代适配。移除旧全身和旧手部绘制入口。保留逐像素 V2、手部、水洗、网络键与 `off`。保留原配置键以接受旧存档，Forge 将 `legacy` 迁移为 `new-prototype`。|
|材质|CurseForge 文件 6307493 对应的原 JAR 与本地输入 SHA-256 一致；mcmod.info 署名 MrBlackGoo、CrishNate|独立材质审核。兼容版引用 Minecraft 资源；公开原版材质版嵌入 9 张已核纹理。完整本地导入继续支持。|

旧版证据文件见 [BlockBog](../../research/original-phase3/evidence/source/BlockBog.cfr.txt)、[BlockMorass](../../research/original-phase3/evidence/source/BlockMorass.cfr.txt)、[BlockMoor](../../research/original-phase3/evidence/source/BlockMoor.cfr.txt) 和 [1.7.10 实机日志](../../deliverables/r2-arch-p6/logs/original-moor.log)。

## 创造栏、旧身份与现代支撑

现代运行时的九个英文显示名均为 Moor，各物品 NBT 为空。表内全栏序号从 1 起算。独立 `mfqm:moor` 位于第 22 项，名称为 Temp Morass Converter。旧 meta 对应依据物品和注册映射；旧 getSubBlocks 明列 1–8。表中第 1 项代表现代创造栏另外展示的基础方块物品，不据此推定旧创造栏也额外列出 meta 0。

|系列次序|全栏序号|物品（mfqm 命名空间）|旧注册名 / meta|放置后的 mfqm:morass variant|硬底（格）|
|---:|---:|---|---|---:|---:|
|1|10|morass|MFQM:Morass / 0|0|.70|
|2|146|morass_1|MFQM:Morass / 1|1|.50|
|3|147|morass_2|MFQM:Morass / 2|2|.25|
|4|148|morass_3|MFQM:Morass / 3|3|无|
|5|149|morass_4|MFQM:Morass / 4|4|无|
|6|150|morass_5|MFQM:Morass / 5|5|无|
|7|151|morass_6|MFQM:Morass / 6|6|无|
|8|152|morass_7|MFQM:Morass / 7|7|无|
|9|153|morass_8|MFQM:Morass / 8|8|无|

## 授权与交付

原 JAR SHA-256 为 `2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b`。官方许可页的声明是 “This work is dedicated to the public domain.”。以官方文件、项目署名和逐项来源审查作为依据。公开范围取 Moor0–7 及 Moor_side1。对桶图标、与原版木纹相似的方块、来源未单独确认的音效等，继续保留本地导入方式。CSV 包含 297 项 PNG、动画描述和音效的路径、哈希及决定。未使用 AI 贴图、未修改旧 JAR。参见 [逐项决定](ASSET_RIGHTS.csv)、[包内署名](MFQM-ASSET-LICENSE.txt)、[许可原文](https://www.curseforge.com/minecraft/mc-mods/more-fun-quicksand-mod/license)、[发行文件](https://www.curseforge.com/minecraft/mc-mods/more-fun-quicksand-mod/files/6307493)。

## 回归测试

|层次|实测范围|结果与证据|
|---|---|---|
|Gradle / Forge|Java 17，clean、test、build、重混淆测试夹具、runGameTestServer|53 项单元测试，62 项必需 GameTest。53 项计数来自 JUnit XML。包括原有 Bog 平地一格扩散、13 家族桶回收和放置、水冲毁、第三方测试方块与容器、材质遮光、挖掘目标、存档、污渍与移动测试。|
|挖掘穷举|13 家族 × 16 个 LEVEL × 徒手/铁锹 × 生存/创造|832 项通过；使用世界射线、读取进度、走 ServerPlayerGameMode.destroyBlock，并断言目标随后为空气。水保护的另行矩阵包含 51 种材料 × 4 类水操作。|
|安装包挖掘|单人实际客户端与独立专服各 8 例|每例都记录射线或所挖状态、客户端移除、服务端唯一一次 BreakEvent 及稍后的格子状态。两种模式均实测水下徒手 Tar、水下铁锹挖流动 Honey、脚陷 Mud 挖 Acid。流动 Sinky Liquid 的记录能看到成功破坏后重新流入。|
|Moor 支撑|9 变体 × 开放/封边 × 有底/无底 × 单层/叠层|72 组实际实体移动结果。无材料硬底的格子，在下方有石头时由石头托住；另有接触期跳跃约束检查。|
|破裂|9 个起始态 × 3 个抽签分支、同位置重复接触、已加载区块接缝、拒绝加载远端|27 项序列验证初始、过渡、终态与序列化。固定种子 1701 的 100,000 次设计抽签分别产生 29,930 / 50,204 / 19,866 个结果。|
|污渍|实际单人客户端，资源重载和局部水洗|手部所在材料覆盖的像素从 92 降到 33，腿部泥污保持 32。原始屏幕帧、掩码、CSV 与哈希保存在 logs/pixels，原始客户端日志为 coating.log。旧配置迁移首次记录在 single-first.log。|
|注册与资源|与历史运行时 JSON 全量比较；三种安装包逐类比对|注册表和 153 个创造栏条目相同。三种包的 159 个 class 内容字节相同。兼容版含 0 张旧 PNG；公开原版材质版含 9 张；完整本地版含 136 张。完整本地导入验证了 377 个资源条目和模型引用。|

最早的编译、配置或测试场景失败记录一并保留。初次 GameTest 暴露 Forge 对配置校验器传入 null 的问题，已修正。首轮安装包夹具未保持攻击键；水下观察窗的玻璃也曾被射线命中。最终夹具使用正常持续攻击，并用侧挂标牌隔水，服务端记录水下标志。正式安装只需选择一个玩法 JAR。详细限制见 [已知问题](KNOWN_ISSUES.zh-CN.md)。

安装包实机补测中，本地完整原版材质版的第三人称前后视角均在材料边界收近，视线起点进入泥浆后命中所在格；第一人称开启和隐藏 HUD 时，探针采样到的通道范围均为 3–8。实际生存破坏了泥浆，后方草块保留。两名客户端连接同一专服时，观察者收到另一玩家的污渍，记录包含离开、重新进入追踪范围后的同步；操作者跨维度、重生后的材料像素计数均为 32 / 66 / 27。详见 logs/camera-target.log、actor.log、watcher.log 和 coating-dedicated.log。

全量安装包比较覆盖三版的 class 与注册模型资源引用；两次公开兼容版构建的整个 JAR 字节相同。PR 目标为 r2b1-mud-prototype。仅保留本阶段的发布记录，后续原版逐方法解析有待新的正式任务书。

## 最终复验

独立专服生成 25 项进行中的草层任务并立即保存。读取磁盘中的位置和分支，重启后逐格比对，25/25 与已保存的结果相符，覆盖 COOLDOWN、BREAK、FINISH。首次读回脚本遇到启动超时，另一次在演化结束前只观察到 11 格。最终核对沿用原存档和原有 25 项预期值，未重新播种。见 [写盘解析](../../deliverables/r2-arch-p6/logs/rupture-inspect.log)、[逐格结果](../../deliverables/r2-arch-p6/logs/rupture-disk-final.log) 和 [最终汇总](../../deliverables/r2-arch-p6/logs/rupture-final-driver.log)。

并行实验期间有一次 Gradle 守护进程在内存压力下退出。随后使用 1 GiB Gradle 堆重新执行 clean、test、build、夹具重混淆及 GameTest，4 分 39 秒构建成功。最终 JUnit 53/53、Forge GameTest 62/62。对最后一次重建的兼容 JAR 和测试夹具逐字节比较，均与交付文件相同。日志保留了成功和失败两次记录。[最终 Gradle 日志](../../deliverables/r2-arch-p6/logs/closure-gradle.log) · [失败尝试](../../deliverables/r2-arch-p6/logs/attempts/closure-memory.log) · [校验清单](../../deliverables/r2-arch-p6/SHA256SUMS)
