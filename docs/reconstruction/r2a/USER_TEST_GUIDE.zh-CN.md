# 安装与复现

1. 使用 Java 17 和 Minecraft 1.20.1 Forge 47.2.0。在单机和专服的 mods 下各放一份 deliverables/r2a/mfqm-reborn-r2a-public.jar。先移出同 ID 的旧版。公开包使用 Minecraft 原版占位资源；私人材质版的 Windows 命令见下。
2. 建立允许命令的专用新创造世界。把 deliverables/r2a/mfqm-r2a-test-field.zip 放入该存档的 datapacks 文件夹。退出并重新打开世界，或重启专服。测试场需要额外维度，首次安装请完整重启。
3. 管理员执行下列命令。第一条显式加载 20 个区块，等约 20 秒；首次生成时可能更久。若出现 R2A_FIELD_ABORT，检查场内有无物品方块或未加载区块，再重试。在普通维度执行生成命令不会建场。

```mcfunction
/execute in r2a:lab run forceload add 0 0 63 79
/execute in r2a:lab run function r2a:build_confirm
/gamemode creative
/execute in r2a:lab run tp @s 4.5 103 4.5
```

4. 创造栏含 153 个栈。要一次领取同家族变体，输入 `/function r2a:kit/` 并用 Tab 选择家族，例如 `/function r2a:kit/blossom`。全部流体桶用 `/function r2a:kit/buckets`。在静态展位阅读物品 ID、方块状态或查同目录 R2A_TEST_FIELD_MANIFEST.csv。每个流体槽有玻璃底和侧壁。把准星对准源旁的**流动态**，用本族满桶放置，再用空桶收回。在生存与创造下分别检查持桶变化。在有支撑的格位分别放置红石粉、火把，并从旁边引入流体。每次应冲走目标并掉落一个对应物品。换成草径、栅栏、台阶和干楼梯应保留结构；已含水楼梯应保留水。
5. 清理前撤走自行添加的建筑和设备。管理员运行 `/execute in r2a:lab run function r2a:clean_confirm`。看到 R2A_FIELD_CLEANED 后再执行 `/execute in r2a:lab run forceload remove 0 0 63 79`。改动了格内材料时，清理会拒绝；按清单复原或清空改动格后再试。返回主世界可用 `/execute in minecraft:overworld run tp @s 0 100 0`（创造模式）。备份能保留需要继续分析的现象。
6. 反馈请附 JAR 的 SHA-256、语言、模式、模组列表、展位坐标、F3 所见 ID/state、操作前后桶数量和相关日志。截图尽量包含准星和目标；多人游戏另记服务端重启后是否仍在。

## Windows 私人材质包

完整解压项目 ZIP，进入含 forge-1.20.1 的目录。准备 Python 3、JDK 17 和自行持有的原始 JAR。在 cmd 中运行：

```bat
deliverables\r2a\tools\build-private-windows.cmd --jar "D:\Mods\MoreFunQuicksandMod-1.1.1-1.7.10.jar"
```

完成后从 local-original-assets\r2a\mfqm-reborn-r2a-private.jar 取包。输入原始 JAR 只读，私有结果留在本地。首次下载 Forge/Gradle 依赖需要联网。测试夹具 r2afixture 仅供开发验证，玩家无需安装。Windows 官方启动器实测状态见测试矩阵。
