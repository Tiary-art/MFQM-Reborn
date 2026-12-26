# DEV-008 放置短测

只用新建的本地临时单人世界，Java 17、Minecraft 1.20.1、Forge 47.2.0。先备份实例，移走旧版 MFQM，在 mods 里只放一份本目录的 `mfqm-dev008-public.jar` 或下述私有 JAR。放置修复直接生效。无需安装 YSM 或女仆。

在完整工程根目录打开 Windows CMD，安装 Python 3 和 JDK 17。私有构建只传一个本地原始 JAR 路径，示例路径请替换。

```bat
.\dev-008\build-local.cmd "D:\MFQM\MoreFunQuicksandMod-1.1.1-1.7.10.jar"
```

取 `local-original-assets\dev008\mfqm-dev008-private-local.jar`，只供本地使用。省略参数可构建公共包。Gradle 内部文件名沿用 experiment007pair，勿再将其复制到 mods。建议沿用以下 JVM 参数，改后重启。

```
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev005.entry=true -Ddev005.acceleration=B -Ddev005.end=5 -Ddev005.power=2 -Ddev005.walk=0.21585 -Ddev005.drag=soft -Ddev007.maid=true -Ddev007.skins=true -Ddev007.ysm=true -Ddev007.ysmTrace=true
```

## 四组操作

开作弊的创造超平坦，平地用石头做底和围边。各池至少相隔四格，勿在已有建筑里倒桶。需要检查消耗时用 /gamemode survival，准备好 /gamemode creative 返回。勿在介质内切生存。

1. **睡莲**。分别在单格池中放水、Bog、稳定液态泥潭、普通液态泥潭。手持自定义睡莲对准源中央右键，前三种能放，最后一种和冰不能放。另做长槽只在一端倒入，瞄准流动段，不能在该段生根。避免射线穿过流动段命中远处的源。抽走底液后睡莲消失。
2. **卷须和沼泽草**。卷须放肉壁或吞噬血肉上，泥土、草方块及普通流沙上应拒绝。沼泽草能放石头、草方块，拒绝湿泥炭及 mire。破坏支撑物，观察上方消失。另试剪刀剪取卷须、沼泽草和枯叶，普通破坏卷须和枯叶不返本体。
3. **台阶与原木**。用 F3 查看六种植物墙台阶的 type，0 为上半，其余为下半，再点空半边不能变 double。蜡丛林原木两组各转四向放置，variant 分别落在 0–3、4–7。用精准采集取回，再转向放置，检查仍属原组。
4. **地毯与桶**。在有底平台放两色沉陷地毯，撤掉一格支撑，下方留一格空气和硬底，等待更新，检查下移保色。生存模式普通拆除核对颜色。另在池中倒 Bog，空桶回收源。黏土桶、沙桶放固体后返空桶，巧克力粉桶不倾倒。检查箱内物品仍在。

回退时退出游戏，移走 DEV-008，恢复原 JAR、启动参数和备份。不要用旧包覆盖保存含新草状态的测试世界。若有差异，只需提供该组操作、F3 指向状态和截图。
