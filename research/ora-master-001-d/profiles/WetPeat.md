# MFQM:WetPeat · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 WetPeatBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@5757，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Wet Peat。B 类内直接配置字段 DmgMul, QSCover, QSOpacity，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockWetPeat → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockWetPeat#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 991912e0c12f9b70c6f4ec38d1456c3e55c367820fe6e3b575013e2e568eba48，javap / CFR 行 330 / 161
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockWetPeat#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|jump|meta|stuck|suction|surface_change_candidate|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:WetPeat/0 / MFQM:WetPeat / 4 / 1.0 / none
- MFQM:WetPeat/1 / MFQM:WetPeat / 1 / 1.0 / none
- MFQM:WetPeat/3 / MFQM:WetPeat / 3 / 1.0 / none
- MFQM:WetPeat/7 / MFQM:WetPeat / 7 / 1.0 / none
- MFQM:WetPeat/15 / MFQM:WetPeat / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 3 / MFQM:WetPeat / 4 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 1 / 1 / MFQM:WetPeat / 1 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 2 / 2 / MFQM:WetPeat / 4 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 3 / 3 / MFQM:WetPeat / 3 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 4 / 4 / MFQM:WetPeat / 4 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 5 / 5 / MFQM:WetPeat / 5 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 6 / 6 / MFQM:WetPeat / 6 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 7 / 7 / MFQM:WetPeat / 7 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 8 / 8 / MFQM:WetPeat / 8 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 9 / 9 / MFQM:WetPeat / 9 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 10 / 10 / MFQM:WetPeat / 10 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 11 / 11 / MFQM:WetPeat / 11 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 12 / 12 / MFQM:WetPeat / 2 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 13 / 13 / MFQM:WetPeat / 13 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 14 / 14 / MFQM:WetPeat / 14 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0
- 15 / 15 / MFQM:WetPeat / 15 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/1.5。取负前 oy 按源码顺序为 y - p + 1.0；y - p - 0.5。K 比较常量 0.45, 0.5, 0.9, 1.2, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0。不能串行为一个公式。坐标修正 func_70107_b@1608,1891。
- Y 读写 field_70181_x@16,290,574,587,597,604,1096,1118,1194,1243,1381,1403,1652,1665,1674,1694,1708,1721,1730,1750,2010,2023,2032,2052,2066,2079,2088,2108,2157,2170,2179,2199,2241,2253,2260。web、受困及吸附候选 suctionWorldCheck@1087,1372 func_70110_aj@1284,1641,1999,2116,2268,2322 setStuckEffect@1494,1951,2228,2297。
- 客户端标记 field_72995_K@368,948。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 3 / 0.12 / 0.0 / -0.32 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 3 / 0.12 / 0.0 / 0.0 / 0.0 / 0.061001824721697524 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 3 / 0.12 / 0.0 / 0.25 / 0.0 / 0.061001824721697524 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 3 / 0.12 / 0.09 / -0.32 / 0.0 / -0.21333333333333335 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 3 / 0.12 / 0.09 / 0.0 / 0.0 / 0.061001824721697524 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 3 / 0.12 / 0.09 / 0.25 / 0.0 / 0.061001824721697524 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 3 / 0.55 / 0.0 / -0.32 / 0.0 / -0.21333333333333335 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 3 / 0.55 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 3 / 0.55 / 0.0 / 0.25 / 0.0 / 0.0 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 3 / 0.55 / 0.09 / -0.32 / 0.0 / -0.21333333333333335 / 0.0 / true / -0.060000000000002274 / 0.0 / 0.0 / False / False
- 3 / 0.55 / 0.09 / 0.0 / 0.0 / 0.0 / 0.0 / true / -0.060000000000002274 / 0.0 / 0.0 / False / False
- 3 / 0.55 / 0.09 / 0.25 / 0.0 / 0.0 / 0.0 / true / -0.060000000000002274 / 0.0 / 0.0 / False / False
- 3 / 0.96 / 0.0 / -0.32 / 0.0 / -0.14300833333333218 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 3 / 0.96 / 0.0 / 0.0 / 0.0 / 0.07032500000000115 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 3 / 0.96 / 0.0 / 0.25 / 0.0 / 0.07032500000000115 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 3 / 0.96 / 0.09 / -0.32 / 0.0 / -0.15054315476190305 / 0.0 / true / -0.07714285714286007 / 0.0 / 0.0 / False / False
- 3 / 0.96 / 0.09 / 0.0 / 0.0 / 0.06279017857143031 / 0.0 / true / -0.07714285714286007 / 0.0 / 0.0 / False / False
- 3 / 0.96 / 0.09 / 0.25 / 0.0 / 0.06279017857143031 / 0.0 / true / -0.07714285714286007 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 4 / passive.EntityPig / 0.0 / -0.14666666666666667 / 0.0 / False / False
- 4 / Item / 0.08 / -0.22 / 0.0 / False / False
- 4 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
