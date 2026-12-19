# MFQM:Morass · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 MorassBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@5683，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Moor, 1→Moor, 2→Moor, 3→Moor, 4→Moor, 5→Moor, 6→Moor, 7→Moor, 8→Moor, 9→Moor。B 类内直接配置字段 AOA, AOADimGardencia, DmgMul, QSCover, QSOpacity，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockMorass → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockMorass#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code b12bf44fcf05d8b3e46d019569ed0956f389ff28336c23e682474420d92b5202，javap / CFR 行 540 / 228
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockMorass#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|jump|meta|stuck|suction|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:Morass/0 / MFQM:Morass / 0 / 1.0 / 150.51
- MFQM:Morass/1 / MFQM:Morass / 1 / 1.0 / 150.51
- MFQM:Morass/3 / MFQM:Morass / 3 / 1.0 / 150.51
- MFQM:Morass/7 / MFQM:Morass / 7 / 1.0 / 150.51
- MFQM:Morass/15 / MFQM:Morass / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:Morass / 0 / 0.045 / -0.18346534653464897 / 0.0 / false / 0.0
- 1 / 1 / MFQM:Morass / 1 / 0.045 / -0.19296534653465347 / 0.0 / false / 0.0
- 2 / 2 / MFQM:Morass / 2 / 0.045 / -0.233465346534649 / 0.0 / false / 0.0
- 3 / 3 / MFQM:Morass / 3 / 0.0225 / -0.19296534653465347 / 0.0 / false / 0.0
- 4 / 4 / MFQM:Morass / 4 / 0.0225 / -0.19296534653465347 / 0.0 / false / 0.0
- 5 / 5 / MFQM:Morass / 5 / 0.0225 / -0.19296534653465347 / 0.0 / false / 0.0
- 6 / 6 / MFQM:Morass / 6 / 0.015 / -0.19296534653465347 / 0.0 / false / 0.0
- 7 / 7 / MFQM:Mire / 10 / 0.015 / -0.2215080717078641 / 0.0 / false / 0.0
- 8 / 8 / MFQM:Morass / 9 / 0.015 / -0.2215080717078641 / 0.0 / false / 0.0
- 9 / 9 / MFQM:Mire / 10 / 0.01125 / -0.25346534653465347 / 0.0 / false / 0.0
- 10 / 10 / MFQM:Mire / 10 / 0.01125 / -0.25346534653465347 / 0.0 / false / 0.0
- 11 / 11 / MFQM:Mire / 10 / 0.01125 / -0.25346534653465347 / 0.0 / false / 0.0
- 12 / 12 / MFQM:Mire / 10 / 0.009 / -0.25346534653465347 / 0.0 / false / 0.0
- 13 / 13 / MFQM:Mire / 10 / 0.009 / -0.25346534653465347 / 0.0 / false / 0.0
- 14 / 14 / MFQM:Mire / 10 / 0.009 / -0.25346534653465347 / 0.0 / false / 0.0
- 15 / 15 / MFQM:Mire / 10 / 0.0075 / -0.25346534653465347 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 independent Morass。取负前 oy 按源码顺序为 y - p + 1.0；y - p - 0.5。K 比较常量 0.45, 0.5, 0.9, 1.25, 1.35, 1.4，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X *= 0.5 / mtdkof；X *= 0.5；X *= 0.5880000114440918。不能串行为一个公式。坐标修正 —。
- Y 读写 field_70181_x@29,583,908,921,929,942,949,955,962,1047,1053,1060,1081,1087,1094,1115,1121,1128,2035,2053,2226,2248,2257,2271,2307,2320,2329,2353,2362,2372,2441,2463,2685,2698,2707,2727,2741,2754,2763,2783,2802,2815,2824,2844,2887,2899,2906,3011,3026,3033,3042,3049。web、受困及吸附候选 suctionWorldCheck@2026,2432 func_70110_aj@2145,2674,2791,2914,2976 setStuckEffect@2626,2874,2944。
- 客户端标记 field_72995_K@646,1506。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.17346534653465345 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.08 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.08 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / -0.32 / 0.045 / -0.18346534653464897 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / 0.0 / 0.045 / 0.0700000000000045 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / 0.25 / 0.045 / 0.0700000000000045 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.17346534653465345 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.08 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.08 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.09 / -0.32 / 0.045 / -0.17296534653465345 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.09 / 0.0 / 0.045 / 0.0805 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.09 / 0.25 / 0.045 / 0.0805 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.17996534653465346 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.0735 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.070875 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.045 / -0.18784034653465273 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.045 / 0.06562500000000074 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.045 / 0.0632812500000007 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.04 / -0.09375742574257424 / 0.0 / True / False
- 0 / Item / 0.04704000091552734 / 0.1 / 0.0 / False / False
- 0 / item.EntityBoat / 0.04704000091552734 / 0.1 / 0.0 / False / False
