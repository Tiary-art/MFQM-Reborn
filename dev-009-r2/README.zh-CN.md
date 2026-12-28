# DEV-009-R2 泥潭接触

基线 c67cede47a5c55dd0b72fbb01bd136b29c34c283（#49）。[可复制验收步骤](QUICKTEST.zh-CN.txt) · [测试记录](RESULTS.md) · [碰撞记录](logs/contact.txt)

## R1 差异与接入

LegacyVariants 将 mire 创建为 MoorBlocks.Mire。R1 成品该类仅有随机更新委托，继承的 LegacyBlocks.MaterialBlock.entityInside 处理伤害。MoorSurface.contact 只接 Morass。dev-006 和 dev-007-pair 的 init.gradle 没有补入这条破裂路径。属于缺失实现。旧 originalSurface 参数无效。R2 在 Mire.entityInside 调用父类之前取服务端活体的即时速度，在每个实际来源格独立执行地形部分。保留父类、随机更新、草面逻辑、注册及旧存档。无需新开关。仅诊断受 dev009.mireTrace 控制。liquid_mire 和 stable_liquid_mire 不属于 BlockMire。

## 原版链路

依据 [BlockMire](../research/original-phase3/evidence/source/BlockMire.cfr.txt) 89–103、207–581，[字节码](../research/task-001/evidence/MoreFunQuicksandMod__main__blocks__BlockMire.bytecode.txt) 和 [BlockMorass](../research/original-phase3/evidence/source/BlockMorass.cfr.txt) 91–103、323–466。下述 PC 分属 BlockMire 的方法。方法身份为 MoreFunQuicksandMod/main/blocks/BlockMire 的 func_149670_a(Lnet/minecraft/world/World;IIILnet/minecraft/entity/Entity;)V 和 Breaking(Lnet/minecraft/world/World;IIII)I。

01. [ORA-C 时序](../research/ora-master-001-c/README.zh-CN.md) 记录 Entity.func_70091_d PC 1887 → func_145775_I PC 170 → 每格回调。每次移动后的包围盒可能覆盖多格，同一刻可多次移动。原版非活体只在 K<1.25 设 web。活体中 MuddyBlob 再生并提前退出，TBL 类匹配或 AoA 两特定维度（Gardencia、Greckon）下免疫的非玩家也提前返回。原有溺水检查和玩家污渍在前。现代仅接 LivingEntity，未见这些特殊对象的等价注册，跨模组豁免 UNKNOWN。

02. 以回调格 y 和实体 posY 计算 K，玩家为 −(y−posY+1)，其他为 −(y−posY−0.5)。under 要求 0<K<1.2。现代以 getY 代入，未换成 HUD 深度。仅 under 下非玩家转向可触发移动，玩家转头超过 10 度是客户端条件。任一水平轴与上一位置差绝对值严格大于 0.01 也算移动。距离 d 为两轴平方和的 0.5 次幂。周期 floor(clamp(32/(1+10d),16,32))。Y 增量大于 0.2 算跳。湿度 m，F=1+min(2m,12)，回调入口速度 vy < −0.1/max(1,F/2f) 算坠入。PC 484 先读，777–807 的原版运动结算在后。持续满足也能触发，没有首次进入锁。本轮没有复制第二套速度写入。

03. PC 1129–1197 使用世界总刻 t。每 128 刻，或移动且整除移动周期，或跳且整除 8，或坠入，四者任一成立即进入一次。涉水靴系数 2，K<1.3 或 m>5 回 1。PC 1135 lrem 先于 1139 lmul，(t%128)×系数为零等价于 t%128 为零。只对地形入口做等价化简。装备对实际运动的影响不在此式。

04. 服务端 PC 1198–1303 仅当 t%32=0 或 under 才尝试改变来源湿度。m=15 改 13。否则先抽 nextInt(1+m/2)，抽零、m<2、静止且无跳跃坠入，任一成立则加一。即使没改湿度仍抽周围九格。R1 的天气干燥、雨水增湿、覆盖和下方空气转换仍独立执行。旧 ruptured=true 且 moisture=0 沿用 R1 的 10 语义。

05. PC 1350、1384、1420、1455、1489、1525、1562、1596、1632 依次调用西北、北、东北、东、中心、西、西南、南、东南。四角各 1/4，传更新后的 m 整除 4。其余各 1/2，传 m 整除 2。Breaking PC 33–40 以 min(15,max(目标湿度,传入值)) 更新 Mire。PC 72–102 将 Morass 0–8 变 9，9 变 Mire 10。原版返回 1、1、2，其他 0。调用者丢弃返回值。现代跳过等值写入，另计实际变化。

06. Morass 自身移动阈值 0.0015，周期取一半向下取整，要求源状态正值并满足其表面或概率条件。先处理中心，已转泥潭就返回，继续时四角 1/6、其余 1/4。它的 Breaking 只处理草面，不向 Mire 传湿度。两套都没有在 Breaking 内递归。原版 Mire 414 行后声音、气泡、吸附、web 与运动分流没有再次调用 Breaking。R2 不修改这些子系统，但新增世界随机数消耗会改变后续抽样序列。

## 为什么看起来隔格

单次来源的水平切比雪夫半径严格为 1。现代跨界实验同一刻两个来源中，第二格命中距中心格两格的草面，见测试记录。原版 Mire 随机更新 107–205 改自身，Morass 随机更新 104–182 可因上覆转泥潭、下移、恢复。二者均没有远距 Breaking。实体后续移到新泥潭也可形成新来源。用户原场景逐刻来源 UNKNOWN。未新增远距或递归传播。

保留 R1 已加载区块、世界边界、方块实体、授权、旧延迟任务和每目标每刻一次写入保护。分别抽取多个来源，但同刻第二次命中可能无法把刚变 9 的格再转成泥潭。失败写入不借用未生效的湿度。该差异、跨版本坐标和随机流、旧模组豁免仍为 PARTIAL。回滚恢复备份。
