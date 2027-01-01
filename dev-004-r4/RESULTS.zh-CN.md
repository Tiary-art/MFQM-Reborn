# DEV-004-R4 客户端验证

结论限公共版 Forge 47.2.0 集成单人世界、脚本控制的真实客户端。用户手感与私有材质画面仍待复测。[安装与根因](README.zh-CN.md) · [复现与字段](REPRODUCE.zh-CN.md) · [分场景统计](frames.csv) · [日志汇总](logs/summary.log)

## 两处提前遮挡均复现

固定站姿，普通流沙深度 1.424，眼高坐标 151.196，表面 151。R3 首轮错过 HUD 恰为 79% 的帧，复测捕获 1 帧，亮度读数从 255 到 21。R4 对应 1 帧保持 255。Bog 深度 1.314，眼位 151.19489，液面 150.88889。HUD 为 73% 且眼睛未覆盖时 R3 有 8/8 帧提前遮挡，R4 为 0/9。这里只比较固定位置，不统计成自然下沉概率。

|公共版固定位置|R3|R4|
|---|---|---|
|普通流沙浅层|![旧](screens/r3/0-shallow-FIRST_PERSON.png)|![新](screens/r4/0-shallow-FIRST_PERSON.png)|
|Bog 浅层|![旧](screens/r3/1-shallow-FIRST_PERSON.png)|![新](screens/r4/1-shallow-FIRST_PERSON.png)|
|Bog 眼部覆盖|![旧](screens/r3/1-deep-FIRST_PERSON.png)|![新](screens/r4/1-deep-FIRST_PERSON.png)|
|Bog 后视|![旧](screens/r3/1-shallow-THIRD_PERSON_BACK.png)|![新](screens/r4/1-shallow-THIRD_PERSON_BACK.png)|
|Bog 前视|![旧](screens/r3/1-shallow-THIRD_PERSON_FRONT.png)|![新](screens/r4/1-shallow-THIRD_PERSON_FRONT.png)|

## 运动与回归

每版 1264 服务端刻，含定位与放开运动区间。R3 第一人称 528 帧中 62 帧提前。R4 第一人称 589 帧含潜行 39 帧和跳跃输入 145 帧。覆盖 284 帧均变暗，未覆盖 305 帧均未改变采样区。两次运行帧率不同，按各自当前眼位对照实际帧缓冲区，不按帧号强行配对。只验证本地当前刻几何，不保证相机插值和远端服务器逐帧一致。

|验收项|结果|边界|
|---|---|---|
|SOLID_OVERLAY_THRESHOLD|PASS|普通、松软流沙、泥浆及叠层样本，无提前或漏遮挡|
|FLUID_OVERLAY_THRESHOLD|PASS|Bog、流动 Bog、Morass 样本，无提前或漏遮挡，未穷举液面斜坡|
|BREATHING_OVERLAY_SYNC|PASS|本地采样一致，含 109 帧水下呼吸保护中的覆盖及创造场景|
|OVERLAY_EXIT_RECOVERY|PASS|10 对相邻第一人称覆盖到离开帧立即恢复，含受控退出。浅层受限上浮未证明能从深处自行游过眼线|
|OXYGEN_REGRESSION|PARTIAL|观察到空气下降、恢复及伤害，夹具会设置空气为 2 加速测试。未完整测耐久、所有装备和气泡条绘制|
|THIRD_PERSON_REGRESSION|PARTIAL|前后视合计 97 帧无第一人称遮罩，近距离画面受碰撞影响。未穷举镜头角度。眼部覆盖时 282/284 帧射线命中方块，另两帧未命中，未做实际挖掘验收|
|R3_BUBBLE_REGRESSION|PARTIAL|12 次创建，10 次可见，7 次破裂，2 次取消。未重做全生命周期、手动与长木棍矩阵|
|USER_TEST_JAR_READINESS|PARTIAL|仅限临时单人测试。Windows 脚本与私有版游戏未实跑，用户验收待定|

## 构建与隔离

Java 17 公共构建、53 项单测、62 项必需 GameTest 通过。离线认证不可用，GameTest 结束时配置监听清理出现 watchedDir 空指针，Gradle 仍成功，详见 [日志](logs/gametest.log)。Linux 私有构建比对 377 项资源，公私 176 个类完全一致。R3 的 175 个类中 173 个字节不变，另两处为 MaterialView 入口与 Client 版本标识，新增 BreathingView。首次核对脚本误将日志前缀也当版本标识，修正核对范围后通过，见 [包检查](logs/packages.log)。

氧气、物理、污渍、清洗、流体冲毁和注册代码未改。未重新人工验收上述全套行为。公开审计限本次差异及公共包，排除私有资源、原件、夹具类与完整反编译资料，既有历史归档未动。未切换生产物理，未启动 DEV-005。
