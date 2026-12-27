# DEV-009 表面短测

只用新建的本地临时单人世界，Java 17、Minecraft 1.20.1、Forge 47.2.0。先备份实例，移走旧版 MFQM，在 mods 里只放一份本目录的 `mfqm-dev009-public.jar` 或下述私有 JAR。睡莲和泥浆修复直接生效。无需安装 YSM 或女仆。

在完整工程根目录打开 Windows CMD，安装 Python 3 和 JDK 17。私有构建只传一个本地原始 JAR 路径，示例路径请替换。

```bat
.\dev-009\build-local.cmd "D:\MFQM\MoreFunQuicksandMod-1.1.1-1.7.10.jar"
```

取 `local-original-assets\dev009\mfqm-dev009-private-local.jar`，只供本地使用。省略参数可构建公共包。Gradle 内部文件名沿用 experiment007pair，勿再将其复制到 mods。建议沿用以下 JVM 参数，改后重启。

```
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev005.entry=true -Ddev005.acceleration=B -Ddev005.end=5 -Ddev005.power=2 -Ddev005.walk=0.21585 -Ddev005.drag=soft -Ddev007.maid=true -Ddev007.skins=true -Ddev007.ysm=true -Ddev007.ysmTrace=true
```
可选原版草面实验在上面一行末尾加空格和 `-Ddev009.originalSurface=true`，重启。默认沿用 P6。切换时用不同的全新测试池，旧排队任务仍会完成。旧档必须先退出并备份整个存档和旧包，回退请还原备份，不能指望反向转换。

## 只需三组

临时创造超平坦，允许作弊，站在空旷平地不移动，先检查前方 X 正向 2–22 格、Z 正向 0–8 格没有建筑和实体。以下命令会覆盖这片区域。切生存前先确保有退路，准备 /gamemode creative。

1. 睡莲。在石槽里分别放 Bog 和酸液源，手持原版睡莲点源，切第三人称观察高度、站立和撤底单次掉落。另把一侧围边去掉试流动段，应拒放。冰保留原版存活规则，直接右键冰还受原版命中路径限制。

```
/fill ~2 ~ ~ ~6 ~1 ~2 stone
/setblock ~3 ~1 ~1 mfqm:bog
/setblock ~5 ~1 ~1 mfqm:acid
/give @s minecraft:lily_pad 8
```

2. 泥浆。硬底和四周封闭，四格依次可陷入约 0.30、0.50、0.75、1 格（最后由石底托住）。停稳后看 F3 脚底，别用 HUD 百分比代替格数。退出后从原站位执行最后一行，最深一格应被侧水修正为浅档，F3 depth 仍为 3。

```
/fill ~8 ~ ~ ~16 ~1 ~3 stone
/setblock ~9 ~1 ~1 mfqm:mud[depth=0]
/setblock ~11 ~1 ~1 mfqm:mud[depth=1]
/setblock ~13 ~1 ~1 mfqm:mud[depth=2]
/setblock ~15 ~1 ~1 mfqm:mud[depth=3]
/setblock ~15 ~1 ~2 water
```

3. 草面。先在默认模式踩入中心观察约两秒的结果，可能不变、经 9 破裂或直达泥潭。再开对照模式重建，坠入 7 时检查即时破裂及一圈邻格。用 F3 看 variant 和 ruptured。单次不变化不能判断概率。

```
/fill ~17 ~ ~3 ~21 ~1 ~7 stone
/fill ~18 ~1 ~4 ~20 ~1 ~6 mfqm:morass[variant=7]
```
