# MFQM:DenseWebbing · 固态陷入 · PARTIAL

按独立分支保留，见算法表。注册 DenseWebBlock，MoreFunQuicksandMod/main/MFQM#preInit(Lcpw/mods/fml/common/event/FMLPreInitializationEvent;)V@6675，条件 no enclosing if in source。默认创造栏 damage→候选名称 0→Dense Webbing。B 类内直接配置字段 DmgMul, QSCover，不含外部事件与间接配置。

- MoreFunQuicksandMod/main/blocks/BlockDenseWeb → net/minecraft/block/Block
- 接触 MoreFunQuicksandMod/main/blocks/BlockDenseWeb#func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V，原 Code 77307d6f2768f9ef5ce11794d60bcccd7805ee5b330d491e91356ba8920ad500，javap / CFR 行 131 / 109
- 碰撞 MoreFunQuicksandMod/main/blocks/BlockDenseWeb#func_149668_a(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;
- 状态用途与依赖线索 direct_motion_or_state|jump|stuck|suction|web。特殊实体类型检查 net/minecraft/entity/EntityLivingBase|net/minecraft/entity/monster/EntityCaveSpider|net/minecraft/entity/monster/EntitySpider|net/minecraft/entity/player/EntityPlayer，不自动推定豁免。

## 单格实测

请求 / 实际 / meta / 局部 bounds 顶 / 世界碰撞顶（基准 150）。不等同于渲染表面。

- MFQM:DenseWebbing/0 / MFQM:DenseWebbing / 0 / 0.800000011920929 / none
- MFQM:DenseWebbing/1 / MFQM:DenseWebbing / 1 / 1.0 / none
- MFQM:DenseWebbing/3 / MFQM:DenseWebbing / 3 / 1.0 / none
- MFQM:DenseWebbing/7 / MFQM:DenseWebbing / 7 / 1.0 / none
- MFQM:DenseWebbing/15 / MFQM:DenseWebbing / 15 / 1.0 / none

## 单层 metadata 扫描

猪，入速 (0.09,−0.32,0)，Y=150.88。请求 / 实际 / 出口块 / 出口 meta / 出 XYZ 速度 / web / X 坐标差。REPLACED 表示放置后身份已变，跳过直接调用。非创造栈编号仅作探测。

- 0 / 0 / MFQM:DenseWebbing / 0 / 0.0 / -0.16 / 0.0 / false / 0.0
- 1 / 1 / MFQM:DenseWebbing / 1 / 0.0 / -0.16 / 0.0 / false / 0.0
- 2 / 2 / MFQM:DenseWebbing / 2 / 0.0 / -0.16 / 0.0 / false / 0.0
- 3 / 3 / MFQM:DenseWebbing / 3 / 0.0 / -0.16 / 0.0 / false / 0.0
- 4 / 4 / MFQM:DenseWebbing / 4 / 0.0 / -0.16 / 0.0 / false / 0.0
- 5 / 5 / MFQM:DenseWebbing / 5 / 0.0 / -0.16 / 0.0 / false / 0.0
- 6 / 6 / MFQM:DenseWebbing / 6 / 0.0 / -0.16 / 0.0 / false / 0.0
- 7 / 7 / MFQM:DenseWebbing / 7 / 0.0 / -0.16 / 0.0 / false / 0.0
- 8 / 8 / MFQM:DenseWebbing / 8 / 0.0 / -0.16 / 0.0 / false / 0.0
- 9 / 9 / MFQM:DenseWebbing / 9 / 0.0 / -0.16 / 0.0 / false / 0.0
- 10 / 10 / MFQM:DenseWebbing / 10 / 0.0 / -0.16 / 0.0 / false / 0.0
- 11 / 11 / MFQM:DenseWebbing / 11 / 0.0 / -0.16 / 0.0 / false / 0.0
- 12 / 12 / MFQM:DenseWebbing / 12 / 0.0 / -0.16 / 0.0 / false / 0.0
- 13 / 13 / MFQM:DenseWebbing / 13 / 0.0 / -0.16 / 0.0 / false / 0.0
- 14 / 14 / MFQM:DenseWebbing / 14 / 0.0 / -0.16 / 0.0 / false / 0.0
- 15 / 15 / MFQM:DenseWebbing / 15 / 0.0 / -0.16 / 0.0 / false / 0.0

