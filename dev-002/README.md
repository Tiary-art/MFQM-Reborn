# DEV-002 · 五材料实验室

DEV-002_STATUS = PARTIAL。EXPERIMENTAL_PHYSICS_READINESS = CONDITIONAL_READY，仅允许下述隔离夹具。PRODUCTION_SWITCH_READINESS = NOT_READY。

## 边界与恢复

基线 ora-001-original-audit 3f097af8ca8cabe58a45a0e7a8fdf7ab6b02d553，#17 合并 ea5387d492a7cb8249442ecb50f85f162cbd6ad5，#18 合并至基线。dev-001 和 research/ora-master-001-e 的 SHA 清单分别 26、43 项通过。保留 D 49 档案，沿用 DEV-001 catalog 和 Contracts；冻结 161 类、1955 方法、25971 普通结果、12282 边，现代实验贡献原版动态覆盖 0。

只由显式 Gradle 初始化脚本追加测试源。未加载脚本时没有实验类进入运行链。脚本加载但没有 reference 开关时测试跳过动作，必须查 complete 标记。逗号列表可单选，未知键拒绝。每组两只不加入世界 tick 列表的独立 Pig 子类。实验只在默认状态单格、无装备、旧 meta 0 对应样本运行；没有注册变更。对照只调用 MotionRuntime.prepare，实验只应用 Reference 一次，再各自在服务端真实世界 move 两次。不代表全 tick、玩家或两端。删除命令行开关和初始化参数即可回退。候选阻力及浮力仅由离线测试调用。

## 复现

在仓库根，Java 17、Gradle 8.1.1、Forge 47.2.0，离线需要已缓存依赖。选用独立无存档目录。

```sh
bash dev-002/check.sh
(cd forge-1.20.1 && DEV002_MATERIALS=quicksand,soft_quicksand,mud,bog,morass DEV002_STRATEGY=reference gradle --offline -I ../dev-002/init.gradle -Pphase7GameTestDir=run/dev002 runGameTestServer) >/tmp/trial.log 2>&1
grep -E '^DEV002|required tests|BUILD SUCCESSFUL|Failed to request' /tmp/trial.log >dev-002/logs/forge.log
python dev-002/compare.py
(cd forge-1.20.1 && gradle --offline test --rerun build)
python deliverables/r2a/tools/build_private.py --jar "$ORIGINAL_JAR" --offline --verify-only
(cd dev-001 && python isolation.py "$PREVIOUS_PUBLIC_JAR")
```

先在干净副本复现，日志含随机 UUID 与世界 tick。logs/first.log 为首轮节选，K 调用误把方块 Y 与实体 Y 对调，普通流沙也算错，整轮作废。离线 .8+.2 切面测试另暴露浮点伪重叠，修正判据为时间区间长 >1e-12。logs/forge.log 保留第二轮全部 DEV002 行与验收摘要，认证公钥请求失败未阻止 GameTest。63/63 必需测试通过。logs/build.log 为常规构建，test 命中缓存，另见 retest.log 强制执行及 53 项测试结果。assets.log 核对既有私有产物 377 项和 159 个类字节一致性，未重建私有版。未运行现代客户端、普通独立专服、存档迁移、真人或远程联机。未发布 JAR。

## 原版参照与误差

证据按注册键连接 research/ora-master-001-d/ledger/materials.csv 的 contact、codeSHA、cfrLine 与 depth.csv 的 actualMeta=0、inset=.12、inputX=.09、inputY=-.32 直接调用。参考条件时间 1、Z=0、前后 X 差 .09。现代世界时间见日志。以格/tick 计，生产 prepare 五组均为 (.09,−.012)，输入夹具相同。difference.csv 分列原始值、输出、误差、坐标修正和首次位移。现代参考值如下。

