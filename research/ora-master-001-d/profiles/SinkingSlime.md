# MFQM:SinkingSlime · 流体陷入 · PARTIAL

按独立分支保留，见算法表。注册 SlimeBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6344，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Sinking Slime。B 类内直接配置字段 DmgMul, QSCover, QSOpacity，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/liquids/BlockSlime → net/minecraftforge/fluids/BlockFluidClassic
- 接触 MoreFunQuicksandMod/main/liquids/BlockSlime#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 655ebb3679cca4a33a3ced91295b5178641e6527456af5de8e50346332f18a83，javap / CFR 行 154 / 112
- 碰撞 EXTERNAL_OR_UNKNOWN
- 状态用途与依赖线索 direct_motion_or_state|effects|fluid_candidate|jump|meta|stuck|suction|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/monster/EntitySlime|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:SinkingSlime/0 / MFQM:SinkingSlime / 0 / 1.0 / none
- MFQM:SinkingSlime/1 / MFQM:SinkingSlime / 1 / 1.0 / none
- MFQM:SinkingSlime/3 / MFQM:SinkingSlime / 3 / 1.0 / none
- MFQM:SinkingSlime/7 / MFQM:SinkingSlime / 7 / 1.0 / none
- MFQM:SinkingSlime/15 / MFQM:SinkingSlime / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:SinkingSlime / 0 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 1 / 1 / MFQM:SinkingSlime / 1 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 2 / 2 / MFQM:SinkingSlime / 2 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 3 / 3 / MFQM:SinkingSlime / 3 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 4 / 4 / MFQM:SinkingSlime / 4 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 5 / 5 / MFQM:SinkingSlime / 5 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 6 / 6 / MFQM:SinkingSlime / 6 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 7 / 7 / MFQM:SinkingSlime / 7 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 8 / 8 / MFQM:SinkingSlime / 8 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 9 / 9 / MFQM:SinkingSlime / 9 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 10 / 10 / MFQM:SinkingSlime / 10 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 11 / 11 / MFQM:SinkingSlime / 11 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 12 / 12 / MFQM:SinkingSlime / 12 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 13 / 13 / MFQM:SinkingSlime / 13 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 14 / 14 / MFQM:SinkingSlime / 14 / 0.0819 / -0.16 / 0.0 / false / 0.0
- 15 / 15 / MFQM:SinkingSlime / 15 / 0.0819 / -0.16 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/2.0。取负前 oy 按源码顺序为 y - p + 1.0 - mtd；y - p - 0.5 - mtd。K 比较常量 0.35, 0.45, 0.5, 0.9, 1.0, 1.2, 1.25, 1.35, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X *= 0.91；X *= ftrop；X += (xx - entity.field_70165_t) / Math.max(10.0, kof1m * 50.0)。不能串行为一个公式。坐标修正 func_70107_b@2290。
- Y 读写 field_70181_x@26,318,595,608,618,625,699,705,712,733,739,746,767,773,780,1238,1258,1357,1379,1498,1551,2003,2025,2091,2144,2335,2342,2564,2577,2586,2606,2620,2633,2642,2662,2681,2694,2703,2723,2766,2778,2785。web、受困及吸附候选 suctionWorldCheck@1229,1348,1994 setStuckEffect@2154,2505,2753,2823 func_70110_aj@2159,2553,2670,2793,2927。
- 客户端标记 field_72995_K@371,1611,1678,2854。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0819 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.04258799999999851 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / 0.25 / 0.04258799999999851 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.09493074792243612 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.06506925207756388 / 0.0 / true / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.06506925207756388 / 0.0 / true / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0819 / -0.09493074792243612 / 0.0 / true / -0.06749999999999545 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0819 / 0.06506925207756388 / 0.0 / true / -0.06749999999999545 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0819 / 0.06506925207756388 / 0.0 / true / -0.06749999999999545 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.08650000000000001 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.0735 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / -1.4265 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0819 / -0.09287671232876636 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0819 / 0.06712328767123364 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0819 / -1.4328767123287665 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0728 / -0.06559546313799666 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
