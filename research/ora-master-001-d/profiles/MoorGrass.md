# MFQM:MoorGrass · 外部继承/功能装饰 · PARTIAL

草本。注册 MoorGrassBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@8129，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Moor Grass, 1→Moor Grass, 2→Moor Grass, 3→Bog Grass, 4→Bog Grass, 5→Cranberry Grass。B 类内直接配置字段 未检出，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockMoorGrass → net/minecraft/block/BlockBush
- 接触 EXTERNAL_OR_UNKNOWN，原 Code 外部，javap / CFR 行  / —
- 碰撞 EXTERNAL_OR_UNKNOWN
- 状态用途与依赖线索 见父类。特殊实体类型检查 未检出，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:MoorGrass/0 / MFQM:MoorGrass / 0 / 0.800000011920929 / none
- MFQM:MoorGrass/1 / MFQM:MoorGrass / 1 / 0.800000011920929 / none
- MFQM:MoorGrass/3 / MFQM:MoorGrass / 3 / 0.25 / none
- MFQM:MoorGrass/7 / MFQM:MoorGrass / 7 / 0.800000011920929 / none
- MFQM:MoorGrass/15 / MFQM:MoorGrass / 15 / 0.800000011920929 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:MoorGrass / 0 / 0.09 / -0.32 / 0.0 / false / 0.0
- 1 / 1 / MFQM:MoorGrass / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 2 / 2 / MFQM:MoorGrass / 2 / 0.09 / -0.32 / 0.0 / false / 0.0
- 3 / 3 / MFQM:MoorGrass / 3 / 0.09 / -0.32 / 0.0 / false / 0.0
- 4 / 4 / MFQM:MoorGrass / 4 / 0.09 / -0.32 / 0.0 / false / 0.0
- 5 / 5 / MFQM:MoorGrass / 5 / 0.09 / -0.32 / 0.0 / false / 0.0
- 6 / 6 / MFQM:MoorGrass / 6 / 0.09 / -0.32 / 0.0 / false / 0.0
- 7 / 7 / MFQM:MoorGrass / 7 / 0.09 / -0.32 / 0.0 / false / 0.0
- 8 / 8 / MFQM:MoorGrass / 8 / 0.09 / -0.32 / 0.0 / false / 0.0
- 9 / 9 / MFQM:MoorGrass / 9 / 0.09 / -0.32 / 0.0 / false / 0.0
- 10 / 10 / MFQM:MoorGrass / 10 / 0.09 / -0.32 / 0.0 / false / 0.0
- 11 / 11 / MFQM:MoorGrass / 11 / 0.09 / -0.32 / 0.0 / false / 0.0
- 12 / 12 / MFQM:MoorGrass / 12 / 0.09 / -0.32 / 0.0 / false / 0.0
- 13 / 13 / MFQM:MoorGrass / 13 / 0.09 / -0.32 / 0.0 / false / 0.0
- 14 / 14 / MFQM:MoorGrass / 14 / 0.09 / -0.32 / 0.0 / false / 0.0
- 15 / 15 / MFQM:MoorGrass / 15 / 0.09 / -0.32 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > —，移动项 —，跳跃候选 ΔY > —。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 external。取负前 oy 按源码顺序为 未提取。K 比较常量 —，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 未提取。不能串行为一个公式。坐标修正 —。
- Y 读写 —。web、受困及吸附候选 —。
- 客户端标记 —。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.09 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.09 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.09 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.09 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.09 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.09 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.09 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.09 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.09 / 0.25 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.08 / -0.22 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
