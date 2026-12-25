# MFQM:Mucus · 流体陷入 · PARTIAL

按独立分支保留，见算法表。注册 MucusBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6401，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Mucus。B 类内直接配置字段 AOA, AOADimCrystevia, DmgMul, QSCover, QSOpacity，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/liquids/BlockMucus → net/minecraftforge/fluids/BlockFluidClassic
- 接触 MoreFunQuicksandMod/main/liquids/BlockMucus#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 22dc2d8560345b260e3c3802d0aa567d02c7f022015b3114411bb34d37c727f2，javap / CFR 行 141 / 106
- 碰撞 EXTERNAL_OR_UNKNOWN
- 状态用途与依赖线索 direct_motion_or_state|effects|fluid_candidate|jump|meta|stuck|suction|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/item/EntityItem|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:Mucus/0 / MFQM:Mucus / 0 / 1.0 / none
- MFQM:Mucus/1 / MFQM:Mucus / 1 / 1.0 / none
- MFQM:Mucus/3 / MFQM:Mucus / 3 / 1.0 / none
- MFQM:Mucus/7 / MFQM:Mucus / 7 / 1.0 / none
- MFQM:Mucus/15 / MFQM:Mucus / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:Mucus / 0 / 0.0 / -0.16 / 0.0 / false / 0.0
- 1 / 1 / MFQM:Mucus / 1 / 0.0 / -0.16 / 0.0 / false / 0.0
- 2 / 2 / MFQM:Mucus / 2 / 0.0 / -0.16 / 0.0 / false / 0.0
- 3 / 3 / MFQM:Mucus / 3 / 0.0 / -0.16 / 0.0 / false / 0.0
- 4 / 4 / MFQM:Mucus / 4 / 0.0 / -0.16 / 0.0 / false / 0.0
- 5 / 5 / MFQM:Mucus / 5 / 0.0 / -0.16 / 0.0 / false / 0.0
- 6 / 6 / MFQM:Mucus / 6 / 0.0 / -0.16 / 0.0 / false / 0.0
- 7 / 7 / MFQM:Mucus / 7 / 0.0 / -0.16 / 0.0 / false / 0.0
- 8 / 8 / MFQM:Mucus / 8 / 0.0 / -0.16 / 0.0 / false / 0.0
- 9 / 9 / MFQM:Mucus / 9 / 0.0 / -0.16 / 0.0 / false / 0.0
- 10 / 10 / MFQM:Mucus / 10 / 0.0 / -0.16 / 0.0 / false / 0.0
- 11 / 11 / MFQM:Mucus / 11 / 0.0 / -0.16 / 0.0 / false / 0.0
- 12 / 12 / MFQM:Mucus / 12 / 0.0 / -0.16 / 0.0 / false / 0.0
- 13 / 13 / MFQM:Mucus / 13 / 0.0 / -0.16 / 0.0 / false / 0.0
- 14 / 14 / MFQM:Mucus / 14 / 0.0 / -0.16 / 0.0 / false / 0.0
- 15 / 15 / MFQM:Mucus / 15 / 0.0 / -0.16 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 1.5，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/2.0。取负前 oy 按源码顺序为 y - p + 1.0 - mtd；y - p - 0.5 - mtd。K 比较常量 0.45, 0.5, 0.9, 1.2, 1.3, 1.35, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0；X += (xx - entity.field_70165_t) / Math.max(10.0, kof1m * 50.0)。不能串行为一个公式。坐标修正 func_70107_b@2513。
- Y 读写 field_70181_x@26,354,617,630,640,647,1171,1177,1184,1205,1211,1218,1239,1245,1252,1645,1665,1764,1786,1860,1881,2207,2229,2318,2339,2650,2663,2672,2692,2706,2719,2728,2748,2767,2780,2789,2809,2852,2864,2871。web、受困及吸附候选 suctionWorldCheck@1636,1755,2198 setStuckEffect@1940,2349,2591,2839,2909 func_70110_aj@2448,2639,2756,2879,2934。
- 客户端标记 field_72995_K@407,1273。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.047282608695652324 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.047282608695652324 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / 0.047282608695652324 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / 0.047282608695652324 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.0914578947368413 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.06854210526315871 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.06854210526315871 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.0914578947368413 / 0.0 / false / -0.06749999999999545 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / 0.06854210526315871 / 0.0 / false / -0.06749999999999545 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / 0.06854210526315871 / 0.0 / false / -0.06749999999999545 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.0893 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.0707 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.0707 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.09630630630630536 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / 0.06369369369369464 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / 0.06369369369369464 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / -0.0533782608695655 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
