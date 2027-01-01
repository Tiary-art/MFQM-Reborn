# MFQM:LiquidMire0 · 流体陷入 · PARTIAL

按独立分支保留，见算法表。注册 LiquidMireBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6155，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Liquid Mire。B 类内直接配置字段 QSCover, QSOpacity，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/liquids/BlockLiquidMire → net/minecraftforge/fluids/BlockFluidClassic
- 接触 MoreFunQuicksandMod/main/liquids/BlockLiquidMire#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code cabadcfaf35063ed51efe8cf4c4705239b952569310c8b0b5a490f6d66665f66，javap / CFR 行 599 / 203
- 碰撞 EXTERNAL_OR_UNKNOWN
- 状态用途与依赖线索 direct_motion_or_state|effects|fluid_candidate|jump|meta|web。特殊实体类型检查 MoreFunQuicksandMod/main/entity/EntityMuddyBlob|net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:LiquidMire0/0 / MFQM:LiquidMire0 / 0 / 1.0 / none
- MFQM:LiquidMire0/1 / MFQM:LiquidMire0 / 1 / 1.0 / none
- MFQM:LiquidMire0/3 / MFQM:LiquidMire0 / 3 / 1.0 / none
- MFQM:LiquidMire0/7 / MFQM:LiquidMire0 / 7 / 1.0 / none
- MFQM:LiquidMire0/15 / MFQM:LiquidMire0 / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:LiquidMire0 / 0 / 0.0 / -0.256 / 0.0 / false / 0.0
- 1 / 1 / MFQM:LiquidMire0 / 1 / 0.0 / -0.256 / 0.0 / false / 0.0
- 2 / 2 / MFQM:LiquidMire0 / 2 / 0.0 / -0.001855721637312097 / 0.0 / false / 0.0
- 3 / 3 / MFQM:LiquidMire0 / 3 / 0.0 / -0.0018679937046273958 / 0.0 / false / 0.0
- 4 / 4 / MFQM:LiquidMire0 / 4 / 0.0 / -0.0018746815631779817 / 0.0 / false / 0.0
- 5 / 5 / MFQM:LiquidMire0 / 5 / 0.0 / -0.0018710713742078398 / 0.0 / false / 0.0
- 6 / 6 / MFQM:LiquidMire0 / 6 / 0.0 / -0.0018718627643356425 / 0.0 / false / 0.0
- 7 / 7 / MFQM:LiquidMire0 / 7 / 0.0 / -0.0018732065584918277 / 0.0 / false / 0.0
- 8 / 8 / MFQM:LiquidMire0 / 8 / 0.0 / -0.0018626617689580236 / 0.0 / false / 0.0
- 9 / 9 / MFQM:LiquidMire0 / 9 / 0.0 / -0.0018780855754008596 / 0.0 / false / 0.0
- 10 / 10 / MFQM:LiquidMire0 / 10 / 0.0 / -0.0018577154497455863 / 0.0 / false / 0.0
- 11 / 11 / MFQM:LiquidMire0 / 11 / 0.0 / -0.001861378200860405 / 0.0 / false / 0.0
- 12 / 12 / MFQM:LiquidMire0 / 12 / 0.0 / -0.001877894924006232 / 0.0 / false / 0.0
- 13 / 13 / MFQM:LiquidMire0 / 13 / 0.0 / -0.0018697435197287365 / 0.0 / false / 0.0
- 14 / 14 / MFQM:LiquidMire0 / 14 / 0.0 / -0.001870196940100196 / 0.0 / false / 0.0
- 15 / 15 / MFQM:LiquidMire0 / 15 / 0.0 / -0.0018738247995366115 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > —。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 wave。取负前 oy 按源码顺序为 y - p + 1.0 - height；y - p - 0.5 + height。K 比较常量 0.0, 1.3, 1.35，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0。不能串行为一个公式。坐标修正 —。
- Y 读写 field_70181_x@26,252,343,369,382,778,784,791,812,818,825,846,852,859,920,1090,1108,1119,1129,1140,1147,1165,1172,1213,1220,1226,1236,1342,1349。web、受困及吸附候选 func_70110_aj@1419。
- 客户端标记 field_72995_K@425。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.256 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / -0.026872834026764107 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / -0.061863301637602355 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / -0.256 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / -0.0618589869009023 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / -0.06187731623887134 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.0083720835783215 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / -0.008370488337973126 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / -0.04337730466455371 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.008371379391609004 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / -0.04336479546704213 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / -0.04337223944698658 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.0018663098608239451 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / -0.0018639126741825556 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / -0.0018642167714086934 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.0018761759740075156 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / -0.036864759384269176 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / -0.03686381020367688 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / -0.176 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
