# DEV-007-R2 · Windows 快测

Java 17，Minecraft 1.20.1，Forge 47.2.0。备份实例，移走旧 MFQM，只装一个 `mfqm-dev007-r2-public.jar`。新建临时单人世界，不开放局域网。参数加在启动器的 JVM 参数栏，重启生效。

## 第一轮 · YSM 2.6.5 玩家，仅诊断

另装 `ysm-2.6.5-forge+mc1.20.1-release.jar`，先不装女仆、光影或渲染优化模组。

```
-Ddev004.coat=true -Ddev007.ysm=true -Ddev007.ysmTrace=true -Ddev007.maid=false
```

在控制设置中查「打开玩家模型界面」，使用绑定键选择可辨认的内置模型并应用。关菜单，F5 切第三人称，空手、卸下装备。**走入普通流沙，离开走几步，入水，退出世界。** 每处约停 3 秒，不用 F8、不用截图、不用切换模型。没有 YSM 污渍是本版预期。

只需发回实例下 **logs/mfqm-ysm-r2.log**，可改成 .txt。每次启动诊断会把前一份备份为 mfqm-ysm-r2.previous.log。若只有 UNKNOWN 或 VANILLA 再考虑追加一次切模定位。若崩溃，查 latest.log 第一处相关 ERROR 和 Caused by，遮盖用户名、路径和令牌。

## 可选第二轮 · 女仆功能实验

单独用车万女仆 1.5.3，移走 YSM。替换上一组参数。

```
-Ddev004.coat=true -Ddev007.maid=true -Ddev007.skins=true
```

用普通模型的灵梦、灵梦第二皮肤或魔理沙。让一只接触流沙，另一只同皮肤留在干地。看离开转身是否贴合、清水能否洗掉，再试带污渍换肤。Gecko 和 YSM 女仆不在范围内。

## 回退和私有构建

删掉 dev007.skins 参数可退回只对默认灵梦生效。关闭玩家探针删除两个 dev007.ysm 开头的参数。完整回退请移除 R2，恢复原包及备份。不要叠装。

从完整工程根目录运行以下命令之一。私有构建另需 Python 3、本地原始 MFQM 1.1.1。结果在 local-original-assets\dev007r2，私有包为 mfqm-dev007-r2-private-local.jar，仅供本地使用。

```bat
dev-007-r2\build-local.cmd
dev-007-r2\build-local.cmd "D:\Mods\MFQM-1.1.1.jar"
```
