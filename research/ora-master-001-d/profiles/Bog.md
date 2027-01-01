# MFQM:Bog · 流体陷入 · PARTIAL

按独立分支保留，见算法表。注册 BogBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@5481，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Bog。B 类内直接配置字段 DmgMul, QSCover, QSOpacity，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/liquids/BlockBog → net/minecraftforge/fluids/BlockFluidClassic
- 接触 MoreFunQuicksandMod/main/liquids/BlockBog#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 7507bca9401eefdf13ed5fe48b1ba9d9b43c3411213527655dbb078fc7862eb0，javap / CFR 行 162 / 106
- 碰撞 EXTERNAL_OR_UNKNOWN
- 状态用途与依赖线索 direct_motion_or_state|fluid_candidate|jump|meta|stuck|suction|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:Bog/0 / MFQM:Bog / 0 / 1.0 / none
- MFQM:Bog/1 / MFQM:Bog / 1 / 1.0 / none
- MFQM:Bog/3 / MFQM:Bog / 3 / 1.0 / none
- MFQM:Bog/7 / MFQM:Bog / 7 / 1.0 / none
- MFQM:Bog/15 / MFQM:Bog / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:Bog / 0 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 1 / 1 / MFQM:Bog / 1 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 2 / 2 / MFQM:Bog / 2 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 3 / 3 / MFQM:Bog / 3 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 4 / 4 / MFQM:Bog / 4 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 5 / 5 / MFQM:Bog / 5 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 6 / 6 / MFQM:Bog / 6 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 7 / 7 / MFQM:Bog / 7 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 8 / 8 / MFQM:Bog / 8 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 9 / 9 / MFQM:Bog / 9 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 10 / 10 / MFQM:Bog / 10 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 11 / 11 / MFQM:Bog / 11 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 12 / 12 / MFQM:Bog / 12 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 13 / 13 / MFQM:Bog / 13 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 14 / 14 / MFQM:Bog / 14 / 0.0225 / -0.064 / 0.0 / false / 0.0
- 15 / 15 / MFQM:Bog / 15 / 0.0225 / -0.064 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/5.0。取负前 oy 按源码顺序为 y - p + 1.0 - mtd；y - p - 0.5 - mtd。K 比较常量 0.45, 0.5, 0.9, 1.2, 1.25, 1.3, 1.35, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X *= 0.25；X *= ftrop；X = 0.0。不能串行为一个公式。坐标修正 func_70107_b@1679,2129。
- Y 读写 field_70181_x@26,362,639,652,662,669,1400,1407,1416,1423,1466,1523,1743,1800,1822,1917,1974,2186,2193,2443,2456,2465,2485,2499,2512,2521,2541,2560,2573,2582,2602,2644,2656,2663。web、受困及吸附候选 func_70110_aj@1619,2069,2432,2549,2671,2725 suctionWorldCheck@1791,2177 setStuckEffect@2360,2631,2700。
- 客户端标记 field_72995_K@415。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.064 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0225 / -0.064 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0225 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0225 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / 0.010999999999999996 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0225 / 0.010999999999999996 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0225 / 0.075 / 0.0 / false / -0.04499999999995907 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0225 / 0.075 / 0.0 / false / -0.04499999999995907 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / 0.012124999999999997 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.076125 / 0.0 / true / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / 0.011371287128712868 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / 0.07537128712871287 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / 0.07797029702970297 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.02 / 0.031 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
