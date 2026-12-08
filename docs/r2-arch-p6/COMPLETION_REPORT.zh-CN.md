# R2-ARCH P6 收尾报告

目标为 Minecraft 1.20.1、Forge 47.2.0、Java 17。基线是已合并 PR #10 的 `e59ee0dea933707c74e2728ecf2cea9ff8b743b6`。玩法源码提交为 `2c310dd`。P6 改动集中在流体挖掘、Morass 支撑与破裂、旧版污渍渲染清理。下载与构建见 [安装手册](PLAYTEST.zh-CN.md)。记录在 [测试日志](../../deliverables/r2-arch-p6/logs/)。

## 证据及实现边界

|对象|原版证据|本次决策与评级|
|---|---|---|
|Bog 挖掘|1.1.1 BlockBog 的 func_149737_a 返回 -1，见反编译文件第 97–98 行。ORIGINAL|DESIGN_OVERRIDE。13 个 MFQM 流体家族的全部 LEVEL 使用流面高度作为选取框，硬度 .5，走现代玩家挖掘进度、手持工具和水下修正。源和流都能被挖除；专用挖掘回调移除该格流体。不给方块物品，保留统计、消耗及已有桶路径。|
|独立 Moor 和 Morass|BlockMoor 第 227 行返回空碰撞。BlockMorass 第 184 行起的碰撞与邻接相关，第 631 行起列出 1–8。旧游戏探针分别组合开放/封闭与有底/无底，记录 40 种场景的第 1、10、40 tick。ORIGINAL，仅覆盖所测分支|DESIGN_OVERRIDE。有效硬底按创造栏名称与实际放置结果分档；原有阻力参数独立。运动及不同实体长期轨迹仍为 PARTIAL。|
|破裂概率和时序|旧 BlockMorass.Breaking 第 91 行起；旧版的接触、相邻取样和随机条件不等同于 P6。ORIGINAL 限于有证据的路径|DESIGN_OVERRIDE。仅服务器抽签。30% 保留并冷却 40 刻，50% 在第 20 刻进入 9、第 40 刻进入 ruptured Mire，20% 在第 40 刻直接进入 ruptured Mire。400 ms 卡顿期间的墙钟耗时不能代替游戏刻。|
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
