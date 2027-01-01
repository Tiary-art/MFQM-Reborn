# MFQM:Acid · 流体陷入 · PARTIAL

按独立分支保留，见算法表。注册 AcidBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6940，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Acid。B 类内直接配置字段 AOA, AOADimIromine, QSBubble, QSOpacity，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/liquids/BlockAcid → net/minecraftforge/fluids/BlockFluidClassic
- 接触 MoreFunQuicksandMod/main/liquids/BlockAcid#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 2c29ded43fb732d1f9269f1329ff881a094356e29441ef396badf0827bf6754b，javap / CFR 行 138 / 101
- 碰撞 EXTERNAL_OR_UNKNOWN
- 状态用途与依赖线索 direct_motion_or_state|effects|fluid_candidate|jump|meta。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/item/EntityItem|net/minecraft/entity/passive/EntityWaterMob|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:Acid/0 / MFQM:Acid / 0 / 1.0 / none
- MFQM:Acid/1 / MFQM:Acid / 1 / 1.0 / none
- MFQM:Acid/3 / MFQM:Acid / 3 / 1.0 / none
- MFQM:Acid/7 / MFQM:Acid / 7 / 1.0 / none
- MFQM:Acid/15 / MFQM:Acid / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:Acid / 0 / 0.0 / -0.256 / 0.0 / false / 0.0
- 1 / 1 / MFQM:Acid / 1 / 0.0 / -0.256 / 0.0 / false / 0.0
- 2 / 2 / MFQM:Acid / 2 / 0.0 / -0.256 / 0.0 / false / 0.0
- 3 / 3 / MFQM:Acid / 3 / 0.0 / -0.256 / 0.0 / false / 0.0
- 4 / 4 / MFQM:Acid / 4 / 0.0 / -0.256 / 0.0 / false / 0.0
- 5 / 5 / MFQM:Acid / 5 / 0.0 / -0.0014073504583902504 / 0.0 / false / 0.0
- 6 / 6 / MFQM:Acid / 6 / 0.0 / -0.0014072533241528526 / 0.0 / false / 0.0
- 7 / 7 / MFQM:Acid / 7 / 0.0 / -0.0013959457322616842 / 0.0 / false / 0.0
- 8 / 8 / MFQM:Acid / 8 / 0.0 / -0.0013960523832223278 / 0.0 / false / 0.0
- 9 / 9 / MFQM:Acid / 9 / 0.0 / -0.001402438921594154 / 0.0 / false / 0.0
- 10 / 10 / MFQM:Acid / 10 / 0.0 / -0.0014079947525503225 / 0.0 / false / 0.0
- 11 / 11 / MFQM:Acid / 11 / 0.0 / -0.001393791934636779 / 0.0 / false / 0.0
- 12 / 12 / MFQM:Acid / 12 / 0.0 / -0.0013943889960524624 / 0.0 / false / 0.0
- 13 / 13 / MFQM:Acid / 13 / 0.0 / -0.0014019449055436234 / 0.0 / false / 0.0
- 14 / 14 / MFQM:Acid / 14 / 0.0 / -0.001407297600111677 / 0.0 / false / 0.0
- 15 / 15 / MFQM:Acid / 15 / 0.0 / -0.001401831429366914 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > —。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 wave。取负前 oy 按源码顺序为 y - p + 1.0 - height；y - p - 0.5 + height。K 比较常量 1.25, 1.3, 1.45，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0；X *= 1.0E-4。不能串行为一个公式。坐标修正 —。
- Y 读写 field_70181_x@26,152,243,269,282,624,798,816,827,837,848,855,873,880,921,928,934,944,1048,1055,1394。web、受困及吸附候选 —。
- 客户端标记 field_72995_K@325。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.256 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / -0.026396026369406946 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / -0.061408876971358814 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / -0.256 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / -0.06140183222857649 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / -0.06140214530787666 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.256 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / -0.00789753428256145 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / -0.04289567351140968 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.256 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / -0.04289506220272858 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / -0.042892409639915995 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.007897956071664458 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / -0.00790602837518534 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / -0.00789892081676069 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.00789398793461579 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / -0.042908473157545174 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / -0.04289280675426818 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / -0.176 / 0.0 / False / False
- 0 / Item / 8.000000000000001e-06 / 0.0 / 0.0 / False / False
- 0 / item.EntityBoat / 8.000000000000001e-06 / 0.0 / 0.0 / False / False
