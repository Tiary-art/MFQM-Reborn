# MFQM:Tar · 流体陷入 · PARTIAL

按独立分支保留，见算法表。注册 TarBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6735，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Tar。B 类内直接配置字段 ABC, ABCDim2, ABCDim3, ABCDim4, AOA, AOADimBarathos, AOADimDeeplands, AOADimDustopia, AOADimGreckon, AOADimIromine, DmgMul, QSCover, QSGas, QSHotTar, QSOpacity, QSTarTreads, TBL, TBLDim, WLD, WLDDim，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/liquids/BlockTar → net/minecraftforge/fluids/BlockFluidClassic
- 接触 MoreFunQuicksandMod/main/liquids/BlockTar#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 14eec86aa0476007337c72c3a060ab997914ee8cb683ac848c5dad42335abce3，javap / CFR 行 141 / 110
- 碰撞 EXTERNAL_OR_UNKNOWN
- 状态用途与依赖线索 direct_motion_or_state|effects|fluid_candidate|jump|meta|stuck|suction|web。特殊实体类型检查 MoreFunQuicksandMod/main/entity/EntityTarSlime|net/minecraft/entity/EntityLivingBase|net/minecraft/entity/monster/EntityMob|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:Tar/0 / MFQM:Tar / 0 / 1.0 / none
- MFQM:Tar/1 / MFQM:Tar / 1 / 1.0 / none
- MFQM:Tar/3 / MFQM:Tar / 3 / 1.0 / none
- MFQM:Tar/7 / MFQM:Tar / 7 / 1.0 / none
- MFQM:Tar/15 / MFQM:Tar / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:Tar / 0 / 0.0 / -0.16 / 0.0 / false / 0.0
- 1 / 1 / MFQM:Tar / 1 / 0.0 / -0.16 / 0.0 / false / 0.0
- 2 / 2 / MFQM:Tar / 2 / 0.0 / -0.16 / 0.0 / false / 0.0
- 3 / 3 / MFQM:Tar / 3 / 0.0 / -0.16 / 0.0 / false / 0.0
- 4 / 4 / MFQM:Tar / 4 / 0.0 / -0.16 / 0.0 / false / 0.0
- 5 / 5 / MFQM:Tar / 5 / 0.0 / -0.16 / 0.0 / false / 0.0
- 6 / 6 / MFQM:Tar / 6 / 0.0 / -0.16 / 0.0 / false / 0.0
- 7 / 7 / MFQM:Tar / 7 / 0.0 / -0.16 / 0.0 / false / 0.0
- 8 / 8 / MFQM:Tar / 8 / 0.0 / -0.16 / 0.0 / false / 0.0
- 9 / 9 / MFQM:Tar / 9 / 0.0 / -0.16 / 0.0 / false / 0.0
- 10 / 10 / MFQM:Tar / 10 / 0.0 / -0.16 / 0.0 / false / 0.0
- 11 / 11 / MFQM:Tar / 11 / 0.0 / -0.16 / 0.0 / false / 0.0
- 12 / 12 / MFQM:Tar / 12 / 0.0 / -0.16 / 0.0 / false / 0.0
- 13 / 13 / MFQM:Tar / 13 / 0.0 / -0.16 / 0.0 / false / 0.0
- 14 / 14 / MFQM:Tar / 14 / 0.0 / -0.16 / 0.0 / false / 0.0
- 15 / 15 / MFQM:Tar / 15 / 0.0 / -0.16 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/2.0。取负前 oy 按源码顺序为 y - p + 1.0 - 0.075 - mtd；y - p - 0.5 + 0.075 - mtd。K 比较常量 0.45, 0.5, 0.75, 0.9, 1.25, 1.3, 1.35，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0；X += (xx - entity.field_70165_t) / Math.max(5.0, kof1m * 25.0)。不能串行为一个公式。坐标修正 func_70107_b@2962。
- Y 读写 field_70181_x@26,604,863,876,886,893,955,961,968,989,995,1002,1023,1029,1036,1096,1102,1109,1130,1136,1143,1164,1170,1177,2028,2050,2149,2171,2248,2269,2632,2654,2767,2788,3099,3112,3121,3141,3155,3168,3177,3197,3216,3229,3238,3258,3434,3446,3453。web、受困及吸附候选 suctionWorldCheck@2019,2140,2623 func_70110_aj@2311,2897,3088,3205,3461,3516 setStuckEffect@2371,2798,3040,3288,3491。
- 客户端标记 field_72995_K@657,1710,3298。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.07339901477832539 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.07339901477832539 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / 0.07339901477832539 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / 0.07339901477832539 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.0893 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.0707 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.0707 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.09543378995433717 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / 0.06456621004566283 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / 0.06456621004566283 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.0893 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.0707 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.0707 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.09543378995433717 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / 0.06456621004566283 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / 0.06456621004566283 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / -0.037500000000000006 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