## 回调路径

- 移动判据候选 |ΔX| > 0.01，移动项 1.0 + movDis / 2.0，跳跃候选 ΔY > 0.2。仅列匹配到的表达式，其他方向、转身或分支另查。web、吸附及运动写入的必要路径按方法与 PC 见 [guards](../ledger/guards.csv)。

- 算法片段 gate -0.1/2.0。取负前 oy 按源码顺序为 y - p + 1.0；y - p - 0.5。K 比较常量 0.45, 0.5, 0.9, 1.2, 1.25, 1.35，变量解释与例外见 [公式](../FORMULAS.md)。
- X 分支操作 X *= 0.91；X = 0.0；X += (xx - entity.field_70165_t) / Math.max(40.0, kof1m * 50.0)。不能串行为一个公式。坐标修正 —。
- Y 读写 field_70181_x@19,300,618,624,631,652,658,665,686,692,699,729,742,752,759,1215,1233,1330,1348,1417,1474,1622,1644,1931,1980,2215,2234,2276,2295,2304,2310,2319,2325,2382,2389,2431,2438,2447,2454,2463,2469,2548,2560,2567。web、受困及吸附候选 suctionWorldCheck@1206,1321,1613 setStuckEffect@1520,1990,2146,2499,2605 func_70110_aj@1525,2035,2157,2333,2575,2630。
- 客户端标记 field_72995_K@353。氧气、伤害、污渍、气泡、音效、表面换块、流动更新与工具依赖按本注册键过滤 [sites](../ledger/sites.csv)，工具反向查询另见 C 的 tools.csv。缺项为 UNKNOWN。

## 猪直接调用

实际 meta / 几何深度 / 入 X / 入 Y / 出 X / 出 Y / 出 Z / web / 坐标差 XYZ / 落地 / 死亡。零入速仅代表静止瞬间，正 Y 为上行样本，不能当作按键。潜行、连续挣扎、随机成功条件及特殊生物分支未逐项验证。

- 0 / 0.12 / 0.0 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.0 / 0.0 / 0.06141205891619449 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.0 / 0.25 / 0.0 / 0.06141205891619449 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / -0.32 / 0.0 / -0.16 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.0 / 0.0 / 0.001107721120422292 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.12 / 0.09 / 0.25 / 0.0 / 0.001107721120422292 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / -0.32 / 0.0 / -0.085 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.0 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.0 / 0.25 / 0.0 / 0.075 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / -0.32 / 0.0 / -0.085 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.0 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.55 / 0.09 / 0.25 / 0.0 / 0.075 / 0.0 / false / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / -0.32 / 0.0 / -0.08750000000000001 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.0 / 0.0 / 0.0725 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.0 / 0.25 / 0.0 / 0.0725 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / -0.32 / 0.0 / -0.08750000000000001 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.0 / 0.0 / 0.01625560538116589 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False
- 0 / 0.96 / 0.09 / 0.25 / 0.0 / 0.0725 / 0.0 / true / 0.0 / 0.0 / 0.0 / False / False

## 实体对照

meta / 类别 / 出 XYZ 速度 / 落地 / 死亡。船与物品仅测直接入口。长期及工具实测范围见[实验](../EXPERIMENTS.md)。

- 0 / passive.EntityPig / 0.0 / -0.035 / 0.0 / False / False
- 0 / Item / 0.08 / -0.22 / 0.0 / False / False
- 0 / item.EntityBoat / 0.08 / -0.22 / 0.0 / False / False
