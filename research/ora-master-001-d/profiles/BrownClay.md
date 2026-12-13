# MFQM:BrownClay · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 BrownClayBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@5903，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Brown Clay, 1→Brown Clay, 2→Brown Clay, 3→Brown Clay, 4→Mineral Clay, 5→Mineral Clay, 6→Mineral Clay, 7→Mineral Clay。B 类内直接配置字段 DmgMul, QSCover, QSOpacity，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockBrownClay → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockBrownClay#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code be8bf9e2a93f01a687b364594b1fde4399e696a6f471b1d8573ce3a939786e09，javap / CFR 行 366 / 178
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockBrownClay#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|jump|meta|stuck|suction|surface_change_candidate|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:BrownClay/0 / MFQM:BrownClay / 0 / 1.0 / none
- MFQM:BrownClay/1 / MFQM:BrownClay / 3 / 1.0 / none
- MFQM:BrownClay/3 / MFQM:BrownClay / 0 / 1.0 / none
- MFQM:BrownClay/7 / MFQM:BrownClay / 7 / 1.0 / none
- MFQM:BrownClay/15 / MFQM:BrownClay / 5 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 1 / MFQM:BrownClay / 1 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 1 / 0 / MFQM:BrownClay / 0 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 2 / 2 / MFQM:BrownClay / 2 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 3 / 0 / MFQM:BrownClay / 0 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 4 / 6 / MFQM:BrownClay / 5 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 5 / 6 / MFQM:BrownClay / 5 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 6 / 5 / MFQM:BrownClay / 6 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 7 / 7 / MFQM:BrownClay / 7 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 8 / 6 / MFQM:BrownClay / 6 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 9 / 4 / MFQM:BrownClay / 4 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 10 / 7 / MFQM:BrownClay / 7 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 11 / 5 / MFQM:BrownClay / 5 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 12 / 7 / MFQM:BrownClay / 7 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 13 / 5 / MFQM:BrownClay / 5 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 14 / 4 / MFQM:BrownClay / 4 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 15 / 6 / MFQM:BrownClay / 6 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/1.5。取负前 oy 按源码顺序为 y - p + 1.0；y - p - 0.5。K 比较常量 0.45, 0.5, 0.9, 1.2, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0。不能串行为一个公式。坐标修正 —。
- Y 读写 field_70181_x@16,291,575,588,598,605,1295,1317,1393,1442,1580,1602,1686,1735,1957,1970,1979,1999,2013,2026,2035,2055,2074,2087,2096,2116,2159,2171,2178。web、受困及吸附候选 suctionWorldCheck@1286,1571 func_70110_aj@1483,1790,1946,2063,2186,2241 setStuckEffect@1745,1898,2146,2216。
- 客户端标记 field_72995_K@369,1071。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.06141205891619449 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.06141205891619449 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / 0.06141205891619449 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / 0.06141205891619449 / 0.0 / true / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.13833333333333336 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.075 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.075 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.13833333333333336 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / 0.075 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / 0.075 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.13983333333333337 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.0735 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.0735 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.1477083333333326 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / 0.06562500000000074 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / 0.06562500000000074 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / -0.07166666666666667 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
