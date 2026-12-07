# 第一次用 IntelliJ IDEA 打开 MFQM

1. 解压完整工程，或克隆本 PR 的分支。打开含 build.gradle 和 gradlew.bat 的 **forge-1.20.1** 文件夹，按 Gradle 工程导入。项目 SDK 和 Settings → Build Tools → Gradle → Gradle JVM 均选 JDK 17。第一次同步需要下载 ForgeGradle 和游戏依赖。
2. 打开 IDEA Terminal，在该文件夹执行以下命令。先确认 JVM 为 17，再确认任务列表中有 runClient、runGameTestServer。runClient 使用开发资源，游戏数据在该工程的 run 目录。新建一次性创造世界。
   
   ```bat
   gradlew.bat --version
   gradlew.bat tasks --all
   gradlew.bat test
   gradlew.bat runClient
   ```
3. 不改源码也能学习。双击 Shift 搜索 SinkingBlock，Alt+F7 查看 Find Usages，Ctrl+B 跳转声明。包名前缀 art.tiary.mfqm 属于本模组，net.minecraft 属游戏，net.minecraftforge 属 Forge。src/r2aFixture 内是独立测试模组。
4. 要停在游戏 JVM 内，从终端执行 `gradlew.bat runClient --debug-jvm`。进程会在本机等待调试器。创建 **Remote JVM Debug**，选 localhost、5005，点击 Debug。在 SinkingBlock.canPlaceLiquid 行号旁点红点，用 F8 单步。恢复运行后，把水放在材料旁。高频光照断点宜设置条件或观察一次后关闭。
5. 在 Git 工程根目录用 `git switch -c practice/right-click` 创建练习分支。ZIP 没有 Git 历史时可复制到独立练习目录。使用新存档，保留正式存档和发布 JAR。关闭游戏再重新构建。

本轮在 Linux 上执行了 Gradle 构建和 Forge GameTest，另以正式 JAR 启动了游戏。Windows IDEA 导入、调试器连接与 Windows runClient 需要本地验收。
