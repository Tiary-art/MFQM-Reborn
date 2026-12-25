# ORIGINAL ｜工具、实体与介质

对照 [470 个工具相关引用](ledger/tools.csv)、[内部调用及 PC](ledger/chains.csv)和[216 组原版方法调用](ledger/traction.csv)。完整 JVM 方法与 PC 见 [delta](ledger/delta.csv)，除非另注，速度单位是格/tick，系数无量纲。

## 运动链

Rope、Hook、Rescue 的 Handler.onMessage 取服务端连接的玩家，将消息浮点 Len 交给 handleCurLen 或 handleCurLenHook。三个处理器扫描 64 槽，检查对象存在且数组中的玩家名与当前名字引用一致，PC 27 使用 if_acmpne，PC 40 写 curLen。这里只看到引用比较，不能推广为端到端权限保证。合法范围、同步时序及实际接受率 UNKNOWN。阶段 B 的网络 ID 0、1、2 仍适用。

EntityHook 的玩家牵引与 livingGrab、EntityRope 的双端牵引、EntityRescue 的救援逻辑都会涉及重算速度。例见基线 CFR EntityHook 第 695–736、843–910 行，EntityRope 第 786–863 行，EntityRescue 第 637–656 行。部分路径分别按牵引者与目标采样介质，先将坐标差按 mathLen 归一化再乘长度差，用 minAbs 限幅，乘移动因子并叠加旧速度项，再用 getMaxYSpeed 限制 Y。各路径的上限、重量除数和旧速度权重不同。setPosition、骑乘和碰撞分支须单独跟踪，完整发射、抓取、牵引、断开和多人回放仍为 PARTIAL。

## 三类工具的共享公式

1. isInsideOfQuicksand 以 floor(X/Z) 取列。客户端玩家选 floor(Y)，其他情况 floor(Y+1.25)。按 quicksandIDS 的材料索引 i 遍历，逐项先查本格再查下格。命中分别返回 100(i+1) 或 i+1，未命中返回 −1。混合列中顺序有意义。保留原方法的数组依赖。
2. getMovFactor PC 0–168。q=−1 时初值 U=1。q≥100 时 i=整数除法 q/100−1，U=1/(0.625Hᵢ)，H 为 EntityRope.quicksandHardCoof。其他有效编码 i=q−1，U=1/(HᵢD)。D=max(1/(max(frac(Y)+δ,0.25)×8),1)，客户端玩家 δ=0，否则 1.25。对有限正常坐标，该倒数最多 0.5，故 D=1。末尾 min(max(U,0.01)×G,1)，Hook 的 G=10，Rope 和 Rescue 为 5。深度仍可改变采样格和编码。
3. getMaxYSpeed PC 0–100。−1 直接返回。解码后仅 i 属于 3–5、8–12、14–22、26 才抽 nextInt(max(1000 整除 Hᵢ,1))。非零时 PC 92 限为 min(v,0.01625)，零则保留。下行不因这个上限变慢。实测校验允许的结果集合，随机序列及概率没有验证。
4. MFQM.Sign PC 0–19 对正、负、其他返回 1、−1、0，含 NaN 和正负零落到 0。minAbs PC 0–13 返回 min(abs(value),limit)×Sign(value)，负 limit 无额外修复，NaN 按 Java Math.min 传播。

实测以猪作为被查询的活体。普通流沙在实验深度 0.08、0.45、0.9、1.3 的 q 依次为 −1、5、5、500，绳索因子依次 1、0.25、0.25、0.4。深度 0.45 的 Hook 因子 0.5，Bog 上同条件为 1。这里验证原版辅助方法，不推断实际抓钩穿越速度。

## MODERNIZED ｜接口需求，尚未实现

调用方提交运动来源、作用对象、请求位移或冲量、牵引目标、时间步、授权上下文。服务端解析碰撞体、本次扫过的介质、支撑面、实体相对表面深度、姿态、双端材料以及已消费的作用编号。普通绳索、抓钩、装备及加速先按介质约束分解水平和垂直分量，再做沿途碰撞和跨格限制。位移直写也须声明来源，防止借普通牵引跳过沿途介质。按作用编号避免预测和服务端重复施力，同时保留原版不同格的独立回调次序证据。

合法传送、管理员操作与特殊能力分别按授权及落点规则决策，普通工具不能自行声明特权。响应含允许位移、实际冲量、截断原因、离开时需要释放的状态及同步序号。未来差分测试应包括双端不同介质、浅入深出、多人延迟、取消牵引和瞬移重置。未引入任何外部模组实现。
