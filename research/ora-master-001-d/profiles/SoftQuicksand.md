# MFQM:SoftQuicksand · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 SoftQuicksandBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@5636，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Soft Quicksand。B 类内直接配置字段 DmgMul, QSCover，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockSoftQuicksand → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockSoftQuicksand#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 7aca6c895a97b2c22456f6dc123a0112663bc9c1dceb66849f7b05d3da3c3726，javap / CFR 行 129 / 105
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockSoftQuicksand#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|effects|jump|stuck|suction|web。特殊实体类型检查 MoreFunQuicksandMod/main/entity/EntitySandBlob|net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:SoftQuicksand/0 / MFQM:SoftQuicksand / 0 / 0.8500000238418579 / none
- MFQM:SoftQuicksand/1 / MFQM:SoftQuicksand / 1 / 0.8500000238418579 / none
- MFQM:SoftQuicksand/3 / MFQM:SoftQuicksand / 3 / 0.8500000238418579 / none
- MFQM:SoftQuicksand/7 / MFQM:SoftQuicksand / 7 / 0.8500000238418579 / none
- MFQM:SoftQuicksand/15 / MFQM:SoftQuicksand / 15 / 0.8500000238418579 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:SoftQuicksand / 0 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 1 / 1 / MFQM:SoftQuicksand / 1 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 2 / 2 / MFQM:SoftQuicksand / 2 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 3 / 3 / MFQM:SoftQuicksand / 3 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 4 / 4 / MFQM:SoftQuicksand / 4 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 5 / 5 / MFQM:SoftQuicksand / 5 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 6 / 6 / MFQM:SoftQuicksand / 6 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 7 / 7 / MFQM:SoftQuicksand / 7 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 8 / 8 / MFQM:SoftQuicksand / 8 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 9 / 9 / MFQM:SoftQuicksand / 9 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 10 / 10 / MFQM:SoftQuicksand / 10 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 11 / 11 / MFQM:SoftQuicksand / 11 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 12 / 12 / MFQM:SoftQuicksand / 12 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 13 / 13 / MFQM:SoftQuicksand / 13 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 14 / 14 / MFQM:SoftQuicksand / 14 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276
- 15 / 15 / MFQM:SoftQuicksand / 15 / 0.0639 / -0.11496323529412188 / 0.0 / false / -0.04500000000007276

## 回调路径

- 移动判据候选 |ΔX| > 0.001，移动项 1.0 + movDis * 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/2.0。取负前 oy 按源码顺序为 y - p + 1.0 + 0.2；y - p - 0.5 + 0.2。K 比较常量 0.45, 0.5, 0.9, 1.2, 1.3, 1.35, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X *= 0.71；X *= ftrop；X = 0.0；X += (xx - entity.field_70165_t) / Math.max(10.0, kof1m * 50.0)。不能串行为一个公式。坐标修正 func_70107_b@1744,2107。
- Y 读写 field_70181_x@19,304,570,583,593,600,1104,1110,1117,1138,1144,1151,1172,1178,1185,1337,1355,1473,1526,1801,1823,2113,2166,2558,2571,2580,2608,2622,2635,2644,2672,2691,2704,2713,2741,2784,2796,2803。web、受困及吸附候选 suctionWorldCheck@1328,1792 func_70110_aj@1634,1997,2547,2680,2811,2866 setStuckEffect@1928,2499,2771,2841。
- 客户端标记 field_72995_K@357。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.09875000000000002 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.061249999999999985 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.061249999999999985 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0639 / -0.11496323529411434 / 0.0 / false / -0.04499999999995907 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0639 / 0.045036764705885655 / 0.0 / false / -0.04499999999995907 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0639 / 0.045036764705885655 / 0.0 / false / -0.04499999999995907 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.083875 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.076125 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.076125 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.1441240875912402 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / 0.015875912408759785 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / 0.015875912408759785 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.083875 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.076125 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.076125 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.15597328749008182 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / 0.0040267125099181815 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / 0.0040267125099181815 / 0.0 / true / 0.0 / 0.0 / 0.0 / True / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.056799999999999996 / -0.06359848484848263 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
