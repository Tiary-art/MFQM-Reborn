# MFQM:SinkingRug · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 SinkingWoolBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@7394，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Sinking Rug, 1→Sinking Rug, 2→Sinking Rug, 3→Sinking Rug, 4→Sinking Rug, 5→Sinking Rug, 6→Sinking Rug, 7→Sinking Rug, 8→Sinking Rug, 9→Sinking Rug, 10→Sinking Rug, 11→Sinking Rug, 12→Sinking Rug, 13→Sinking Rug, 14→Sinking Rug, 15→Sinking Rug。B 类内直接配置字段 AOA, AOADimCeleve, DmgMul, QSOpacity，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockSinkingWool → net/minecraft/block/BlockColored
- 接触 MoreFunQuicksandMod/main/blocks/BlockSinkingWool#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code a8b691d4e7cdd8ffd4f5cae9799aba1a074ef2954aba697c3345ff749919e18c，javap / CFR 行 57 / 58
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockSinkingWool#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|jump|stuck|suction|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:SinkingRug/0 / MFQM:SinkingRug / 0 / 1.0 / none
- MFQM:SinkingRug/1 / MFQM:SinkingRug / 1 / 1.0 / none
- MFQM:SinkingRug/3 / MFQM:SinkingRug / 3 / 1.0 / none
- MFQM:SinkingRug/7 / MFQM:SinkingRug / 7 / 1.0 / none
- MFQM:SinkingRug/15 / MFQM:SinkingRug / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:SinkingRug / 0 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 1 / 1 / MFQM:SinkingRug / 1 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 2 / 2 / MFQM:SinkingRug / 2 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 3 / 3 / MFQM:SinkingRug / 3 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 4 / 4 / MFQM:SinkingRug / 4 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 5 / 5 / MFQM:SinkingRug / 5 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 6 / 6 / MFQM:SinkingRug / 6 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 7 / 7 / MFQM:SinkingRug / 7 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 8 / 8 / MFQM:SinkingRug / 8 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 9 / 9 / MFQM:SinkingRug / 9 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 10 / 10 / MFQM:SinkingRug / 10 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 11 / 11 / MFQM:SinkingRug / 11 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 12 / 12 / MFQM:SinkingRug / 12 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 13 / 13 / MFQM:SinkingRug / 13 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 14 / 14 / MFQM:SinkingRug / 14 / 0.0639 / -0.16 / 0.0 / false / 0.0
- 15 / 15 / MFQM:SinkingRug / 15 / 0.0639 / -0.16 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/2.0。取负前 oy 按源码顺序为 y - p + 1.0；y - p - 0.5。K 比较常量 0.45, 0.5, 0.9, 1.2, 1.35, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X *= 0.71；X *= ftrop。不能串行为一个公式。坐标修正 func_70107_b@1762,2163。
- Y 读写 field_70181_x@19,297,570,583,593,600,1053,1059,1066,1087,1093,1100,1121,1127,1134,1289,1307,1419,1437,1541,1594,1859,1881,2169,2218,2393,2406,2415,2435,2449,2462,2471,2491,2510,2523,2532,2552,2595,2607,2614。web、受困及吸附候选 suctionWorldCheck@1280,1410,1850 func_70110_aj@1702,2053,2382,2499,2622,2677 setStuckEffect@1984,2334,2582,2652。
- 客户端标记 field_72995_K@350。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.07485 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.07485 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0639 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.033227999999998835 / 0.07485 / 0.0 / false / -0.04499999999995907 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.033227999999998835 / 0.07485 / 0.0 / false / -0.04499999999995907 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.08515 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.07485 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.07485 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0639 / -0.08515 / 0.0 / false / -0.07714285714286007 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0639 / 0.07485 / 0.0 / false / -0.07714285714286007 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0639 / 0.07485 / 0.0 / false / -0.07714285714286007 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.083875 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.076125 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.076125 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0639 / -0.09203124999999925 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0639 / 0.06796875000000076 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0639 / 0.06796875000000076 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.056799999999999996 / -0.03515 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
