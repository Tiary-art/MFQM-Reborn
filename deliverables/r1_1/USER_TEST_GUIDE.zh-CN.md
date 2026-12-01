# 在自己的 Forge 实例复核

1. 解压完整项目，打开 PowerShell，切换到含 `forge-1.20.1` 和 `deliverables` 的目录。安装方法和私有构建命令见 [安装页](README.zh-CN.md)。用 `Get-FileHash .\deliverables\r1_1\mfqm-reborn-r1_1-public.jar -Algorithm SHA256` 校验下载文件；私有 JAR 对照本机 `local-original-assets/r1_1/SHA256SUMS`。
2. 使用无额外资源包的 Forge 47.2.0 实例，只装选定的一个 Reborn 成品。备份并复制测试世界。模组列表应显示版本 `0.1.1-r1.1-visible` 和对应的 public/private 描述。测试完保存该实例的 `logs/latest.log`。
3. 切换 English (US) 与简体中文，按 [创造栏全栈索引](visual-catalog/INDEX.csv) 检查。重点比较 `mfqm:soft_gravel` 与 `mfqm:soft_gravel_1` 的英语，检查蜡的上下面和侧面，观察稀泥浆的平面图标、源液和流动液。检查松软积雪、泥浆各深度、蜡木端面、台阶上下半、黏浆流动动画。按 F3+T 后重复。
4. 需要批量导出时，可为**测试实例**添加 JVM 参数 `"-Dmfqm.r1Atlas=D:\MFQM测试\capture"`，进入世界后自动生成两份 atlas JSON 和截图并退出。每轮使用独立目录。仅在可丢弃的单人世界副本额外使用 `-Dmfqm.r11Gallery=true`，该参数会放置方块、隔离流体并关闭副本的随机刻。进入日常游戏前移除两个参数。
5. 报告差异时附 JAR 的 SHA-256、版本、语言、物品 ID 和 NBT，世界方块另附状态和观察方向。记录启用的资源包与模组；私有原贴图截图留在本地。默认配置之外的旧整合包需要单独的对照。

本轮实测平台为 Linux。Windows 的正式启动器、Python 3.12 与 `.cmd` 在本轮均记为 `NOT_RUN`。
