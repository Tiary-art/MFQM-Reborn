# DEV-007-R2 · Windows 隔离实验

基线 ora-001-original-audit 的 3587986110ef71a671b8cedd5406f0c9d6209cae（PR #36 已合并），dev-007 和 dev-007-r1 两套 SHA256SUMS 均通过。只增加本目录，未修改原版数据库、注册、生产路径或旧交付。两项均为现代开发实验，原版身份及覆盖分母不变。

- [Windows 快测和回退](QUICKTEST.md) · [公开 JAR](mfqm-dev007-r2-public.jar) · [校验清单](SHA256SUMS)
- [YSM 玩家定向诊断](YSM.md) · 无新增绘制，不再按 F8。等待一次 Windows 自动日志。
- [普通女仆实验功能](MAID.md) · 独立开关。静态盘点与运行抽查分开记录。

## 构建复核

Java 17、Gradle 8.1.1、Forge 47.2.0、Minecraft 1.20.1。云端下列 Gradle 命令另带 --offline --no-daemon --max-workers=3 -x downloadAssets、临时 init 脚本重定位 buildDir 至 /tmp/g72 或 /tmp/g72cat。私有版用本地历史 r2a/resources，绝不上传。Windows 脚本仅静态检查，未在 Windows 执行。

```sh
cd forge-1.20.1
gradle -I ../dev-006/init.gradle -I ../dev-007-r2/init.gradle clean test build
# 单独保存重混淆后的 *experiment007r2.jar，再执行私有构建
gradle -I ../dev-006/init.gradle -I ../dev-007-r2/init.gradle jar -PmfqmOriginalAssets="$RES"
gradle -I ../dev-006/init.gradle -I ../dev-007-r2/init.gradle runGameTestServer -Pphase7GameTestDir=/dev/shm/gt72
gradle -I ../dev-007-r2/probe.gradle reobfR2aFixtureJar
cd ../dev-007-r2
javac -d /tmp/r72tests java/Grid.java java/Meter.java tests/*.java
java -ea -cp /tmp/r72tests dev007.GridTest
java -ea -cp /tmp/r72tests dev007r2.ScopeTest
python inventory.py "$MAID_JAR"
python audit.py
python summarize.py
sha256sum -c SHA256SUMS
```

第一次编译调用不存在的 betweenClosed(AABB)，保留失败记录。改为两端 BlockPos 后 clean test build 成功，53 个单测零失败，GridTest、ScopeTest 通过。audit.py 以 DEV-007 为参照逐项对比公开包，排除实验类、清单与两个钩子配置。私有包另用 python audit.py 加私有 JAR 路径确认所有 class 相同。没有原版专有贴图、第三方库、夹具或用户原始日志。

## 夹具复现

沿用 [DEV-007 回放](../dev-007/REPLAY.md)，仅测试专用副本 TrialFour，严禁用于正常存档。安装本次公开包和另行构建的 fixture，Forge 客户端使用本地游戏资产、Xvfb、软件渲染，参数 -Dtrial7=true -Dshots=截图目录 -Dmfqm.pixel.trace=true -Ddev004.coat=true -Ddev007.trace=true。各次使用独立副本，未安装 YSM。

|记录|附加条件|
|---|---|
|so72|无可选模组，dev007.ysm 和 dev007.ysmTrace 都为 true|
|ma72|女仆 1.5.3，dev007.skins=true，skins 按下方列表|
|sw72|女仆，dev007.skins=true，swap=true，默认皮肤带污渍切换|
|off72|女仆，dev007.maid、dev007.skins、dev007.ysm 都为 false|
|cat72|女仆，dev007.skins=true，catalog=true，skins 为 skins.csv 普通候选按顺序逗号连接，每项 10 刻，可能丢帧|
|wash72|同 ma72，longBath=true，在各轮第 180 刻额外停留 260 刻，保持水浴|

```
-Dskins=touhou_little_maid:hakurei_reimu,touhou_little_maid:hakurei_reimu_2,touhou_little_maid:kirisame_marisa,minecraft_15th:alex,touhou_little_maid:motoori_kosuzu
```

测试夹具逐次追加批量及延长水浴分支，早期场次未启用这些分支。所有场次同一公开模组。客户端 stdout 保存为 /tmp/场次.log，python summarize.py --collect 提取夹具事件，舍弃启动参数、路径和无关输出。M7 行依次为临时实体 UUID、实体刻、Y、面数、存量、清除、绘制、耗时纳秒、掩码像素数、摆动、幅度、X。PIXEL_HIT 仅保留行数。运行时退出汇总和原始事件见 logs/。无 YSM 原版第三人称四个窗口各 288 次 full/end；不代表 YSM 已成功。

## 云端回归

[GameTest 摘要](logs/gametest.log) 62/62 必需项通过，使用隔离开发类路径。独立安装测试使用公开包，so72 原玩家接触计数为正，off72 两只女仆加载、未记录新污渍采样，原玩家接触仍为正。初次启动服务器默认配置文件缺失、离线验证服务请求失败，未阻止运行。仅留可公开的测试事件、错误摘要和构建日志。未启动云端 YSM，未测三者同装、私有客户端、联机或 Windows。此交付没有改动旧版或生产物理。
