# MFQM:SoftGravel · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 SoftGravelBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@7086，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Soft Gravel, 1→Silt Sludge。B 类内直接配置字段 AOA, AOADimBarathos, DmgMul, QSCover, QSOpacity，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockSoftGravel → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockSoftGravel#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 6f0aa5408f9ec44c1272aa9c3eca4114cfbdfdeaf2ae8ae1309fe70bd50219d5，javap / CFR 行 145 / 107
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockSoftGravel#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|jump|meta|stuck|suction|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:SoftGravel/0 / MFQM:SoftGravel / 0 / 1.0 / 150.8000030517578
- MFQM:SoftGravel/1 / MFQM:SoftGravel / 1 / 1.0 / none
- MFQM:SoftGravel/3 / MFQM:SoftGravel / 3 / 1.0 / none
- MFQM:SoftGravel/7 / MFQM:SoftGravel / 7 / 1.0 / none
- MFQM:SoftGravel/15 / MFQM:SoftGravel / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:SoftGravel / 0 / 0.24 / 0.0 / 0.0 / false / 0.0
- 1 / 1 / MFQM:SoftGravel / 1 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 2 / 2 / MFQM:SoftGravel / 2 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 3 / 3 / MFQM:SoftGravel / 3 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 4 / 4 / MFQM:SoftGravel / 4 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 5 / 5 / MFQM:SoftGravel / 5 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 6 / 6 / MFQM:SoftGravel / 6 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 7 / 7 / MFQM:SoftGravel / 7 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 8 / 8 / MFQM:SoftGravel / 8 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 9 / 9 / MFQM:SoftGravel / 9 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 10 / 10 / MFQM:SoftGravel / 10 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 11 / 11 / MFQM:SoftGravel / 11 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 12 / 12 / MFQM:SoftGravel / 12 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 13 / 13 / MFQM:SoftGravel / 13 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 14 / 14 / MFQM:SoftGravel / 14 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 15 / 15 / MFQM:SoftGravel / 15 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis * 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate 0.0/1.5。取负前 oy 按源码顺序为 y - p + 1.0；y - p - 0.5。K 比较常量 0.4, 0.45, 0.5, 0.9, 1.2, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0；X -= 0.2 * mul；X -= 0.05 * mul；X += 0.2 * mul；X += 0.05 * mul；X = 0.0；X = 0.0。不能串行为一个公式。坐标修正 —。
- Y 读写 field_70181_x@26,119,620,927,933,957,1081,1340,1351,1361,1368,1981,1999,2068,2117,2255,2277,2341,2390,2612,2625,2634,2654,2668,2681,2690,2710,2761,2774,2783,2803,2845,2857,2864。web、受困及吸附候选 suctionWorldCheck@1972,2246 func_70110_aj@2158,2445,2601,2750,2872,2927 setStuckEffect@2400,2553,2832,2902。
- 客户端标记 field_72995_K@146,1134。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / 0.08360000000000008 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.08360000000000008 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.08360000000000008 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / 0.08360000000000008 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / 0.08360000000000008 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / 0.08360000000000008 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.23 / 0.0 / 0.0 / False / False
- 0 / Item / 0.0 / 0.0 / 0.0 / False / False
- 0 / item.EntityBoat / 0.0 / 0.0 / 0.0 / False / False
