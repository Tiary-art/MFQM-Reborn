# MFQM:TangleRootMoss · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 MossBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6628，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Tangleroot Moss。B 类内直接配置字段 ABCDim2, AOA, AOADimAbyss, AOADimLBorean, DmgMul, QSCover，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockMoss → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockMoss#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 5ee0d5c569faeaff5de0d995891423aeb229817ed70c7650e87fbe1e2a2506ba，javap / CFR 行 165 / 151
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockMoss#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|jump|meta|stuck|suction|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:TangleRootMoss/0 / MFQM:TangleRootMoss / 1 / 0.20000000298023224 / none
- MFQM:TangleRootMoss/1 / MFQM:TangleRootMoss / 1 / 0.20000000298023224 / none
- MFQM:TangleRootMoss/3 / MFQM:TangleRootMoss / 1 / 0.20000000298023224 / none
- MFQM:TangleRootMoss/7 / MFQM:TangleRootMoss / 1 / 0.20000000298023224 / none
- MFQM:TangleRootMoss/15 / MFQM:TangleRootMoss / 1 / 0.20000000298023224 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 1 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 2 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 3 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 4 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 5 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 6 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 7 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 8 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 9 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 10 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 11 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 12 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 13 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 14 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 15 / 1 / MFQM:TangleRootMoss / 1 / 0.09 / -0.32 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.01，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/2.0。取负前 oy 按源码顺序为 y - p + 1.0 + uppa；y - p - 0.5 + uppa。K 比较常量 -0.075, 0.45, 0.5, 0.9, 1.2，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0；X += (xx - entity.field_70165_t) / Math.max(suc, kof1m * 25.0)。不能串行为一个公式。坐标修正 —。
- Y 读写 field_70181_x@19,445,709,722,732,739,1223,1245,1399,1425,1774,1831,1988,2014,2131,2180,2415,2434,2476,2495,2504,2510,2519,2525,2591,2598,2640,2647,2656,2663,2672,2678,2687,2694,2830,2837,2843,2850。web、受困及吸附候选 suctionWorldCheck@1214,1390,1979 setStuckEffect@1877,2190,2346,2724,2888 func_70110_aj@1882,2235,2357,2533,2858,2904。
- 客户端标记 field_72995_K@231,498。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 1 / 0.12 / 0.0 / -0.32 / 0.0 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.12 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.12 / 0.0 / 0.25 / 0.0 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.12 / 0.09 / -0.32 / 0.09 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.12 / 0.09 / 0.0 / 0.09 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.12 / 0.09 / 0.25 / 0.09 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.55 / 0.0 / -0.32 / 0.0 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.55 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.55 / 0.0 / 0.25 / 0.0 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.55 / 0.09 / -0.32 / 0.09 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.55 / 0.09 / 0.0 / 0.09 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.55 / 0.09 / 0.25 / 0.09 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.96 / 0.0 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.96 / 0.0 / 0.0 / 0.0 / 0.06513317275562563 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.96 / 0.0 / 0.25 / 0.0 / 0.06513317275562563 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.96 / 0.09 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.96 / 0.09 / 0.0 / 0.0 / 0.001230785577393128 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.96 / 0.09 / 0.25 / 0.0 / 0.001230785577393128 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 1 / passive.EntityPig / 0.08 / -0.22 / 0.0 / False / False
- 1 / Item / 0.08 / -0.22 / 0.0 / False / False
- 1 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
