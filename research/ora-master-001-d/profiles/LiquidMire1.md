# MFQM:LiquidMire1 · 流体陷入 · PARTIAL

按独立分支保留，见算法表。注册 StableLiquidMireBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6212，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Liquid Mire。B 类内直接配置字段 QSCover, QSOpacity，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/liquids/BlockStableLiquidMire → net/minecraftforge/fluids/BlockFluidClassic
- 接触 MoreFunQuicksandMod/main/liquids/BlockStableLiquidMire#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 7addc67fd77f8e05f8b44e3cc04ab34a0916d4cd43f2f6546ca3592881da3bae，javap / CFR 行 337 / 170
- 碰撞 EXTERNAL_OR_UNKNOWN
- 状态用途与依赖线索 direct_motion_or_state|effects|fluid_candidate|jump|meta|web。特殊实体类型检查 MoreFunQuicksandMod/main/entity/EntityMuddyBlob|net/minecraft/entity/EntityLivingBase|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:LiquidMire1/0 / MFQM:LiquidMire1 / 0 / 1.0 / none
- MFQM:LiquidMire1/1 / MFQM:LiquidMire1 / 1 / 1.0 / none
- MFQM:LiquidMire1/3 / MFQM:LiquidMire1 / 3 / 1.0 / none
- MFQM:LiquidMire1/7 / MFQM:LiquidMire1 / 7 / 1.0 / none
- MFQM:LiquidMire1/15 / MFQM:LiquidMire1 / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:LiquidMire1 / 0 / 0.0 / -0.256 / 0.0 / false / 0.0
- 1 / 1 / MFQM:LiquidMire1 / 1 / 0.0 / -0.256 / 0.0 / false / 0.0
- 2 / 2 / MFQM:LiquidMire1 / 2 / 0.0 / -0.0018746067152516604 / 0.0 / false / 0.0
- 3 / 3 / MFQM:LiquidMire1 / 3 / 0.0 / -0.001874322419358741 / 0.0 / false / 0.0
- 4 / 4 / MFQM:LiquidMire1 / 4 / 0.0 / -0.0018732757084869035 / 0.0 / false / 0.0
- 5 / 5 / MFQM:LiquidMire1 / 5 / 0.0 / -0.0018570265006403234 / 0.0 / false / 0.0
- 6 / 6 / MFQM:LiquidMire1 / 6 / 0.0 / -0.0018636180433052431 / 0.0 / false / 0.0
- 7 / 7 / MFQM:LiquidMire1 / 7 / 0.0 / -0.0018600279756836161 / 0.0 / false / 0.0
- 8 / 8 / MFQM:LiquidMire1 / 8 / 0.0 / -0.001873967368789696 / 0.0 / false / 0.0
- 9 / 9 / MFQM:LiquidMire1 / 9 / 0.0 / -0.0018741683047582365 / 0.0 / false / 0.0
- 10 / 10 / MFQM:LiquidMire1 / 10 / 0.0 / -0.0018576888138385561 / 0.0 / false / 0.0
- 11 / 11 / MFQM:LiquidMire1 / 11 / 0.0 / -0.001878253446725929 / 0.0 / false / 0.0
- 12 / 12 / MFQM:LiquidMire1 / 12 / 0.0 / -0.0018680123255512182 / 0.0 / false / 0.0
- 13 / 13 / MFQM:LiquidMire1 / 13 / 0.0 / -0.0018675488565324827 / 0.0 / false / 0.0
- 14 / 14 / MFQM:LiquidMire1 / 14 / 0.0 / -0.001861038516954031 / 0.0 / false / 0.0
- 15 / 15 / MFQM:LiquidMire1 / 15 / 0.0 / -0.0018774842139451925 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.0015，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > —。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 wave。取负前 oy 按源码顺序为 y - p + 1.0 - height；y - p - 0.5 + height。K 比较常量 0.0, 1.3, 1.35，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X = 0.0。不能串行为一个公式。坐标修正 —。
- Y 读写 field_70181_x@26,252,343,369,382,778,784,791,812,818,825,846,852,859,920,1090,1108,1119,1129,1140,1147,1165,1172,1213,1220,1226,1236,1342,1349。web、受困及吸附候选 func_70110_aj@1419。
- 客户端标记 field_72995_K@425。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.256 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / -0.026865911085956443 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / -0.06185603218597793 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / -0.256 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / -0.06186771287850832 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / -0.06187202583513704 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.00837235157874094 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / -0.008370690475134472 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / -0.04336345188143908 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.008360299890640037 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / -0.043360019653565146 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / -0.04335707366579635 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.0018630880396058552 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / -0.001862576757804171 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / -0.03687835184389063 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.0018710994697264914 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / -0.0018665203211193139 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / -0.03685638253451791 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / -0.176 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
