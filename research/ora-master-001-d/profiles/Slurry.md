# MFQM:Slurry · 流体陷入 · PARTIAL

按独立分支保留，见算法表。注册 SlurryBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6997，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Slurry。B 类内直接配置字段 DmgMul, QSCover, QSGas, QSOpacity, TBL，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/liquids/BlockSlurry → net/minecraftforge/fluids/BlockFluidClassic
- 接触 MoreFunQuicksandMod/main/liquids/BlockSlurry#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code aa602d36c4ba4b9cce4facb5084e0b98deb1360a398a8aba4500dde2bdd4fac2，javap / CFR 行 379 / 192
- 碰撞 EXTERNAL_OR_UNKNOWN
- 状态用途与依赖线索 direct_motion_or_state|effects|fluid_candidate|jump|meta|stuck|suction|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:Slurry/0 / MFQM:Slurry / 0 / 1.0 / none
- MFQM:Slurry/1 / MFQM:Slurry / 1 / 1.0 / none
- MFQM:Slurry/3 / MFQM:Slurry / 3 / 1.0 / none
- MFQM:Slurry/7 / MFQM:Slurry / 7 / 1.0 / none
- MFQM:Slurry/15 / MFQM:Slurry / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:Slurry / 0 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 1 / 1 / MFQM:Slurry / 1 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 2 / 2 / MFQM:Slurry / 2 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 3 / 3 / MFQM:Slurry / 3 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 4 / 4 / MFQM:Slurry / 4 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 5 / 5 / MFQM:Slurry / 5 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 6 / 6 / MFQM:Slurry / 6 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 7 / 7 / MFQM:Slurry / 7 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 8 / 8 / MFQM:Slurry / 8 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 9 / 9 / MFQM:Slurry / 9 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 10 / 10 / MFQM:Slurry / 10 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 11 / 11 / MFQM:Slurry / 11 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 12 / 12 / MFQM:Slurry / 12 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 13 / 13 / MFQM:Slurry / 13 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 14 / 14 / MFQM:Slurry / 14 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 15 / 15 / MFQM:Slurry / 15 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/1.5。取负前 oy 按源码顺序为 y - p + 1.0 - mtd；y - p - 0.5 - mtd。K 比较常量 0.45, 0.5, 0.9, 1.3, 1.35, 1.5，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0。不能串行为一个公式。坐标修正 func_70107_b@2104,2487。
- Y 读写 field_70181_x@26,379,642,655,665,672,1290,1296,1303,1324,1330,1337,1358,1364,1371,1893,1954,2161,2183,2276,2337,2614,2627,2636,2656,2670,2683,2692,2712,2731,2744,2753,2773,2851,2863,2870。web、受困及吸附候选 func_70110_aj@2044,2427,2603,2720,2878,2932 suctionWorldCheck@2152 setStuckEffect@2253,2555,2802,2907。
- 客户端标记 field_72995_K@432,1463。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.06112489498004661 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.06112489498004661 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / 0.06112489498004661 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / 0.06112489498004661 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.07475 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.07475 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / 0.07475 / 0.0 / false / -0.04499999999995907 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / 0.07475 / 0.0 / false / -0.04499999999995907 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.15033333333333335 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.063 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.063 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.16468468468468422 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / 0.048648648648649116 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / 0.048648648648649116 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / -0.14666666666666667 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
