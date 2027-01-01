# MFQM:MeatWall · 特殊接触 · PARTIAL

方向推移与减速。注册 MeatBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@7854，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Flesh, 1→Meat Wall Bottom, 2→Meat Wall Conner, 3→Meat Wall Conner, 4→Meat Wall Conner, 5→Meat Wall Conner, 6→Meat Wall Side, 7→Meat Wall Side, 8→Meat Wall Side, 9→Meat Wall Side, 10→Meat Wall Gland。B 类内直接配置字段 AOA, AOADimAbyss, BoP，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockMeat → net/minecraft/block/BlockContainer
- 接触 MoreFunQuicksandMod/main/blocks/BlockMeat#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 1729b17829bb1ce11952cabe4355a7f87d12fad41bcd6f80287e0a23cb0abdb2，javap / CFR 行 177 / 105
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockMeat#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|meta。特殊实体类型检查 net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:MeatWall/0 / MFQM:MeatWall / 0 / 1.0 / 150.875
- MFQM:MeatWall/1 / MFQM:MeatWall / 1 / 1.0 / 150.875
- MFQM:MeatWall/3 / MFQM:MeatWall / 3 / 1.0 / 150.875
- MFQM:MeatWall/7 / MFQM:MeatWall / 7 / 1.0 / 150.875
- MFQM:MeatWall/15 / MFQM:MeatWall / 15 / 1.0 / 150.875

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:MeatWall / 0 / 0.081 / -0.32 / 0.0 / false / 0.0
- 1 / 1 / MFQM:MeatWall / 1 / 0.081 / -0.32 / 0.0 / false / 0.0
- 2 / 2 / MFQM:MeatWall / 2 / 0.1 / -0.32 / 0.1 / false / 0.0
- 3 / 3 / MFQM:MeatWall / 3 / -0.1 / -0.32 / 0.1 / false / 0.0
- 4 / 4 / MFQM:MeatWall / 4 / -0.1 / -0.32 / -0.1 / false / 0.0
- 5 / 5 / MFQM:MeatWall / 5 / 0.1 / -0.32 / -0.1 / false / 0.0
- 6 / 6 / MFQM:MeatWall / 6 / 0.081 / -0.32 / -0.15 / false / 0.0
- 7 / 7 / MFQM:MeatWall / 7 / 0.081 / -0.32 / 0.15 / false / 0.0
- 8 / 8 / MFQM:MeatWall / 8 / -0.15 / -0.32 / 0.0 / false / 0.0
- 9 / 9 / MFQM:MeatWall / 9 / 0.15 / -0.32 / 0.0 / false / 0.0
- 10 / 10 / MFQM:MeatWall / 10 / 0.081 / -0.32 / 0.0 / false / 0.0
- 11 / 11 / MFQM:MeatWall / 11 / 0.081 / -0.32 / 0.0 / false / 0.0
- 12 / 12 / MFQM:MeatWall / 12 / 0.081 / -0.32 / 0.0 / false / 0.0
- 13 / 13 / MFQM:MeatWall / 13 / 0.081 / -0.32 / 0.0 / false / 0.0
- 14 / 14 / MFQM:MeatWall / 14 / 0.081 / -0.32 / 0.0 / false / 0.0
- 15 / 15 / MFQM:MeatWall / 15 / 0.081 / -0.32 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > —，移动项 —，跳跃候选 ΔY > —。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 independent MeatWall。取负前 oy 按源码顺序为 未提取。K 比较常量 —，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X *= 0.9；X = 0.1；X = -0.1；X = -0.1；X = 0.1；X = -0.15；X = 0.15。不能串行为一个公式。坐标修正 —。
- Y 读写 —。web、受困及吸附候选 —。
- 客户端标记 —。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.081 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.081 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.081 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.081 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.081 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.081 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.081 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.081 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.081 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.07200000000000001 / -0.22 / 0.0 / False / False
- 0 / Item / 0.07200000000000001 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.07200000000000001 / -0.22 / 0.0 / False / False
