# YSM 2.6.5 通用玩家污渍 · Windows 短测

在临时单人世界使用 Java 17、Minecraft 1.20.1、Forge 47.2.0。只留一份 MFQM，换成本目录新构建的 mfqm-dev007-pair-public.jar 或私有包。装 YSM 2.6.5 Forge，不混装 3.0。先关闭光影。不开放局域网。

沿用物理参数，下面各项只保留一份并重启。

```
-Ddev004.coat=true -Ddev007.ysm=true -Ddev007.ysmTrace=true -Ddev007.maid=true -Ddev007.skins=true
```

**本次只需一次短测**。选 YSM 内置 Alex，关菜单，F5 第三人称走进两格深的普通流沙池中央，停 5 秒再出来，等 3 秒后退出。无需安装女仆或切换其他模型。只回传本次实例的 logs/mfqm-pair.log。每次开启诊断启动时都会覆盖该文件，重开游戏前先保存。

若文件不存在，查 logs/latest.log 中 [MFQM-PAIR] build=pair46 的一行。确认 trace、coat、ysm、installed、supported 各开关。没有这行时，先核对实际实例与 JAR 版本。旧 #44 的标准输出可能仅在启动器控制台可见。若看到 profile=player_skin，说明已读取 YSM 指定的玩家皮肤。详见 [本次修正](SKIN.md) 和 [诊断说明](TRACE.md)。

外置模型默认查找实例的 config/yes_steve_model/custom。若安装在其他目录，可添加 JVM 参数 -Ddev007.modelRoot=D:\Models 指向包含各模型文件夹或 ZIP 的父目录。只使用可信模型，勿指向整个磁盘。模型键与相对路径需一致，新增或改包后重启。未支持加密包、在线专用包和没有 ysm.json 的旧格式。详见 [通用加载规则](GENERAL.md)。

如需同时回归原有女仆路径，另装车万女仆 1.5.3，沿用 -Ddev007.maid=true -Ddev007.skins=true。此次不适配 YSM 女仆。回退时移走本包，换回原 MFQM 并恢复旧参数。仅停用新适配可改 -Ddev007.ysm=false 后重启。

完整工程根目录 CMD，安装 Java 17，私有构建另需 Python 3 和本地 MFQM 原始 JAR。脚本不需要也不提取 YSM 包。输出 local-original-assets\dev007pair 下的 mfqm-dev007-pair-public.jar 或 mfqm-dev007-pair-private-local.jar，私有包勿上传。

```bat
dev-007-pair\build-local.cmd
dev-007-pair\build-local.cmd "D:\Mods\MoreFunQuicksandMod-1.1.1-1.7.10.jar"
```
