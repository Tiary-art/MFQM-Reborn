# DEV-005 水平阻力取证

冻结基线 #31 合并 d3679ecd5a2bba15e74be9ee889f00646b85da79，已校验 R6 SHA256SUMS。未获得用户启动器日志，按 R6 推荐的 legacy、temporary、0.20、swim、0.25、0.50、climb 在本地集成世界对照。继承 [C](../research/ora-master-001-c/FORMULAS.zh-CN.md)、[D](../research/ora-master-001-d/ledger/materials.csv)、[E](../research/ora-master-001-e/STATE.md)、[F](../research/ora-master-001-f/VISUAL.md)、[G](../research/ora-master-001-g/README.md)、[H](../research/ora-master-001-h/ledger/objects.csv) 及 [R5](../dev-004-r5/materials.csv)。不变更历史覆盖率。

## R6 客户端对照

见 logs/r6.log.gz 的 W5 C。以客户端实体刻为序，场景时钟异步，可重复或跳过。普通流沙行走 Z 从 19.6942 到 19.9100，末速 0.1179，脚底 151，首次身体边缘接触时格深为零。随后只移动 0.098，末速 0.0535，输入仍 0.98，速度属性仍 0.1。离开硬支撑后脚底到 150.9935，下一步 Z 增量约 0.00392，输入变为 0.196。Mud 同样在深度零时从约 0.216 降到约 0.106。Bog 低表面有落差，初次采到接触时脚底还高于表面。

- ClientMotionPrediction 在玩家 START 调用 MotionRuntime.prepare。ContactSampler 按体积与优先级择主，允许高于表面 0.05，亦处理向下扫过的 entry。SinkMath.solve 给已有速度乘 retention。普通流沙为零，泥浆 0.71 接地再乘 0.1，松软流沙深层有清零和独立居中。客户端原生 travel 仍可重新加速。平地直行 0.098 与失去支撑时的 0.0196 再乘 0.20 能解释两个台阶。数值来自位移和输入，未对原生所有内部赋值插桩。
- R5 Horizontal 仅对普通流沙正深度的自主输入减速。服务端 SinkEngine 另结算速度、状态属性及越界保护，非骑乘普通玩家没有这一分支的显式运动包。StuckAdapter 自有 lease 优先。候选材料未统一调用 makeStuckInBlock，Moor 和 solid_honey 的独立路径不动。没有把碰撞、停止输入或非法位置保护当作黏度清零删除。

## ORIGINAL_REFERENCE

BlockSoftQuicksand.func_149670_a 的完整 JVM 身份与 Code SHA 见 D 表和 [必要边](../research/ora-master-001-d/ledger/guards.csv)。依据冻结 javap 与 CFR 交叉阅读。玩家 K 为 −(方块Y−实体Y+1+0.2)，其他实体为 −(方块Y−实体Y−0.5+0.2)，kof1m 取原始 K 与 0 的较大值。玩家和非玩家的坐标基准不同。此回调 mtd=0，mtdkof=10f。mr_kof 用 min(5+floor(max(0,(10×1.25×(1.5−kof1m))^1.75)),175) 转 int，保留 JVM 非数语义。

活体 PC 189 顺行，旋转或 X/Z 任一位移绝对值大于 0.001 时 movDis 为两维位移平方和的平方根，movKofDiv=1+2×movDis，K<0.9 且旋转时再加 mr_kof×0.002。该除数参与垂直支撑，不能认定为水平 ftrop。X 在 PC 552 乘 0.71，Z 同步。SandBlob 单独返回。上方一格与两格均同材时 K 改为 0.001，只有上一格同材时不走本段。

PC 1050、1445、1454、1462 这条路径要求非特殊生物、1.2≤K<1.3 且非 splash（此前 Y 速度不低于 −0.1）。PC 1570 再乘 ftrop=clamp((K−1.25)×4,0,1)。因此可为零且小于 0.2。玩家后续按世界时间对 max(floor(max((K+0.1)^5,0)),1) 取余触发 web，消费时序沿用 ORA-C。另一条 K<0.9 路径 PC 2175 清 X，disq 为到格中心的水平距离，0.075≤disq<0.5 时 PC 2284 加 (中心X−X)/max(10,kof1m×50)。不能把这些互斥路径合成一次乘法。

## MODERNIZED 与 TEMPORARY_APPROXIMATION

用上一实际水平位移估计自主速度，客户端上一轮没有输入时取零，工具、外力与输入并存尚不能完全分离。v 除以正常步行基准 0.21585 格/刻归一化。A 固定，B 每刻更新。v 限 0.05 到 4，非有限按下限，a=1/v 百分点/秒²。离开支撑的初始刻从零开始，其后每刻增加 a/20 百分点/秒，乘当前姿态高度再除 2000 转格/刻，安全上限 0.03。D 为 ContactSampler 未取整比例，w=clamp(D/0.05,0,1)^2。以 w 插值向 R6 稳态速度交接，跳跃与贴壁仲裁分开，不再乘第二次下沉倍率。硬支撑离开后保留四刻窗口跨低表面，单次水平移动 ≥1.1 或垂直变化 ≥0.25 格拒绝连续，240 刻超时保护。高处落下仍走原入口。没有强制改坐标。

阻力保留倍率为 1−w×(1−M)。已知正常连续路径沿用 R6。原 retention 零或深层居中的失速分支取 K'=1.30−0.05D，用 (0.01+0.71×ftrop(K'))/(1+2×min(2,实际位移)) 作为正值候选，再除独立黏度，上限 0.85。独立居中项保留。K'、正值底限及水平使用移动除数都是现代试验映射，不能当作原版公式。玩家原版通道长度未知，不以 22/45、3/21、19/38 秒拟合。原版专属分支、特殊装备、多人不在本次等价声明内。
