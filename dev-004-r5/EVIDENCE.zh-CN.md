# 水平运动取证

[材料台账](materials.csv)沿用 ORA-D 的注册对象、完整 JVM 方法、Code SHA、局部 X 操作。每一条都保留原分类，包括非陷入对象。可反查 [控制流必要边](../research/ora-master-001-d/ledger/guards.csv)、[字段读写](../research/ora-master-001-b/ledger/physics-field-access.csv)、[原版公式](../research/ora-master-001-c/FORMULAS.zh-CN.md)和 [R1 对照](../dev-004-r1/evidence.csv)。必要边不能证明充分条件。

原版客户端输入经 EntityPlayerSP 更新，EntityLivingBase.func_70636_d PC 555 进入 func_70612_e，原生 moveFlying 加速及摩擦依地面、状态而变。空气路径 PC 620 移动。Entity.func_70091_d PC 131–174 消费已有 web，当前请求 XZ ×0.25，Y 约 ×0.05，清速度与标记。PC 1887 经 func_145775_I PC 170 进入各材料 func_149670_a。后续格可再次写速度并设置未来移动消费的 web。一次移动可能扫多格，同刻可能多次移动。服务端 func_147347_a PC 1049 也可移动，不能在两端各再乘一次。见 [ORA-C 时序](../research/ora-master-001-c/README.zh-CN.md)。

令 y 为当前碰撞格，p 为旧版玩家 posY，m 为旧 metadata。客户端脚底必须读 AABB.minY，不能直接替换 p。下列写入已按 javap 核对。仅描述到达对应 PC 的局部行为。

|注册与映射|玩家 K 与动作检测线索|水平写入 PC|
|---|---|---|
|MFQM:Quicksand → mfqm:quicksand|−(y−p+1)，移动阈值 0.0015，跳跃 0.2|173 条件顺行，571、577 清 XZ。浅 K 路径 1963–2386 含按时序设 web。位移可以非零|
|MFQM:Bog → mfqm:bog|−(y−p+1−m)，0.0015、0.2|196 顺行后 621、634 乘 0.25。1.3≤K<1.35 且非 splash，1366、1375、1380 均顺行可到 1717、1729 再乘 clamp((K−1.25)×4,0,1)。0.5≤K<0.9，1366、1877 跳转及 2375 顺行路径 2381、2387 清零|
|MFQM:DryQuicksand → mfqm:dry_quicksand|BlockSand，−(y−p+1−(m/3))，PC 41、56 保留整数除法，0.001、0.1|204 顺行后 620、626 清零。950 跳转与 2025 顺行路径 2120、2150 叠加流向分量 ×0.25 / max(10×disq,1)。204 跳转另一路 2315、2345 也可加流向。不可把非活体分支套给玩家|

普通流沙与干流沙还要核对 EntitySandBlob 例外。三个对象的移动除数线索均含 1+movDis/2，不代表同一水平阻力。SoftQuicksand 的 0.71、Morass 的 0.5 仅是各自入口数值。当前未把吸附、跳跃、潜行、装备、上覆格与多次移动的全部组合闭环。未改变 R1 垂直参考算法。

R5 在 Forge MovementInputUpdateEvent 的 LOWEST 阶段处理本地单人玩家新采集的 leftImpulse 和 forwardImpulse。输入每次重新生成，离开介质无需清残余修正。对角线按原生 0.98 后的长度归一化，直行满输入 1 → 0.2。此处早于实际位移和碰撞。没有写入既有速度、坐标、跳跃或下沉公式，没有服务端对应乘法。创造、飞行、旁观、骑乘、睡眠和滑翔排除。接触取 ContactSampler 选中的主介质，多材料交界仍需复核。其他模组若改写同一输入事件，来源无法完全分离。移动触发的气泡、疾跑阈值和碰撞可随实际移动变化。
