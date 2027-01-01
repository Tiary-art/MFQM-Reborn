# MFQM:Larvae · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 LarvaeBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6774，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Larvae。B 类内直接配置字段 未检出，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockLarvae → net/minecraft/block/BlockContainer
- 接触 MoreFunQuicksandMod/main/blocks/BlockLarvae#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 5f4f9dafbc7daa3a3ebe3550012644190915844111ad13ff850cfe2bd05c2a9d，javap / CFR 行 128 / 116
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockLarvae#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|effects|jump|stuck|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/item/EntityItem|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:Larvae/0 / MFQM:Larvae / 0 / 1.0 / none
- MFQM:Larvae/1 / MFQM:Larvae / 1 / 1.0 / none
- MFQM:Larvae/3 / MFQM:Larvae / 3 / 1.0 / none
- MFQM:Larvae/7 / MFQM:Larvae / 7 / 1.0 / none
- MFQM:Larvae/15 / MFQM:Larvae / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:Larvae / 0 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 1 / 1 / MFQM:Larvae / 1 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 2 / 2 / MFQM:Larvae / 2 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 3 / 3 / MFQM:Larvae / 3 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 4 / 4 / MFQM:Larvae / 4 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 5 / 5 / MFQM:Larvae / 5 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 6 / 6 / MFQM:Larvae / 6 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 7 / 7 / MFQM:Larvae / 7 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 8 / 8 / MFQM:Larvae / 8 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 9 / 9 / MFQM:Larvae / 9 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 10 / 10 / MFQM:Larvae / 10 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 11 / 11 / MFQM:Larvae / 11 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 12 / 12 / MFQM:Larvae / 12 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 13 / 13 / MFQM:Larvae / 13 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 14 / 14 / MFQM:Larvae / 14 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0
- 15 / 15 / MFQM:Larvae / 15 / 0.0 / -0.11560235990294221 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.001，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.1。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/2.0。取负前 oy 按源码顺序为 y - p + 1.0；y - p - 0.5。K 比较常量 0.01, 0.45, 0.5, 0.6, 0.75, 0.9, 1.2, 1.25，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0。不能串行为一个公式。坐标修正 func_70107_b@1162。
- Y 读写 field_70181_x@16,252,511,524,534,541,819,876,1002,1019,1028,1034,1329,1348,1390,1409,1418,1424,1433,1439,1488,1493,1535,1542,1551,1558,1567,1573,2068,2080,2087。web、受困及吸附候选 setStuckEffect@950,1273,1603,2125 func_70110_aj@1096,1447,2095,2356。
- 客户端标记 field_72995_K@305,1607,2129。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.11077189666036515 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.04922810333963486 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.04922810333963486 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / -0.11560235990291416 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / 0.04439764009708584 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / 0.04439764009708584 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.06 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.06 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.16 / 0.0 / false / -0.07714285714286007 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / 0.014814814814814772 / 0.0 / false / -0.07714285714286007 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / 0.014814814814814772 / 0.0 / false / -0.07714285714286007 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.1 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.06 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.06 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.26 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / -0.1 / 0.0 / true / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / -0.1 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / -0.11 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
