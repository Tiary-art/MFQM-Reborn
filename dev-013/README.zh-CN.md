# DEV-013｜蜂巢、沼泽草与墙体短测

生存采普通蜂巢有一半机会出现一只原版蜜蜂。沼泽草保留普通草顶部十一行，底部落地。植物墙和肉壁 6–9 在指定方向有一个看不见的作用格，会拖住活物。肉壁腺体（10）的稀泥浆需要下界结构。墙口动态模型、旧版全套吸附、卷须四张独立贴图仍未完成。不能靠墙面贴图判断方向。


## 安装

Java 17、Minecraft 1.20.1、Forge 47.2.0。先移走其他 MFQM。只装 mfqm-dev013-public.jar 或以下本地私有包之一，无新增必装依赖。Windows 解压对应提交，在仓库根目录执行，需 Python 3 和 Java 17。

~~~powershell
.\dev-013\build-local.cmd "$env:USERPROFILE\Downloads\MFQM-Original\[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar"
~~~

输出 local-original-assets\dev013\mfqm-dev013-private-local.jar，仅限本地。无参数生成 public。本次交互无需额外开关。沿用 #57 参数，重启生效。

~~~
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev005.entry=true -Ddev005.acceleration=B -Ddev005.end=5 -Ddev005.power=2 -Ddev005.walk=0.21585 -Ddev005.drag=soft -Ddev007.maid=true -Ddev007.skins=true -Ddev007.ysm=true -Ddev007.ysmTrace=true
~~~


## 先准备

只用临时单人世界，开作弊，关闭其他会自动改方块的模组。下列绝对坐标在主世界超平坦上空，先确认范围空闲，创造飞行，不要带宠物。只在指定测试区运行清场指令。

~~~mcfunction
/gamemode creative
/fill 0 99 0 16 99 16 minecraft:stone
/tp @s 8 100 8
~~~

## 蜜蜂和草

- 用 /give @s mfqm:honeycomb 32 取得普通巢，另取 mfqm:honeycomb_empty 空巢和 mfqm:honeycomb_filled 满巢。放在平台上，切生存，用普通斧和精准采集斧各采一排。F3 看蜜蜂或用下方命令确认附近有原版蜜蜂。单次零只是正常结果。空、满巢都不应出蜂，普通斧采满巢仍留液态蜂蜜。对照前移开上一批蜜蜂。
- 从岸上瞄准三块相邻的完整 Morass 顶面，分别手种虞美人、沼泽草和普通草。前后、侧面比较草尖与贴地情况，再检查背包、手持、丢出和重进世界。普通草和花应保持原高，草面破裂后植物不能悬空。六个 stage 共享原有模型入口，不能从贴图判断成熟，F3 查看 stage。可用下方命令对照成熟态。

~~~mcfunction
/execute if entity @e[type=minecraft:bee,distance=..12]
/fill 2 100 2 5 100 2 mfqm:morass
/setblock 5 101 2 mfqm:moor_grass[stage=5]
~~~

## 作用格

|旧值及 variant|植物墙物品|作用格|肉壁物品|作用格|
|---|---|---|---|---|
|6|mfqm:blossom_6|北 −Z|mfqm:meat_wall_6|北 −Z|
|7|mfqm:blossom_7|东 +X|mfqm:meat_wall_7|南 +Z|
|8|mfqm:blossom_8|南 +Z|mfqm:meat_wall_8|西 −X|
|9|mfqm:blossom_9|西 −X|mfqm:meat_wall_9|东 +X|

物品名为植物墙6–9、肉壁6–9。放置方向由编号决定。可先手放，再用下面的 7 号布场复核。隐藏格不能直接瞄准。进出该格或放猪观察向中心偏移，退出重进后再查。普通墙、石头封堵、肉壁朝酸液均不应产生作用格。最后拆墙，原目标应为空气，共用宿主则保留。将目标替换成石头再拆墙，石头不能消失。

~~~mcfunction
/setblock 4 100 8 mfqm:blossom[variant=7]
/setblock 12 100 8 mfqm:meat_wall[variant=7]
/execute if block 5 100 8 mfqm:temp_vore
/execute if block 12 100 9 mfqm:temp_meat
/setblock 4 100 8 air
/execute if block 5 100 8 air
~~~

## 吞噬血肉与肉壁腺体

吞噬血肉放在石面，保持上方空气，上方同层水平曼哈顿距离两格内不要留其他卷须。更新有 1/5 进入下移分支，下面可替换时下移一格。另一分支仅游戏时间为 4 的倍数时再抽 1/1000。等待时间不固定，短时没长不判失败。另可强制放置卷须，检查下方撤掉后是否脱落。

~~~mcfunction
/setblock 8 100 13 mfqm:swallowing_flesh
/setblock 8 101 13 mfqm:tendrils[variant=3]
/setblock 8 100 13 air
/fill 0 99 0 16 106 16 air
~~~

清场前飞离平台。下界只在临时世界确认下列范围无建筑后执行。先建封闭容器，观察用命令。腺体上方四层是十字，第五层只需中心。普通肉壁作对照时先把 10 换成 0（基础物品“血肉”）。腺体每次更新抽 1/25，计划更新间隔 100 tick，另有随机刻。缺一臂或主世界不应产浆，产浆不保证有掉落。测试结束删除临时世界。

~~~mcfunction
/execute in minecraft:the_nether run fill 0 90 0 6 99 6 minecraft:glass hollow
/execute in minecraft:the_nether run fill 2 93 3 4 96 3 mfqm:meat_wall
/execute in minecraft:the_nether run fill 3 93 2 3 96 4 mfqm:meat_wall
/execute in minecraft:the_nether run setblock 3 97 3 mfqm:meat_wall
/execute in minecraft:the_nether run setblock 3 92 3 mfqm:meat_wall[variant=10]
/execute in minecraft:the_nether if block 3 91 3 mfqm:slurry
/execute in minecraft:the_nether run fill 0 90 0 6 99 6 air
~~~

人在下界附近保持区块加载，远程命令不会强制加载。避免站在清理范围内。
