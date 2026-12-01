# 安装 MFQM Reborn R1.1

Minecraft Java 1.20.1、Forge 47.2.0、Java 17。公开版使用 Minecraft 自带的占位材质。要查看原版 MFQM 的蜡、泥潭、稀泥浆及物品图标，请在本机用原版 1.1.1 JAR 构建私有版。

| 选择 | 安装文件 |
|---|---|
| 直接安装公开版 | [mfqm-reborn-r1_1-public.jar](mfqm-reborn-r1_1-public.jar) |
| 安装本地原贴图版 | 在工程根目录运行下方命令，产物位于 `local-original-assets/r1_1/mfqm-reborn-r1_1-private.jar` |

```powershell
.\deliverables\r1_1\tools\build-private-windows.cmd --jar "D:\我的模组\[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar"
.\deliverables\r1_1\tools\build-private-windows.cmd --jar "D:\我的模组\[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar" --verify-only
```

先备份存档，再在实例的 `mods` 中只放一份 MFQM Reborn。首次构建需要 Python 3、JDK 17 和 Gradle Wrapper 联网获取依赖。校验模式重读原 JAR、资源清单与成品；命令行显示已执行的模型检查等级。私有文件留在忽略目录。

[交付 SHA-256](SHA256SUMS) · [构建记录](ARTIFACTS.json) · [完成报告](COMPLETION_REPORT.zh-CN.md) · [本地测试指南](USER_TEST_GUIDE.zh-CN.md)
