# MFQM:SwallowingFlesh · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 SwFleshBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6911，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Swallowing Flesh。B 类内直接配置字段 ABCDim2, AOA, AOADimAbyss, BoP, DmgMul, QSCover, QSOpacity, QSTentacles，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockSwallowingFlesh → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockSwallowingFlesh#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code eb0bbd0eed831d9cad9168ff25cfe067f1efc7ec341c1e861c934d62b669446a，javap / CFR 行 74 / 89
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockSwallowingFlesh#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|jump|stuck|suction|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:SwallowingFlesh/0 / MFQM:SwallowingFlesh / 0 / 1.0 / none
- MFQM:SwallowingFlesh/1 / MFQM:SwallowingFlesh / 1 / 1.0 / none
- MFQM:SwallowingFlesh/3 / MFQM:SwallowingFlesh / 3 / 1.0 / none
- MFQM:SwallowingFlesh/7 / MFQM:SwallowingFlesh / 7 / 1.0 / none
- MFQM:SwallowingFlesh/15 / MFQM:SwallowingFlesh / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:SwallowingFlesh / 0 / 0.0 / -0.16 / 0.0 / false / 0.0
- 1 / 1 / MFQM:SwallowingFlesh / 1 / 0.0 / -0.16 / 0.0 / false / 0.0
- 2 / 2 / MFQM:SwallowingFlesh / 2 / 0.0 / -0.16 / 0.0 / false / 0.0
- 3 / 3 / MFQM:SwallowingFlesh / 3 / 0.0 / -0.16 / 0.0 / false / 0.0
- 4 / 4 / MFQM:SwallowingFlesh / 4 / 0.0 / -0.16 / 0.0 / false / 0.0
- 5 / 5 / MFQM:SwallowingFlesh / 5 / 0.0 / -0.16 / 0.0 / false / 0.0
- 6 / 6 / MFQM:SwallowingFlesh / 6 / 0.0 / -0.16 / 0.0 / false / 0.0
- 7 / 7 / MFQM:SwallowingFlesh / 7 / 0.0 / -0.16 / 0.0 / false / 0.0
- 8 / 8 / MFQM:SwallowingFlesh / 8 / 0.0 / -0.16 / 0.0 / false / 0.0
- 9 / 9 / MFQM:SwallowingFlesh / 9 / 0.0 / -0.16 / 0.0 / false / 0.0
- 10 / 10 / MFQM:SwallowingFlesh / 10 / 0.0 / -0.16 / 0.0 / false / 0.0
- 11 / 11 / MFQM:SwallowingFlesh / 11 / 0.0 / -0.16 / 0.0 / false / 0.0
- 12 / 12 / MFQM:SwallowingFlesh / 12 / 0.0 / -0.16 / 0.0 / false / 0.0
- 13 / 13 / MFQM:SwallowingFlesh / 13 / 0.0 / -0.16 / 0.0 / false / 0.0
- 14 / 14 / MFQM:SwallowingFlesh / 14 / 0.0 / -0.16 / 0.0 / false / 0.0
- 15 / 15 / MFQM:SwallowingFlesh / 15 / 0.0 / -0.16 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/2.0。取负前 oy 按源码顺序为 y - p + 1.0；y - p - 0.5。K 比较常量 0.45, 0.5, 0.9, 1.2, 1.35, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0。不能串行为一个公式。坐标修正 —。
- Y 读写 field_70181_x@19,349,608,621,631,638,995,1001,1008,1029,1035,1042,1063,1069,1076,1403,1421,1524,1546,1642,1695,1833,1855,1940,1993,2215,2228,2237,2257,2271,2284,2293,2313,2332,2345,2354,2374,2417,2429,2436。web、受困及吸附候选 suctionWorldCheck@1394,1515,1824 func_70110_aj@1736,2048,2204,2321,2444,2499 setStuckEffect@2003,2156,2404,2474。
- 客户端标记 field_72995_K@402,1168。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.085 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.085 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / 0.075 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.086775 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.073225 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.073225 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.09462053571428498 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / 0.06537946428571502 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / 0.06537946428571502 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / -0.035 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
