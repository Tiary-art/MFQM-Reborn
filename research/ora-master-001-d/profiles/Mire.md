# MFQM:Mire · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 MireBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6458，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Mire。B 类内直接配置字段 AOA, AOADimGardencia, AOADimGreckon, DmgMul, QSCover, QSOpacity, TBL，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockMire → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockMire#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 3c73f04788bf29bbfca330c0b2b8796c3cbad6f32058c633abf1952259f67eef，javap / CFR 行 540 / 208
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockMire#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|effects|jump|meta|stuck|suction|surface_change_candidate|web。特殊实体类型检查 MoreFunQuicksandMod/main/entity/EntityMuddyBlob|net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:Mire/0 / MFQM:Mire / 0 / 1.0 / none
- MFQM:Mire/1 / MFQM:Mire / 1 / 1.0 / none
- MFQM:Mire/3 / MFQM:Mire / 3 / 1.0 / none
- MFQM:Mire/7 / MFQM:Mire / 7 / 1.0 / none
- MFQM:Mire/15 / MFQM:Mire / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:Mire / 0 / 0.0 / -0.16 / 0.0 / false / 0.0
- 1 / 1 / MFQM:Mire / 1 / 0.0 / -0.16 / 0.0 / false / 0.0
- 2 / 2 / MFQM:Mire / 2 / 0.0 / -0.16 / 0.0 / false / 0.0
- 3 / 3 / MFQM:Mire / 3 / 0.0 / -0.16 / 0.0 / false / 0.0
- 4 / 4 / MFQM:Mire / 4 / 0.0 / -0.16 / 0.0 / false / 0.0
- 5 / 5 / MFQM:Mire / 5 / 0.0 / -0.16 / 0.0 / false / 0.0
- 6 / 6 / MFQM:Mire / 6 / 0.0 / -0.16 / 0.0 / false / 0.0
- 7 / 7 / MFQM:Mire / 7 / 0.0 / -0.16 / 0.0 / false / 0.0
- 8 / 8 / MFQM:Mire / 8 / 0.0 / -0.16 / 0.0 / false / 0.0
- 9 / 9 / MFQM:Mire / 9 / 0.0 / -0.16 / 0.0 / false / 0.0
- 10 / 10 / MFQM:Mire / 10 / 0.0 / -0.16 / 0.0 / false / 0.0
- 11 / 11 / MFQM:Mire / 11 / 0.0 / -0.16 / 0.0 / false / 0.0
- 12 / 12 / MFQM:Mire / 12 / 0.0 / -0.16 / 0.0 / false / 0.0
- 13 / 13 / MFQM:Mire / 13 / 0.0 / -0.16 / 0.0 / false / 0.0
- 14 / 14 / MFQM:Mire / 14 / 0.0 / -0.16 / 0.0 / false / 0.0
- 15 / 15 / MFQM:Mire / 15 / 0.0 / -0.16 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.01，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/2.0。取负前 oy 按源码顺序为 y - p + 1.0；y - p - 0.5。K 比较常量 0.45, 0.5, 0.9, 1.2, 1.25, 1.3, 1.35, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0；X += (xx - entity.field_70165_t) / Math.max(10.0, kof1m * 50.0)。不能串行为一个公式。坐标修正 —。
- Y 读写 field_70181_x@16,484,777,790,800,807,869,875,882,903,909,916,937,943,950,1010,1016,1023,1044,1050,1057,1078,1084,1091,2274,2296,2410,2432,2562,2572,2589,2595,2602,2611,2618,2702,2708,2717,2724,2801,2858,2880,3260,3274,3283,3304,3318,3332,3341,3362,3471,3484,3493,3513,3527,3540,3549,3569,3588,3601,3610,3630,3673,3685,3692。web、受困及吸附候选 suctionWorldCheck@2265,2401,2849 setStuckEffect@2735,2792,3201,3660,3730 func_70110_aj@2740,2751,3249,3460,3577,3700,3755。
- 客户端标记 field_72995_K@571,1191。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.086775 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.55 / 0.0 / 0.0 / 0.0 / 0.073225 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.55 / 0.0 / 0.25 / 0.0 / 0.073225 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 1 / 0.55 / 0.09 / -0.32 / 0.0 / -0.09462053571428498 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 2 / 0.55 / 0.09 / 0.0 / 0.0 / 0.06537946428571502 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 2 / 0.55 / 0.09 / 0.25 / 0.0 / 0.06537946428571502 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 2 / 0.96 / 0.0 / -0.32 / 0.0 / -0.083875 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 3 / 0.96 / 0.0 / 0.0 / 0.0 / 0.076125 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 3 / 0.96 / 0.0 / 0.25 / 0.0 / 0.076125 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 3 / 0.96 / 0.09 / -0.32 / 0.0 / -0.09203124999999925 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 3 / 0.96 / 0.09 / 0.0 / 0.0 / 0.06796875000000076 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 3 / 0.96 / 0.09 / 0.25 / 0.0 / 0.06796875000000076 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 1 / passive.EntityPig / 0.0 / -0.11 / 0.0 / False / False
- 1 / Item / 0.08 / -0.22 / 0.0 / False / False
- 1 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