|材料|限定分支|参考输出 X,Y|绝对 Y 误差|仍禁止扩展|
|---|---|---|---|---|
|Quicksand|K=1.38，X 清零，V/2|0, −.16|0|深层及跳跃|
|SoftQuicksand|K=1.18，X×.71，V/2 加 .0735 阻力项，整数分段回退 .045|.0639, −.11496323529411766|3.32e−15|其他 meta、吸附|
|Mud|X×.71，V/10|.0639, −.032|0|覆盖层与硬底组合|
|Bog|X×.25，V/5|.0225, −.064|0|流动层与实体例外|
|Morass|X×.5，V/1.25/1.01 加 min 分支，此处取 1.45−K|.045, −.1834653465346534|4.45e−15|其他随机结果、地面标志|

K 使用相对原点；绝对坐标相减与相对坐标的舍入不能称为逐位一致。五组均仅通过该点。Morass 实际首移 −.18，Block.updateEntityAfterFallOn 有写入，出口值不能直接充当位移。Soft 总 X 位移 .0189。web 消费与 Morass 非活体沿用 Original 单测，没有在活体中擅自设置 web 或推断全程支撑。其余 44 个注册对象以及五种材料域外路径都禁止实验写入。

## 运动写入责任与边界

|阶段|现有责任及风险|实验处理|
|---|---|---|
|输入、跳跃、潜行|ClientMotionPrediction、MotionRuntime 玩家 START、跳跃事件，客户端与服务端可能重复预测|未接管，需配对输入序号|
|采样|ContactSampler 选主材，MudGeometry 解析邻域，OriginalContactBridge、StuckAdapter 为特定接触适配|仅用 prepare 对照，保留每次 onInsideBlock，不据主材重构顺序|
|速度与坐标|原生 travel、重力、move 碰撞裁剪，MotionRuntime 准备，SinkEngine 结算，SinkState 保存|按 UUID、side、tick、seq 留起止位置、AABB、速度、write 调用点；重载转发可能只见 Entity.setDeltaMovement，不能唯一归因。Soft 单独记录坐标差|
|外力及载具|rescue、BoatMotion 服务端支撑|仅模拟，禁止末帧再施力|
|同步|SinkNetwork 状态和原生位置包|未发包，回弹仍待验证|

D 的原版体素顺序 X 外、Y 中、Z 内，web 由下一次移动消费。现代 boundary 首移按 inside 序号 0/1/2/4 收到普通、Bog、Mud、松软，中间有空气；cell 是移后空间枚举，不能用其顺序替代回调。第 2 次退到 X104，第 3 次请求 +6，实际到约 105.55，碰撞裁剪不可忽略。同材与异材竖叠、水平和角点、空气出入、高速下落由 PathLab 的离线单位盒补充。三轴时间区间求交，按首次进入再 XYZ 排序；并非原版遍历，也不覆盖非整形状或弯曲路径。分段时需在碰撞后按剩余路径重扫。当前仅在完整合成场景上保守取一次最强约束，可能提前减速。

MODERNIZED 的 entry 对初速设下限 −.18，按材料系数除以 (1+深度)²；80 步模拟收绳穿过两材后恢复空气限速。服务端核验身份、移动键、方向、幅度、路径与目标白名单，仅测试管理员可跳过普通约束；未接入真实第三方、反重放或加载区块。船只候选为带阻尼速度反馈，无坐标写入。初始高度误差 .8、V=−4，五组 300 步误差 <1e−12 且未越过平衡点。原版对照见 D 长程日志，普通与松软最终触底，Mud 支撑，Morass 振荡。未验证驾驶、乘客、跨界浮力或真船。不能宣称修好抽搐、FOV、落地音或联机回弹。

## 审计与恢复点

仅 dev-002 新增文本，未加入原始 JAR、贴图、音频、反编译文件、世界、生产产物。历史 source-and-disassembly.zip 仍有分发风险，保留并建议限制访问。下次先从 difference.csv 的 Morass 裁剪和 boundary 第三移开始，在原生 move 前后补全实际路径、多层、客户端与服务端配对，再考虑扩大实验域。本轮不切换生产。
