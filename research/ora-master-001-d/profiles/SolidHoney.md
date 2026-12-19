# MFQM:SolidHoney · 特殊接触 · PARTIAL

黏性支撑面。注册 SolidHoneyBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@7199，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Solid Honey。B 类内直接配置字段 未检出，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockSolidHoney → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockSolidHoney#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 3e9ea86b22529685cd121a9def2bbe021a382ce967595c136100fe31b0cab42c，javap / CFR 行 432 / 114
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockSolidHoney#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|effects|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:SolidHoney/0 / MFQM:SolidHoney / 0 / 1.0 / 150.97500610351562
- MFQM:SolidHoney/1 / MFQM:Honey / 0 / 1.0 / none
- MFQM:SolidHoney/3 / MFQM:Honey / 0 / 1.0 / none
- MFQM:SolidHoney/7 / MFQM:Honey / 0 / 1.0 / none
- MFQM:SolidHoney/15 / MFQM:Honey / 0 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:SolidHoney / 0 / 0.0 / 0.07520000000000004 / 0.0 / false / 0.0
- 1 / REPLACED / NA / NA / NA / NA / NA / NA / NA
- 2 / REPLACED / NA / NA / NA / NA / NA / NA / NA
- 3 / REPLACED / NA / NA / NA / NA / NA / NA / NA
- 4 / REPLACED / NA / NA / NA / NA / NA / NA / NA
- 5 / REPLACED / NA / NA / NA / NA / NA / NA / NA
- 6 / REPLACED / NA / NA / NA / NA / NA / NA / NA
- 7 / REPLACED / NA / NA / NA / NA / NA / NA / NA
- 8 / REPLACED / NA / NA / NA / NA / NA / NA / NA
- 9 / REPLACED / NA / NA / NA / NA / NA / NA / NA
- 10 / REPLACED / NA / NA / NA / NA / NA / NA / NA
- 11 / REPLACED / NA / NA / NA / NA / NA / NA / NA
- 12 / REPLACED / NA / NA / NA / NA / NA / NA / NA
- 13 / REPLACED / NA / NA / NA / NA / NA / NA / NA
- 14 / REPLACED / NA / NA / NA / NA / NA / NA / NA
- 15 / REPLACED / NA / NA / NA / NA / NA / NA / NA

## 回调路径

- 移动判据候选 |ΔX| > —，移动项 —，跳跃候选 ΔY > —。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 independent SolidHoney。取负前 oy 按源码顺序为 y - p + 1.0；y - p - 0.5。K 比较常量 1.485，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0。不能串行为一个公式。坐标修正 —。
- Y 读写 field_70181_x@81,188,212,278。web、受困及吸附候选 func_70110_aj@288。
- 客户端标记 —。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / 0.07520000000000004 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.07520000000000004 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.07520000000000004 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / 0.07520000000000004 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / 0.07520000000000004 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / 0.07520000000000004 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / 0.07950000000000011 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.07950000000000011 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.07950000000000011 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / 0.07950000000000011 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / 0.07950000000000011 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / 0.07950000000000011 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / 0.08360000000000008 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.08360000000000008 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.08360000000000008 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / 0.08360000000000008 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / 0.08360000000000008 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / 0.08360000000000008 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / 0.07749999999999994 / 0.0 / True / False
- 0 / Item / 0.0 / 0.0 / 0.0 / False / False
- 0 / item.EntityBoat / 0.0 / 0.0 / 0.0 / False / False
