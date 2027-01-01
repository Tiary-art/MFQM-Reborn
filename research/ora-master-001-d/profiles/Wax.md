# MFQM:Wax · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 WaxBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@5981，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Wax。B 类内直接配置字段 AOA, AOADimIromine, DmgMul, QSCover，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockWax → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockWax#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code dc5784e94e8f5c0f0c875f45b01e7fc6c8e1c358e68311f09f451f30d67c9407，javap / CFR 行 80 / 84
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockWax#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|jump|meta|stuck|suction|surface_change_candidate|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:Wax/0 / MFQM:Wax / 0 / 1.0 / 150.99
- MFQM:Wax/1 / MFQM:Wax / 1 / 1.0 / 150.9
- MFQM:Wax/3 / MFQM:Wax / 3 / 1.0 / none
- MFQM:Wax/7 / MFQM:Wax / 7 / 1.0 / none
- MFQM:Wax/15 / MFQM:Wax / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:Wax / 0 / 0.09 / -0.32 / 0.0 / false / 0.0
- 1 / 1 / MFQM:Wax / 1 / 0.000891089108910891 / -0.085 / 0.0 / false / 0.0
- 2 / 2 / MFQM:Wax / 2 / 0.00044776119402985075 / -0.085 / 0.0 / false / 0.0
- 3 / 3 / MFQM:Wax / 3 / 0.0 / -0.085 / 0.0 / false / 0.0
- 4 / 4 / MFQM:Wax / 4 / 0.0 / -0.085 / 0.0 / false / 0.0
- 5 / 5 / MFQM:Wax / 5 / 0.0 / -0.085 / 0.0 / false / 0.0
- 6 / 6 / MFQM:Wax / 6 / 0.0 / -0.085 / 0.0 / false / 0.0
- 7 / 7 / MFQM:Wax / 7 / 0.0 / -0.085 / 0.0 / false / 0.0
- 8 / 8 / MFQM:Wax / 8 / 0.0 / -0.085 / 0.0 / false / 0.0
- 9 / 9 / MFQM:Wax / 9 / 0.0 / -0.085 / 0.0 / false / 0.0
- 10 / 10 / MFQM:Wax / 10 / 0.0 / -0.085 / 0.0 / false / 0.0
- 11 / 11 / MFQM:Wax / 11 / 0.0 / -0.085 / 0.0 / false / 0.0
- 12 / 12 / MFQM:Wax / 12 / 0.0 / -0.08515 / 0.0 / false / 0.0
- 13 / 13 / MFQM:Wax / 13 / 0.0 / -0.08515 / 0.0 / false / 0.0
- 14 / 14 / MFQM:Wax / 14 / 0.0 / -0.08515 / 0.0 / false / 0.0
- 15 / 15 / MFQM:Wax / 15 / 0.0 / -0.08515 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/2.0。取负前 oy 按源码顺序为 y - p + 1.0；y - p - 0.5。K 比较常量 0.45, 0.5, 0.9, 1.2, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X /= (mtd * 100 + 1)；X = 0.0；X += (xx - entity.field_70165_t) / Math.max(10.0, kof1m * 50.0)。不能串行为一个公式。坐标修正 func_70107_b@2362,2903。
- Y 读写 field_70181_x@26,296,605,618,628,635,2065,2083,2179,2232,2630,2652,2716,2768,3084,3097,3106,3126,3140,3153,3162,3182,3201,3214,3223,3243,3286,3298,3305。web、受困及吸附候选 suctionWorldCheck@2056,2621 setStuckEffect@2242,2778,3031,3273,3343 func_70110_aj@2783,3073,3190,3313,3375。
- 客户端标记 field_72995_K@349,1099。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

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
