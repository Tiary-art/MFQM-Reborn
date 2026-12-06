# 安装与本地私有构建

在 Minecraft 1.20.1 Forge 47.2.0、Java 17 的独立实例中安装此目录的 mfqm-reborn-r2b1-mud-prototype-public.jar。普通游玩只安装一个 MFQM JAR。启用方法、命令、测试夹具用途见 [中文指南](../../docs/r2b1-mud/USER_TEST_GUIDE.zh-CN.md)。先在独立创造存档验证。

私有材质版需要下载并解压整个分支工程，安装 Java 17 和 Python 3。在 Windows 命令提示符切换到工程根目录，执行已有的 UTF-8 入口：

```bat
deliverables\r2a\tools\build-private-windows.cmd --jar "D:\游戏资料\[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar"
deliverables\r2a\tools\build-private-windows.cmd --jar "D:\游戏资料\[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar" --verify-only
```

首次构建需要 Gradle/Forge 的依赖，缓存完整时可附加 --offline。产物在 local-original-assets/r2b1-mud/mfqm-reborn-r2b1-mud-prototype-private.jar。该目录属于本地数据。脚本只读取旧 JAR。私有 JAR 与 public.jar 选择一个安装。公共交付 checksum 可用 PowerShell 的 Get-FileHash -Algorithm SHA256 检查。

从提交 4612c69 执行离线 clean/test/build 及夹具重混淆后，两份 JAR 的 SHA-256 与实机使用的文件逐字节一致。重建输出见 logs/rebuild-final-sources.log，原型源码提交及重建提交见 ARTIFACTS.json。
