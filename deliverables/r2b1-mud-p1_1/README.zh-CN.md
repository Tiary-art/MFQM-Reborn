# 安装 P1.1

Minecraft Java 1.20.1、Forge 47.2.0、Java 17。把本目录 **mfqm-reborn-r2b1-mud-p1_1-public.jar** 放进实例 mods，移出旧版本 MFQM 主 JAR。公开包使用原版占位纹理。测试夹具 mfqm-p11-test-only.jar 仅用于隔离验收世界；普通游玩只需主 JAR。污渍沿用已有世界的 coatingMode 和 coatingIncludeUnconfirmed 配置。

### Windows 本地生成私有材质版

用文件资源管理器解压完整项目 ZIP。在含 forge-1.20.1、deliverables 的项目根目录打开 PowerShell。第一行打开文件选择器，选你本地的原始 1.7.10 模组 JAR；点取消会停止。

```powershell
Add-Type -AssemblyName System.Windows.Forms; $pick = New-Object System.Windows.Forms.OpenFileDialog; $pick.Filter = "Minecraft mod (*.jar)|*.jar"; if ($pick.ShowDialog() -ne "OK") { throw "未选择原始 JAR" }; $originJar = $pick.FileName
py -3 -X utf8 .\deliverables\r2a\tools\build_private.py --jar "$originJar"
py -3 -X utf8 .\deliverables\r2a\tools\build_private.py --jar "$originJar" --verify-only
```

也可以把引号内内容换成你自己的路径，直接从命令提示符执行：

```bat
py -3 -X utf8 .\deliverables\r2a\tools\build_private.py --jar "你的原始JAR完整路径"
```

输出文件是 **local-original-assets/r2b1-mud-p1_1/mfqm-reborn-r2b1-mud-p1_1-private.jar**。用它替换公开 JAR。阶段名由 gradle.properties 的 mod_version 自动推导；环境已有完整 Gradle 缓存时可加 --offline。Windows 快捷脚本在 deliverables/r2a/tools/build-private-windows.cmd，使用相同参数。私有 JAR 和旧资源只保存在本地。

公开包可用 Get-FileHash 查看 SHA256，与本目录 SHA256SUMS 核对。Linux 私有构建实测与 Windows 状态列在完成报告。[报告](../../docs/r2b1-mud-p1_1/COMPLETION_REPORT.zh-CN.md) · [用户验收步骤](../../docs/r2b1-mud-p1_1/USER_TEST_GUIDE.zh-CN.md) · [IDEA 入门](../../docs/learning/IDEA_START_HERE.zh-CN.md)
