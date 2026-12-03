# 如何复测 R2-B1

## 1.7.10 原版

使用装有原始 MFQM 1.1.1 的 Forge 1.7.10 客户端副本，带可写的独立 gameDir 和游戏资源。探针会创建或打开名为 `R11LegacyGallery` 的创造存档，临时改动探针周围方块并在末尾切换测试玩家到生存模式。保留原始 JAR 原文件。将副本的 MFQM.cfg 中 `Force camera to firstperson in deep` 设为 false，以便观测前后两个视角。

1. 从 `legacy_block_catalog.json` 按顺序取每行的 `legacy_id`，一行一个写入 gameDir 的 `ids.txt`。
2. 将独立探针编译为 Java 8 字节码。编译用已安装的 Forge/FML、LWJGL 及依赖组成的 1.7.10 客户端类路径。例：`javac --release 8 -cp "$LEGACY_CP" -d probe-classes reconstruction/tooling/r2b1/LegacyPickProbe.java`。再执行 `jar cf pick-probe.jar -C probe-classes .`，仅将这个额外的探针包放入副本的 mods。
3. 以 Java 8 正常启动 Forge 客户端，等待出现 `P0_ORACLE_COMPLETE`。各行的射线偏移 0 指材料本格，2 指后面的草地/泥土对照格。metaOne 指把 metadata 设为 1 后的横向射线。camera 的 mode 1/2 分别指背后/前方；色彩采样在原遮挡处理前清屏为洋红色。专服线程最后用原版生存挖掘控制器对真实射线命中目标开始挖掘、推进进度并完成破坏。
4. 将原始输出保存于 `deliverables/r2b1/logs/original-client.log` 后，从仓库根运行 `python reconstruction/tooling/r2b1/oracle.py`，可重建 CSV 与现代测试使用的 TSV。[原版测试源码](../../../reconstruction/tooling/r2b1/LegacyPickProbe.java)

## Forge 1.20.1

使用 Java 17 进入 `forge-1.20.1` 执行 `./gradlew clean test build reobfR2aFixtureJar runGameTestServer --console=plain`。发布主 JAR 和独立重混淆 fixture JAR 在 `build/libs`。正常游玩只安装主 JAR。

联机测试分别启动正式 Forge 客户端和测试专服，两端安装相同主 JAR 和 fixture，并传入 `-Dr2afixture.pickScene=true`。在测试专服中用 R2Audit 进入主世界。控制台应记录 outside、shallow、deep、stale 和 mined；客户端应记录四个镜头读数、第一人称帧的像素范围和 `P0_CLIENT_COMPLETE`。测试用的旧目标数据包应该触发 P0_SERVER_PACKET 的取消记录。公开截图可用客户端 JVM 参数 `-Dr2afixture.pickImage=/absolute/path/mud.png` 导出。私有材质的截图留在本地。

换用私有版时，在仓库根执行 `python deliverables/r2a/tools/build_private.py --jar "/path/to/original.jar"`。在同一个测试存档副本安装 `local-original-assets/r2b1/mfqm-reborn-r2b1-private.jar`，不要同时加载两个 MFQM 主 JAR。使用整个本地 Gradle 缓存时可传入 `--offline`。

在实际客户端加载单独的 `bottom-face-test.zip` 可检查底面取图；这个测试资源包只覆盖泥浆模型。指定截图路径，游戏测试结束后执行 `python reconstruction/tooling/r2b1/verify_frame.py`，会核验取样区红通道占优，最亮通道不超过 26。普通游玩无需安装测试资源包。
