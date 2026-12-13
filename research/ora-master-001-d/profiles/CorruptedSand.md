# MFQM:CorruptedSand · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 CSandBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6816，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Corrupted Sand。B 类内直接配置字段 DmgMul，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockCorruptedSand → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockCorruptedSand#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code d1796db5876a1303070d240c8aff8712c17c83cde5ce89968344059b57e06d9b，javap / CFR 行 49 / 71
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockCorruptedSand#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|effects|jump|meta|stuck|suction|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:CorruptedSand/0 / MFQM:CorruptedSand / 0 / 1.0 / none
- MFQM:CorruptedSand/1 / MFQM:CorruptedSand / 1 / 0.9375 / none
- MFQM:CorruptedSand/3 / MFQM:CorruptedSand / 3 / 0.8125 / none
- MFQM:CorruptedSand/7 / MFQM:CorruptedSand / 7 / 0.5625 / none
- MFQM:CorruptedSand/15 / MFQM:CorruptedSand / 15 / 0.10000000149011612 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:CorruptedSand / 0 / 0.0 / 0.0 / 0.0 / false / 0.0
- 1 / 1 / MFQM:CorruptedSand / 1 / 0.0 / 0.0 / 0.0 / false / 0.0
- 2 / 2 / MFQM:CorruptedSand / 2 / 0.0 / 0.0 / 0.0 / false / 0.0
- 3 / 3 / MFQM:CorruptedSand / 3 / 0.0 / 0.0 / 0.0 / false / 0.0
- 4 / 4 / MFQM:CorruptedSand / 4 / 0.0 / 0.0 / 0.0 / false / 0.0
- 5 / 5 / MFQM:CorruptedSand / 5 / 0.0 / 0.0 / 0.0 / false / 0.0
- 6 / 6 / MFQM:CorruptedSand / 6 / 0.0 / 0.0 / 0.0 / false / 0.0
- 7 / 7 / MFQM:CorruptedSand / 7 / 0.09 / -0.32 / 0.0 / false / 0.0
- 8 / 8 / MFQM:CorruptedSand / 8 / 0.09 / -0.32 / 0.0 / false / 0.0
- 9 / 9 / MFQM:CorruptedSand / 9 / 0.09 / -0.32 / 0.0 / false / 0.0
- 10 / 10 / MFQM:CorruptedSand / 10 / 0.09 / -0.32 / 0.0 / false / 0.0
- 11 / 11 / MFQM:CorruptedSand / 11 / 0.09 / -0.32 / 0.0 / false / 0.0
- 12 / 12 / MFQM:CorruptedSand / 12 / 0.09 / -0.32 / 0.0 / false / 0.0
- 13 / 13 / MFQM:CorruptedSand / 13 / 0.09 / -0.32 / 0.0 / false / 0.0
- 14 / 14 / MFQM:CorruptedSand / 14 / 0.09 / -0.32 / 0.0 / false / 0.0
- 15 / 15 / MFQM:CorruptedSand / 15 / 0.09 / -0.32 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.001，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.1。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/2.0。取负前 oy 按源码顺序为 y - p + 1.0 - mtd / 16.0；y - p - 0.5 - mtd / 16.0。K 比较常量 0.45, 0.5, 0.9, 1.2, 1.35, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0；X += (xx - entity.field_70165_t) / Math.max(2.5, kof1m * 5.0)。不能串行为一个公式。坐标修正 func_70107_b@1715。
- Y 读写 field_70181_x@26,308,567,580,590,597,1070,1092,1143,1150,1416,1473,1499,1522,1579,1830,1837,1879,1886,1895,1902,1955,1968,1977,1997,2011,2024,2033,2053,2072,2085,2094,2114,2193,2205,2212。web、受困及吸附候选 suctionWorldCheck@1061 setStuckEffect@1589,1783,2144,2250 func_70110_aj@1649,1944,2061,2220,2275,2300,2384。
- 客户端标记 field_72995_K@361,933,2343。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.08515 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.07485 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / -0.17515 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.14415873015872577 / 0.0 / false / -0.04499999999995907 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / 0.01584126984127424 / 0.0 / false / -0.04499999999995907 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / -0.23415873015872576 / 0.0 / false / -0.04499999999995907 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.097 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.063 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / -0.187 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.1613513513513509 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / -0.0013513513513508865 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / -0.2513513513513509 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / -0.09217857142856789 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
