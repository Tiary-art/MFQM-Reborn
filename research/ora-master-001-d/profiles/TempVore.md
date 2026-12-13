# MFQM:TempVore · 临时陷阱 · PARTIAL

花陷阱临时吸入。注册 VoreHoleBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@7666，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Temp Vore Hole。B 类内直接配置字段 QSCover，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockVoreHole → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockVoreHole#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 97717a0c3b8d80434fdebaaeb66058c4bbb5e877fcfcc448a76d95d12c495a85，javap / CFR 行 66 / 67
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockVoreHole#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|jump|suction|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:TempVore/0 / minecraft:air / 0 / 1.0 / none
- MFQM:TempVore/1 / minecraft:air / 0 / 1.0 / none
- MFQM:TempVore/3 / minecraft:air / 0 / 1.0 / none
- MFQM:TempVore/7 / minecraft:air / 0 / 1.0 / none
- MFQM:TempVore/15 / minecraft:air / 0 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:TempVore / 0 / 0.09 / -0.32 / 0.0 / false / 0.0
- 1 / 1 / MFQM:TempVore / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 2 / 2 / MFQM:TempVore / 2 / 0.09 / -0.32 / 0.0 / false / 0.0
- 3 / 3 / MFQM:TempVore / 3 / 0.09 / -0.32 / 0.0 / false / 0.0
- 4 / 4 / MFQM:TempVore / 4 / 0.09 / -0.32 / 0.0 / false / 0.0
- 5 / 5 / MFQM:TempVore / 5 / 0.09 / -0.32 / 0.0 / false / 0.0
- 6 / 6 / MFQM:TempVore / 6 / 0.09 / -0.32 / 0.0 / false / 0.0
- 7 / 7 / MFQM:TempVore / 7 / 0.09 / -0.32 / 0.0 / false / 0.0
- 8 / 8 / MFQM:TempVore / 8 / 0.09 / -0.32 / 0.0 / false / 0.0
- 9 / 9 / MFQM:TempVore / 9 / 0.09 / -0.32 / 0.0 / false / 0.0
- 10 / 10 / MFQM:TempVore / 10 / 0.09 / -0.32 / 0.0 / false / 0.0
- 11 / 11 / MFQM:TempVore / 11 / 0.09 / -0.32 / 0.0 / false / 0.0
- 12 / 12 / MFQM:TempVore / 12 / 0.09 / -0.32 / 0.0 / false / 0.0
- 13 / 13 / MFQM:TempVore / 13 / 0.09 / -0.32 / 0.0 / false / 0.0
- 14 / 14 / MFQM:TempVore / 14 / 0.09 / -0.32 / 0.0 / false / 0.0
- 15 / 15 / MFQM:TempVore / 15 / 0.09 / -0.32 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.001，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.1。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 independent TempVore。取负前 oy 按源码顺序为 y - p + 1.0；y - p - 0.5。K 比较常量 1.25，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X += (xx - entity.field_70165_t) / Math.max(5.0, kof1m * 25.0)；X += (xx - entity.field_70165_t) / Math.max(5.0, kof1m * 25.0)。不能串行为一个公式。坐标修正 —。
- Y 读写 field_70181_x@16,343,810,1010,1017,1041,1048,1089,1096,1327,1334。web、受困及吸附候选 func_70110_aj@845,853,1146 suctionWorldCheck@1080,1318。
- 客户端标记 field_72995_K@396。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.0625 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.09 / -0.32 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.09 / 0.0 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.09 / 0.0625 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / 0.0 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.0 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.09 / 0.0 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.09 / 0.0 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.09 / 0.0 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / 0.0 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.0 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.0 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.09 / -0.1 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.09 / 0.0 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.09 / 0.0 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

UNKNOWN
