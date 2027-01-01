# MFQM:SinkingClay · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 SClayBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6581，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Sinking Clay。B 类内直接配置字段 DmgMul, QSCover, QSOpacity，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockSinkingClay → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockSinkingClay#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 0099940845610b85f8e3d24d44ac93259abd11b52bc20994292a91ae0fa3a02a，javap / CFR 行 579 / 228
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockSinkingClay#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|jump|meta|stuck|suction|surface_change_candidate|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:SinkingClay/0 / MFQM:SinkingClay / 0 / 1.0 / none
- MFQM:SinkingClay/1 / MFQM:SinkingClay / 1 / 1.0 / none
- MFQM:SinkingClay/3 / MFQM:SinkingClay / 3 / 1.0 / none
- MFQM:SinkingClay/7 / MFQM:SinkingClay / 7 / 1.0 / none
- MFQM:SinkingClay/15 / MFQM:SinkingClay / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:SinkingClay / 0 / 0.08190000236034393 / 0.08 / 0.0 / false / 0.0
- 1 / 1 / MFQM:SinkingClay / 1 / 0.08190000236034393 / 0.08 / 0.0 / false / 0.0
- 2 / 2 / MFQM:SinkingClay / 2 / 0.08190000236034393 / 0.08 / 0.0 / false / 0.0
- 3 / 3 / MFQM:SinkingClay / 3 / 0.08190000236034393 / 0.08 / 0.0 / false / 0.0
- 4 / 4 / MFQM:SinkingClay / 4 / 0.08190000236034393 / 0.08 / 0.0 / false / 0.0
- 5 / 5 / MFQM:SinkingClay / 6 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 6 / 6 / MFQM:SinkingClay / 7 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 7 / 7 / MFQM:SinkingClay / 8 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 8 / 8 / MFQM:SinkingClay / 9 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 9 / 9 / MFQM:SinkingClay / 10 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 10 / 10 / MFQM:SinkingClay / 11 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 11 / 11 / MFQM:SinkingClay / 12 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 12 / 12 / MFQM:SinkingClay / 13 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 13 / 13 / MFQM:SinkingClay / 14 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 14 / 14 / MFQM:SinkingClay / 15 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 15 / 15 / MFQM:SinkingClay / 13 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 1.5，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/1.5|-0.1/10.0。取负前 oy 按源码顺序为 y - p + 1.0；y - p - 0.5。K 比较常量 0.45, 0.5, 0.9, 1.35, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0；X *= 0.91f；X = 0.0；X += (xx - entity.field_70165_t) / Math.max(10.0, kof1m * 25.0)；X *= 0.5880000114440918。不能串行为一个公式。坐标修正 —。
- Y 读写 field_70181_x@16,308,592,605,615,622,673,733,746,756,763,2312,2334,2467,2524,2558,2564,2571,2597,2604,2745,2827,2849,3229,3243,3252,3269,3283,3297,3306,3323,3382,3395,3404,3424,3438,3451,3460,3480,3499,3512,3521,3541,3583,3589,3596,3609,3621,3628,3732,3747,3754,3763,3770。web、受困及吸附候选 suctionWorldCheck@2303,2818 func_70110_aj@2750,3218,3371,3488,3636,3697 setStuckEffect@2761,3170,3571,3666。
- 客户端标记 field_72995_K@386,842,2620。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / 0.08 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.08 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.08 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / -0.32 / 0.08190000236034393 / 0.08 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / 0.0 / 0.08190000236034393 / 0.08 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / 0.25 / 0.08190000236034393 / 0.08 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / 0.1 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.1 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.1 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 5 / 0.55 / 0.09 / -0.32 / 0.0 / -0.14835691823899272 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 6 / 0.55 / 0.09 / 0.0 / 0.0 / 0.06497641509434063 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 6 / 0.55 / 0.09 / 0.25 / 0.0 / 0.06497641509434063 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 6 / 0.96 / 0.0 / -0.32 / 0.0 / -0.14333333333333337 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 7 / 0.96 / 0.0 / 0.0 / 0.0 / 0.06999999999999999 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 7 / 0.96 / 0.0 / 0.25 / 0.0 / 0.06999999999999999 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 7 / 0.96 / 0.09 / -0.32 / 0.0 / -0.15165932452275976 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 8 / 0.96 / 0.09 / 0.0 / 0.0 / 0.06167400881057358 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 8 / 0.96 / 0.09 / 0.25 / 0.0 / 0.06167400881057358 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 5 / passive.EntityPig / 0.0728000020980835 / 0.1 / 0.0 / True / False
- 5 / Item / 0.04704000091552734 / 0.1 / 0.0 / False / False
- 5 / item.EntityBoat / 0.04704000091552734 / 0.1 / 0.0 / False / False
