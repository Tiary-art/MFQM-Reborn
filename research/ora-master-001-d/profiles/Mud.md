# MFQM:Mud · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 MudBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@5374，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Mud, 1→Mud, 2→Mud, 3→Mud。B 类内直接配置字段 ABC, ABCDim1, ABCDim3, AOA, AOADimAbyss, AOADimGardencia, AOADimGreckon, AOADimVoxPonds, DmgMul, EUD, EUDDim, QSCover, QSOpacity, TBL, TBLDim, WLD, WLDDim，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockMud → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockMud#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 9a8c5059f2b18027df135a0ab21e299462f68e5f967c1b6e004e9ed2384bd157，javap / CFR 行 515 / 201
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockMud#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|effects|jump|meta|stuck|suction|web。特殊实体类型检查 MoreFunQuicksandMod/main/entity/EntityMuddyBlob|net/minecraft/entity/EntityLivingBase|net/minecraft/entity/monster/EntityMob|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:Mud/0 / MFQM:Mud / 0 / 1.0 / 150.6999969482422
- MFQM:Mud/1 / MFQM:Mud / 1 / 1.0 / 150.6999969482422
- MFQM:Mud/3 / MFQM:Mud / 3 / 1.0 / 150.6999969482422
- MFQM:Mud/7 / MFQM:Mud / 7 / 1.0 / 150.6999969482422
- MFQM:Mud/15 / MFQM:Mud / 15 / 1.0 / 150.6999969482422

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:Mud / 0 / 0.09 / -0.32 / 0.0 / false / 0.0
- 1 / 1 / MFQM:Mud / 1 / 0.09 / -0.32 / 0.0 / false / 0.0
- 2 / 2 / MFQM:Mud / 2 / 0.09 / -0.32 / 0.0 / false / 0.0
- 3 / 3 / MFQM:Mud / 3 / 0.09 / -0.32 / 0.0 / false / 0.0
- 4 / 4 / MFQM:Mud / 4 / 0.09 / -0.32 / 0.0 / false / 0.0
- 5 / 5 / MFQM:Mud / 5 / 0.09 / -0.32 / 0.0 / false / 0.0
- 6 / 6 / MFQM:Mud / 6 / 0.09 / -0.32 / 0.0 / false / 0.0
- 7 / 7 / MFQM:Mud / 7 / 0.09 / -0.32 / 0.0 / false / 0.0
- 8 / 8 / MFQM:Mud / 8 / 0.09 / -0.32 / 0.0 / false / 0.0
- 9 / 9 / MFQM:Mud / 9 / 0.09 / -0.32 / 0.0 / false / 0.0
- 10 / 10 / MFQM:Mud / 10 / 0.09 / -0.32 / 0.0 / false / 0.0
- 11 / 11 / MFQM:Mud / 11 / 0.09 / -0.32 / 0.0 / false / 0.0
- 12 / 12 / MFQM:Mud / 12 / 0.09 / -0.32 / 0.0 / false / 0.0
- 13 / 13 / MFQM:Mud / 13 / 0.09 / -0.32 / 0.0 / false / 0.0
- 14 / 14 / MFQM:Mud / 14 / 0.09 / -0.32 / 0.0 / false / 0.0
- 15 / 15 / MFQM:Mud / 15 / 0.09 / -0.32 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.001，移动项 1.0 + movDis * 5.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/10.0。取负前 oy 按源码顺序为 y - p + 1.0；y - p - 0.5。K 比较常量 0.45, 0.475, 0.5, 0.9, 1.25, 1.3, 1.35, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X *= 0.1；X *= 0.71。不能串行为一个公式。坐标修正 func_70107_b@2591,2994。
- Y 读写 field_70181_x@16,654,978,984,1008,1083,1089,1096,1117,1123,1130,1151,1157,1164,1224,1230,1237,1258,1264,1271,1292,1298,1305,1852,1865,1875,1882,2197,2219,2355,2362,2371,2378,2387,2448,2648,2670,2790,2851,3168,3181,3190,3210,3224,3237,3246,3266,3334,3347,3356,3376,3419,3430,3436,3443。web、受困及吸附候选 suctionWorldCheck@2188,2639 func_70110_aj@2531,2934,3115,3157,3274,3489,3506 setStuckEffect@2761,3104,3406,3484。
- 客户端标记 field_72995_K@722。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.032 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.06153512917454357 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.06153512917454357 / 0.0 / false / 0.0 / 0.0 / 0.0 / True / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0639 / -0.032 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0639 / 0.06153512917454357 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0639 / 0.06153512917454357 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.032 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0639 / -0.032 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0639 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0639 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / 0.03687499999999999 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.06887499999999999 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.06887499999999999 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0639 / 0.008514705882355915 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0639 / 0.040514705882355916 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0639 / 0.040514705882355916 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.08 / 0.08099999999999995 / 0.0 / True / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
