# 复现

基于 #28 合并点 3c587f9b66fc596ebcc7ffe1533936f232ce9bd4 和 R3 提交 a551a50ba87d832d6c70e334f5e8b76b7516f5bd。已复核 dev-004-r3/SHA256SUMS，R3 公共包为 9e894370602503709da9c822e813096f6463c9cf4c48906fc6e6c5822fbe5a3a。下列命令在有离线缓存的 Java 17、Gradle 8.1.1 环境使用。每次 jar 后单独复制 build/libs/*experiment004r4.jar，避免私有版覆盖公共版。

```sh
cd forge-1.20.1
gradle --offline -I ../dev-004-r4/init.gradle clean test build
gradle --offline -I ../dev-004-r4/init.gradle runGameTestServer -Pphase7GameTestDir=/tmp/r4gtest
gradle --offline -I ../dev-004-r4/init.gradle reobfR2aFixtureJar
gradle --offline -I ../dev-004-r4/init.gradle jar -PmfqmOriginalAssets="$RES"
cd ..
python dev-004-r4/packages.py "$PUBLIC" "$PRIVATE" "$RES/.mfqm-import-manifest.json"
python dev-004-r4/analyze.py
python dev-004-r4/audit.py
(cd dev-004-r4 && sha256sum -c SHA256SUMS)
```

实际使用 R3、R4 公共包各做两次 Forge 47.2.0 游戏客户端运行，使用 R3 同款 Xvfb 1024×768 和集成服务器，视距 4、模拟距离 5。使用带命令权限的临时世界副本 TrialFour。每次单独还原副本，绝不使用真实存档。仅测试实例额外放置 build/libs/*-r2a-fixture.jar。夹具会修改地形、模式、状态、空气和位置并自动退出游戏。按 README 的 JVM 参数再加 `-Dr4.eye=true -Dr4.out=已有的截图目录`，游戏参数 `--quickPlaySingleplayer TrialFour`。第二轮加 `-Dr4.hold=true`。只保留标准输出 E4、R3 和 D4 MOVE 中 R2_SWIM 行，分别保存为 logs/view3.log、view4.log、hold3.log、hold4.log。首轮使用基础夹具，第二轮在同一夹具增加 hold 分支。游戏包均未包含测试代码。原始 GameTest 输出仅归一化路径及行末空格。

- view 每段 158 刻，普通流沙、松软流沙、泥浆、Bog、Morass、流动 Bog、松软流沙覆普通流沙、创造模式 Bog。每段开头有定位，25–41、64–87、89–111、129–157 为解除定位后的运动区间。62 刻施加 25 刻水下呼吸，89 刻非创造的空气设为 2 加速伤害测试。72–84 刻潜行，129 刻起按跳跃。期间有地形和网络修正，按采样位置而非设定值分析。不同进程逐帧序号不可直接相减。
- hold 每段 158 刻，在两端固定位置和前一位置，不写 HUD、眼部布尔值、渲染结果或空气。两段分别为普通流沙和 Bog。0–59 刻深度分别 1.424、1.314，60–79 刻为 1.61，80–139 刻为 1.63，末段返回浅层。切换第一、第三后、第三前。服务端快照经过同步，实际显示值以帧为准。
- E4 S / F 的共同字段依次为场景总刻、实体刻、快照百分数、实际接触深度、脚底 Y、眼部兼呼吸 Y、主介质表面 Y、眼格表面 Y（NaN 为空气等非介质）、眼部覆盖、空气、姿态、眼格状态、生命、是否有水下呼吸。S 的百分数为当时能力值，F 的百分数为 HUD 取整输入，HUD 隐藏或未激活时不保证绘制。F 另记录视角、插值眼 Y、镜头 Y、绘制前后采样最大 RGB 通道、射线命中类型、跳跃键。
- 在 RenderGuiEvent.Pre 最高和最低优先级之间比较同帧缓冲区左上象限 16×16 区域，排除 HUD 文字。R4 首轮第一人称再独立检查遮挡帧最大通道 ≤26、未遮挡帧 >26。该阈值仅用于此场景图像复核，不参与游戏。按帧检查即时切换，无法推断未渲染的刻。截图为夹具读取公共版实际帧缓冲区并缩小到 256×144，包含视角，不包含随后绘制的 HUD。诊断不单凭黑屏认定贴图或空气正确。

R3 额外重复一次 hold，参数不变，保存到 logs/repeat3.log。首次 hold3 没有采集到普通流沙 HUD 恰为 79 的第一人称帧，保留原记录。screens/r3 使用 hold3 并从 repeat3 补齐缺图，screens/r4 使用 hold4。截图按场景与视角采集，具体 HUD 数字见日志，不要求截图与精确百分比帧为同一帧。
