# DEV-004-R2 单人实验说明

本包供临时单人存档对照。使用 Forge 47.2.0、Minecraft 1.20.1、Java 17，关闭局域网共享。不要放入专服、连接远程服务器、使用重要存档或同时安装两版 MFQM。没有实现整个游戏的联网封锁。

## 启动和操作

1. 在单独实例的 mods 中只放本目录的 mfqm-dev004r2-public-experimental.jar。SHA-256 为 `5be989df5b99ac23d27b252075fbc1143966d33cd7c0fa77b952b2fa7942fff8`。不装任何 fixture 包。
2. 要私有材质，使用包含 dev-004-r1、dev-004-r2 和 forge-1.20.1 的源码树，在根目录的 Windows CMD 执行 `dev-004-r2\build-local.cmd "D:\Mods\MFQM-1.1.1.jar"`，替换为本人的原件路径。需要 Python 3、JDK 17、Gradle Wrapper 所需依赖。以 local-original-assets\dev004r2\mfqm-dev004r2-private-local.jar 替换公共包。无参数可构建公共版。私有产物仅本地使用。Windows CMD 未实测，Linux 已验证公私构建和 377 个资源。
3. 在启动器 **JVM 参数** 加以下整行。所有开关需完全重启，按键绑定可在控制设置中即时修改。

```
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.bubbles=true -Ddev004.coat=true -Ddev004.trace=true
```

4. 进世界按 **N**，在聊天区查看版本、模式、材料、气泡、污渍、实际游泳开关、V、p、诊断与本地状态。若看不到，请检查是否装错包、按键冲突、聊天或 HUD 被隐藏。按键设置分类为 MFQM。面板为只读，local=false 时不作本地验收。
5. **B** 调试气泡，准星对准五种材料的裸露面或脚下处于有效材料中，顶面上方留空气。可连续按，最多同时 64 个。按键未启用会显示提示。自然生成概率与身体气泡触发不在本次修改内。每次安装后先用 N 确认，R1 用户反馈已证实未启用开关会造成误测。
6. 游泳用生存模式、无装备药效。优先试三层普通流沙及松软流沙，在浅、中、深处分别按住或间歇按空格，再用前进加疾跑复核。退出介质后对照普通水。建议记录画面、材料、层数、N 状态与启动器控制台 R2 行。诊断可能产生大量日志，反馈后关闭。
7. 回退时退出实例，移除 R2 和参数，换回以前的单一 JAR 及原存档备份。

|模式|行为|
|---|---|
|legacy，默认|既有生产运动路径。只有加 dev004.swim=true 才试用独立的现代化游泳。|
|reference|R1 有限原版参考分支，保留 R1 Bog 防上游保护。即使请求 R2 游泳也不启用。|
|modernized|R1 现代候选和 Bog 保护，不叠加 R2 游泳。|

气泡、污渍、诊断开关分别独立。可用 `-Ddev004.materials=quicksand,soft_quicksand,mud,bog,morass` 缩小运动实验名单，逗号两侧不要空格。气泡支持固定首批五种，独立于该运动名单。默认 V=0.025、p=2；JVM 可用 `-Ddev004.v=0.025 -Ddev004.p=2` 调整，范围 0<V≤0.05、1≤p≤5，非法组合整体回退默认。当前五种材料保留各自原运动和碰撞，游泳上限共用一组参数。

[研究、测试与限制](RESULTS.zh-CN.md) · [矩阵](matrix.csv) · [逐刻](steps.csv) · [气泡](bubbles.csv) · [文件校验](SHA256SUMS)
