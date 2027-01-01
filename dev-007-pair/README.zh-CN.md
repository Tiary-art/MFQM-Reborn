# DEV-007 Pair · YSM 2.6.5 通用玩家污渍实验

**当前版本见 [通用加载规则和验证](GENERAL.md)**。下文保留双模型版本的历史依据，原来的首皮肤限制不再适用。

[Windows 短测](QUICKTEST.md) · [公开包](mfqm-dev007-pair-public.jar) · [清单](SHA256SUMS)

上一版记录 PARTIAL / WINDOWS_PENDING。基线 7a70e326ffe53384477d8f4fc134d5749d1d53ca。独立构建，沿用 DEV-006、R2 女仆与 R2.1 原玩家过滤修正，移除该构建中的顶点诊断，未改旧目录。MODERN_BRIDGE，无原版对应 ID、注册、存档、网络或 ORA 覆盖增量。没有合并研究 PR #39 或改用快照。

## 酒狐高度修正 · PARTIAL / WINDOWS_PENDING

基于 #42 合并提交 20d4233。只调整酒狐第一款人形首皮肤的绑定姿势采样比例，沿用脚底原点、朝向、共享 UV 一致性、染色和每采样刻 48 像素清洗预算。默认模型和普通女仆保持不变。没有改 YSM 绘制、玩家尺寸、碰撞或氧气。

旧 1 倍下，Head 枢轴 31.7 / 16 ≈ 1.98 格。人形非透明 UV 首采样点最高 2.7463 格。内置 main.animation.json 的 parallel1 在 MRoot 使用 v.player_size??1，无法从绑定姿势读取最终动画身高。以约 1.8 格为站立校准目标，采用 0.65 等比缩放 XYZ，最高首采样点约 1.7851 格。此值为现代适配估计，非 YSM 固定渲染倍率。横向接触和浅层覆盖也会变化。参数见短测。

[离线对照](logs/fox-height.log) 使用本地发行包，水平无限宽、脚底为零、两层完整介质，水面 1 + 8/9。旧版 8539 个染色 UV 中 446 个洗不到。新版 11514 个非透明 UV 中 11504 个染色，240 个有效采样刻后残留 0。仍有 10 个 UV 未通过全部映射点接触检查，保留防串色规则。深度 0.4 格酒狐双侧 707、单侧 67，默认模型仍为 492、246。此测试不含真实动作、游姿和池边。下文旧记录保留供对照。

## 路径与边界

YSM 2.6.5 Forge 发行包 SHA-256 25b5e902b96f4c298690208f8b433cbc31737c23f87590354dbd86f00207bc8f。玩家渲染器 o0ooO0o0ooo000OOO0o0oo0o 的 Player 重载 PC 66 投递 Forge 事件，PC 80 读材质，PC 91 调父类。父类 OOoo0o0oO000ooO0Oo00OoOo 的 ResourceLocation 重载 PC 308–334 用非空参数选择 RenderType。Pair.install 仅调用这一版本公开成员。活动皮肤名对应的默认回退取键表序号 0（oOoO0Oo0oO0o00O0oO0ooooo PC 14–31）。实际事件模型名、列表顺序、材质覆盖能否生效均待实机。只允许本地未公开单人世界第三人称，限定实体渲染阶段、当前相机和玩家、无菜单、无其他材质覆盖。其他渲染器的重复世界通道无法完全识别。每玩家刻最多更新一次。禁止修改第三方 JAR，不读回 GPU 或访问受保护模型。

从本机安装包 assets/yes_steve_model/builtin 读取两款的公开 models/main.json 和首张材质。默认 default 的 default.png 为 128²，按配置 0.7 比例。酒狐 wine_fox/01_taisho_maid 的 skin.png 为 256²，按下述 0.65 校准。署名与许可见各自 ysm.json，默认 CC0（哥斯拉、蓝玫瑰等），酒狐 CC BY-NC-SA 4.0（完美冻结、哥斯拉、白帆小喵等），仅本地非商业试验。不分发模型、材质或改图。

Atlas 解析 AllBody 子树、立方体旋转和面 UV / 箱式 UV。用站姿、身体朝向与脚底原点估算接触，复用 MudContact 与 MaterialBrush，跳过全透明像素，染色为不透明，水中每采样刻最多恢复 48 个像素。仅在有污渍时提交动态材质，依赖 YSM 自身动画维持附着。共享 UV 所有映射点都接触同一材料才着色，都接触水才清洗。换模型、非首皮肤、原玩家回退事件、贴图重载或退出清理。第一人称、菜单或未渲染时不采样也不洗。

未取得动画后顶点。弯腿、姿势变化、隐藏部件、模型变身、旋转及非整数箱式 UV 可能误差，酒狐单侧共享区不显色。暂不支持资源包替换、同名自定义模型、其他皮肤、光影或多人。不要将离线模拟当作 YSM 已显示污渍。后续若增加模型，先独立核对模型键、首皮肤、缩放、UV 冲突与许可，再补专用测试，不放开全局匹配。

## 复核命令

在 forge-1.20.1 目录运行，云端使用 Java 17、Gradle 8.1.1、离线缓存、独立临时 buildDir 和 -x downloadAssets。私有版通过 -PmfqmOriginalAssets 指定本地资源。

```sh
gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle clean test build
gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle clean runGameTestServer -Pphase7GameTestDir=/dev/shm/gtpair
cd ../dev-007-pair
# CP 为 Gson 与 JOML 所在的 Forge 开发 classpath，YSM 为本地发行文件
javac -proc:none -cp "$CP" -d /tmp/pairtest java/Atlas.java tests/Check.java
java -cp "/tmp/pairtest:$CP" Check "$YSM"
python tests/audit.py "$YSM"
sha256sum -c SHA256SUMS
```

[修正前离线结果](logs/atlas.log) 的低位统计按各 UV 首个采样点去重，和真实左右腿覆盖面积不同。模拟双腿 0.4 格、过滤透明后默认 492、酒狐 500，单侧 246 和 0。全浸水模拟各需 11 个采样刻。公开包审计比较既有类与资源字节，不能代表运行时画面。Windows CMD、YSM 实机、三模组同装均 NOT_RUN。

## 上一版交付检查

公开 clean test build 通过 53 项，GameTest 必需项 62/62。独立临时目录初次启动缺 server.properties、Yggdrasil 公钥请求及退出配置跟踪报错保留在 logs/gametest-excerpt.log。实际公开 JAR 加独立测试夹具、不装 YSM 和女仆、开启适配，进入临时单人世界并保存退出，见 logs/client-excerpt.log。仅验证缺依赖回退，未验收原玩家污渍画面。私有资源 377 文件验证、Gradle jar 和 ZIP 完整性通过。原始运行日志保留在开发环境 /tmp/gtpair.log、/tmp/pairvan.log，公开仅摘录。暂停于 Windows 双模型试用，后续按具体回传定位。

## 高度修正构建

沿用上面的 Gradle 命令（独立 buildDir、私有 clean jar 使用本地已提取资源）。[构建记录](logs/fox-build.log) 包含三包静态检查。对两个重混淆成品分别在 Check 测试 classpath 首位放入成品 JAR，输出与 logs/fox-height.log 一致。公开包与 #42 相比仅 Atlas 和 Pair$State 类内容变化。没有重新启动 YSM 2.6.5、测试 Windows CMD 或验证实际姿态和画面。本次日志保留于构建机 /tmp/pbuild265.log、/tmp/foxpriv.log、/tmp/gtpair265.log。
