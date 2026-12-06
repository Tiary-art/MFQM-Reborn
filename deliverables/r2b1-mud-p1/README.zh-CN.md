# 安装与私有材质

Minecraft Java 1.20.1，Forge 47.2.0，Java 17。将本目录的 mfqm-reborn-r2b1-mud-p1-public.jar 放入独立实例 mods，移出旧 MFQM JAR。新建创造测试世界，退出后在 saves/世界名/serverconfig/mfqm-server.toml 内设置 coatingMode = "new-prototype"，专服使用世界目录下对应配置。已经开启该模式的世界无需更改。coatingIncludeUnconfirmed 默认 true；设为 false 可以关闭六族原版资格未知材料的临时污染。legacy 是默认模式，off 关闭污渍显示。

**Windows 私有构建**需解压完整工程，并安装 JDK 17 和 Python 3。在工程根目录的命令提示符运行：

```bat
deliverables\r2a\tools\build-private-windows.cmd --jar "D:\游戏资料\[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar"
deliverables\r2a\tools\build-private-windows.cmd --jar "D:\游戏资料\[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar" --verify-only
```

使用 local-original-assets/r2b1-mud-p1/mfqm-reborn-r2b1-mud-p1-private.jar 替换 public 包，保留原始旧 JAR 在本地。Java 与 Gradle 依赖首次下载需要联网，完整缓存可加 --offline。Windows 实际运行状态见报告。

**手动重放双材料**只在一次性创造世界使用。另装本目录 mfqm-coating-p1-test-only.jar，JVM 参数添加 -Dmfqm.pixel.scene=true，开启命令。以下命令会清理固定测试区块并移动角色。先执行 /pixel_scene clean 建台，按 F5 切到正面，再依次执行：

```text
/pixel_station rinse 0
/pixel_station leg 0
/pixel_station left 144
/pixel_station out 0
/pixel_station leftwash 0
/pixel_station left 64
/pixel_station out 0
```

每步停留 2–3 秒，可同时看到泥浆腿和流沙手。144 为普通流沙默认状态，64 为松软流沙默认状态。查看右手可用 /pixel_station right 144。方块状态键为清单槽号乘16再加状态值。coating-face-test.zip 是**可选**的纯模型 JSON 资源包，可放入 resourcepacks，用于验证多面材质及资源重载。

自动录制另加 -Dmfqm.pixel.trace=true -Dmfqm.pixel.p1=true -Dmfqm.pixel.output=可写绝对目录（含空格时将整个 JVM 参数加引号）。进入测试世界后会循环清洗和触碰各材料、记录掩码/皮肤/帧并自动退出。专服场景还需服主开启场景参数并给测试账号操作员权限。普通游玩只需主模组。

双手短序列可在上述自动录制参数后加 -Dmfqm.pixel.bothHands=true。它会先全身清洗，再分别把右手伸入泥浆、左手伸入普通流沙，最后移到空气中。Windows 验收时可先在 cmd 用 certutil -hashfile 对公开主模组执行 SHA256 并与本目录 SHA256SUMS 核对；私有包以本机 --verify-only 的核验结果为准。

开发者可在 forge-1.20.1 目录用 Java 17 重放以下命令。日志中的 GameTest 包含测试夹具，安装公开主模组无需安装夹具。

```sh
./gradlew clean test build reobfR2aFixtureJar runGameTestServer
```

逐 UV 对照需 Python 和 Pillow。游戏夹具在输出目录保存每阶段的 CSV、派生皮肤和掩码。将它们连同自己的原版客户端 JAR 传给 docs/r2b1-mud-p1/tools/verify_pixels.py；验收私有版时再传入本地私有 JAR。已染色存档可用 --clean-skin 传同模型、同账号之前录得的干净皮肤。

Windows 装包后进入新世界，核验右手泥浆、左手普通流沙、抬手保持、局部水洗、F3+T、退回标题并重进。再进入使用同版本的测试专服，从第二客户端观察。把 latest.log 和截图留在本地，不公开旧模组提取出的材质。
