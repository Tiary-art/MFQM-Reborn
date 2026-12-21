# R2.1 · Windows 短测

这是诊断包。不会在 YSM 模型上添加污渍，不需要 F8 或切换模型。

1. 备份实例，移走旧 MFQM。用 Java 17、Minecraft 1.20.1、Forge 47.2.0，只放 `mfqm-dev007-r21-public.jar` 和 `ysm-2.6.5-forge+mc1.20.1-release.jar`。先不装女仆、光影或其他渲染扩展。
2. 这轮只用下面这行 JVM 参数，删掉同名重复项，重启游戏。

```
-Ddev004.coat=true -Ddev007.ysm=true -Ddev007.ysmTrace=true -Ddev007.maid=false
```

3. 临时单人世界，不向局域网开放。选好可辨认的 YSM 内置玩家模型，关菜单，空手、无装备。F5 切第三人称，保持界面可见，站立和走动约 15 秒。
4. 看左上角 R2.1。如果窗口始终为 0，直接退出。如果有窗口，再走入普通流沙并离开。退出世界即可。

只发本次实例下最新的 **logs/mfqm-ysm-r21-时间戳.log**，可把后缀改成 txt。若日志写入失败，只需 HUD 截图和 latest.log 中包含 DEV-007-R2.1 的相关行，遮盖路径与账户。不要发整个游戏目录。

「已记录写入」表示探针看到了方法调用，无法据此确认模型可用。窗口数、YSM 返回数和原版返回数分别显示。若出现「日志失败」，仍可从游戏中看到心跳。界面被隐藏时按 F1 恢复。

## 回退

关闭游戏，移除 R2.1，放回原包并恢复原启动参数。特别注意，本轮参数会关闭女仆污渍，日常使用需恢复之前有效的 `-Ddev007.maid=true -Ddev007.skins=true`。仅关闭诊断可以移除 dev007.ysmTrace 与 dev007.ysm。不要叠装。

## 可选本地构建

从完整工程根目录用 CMD 运行以下之一。私有构建需本地原始 MFQM 1.1.1 和 Python 3。输出在 local-original-assets\dev007r21，私有包为 mfqm-dev007-r21-private-local.jar。此次短测用公开包即可。

```bat
dev-007-r21\build-local.cmd
dev-007-r21\build-local.cmd "D:\Mods\MFQM-1.1.1.jar"
```
