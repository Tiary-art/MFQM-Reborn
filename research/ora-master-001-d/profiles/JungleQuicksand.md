# MFQM:JungleQuicksand · 流体陷入 · PARTIAL

按独立分支保留，见算法表。注册 JungleQuicksandBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6098，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Jungle Quicksand。B 类内直接配置字段 ABCDim2, ABCDim3, ABCDim4, AOA, AOADimAbyss, AOADimGardencia, DmgMul, QSCover, QSOpacity, TBL，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/liquids/BlockJungleQuicksand → net/minecraftforge/fluids/BlockFluidClassic
- 接触 MoreFunQuicksandMod/main/liquids/BlockJungleQuicksand#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 87d25abbf5ece92e11d293e9791ae1869384f1d82eb0dff6238d262e01bdd483，javap / CFR 行 156 / 104
- 碰撞 EXTERNAL_OR_UNKNOWN
- 状态用途与依赖线索 direct_motion_or_state|fluid_candidate|jump|meta|stuck|suction|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:JungleQuicksand/0 / MFQM:JungleQuicksand / 0 / 1.0 / none
- MFQM:JungleQuicksand/1 / MFQM:JungleQuicksand / 1 / 1.0 / none
- MFQM:JungleQuicksand/3 / MFQM:JungleQuicksand / 3 / 1.0 / none
- MFQM:JungleQuicksand/7 / MFQM:JungleQuicksand / 7 / 1.0 / none
- MFQM:JungleQuicksand/15 / MFQM:JungleQuicksand / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:JungleQuicksand / 0 / 0.0 / -0.16 / 0.0 / false / 0.0
- 1 / 1 / MFQM:JungleQuicksand / 1 / 0.0 / -0.16 / 0.0 / false / 0.0
- 2 / 2 / MFQM:JungleQuicksand / 2 / 0.0 / -0.16 / 0.0 / false / 0.0
- 3 / 3 / MFQM:JungleQuicksand / 3 / 0.0 / -0.16 / 0.0 / false / 0.0
- 4 / 4 / MFQM:JungleQuicksand / 4 / 0.0 / -0.16 / 0.0 / false / 0.0
- 5 / 5 / MFQM:JungleQuicksand / 5 / 0.0 / -0.16 / 0.0 / false / 0.0
- 6 / 6 / MFQM:JungleQuicksand / 6 / 0.0 / -0.16 / 0.0 / false / 0.0
- 7 / 7 / MFQM:JungleQuicksand / 7 / 0.0 / -0.16 / 0.0 / false / 0.0
- 8 / 8 / MFQM:JungleQuicksand / 8 / 0.0 / -0.16 / 0.0 / false / 0.0
- 9 / 9 / MFQM:JungleQuicksand / 9 / 0.0 / -0.16 / 0.0 / false / 0.0
- 10 / 10 / MFQM:JungleQuicksand / 10 / 0.0 / -0.16 / 0.0 / false / 0.0
- 11 / 11 / MFQM:JungleQuicksand / 11 / 0.0 / -0.16 / 0.0 / false / 0.0
- 12 / 12 / MFQM:JungleQuicksand / 12 / 0.0 / -0.16 / 0.0 / false / 0.0
- 13 / 13 / MFQM:JungleQuicksand / 13 / 0.0 / -0.16 / 0.0 / false / 0.0
- 14 / 14 / MFQM:JungleQuicksand / 14 / 0.0 / -0.16 / 0.0 / false / 0.0
- 15 / 15 / MFQM:JungleQuicksand / 15 / 0.0 / -0.16 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/2.0。取负前 oy 按源码顺序为 y - p + 1.0 - mtd；y - p - 0.5 - mtd。K 比较常量 0.45, 0.5, 0.9, 1.2, 1.35, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0。不能串行为一个公式。坐标修正 —。
- Y 读写 field_70181_x@26,487,746,759,769,776,1319,1325,1332,1353,1359,1366,1387,1393,1400,1552,1570,1659,1708,1846,1868,1934,1983,2205,2218,2227,2247,2261,2274,2283,2303,2322,2335,2344,2364,2407,2419,2426。web、受困及吸附候选 suctionWorldCheck@1543,1837 func_70110_aj@1749,2038,2194,2311,2434,2489 setStuckEffect@1993,2146,2394,2464。
- 客户端标记 field_72995_K@540。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.06153512917454357 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.06153512917454357 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / 0.06153512917454357 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / 0.06153512917454357 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.08515 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.07485 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.07485 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.08515 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / 0.07485 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / 0.07485 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.086775 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.073225 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.073225 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.09462053571428498 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / 0.06537946428571502 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / 0.06537946428571502 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / -0.03515 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
