# MFQM:DryQuicksand · 流体陷入 · PARTIAL

按独立分支保留，见算法表。注册 SandBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@5579，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Dry Quicksand。B 类内直接配置字段 ABC, ABCDim3, ABCDim4, AOA, AOADimPrecasia, DmgMul, QSOpacity, WLD, WLDDim，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/liquids/BlockSand → net/minecraftforge/fluids/BlockFluidClassic
- 接触 MoreFunQuicksandMod/main/liquids/BlockSand#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code b2e82edcfcd2f2be188d6d841c1379eb9341a215e9c9e4525085e952197cc12b，javap / CFR 行 140 / 103
- 碰撞 EXTERNAL_OR_UNKNOWN
- 状态用途与依赖线索 direct_motion_or_state|effects|fluid_candidate|jump|meta|stuck|web。特殊实体类型检查 MoreFunQuicksandMod/main/entity/EntitySandBlob|net/minecraft/entity/EntityLivingBase|net/minecraft/entity/monster/EntityMob|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:DryQuicksand/0 / MFQM:DryQuicksand / 0 / 1.0 / none
- MFQM:DryQuicksand/1 / MFQM:DryQuicksand / 1 / 1.0 / none
- MFQM:DryQuicksand/3 / MFQM:DryQuicksand / 3 / 1.0 / none
- MFQM:DryQuicksand/7 / MFQM:DryQuicksand / 7 / 1.0 / none
- MFQM:DryQuicksand/15 / MFQM:DryQuicksand / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:DryQuicksand / 0 / 0.0 / -0.10461394397892038 / 0.0 / false / 0.0
- 1 / 1 / MFQM:DryQuicksand / 1 / 0.0 / -0.10461394397892038 / 0.0 / false / 0.0
- 2 / 2 / MFQM:DryQuicksand / 2 / 0.0 / -0.10461394397892038 / 0.0 / false / 0.0
- 3 / 3 / MFQM:DryQuicksand / 3 / 0.0 / -0.15128375313115 / 0.0 / false / 0.0
- 4 / 4 / MFQM:DryQuicksand / 4 / 0.0 / -0.15128375313115 / 0.0 / false / 0.0
- 5 / 5 / MFQM:DryQuicksand / 5 / 0.0 / -0.15128375313115 / 0.0 / false / 0.0
- 6 / 6 / MFQM:DryQuicksand / 6 / 0.0 / -0.157178920030928 / 0.0 / false / 0.0
- 7 / 7 / MFQM:DryQuicksand / 7 / 0.0 / -0.157178920030928 / 0.0 / false / 0.0
- 8 / 8 / MFQM:DryQuicksand / 8 / 0.0 / -0.157178920030928 / 0.0 / false / 0.0
- 9 / 9 / MFQM:DryQuicksand / 9 / 0.0 / -0.15875301468530814 / 0.0 / false / 0.0
- 10 / 10 / MFQM:DryQuicksand / 10 / 0.0 / -0.15875301468530814 / 0.0 / false / 0.0
- 11 / 11 / MFQM:DryQuicksand / 11 / 0.0 / -0.15875301468530814 / 0.0 / false / 0.0
- 12 / 12 / MFQM:DryQuicksand / 12 / 0.0 / -0.15934286149977991 / 0.0 / false / 0.0
- 13 / 13 / MFQM:DryQuicksand / 13 / 0.0 / -0.15934286149977991 / 0.0 / false / 0.0
- 14 / 14 / MFQM:DryQuicksand / 14 / 0.0 / -0.15934286149977991 / 0.0 / false / 0.0
- 15 / 15 / MFQM:DryQuicksand / 15 / 0.0 / -0.15961218678662228 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.001，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.1。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/2.0。取负前 oy 按源码顺序为 y - p + 1.0 - (mtd / 3)；y - p - 0.5 - (mtd / 3)。K 比较常量 0.45, 0.5, 0.9, 1.2, 1.35, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0；X += vec_flow.field_72450_a * 0.25 / Math.max(10.0 * disq, 1.0)；X += vec_flow.field_72450_a * 0.25 / Math.max(10.0 * disq, 1.0)。不能串行为一个公式。坐标修正 func_70107_b@1634。
- Y 读写 field_70181_x@26,372,631,644,654,661,1004,1010,1017,1038,1044,1051,1072,1078,1085,1145,1151,1158,1179,1185,1192,1213,1219,1226,1350,1403,1438,1491,1761,1774,1783,1803,1817,1830,1839,1859,1878,1891,1900,1920,1999,2011,2018。web、受困及吸附候选 setStuckEffect@1501,1702,1950,2188 func_70110_aj@1568,1750,1867,2158,2213。
- 客户端标记 field_72995_K@425。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.09858794108380552 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.06141205891619449 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.06141205891619449 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / -0.1046139439788854 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / 0.05538605602111459 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / 0.05538605602111459 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.08515 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.07485 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.07485 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.08515 / 0.0 / false / -0.07200000000000273 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / 0.07485 / 0.0 / false / -0.07200000000000273 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / 0.07485 / 0.0 / false / -0.07200000000000273 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.097 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.063 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.063 / 0.0 / true / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.11135135135135088 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / 0.048648648648649116 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / 0.048648648648649116 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / -0.03515 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
