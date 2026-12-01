# 原版实测条件

使用 Forge 10.13.4.1614、Minecraft 1.7.10、Temurin 8、Linux/Mesa，加载未改写的原模组。默认配置下，MFQM 栏观测到 130 项，食物栏 7 项，装饰栏 2 项。另对 174 个候选构造实际堆栈，读取名称、图标并绘制。被构造出的隐藏候选仍标为创造栏不可见。

另在原版单人世界实放 49 种方块。41 种保持初始方块和 metadata 0，38 种能与现代世界逐面或按流体 still/flow 核对一致。蜡等 8 种在取样前改变了状态；睡莲、沼泽草、枯叶堆为特殊几何。未复测其他模组、旧整合包配置或相同镜头的世界像素。GUI 渲染调用能提供某一时刻的图像；透明、光照、摆放、动态状态和整段动画时序需要各自取证。原用户截图未随仓库提供。

复测旧版时，在单独实例用 `LegacyVisibleProbe.java` 编译 Java 8 诊断模组，将其与原模组放入 `mods`。编译 classpath 包含 1.7.10 Forge universal、Gson、LWJGL。将附带的 TSV 放在实例工作目录，默认英文启动后自动导出 JSON 和 PNG 并退出；原版 JAR、图片和私有 JAR 均不入库。

[原版探针](../tooling/r1_1/LegacyVisibleProbe.java) · [候选输入](../../deliverables/r1_1/visual-catalog/candidate-stacks.tsv) · [原版实测日志](../../deliverables/r1_1/logs/legacy-client.log)

重放世界采样时，将独立的 [LegacyWorldProbe](../tooling/r1_1/LegacyWorldProbe.java) 装入另一个可丢弃的实例，在实例工作目录放置 [方块清单](../../deliverables/r1_1/visual-catalog/world-blocks.txt)。在 options.txt 设置 `pauseOnLostFocus:false`，以免窗口失焦暂停集成服务器。[原版放置与读取记录](../../deliverables/r1_1/logs/legacy-world-client.log) · [逐面比对](../../deliverables/r1_1/visual-catalog/LEGACY_WORLD_FACES.csv)
