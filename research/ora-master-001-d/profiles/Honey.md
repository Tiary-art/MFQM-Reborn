# MFQM:Honey · 流体陷入 · PARTIAL

按独立分支保留，见算法表。注册 HoneyBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@7160，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Honey。B 类内直接配置字段 DmgMul, QSCover, QSOpacity，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/liquids/BlockHoney → net/minecraftforge/fluids/BlockFluidClassic
- 接触 MoreFunQuicksandMod/main/liquids/BlockHoney#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 0c77aefbb74cc3ccdc101b3918b652ebf7f4d30c644acb25ef8ecbf551eddac7，javap / CFR 行 156 / 105
- 碰撞 EXTERNAL_OR_UNKNOWN
- 状态用途与依赖线索 direct_motion_or_state|effects|fluid_candidate|jump|meta|stuck|suction|web。特殊实体类型检查 MoreFunQuicksandMod/main/entity/EntityBee|net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:Honey/0 / MFQM:Honey / 0 / 1.0 / none
- MFQM:Honey/1 / MFQM:Honey / 1 / 1.0 / none
- MFQM:Honey/3 / MFQM:Honey / 3 / 1.0 / none
- MFQM:Honey/7 / MFQM:Honey / 7 / 1.0 / none
- MFQM:Honey/15 / MFQM:Honey / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:Honey / 0 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 1 / 1 / MFQM:Honey / 1 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 2 / 2 / MFQM:Honey / 2 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 3 / 3 / MFQM:Honey / 3 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 4 / 4 / MFQM:Honey / 4 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 5 / 5 / MFQM:Honey / 5 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 6 / 6 / MFQM:Honey / 6 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 7 / 7 / MFQM:Honey / 7 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 8 / 8 / MFQM:Honey / 8 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 9 / 9 / MFQM:Honey / 9 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 10 / 10 / MFQM:Honey / 10 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 11 / 11 / MFQM:Honey / 11 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 12 / 12 / MFQM:Honey / 12 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 13 / 13 / MFQM:Honey / 13 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 14 / 14 / MFQM:Honey / 14 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 15 / 15 / MFQM:Honey / 15 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/1.5。取负前 oy 按源码顺序为 y - p + 1.0 - mtd；y - p - 0.5 - mtd。K 比较常量 0.45, 0.5, 0.9, 1.3, 1.35, 1.5，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0。不能串行为一个公式。坐标修正 func_70107_b@1860,2237。
- Y 读写 field_70181_x@26,335,598,611,621,628,675,681,688,709,715,722,743,749,756,1554,1572,1655,1716,1917,1939,2032,2093,2358,2371,2380,2400,2414,2427,2436,2456,2475,2488,2497,2517,2559,2571,2578。web、受困及吸附候选 suctionWorldCheck@1545,1908 func_70110_aj@1800,2177,2347,2464,2586,2640 setStuckEffect@2009,2299,2546,2615。
- 客户端标记 field_72995_K@388,1396。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.060304426591052694 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.060304426591052694 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / 0.060304426591052694 / 0.0 / false / -0.04499999999995907 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / 0.060304426591052694 / 0.0 / false / -0.04499999999995907 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.07375 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.07375 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / 0.07375 / 0.0 / false / -0.07499999999998863 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / 0.07375 / 0.0 / false / -0.07499999999998863 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.15383333333333335 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.05949999999999999 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.05949999999999999 / 0.0 / true / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.16738738738738695 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / 0.045945945945946386 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / 0.045945945945946386 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / -0.14666666666666667 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
