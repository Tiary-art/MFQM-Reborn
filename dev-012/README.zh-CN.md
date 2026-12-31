# DEV-012｜草面手种与采集、受热实验

以前 #56 从岸上拿花草点草面，命中了顶面也无法放置。现在朝上支持普通花草和双格花草，破裂 9 也能托住，失去支撑按植物自身规则掉落。满巢普通采集另留下液态蜂蜜。蜡木保留原掉落。蜡块有软硬状态，巧克力和固态蜂蜜会受热。

先在新建临时单人世界做下面三组短测。未实现原模组蜜蜂、BoP 替代掉落、旧蜡全部运动特效及跨维度联动。特殊蜂蜜没有新增自然入口。不会启动世界生成、配方或 AI 开发。

## 安装

Java 17、Minecraft 1.20.1、Forge 47.2.0。先移走其他 MFQM。只装 mfqm-dev012-public.jar 或以下本地私有包之一，无新增必装依赖。Windows 解压对应提交，在仓库根目录执行，需 Python 3 和 Java 17。

~~~powershell
.\dev-012\build-local.cmd "C:\Users\32133\Downloads\MFQM-Original\[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar"
~~~

输出 local-original-assets\dev012\mfqm-dev012-private-local.jar，仅限本地。无参数生成 public。本次交互无需额外开关。沿用 #56 参数，重启生效。

~~~
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev005.entry=true -Ddev005.acceleration=B -Ddev005.end=5 -Ddev005.power=2 -Ddev005.walk=0.21585 -Ddev005.drag=soft -Ddev007.maid=true -Ddev007.skins=true -Ddev007.ysm=true -Ddev007.ysmTrace=true
~~~

参数整行放进启动器 JVM 参数，勿粘入游戏聊天框。老存档缺少的 variant 预期读默认 0，迁移未验。旧包不识别新增状态。回退用旧包和原存档备份。

## 短测一　岸上种植

仅限开启作弊的新超平坦测试世界，在空旷平地站稳，先保持位置不动。以下命令覆盖脚旁区域，保留脚下岸。

~~~text
/gamemode creative
/fill ~-2 ~-2 ~1 ~3 ~-2 ~3 minecraft:stone
/fill ~-2 ~ ~1 ~3 ~2 ~3 minecraft:air
/fill ~-2 ~-1 ~1 ~3 ~-1 ~3 mfqm:morass[variant=0]
/setblock ~1 ~-1 ~1 mfqm:morass[variant=9]
/give @s minecraft:dandelion 3
/give @s minecraft:poppy 3
/give @s minecraft:grass 3
/give @s minecraft:fern 3
/give @s minecraft:sunflower 3
/give @s minecraft:tall_grass 3
/gamemode survival
~~~

站在石岸上，分别瞄不同格顶面点击，成功只减一件。向日葵和高草留足两格，堵住第二格应失败。走开再重进。若 9 被环境更新，先看 F3 属性。进入草面活动，保持施压等到实际破裂，花应随支撑消失。原有随机判定仍在，抽中裂纹约 20 刻，继续施压才可能终破，离开可取消。可另用 /setblock 将花下改为 mfqm:mire，单测掉落。

## 短测二　满巢和两组蜡木

在石槽里摆两行相同样本。第一行空手，第二行用精准斧，均在生存模式挖。

~~~text
/give @s mfqm:honeycomb_filled 2
/give @s mfqm:wax_wood 2
/give @s mfqm:wax_wood_4 2
/give @s minecraft:diamond_axe{Enchantments:[{id:"minecraft:silk_touch",lvl:1s}]}
~~~

满巢普通采集看原位置是否留蜜和空侧能否流出，物品可能为零。精准应掉普通蜂巢且无蜜。两组蜡木普通均另掉丛林原木一根，蜡分别 2–5 和 1–2，精准只回对应组。可朝四个方向分别放置。

## 短测三　隔离石槽

创造模式建互不连通、有石底的两格槽，分别放 mfqm:chocolate 和岩浆、mfqm:solid_honey 和岩浆、mfqm:honey 和水。约 10 刻后看固块，继续等液态更新。巧克力可能很快变泥土。冷却另建石槽，先放冰再放液态巧克力源，单侧冰每次符合条件的更新概率 1/10，可撤换冰引发更新。也可在源的西、东、北三侧都放冰，冻结权重达 15。不要把一次未触发当作失败。另用蜡块侧邻岩浆，观察 F3 的 variant，每次受热更新增加 2，最高 15。20 刻约一秒，受卡顿影响。

原版证据及差异见 EVIDENCE.md，手种定位见 PLANTS.md。实测与未执行项见 RESULTS.md。
