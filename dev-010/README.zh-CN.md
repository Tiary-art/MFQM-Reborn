# DEV-010 ｜浅色泥潭与首批五种流体

## 玩家能看到的变化

过去浅色 Mire 虽有湿度变化，却不能作为裂面目标。现在踩进浅色格或在附近泥潭活动，命中后同状态 9 一样只结算一次，约 20 游戏刻后变深色 Mire（ruptured=true，moisture=10）。先离开触发格会取消。一步指命中后不再经历中间阶段，仍保留概率和冷却。浅色由 ruptured=false 判断，不依赖材质包颜色。此项为用户指定的现代扩展。

过去已有桶、流动、冲毁保护、普通流沙遇岩浆反变干流沙以及草面破裂形成 Mire。五种流体此前统一等 20 刻，只有 Bog 单独减少水平传播。现在干流沙源格遇水变普通流沙，丛林流沙、Bog 和两种液态泥潭遇岩浆在接触格变泥土。普通液态泥潭还能形成 Mire，稳定型不走这条路径。反应在流体更新时检查，流动过程中接触位置可能改变。

## 安装与回退

只在临时单人世界测试。Java 17，Minecraft 1.20.1，Forge 47.2.0。备份并移出旧 MFQM，只装一个版本。公开包用本目录 mfqm-dev010-public.jar。私有版在解压后的本次源码根目录用 PowerShell 运行，需要 Python 3 和可用 Gradle 依赖。

~~~powershell
.\dev-010\build-local.cmd "C:\Users\32133\Downloads\MFQM-Original\[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar"
~~~

取 local-original-assets\dev010\mfqm-dev010-private-local.jar，仅限本地。无参数构建 public。五种流体和浅色破裂无需新开关。沿用完整实验参数，改后重启。

~~~
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev005.entry=true -Ddev005.acceleration=B -Ddev005.end=5 -Ddev005.power=2 -Ddev005.walk=0.21585 -Ddev005.drag=soft -Ddev007.maid=true -Ddev007.skins=true -Ddev007.ysm=true -Ddev007.ysmTrace=true
~~~

回退时还原旧包和备份，已转化方块不会自行还原。未更改玩家运动、饥饿、污渍、模型、全局水标签或 Sinky Liquid 排除。

## 三组布场

新建允许指令的超平坦世界，创造飞行，在空旷高空操作。以下会覆盖 x=0…10、y=218…220、z=0…12 范围内指定区域，先确认无建筑。用 F3 看方块 ID 和 level。20 TPS 下 20 刻约一秒。重复前先重建石槽，避免残液。

**一、源格反应**　封闭双格，先测水。干流沙应约 5 刻内变普通流沙。再重建第一行，把第二行改为 mfqm:bog、mfqm:jungle_quicksand、mfqm:liquid_mire 或 mfqm:stable_liquid_mire，最后一行用 minecraft:lava。约 37–45 刻看原介质位置变泥土。勿混放水和岩浆。

~~~
/fill 0 219 0 3 220 2 minecraft:stone
/setblock 1 220 1 mfqm:dry_quicksand
/setblock 2 220 1 minecraft:water
~~~

**二、普通与稳定**　四周 Mire 使随机分母为 1。约 37 刻后普通型在石底本格成 Mire，稳定型保持液态。再重建，放普通型前先执行 /setblock 1 219 5 minecraft:dirt，此时下格转成 Mire，原源格消失。长时间观察时注意周围 Mire 自身也会变化。

~~~
/fill 0 219 4 6 219 6 minecraft:stone
/fill 0 220 4 6 220 6 mfqm:mire[moisture=10,ruptured=true]
/setblock 1 220 5 mfqm:liquid_mire
/setblock 5 220 5 mfqm:stable_liquid_mire
~~~

**三、平沟和落差**　每次只用一种，替换最后一行的 ID。落差版在放源前加 /fill 2 219 10 9 219 10 minecraft:air，须先铺 /fill 0 218 9 10 218 11 minecraft:stone 作为下层底和 /fill 0 219 9 10 219 11 minecraft:stone 作为侧墙。等待 8 秒，/setblock 1 220 10 minecraft:air 撤源，再观察 14 秒。干流沙平沟可在流出一格后于 x=3 放水看流动段。

~~~
/fill 0 219 9 10 220 11 minecraft:stone
/fill 1 220 10 9 220 10 minecraft:air
/setblock 1 220 10 mfqm:dry_quicksand
~~~

## 证据与实现边界

基线 #53，e34e46e50f7de5e7e086bf9821f53ad753859c47。原版 1.1.1 JAR SHA-256 为 2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b。见 research/original-phase3/evidence/source 中下列同名 cfr.txt，配合 research/task-001/evidence 的 bytecode.txt 和 Forge 10.13.4.1614 BlockFluidClassic。

* BlockSand 336–452、BlockJungleQuicksand 348–464、BlockBog 339–455。旧 LiqFixer 默认 false（MFQM 类初始化 PC 1290），true 时更新直接返回。现代只实现默认路径。func_149749_a 是旧销毁前入口，不能当邻居回调照抄。依次西、东、北、南、下、上，命中第一处岩浆或水即停止，哪怕类型不会反应。旧循环末端无新方向时重查上方，现代只查一次。干流沙旧 meta=0 映射 isSource，遇水写普通流沙并发蠹虫脚步声，音量 0.25，音高 0.2+0.2U。丛林流沙与 Bog 不限源，遇岩浆写泥土。成功返回 2 并结束，未命中分别返回 0、0、1，继续处理。反向转化仍经 LoosePlacement.SAND。
* BlockLiquidMire 76–196、BlockStableLiquidMire 79–155 各自先查岩浆，同样受先遇水限制。四种岩浆反应均在本格灭火声，音量 0.5，音高 2.6+0.8(U−V)，8 个大烟粒子（现代使用服务端粒子分布）。明确匹配水、两种旧水材质液态泥潭及岩浆，不扩大到含水台阶或全部外部流体。
* 五者源下有同种流动格时，先把下格变源，再消耗原格。普通液态泥潭另计下方与水平四邻 Mire/Morass，截到 4，超过 2 为 inMire。源格 PC 607 以 1/(5−计数) 判定，底非空气才处理。草、土、砂、黏土、水等可转底材优先写下格 Mire:10 并移除源（PC 839），否则四侧非空气 canRes 写本格（PC 869）。现代用 MoorSurface.mire() 映射，底材保守列举，保护路径、容器及模组方块。侧面有可冲走出口、同种流体通道或下方可泄流时不封堵。稳定型没有凝成 Mire 的这段。
* 三种两级介质设置 quanta=2、浮点量 1.75。两种泥潭只在父更新临时将 8 改 3 再复原 8。旧父类向下赋 1（PC 294–315），水平达到 quanta 截止（316–336）。现代仍为八级，首三种每格减 4，后两种减 3，落柱用 FALLING，前者到实底不再横扩。实测旧 tickRate 依次 5、45、42、37、37。现代按此排计划刻，邻变通知及随机刻也排队，不在接触回调重复写。桶调用 MaterialBucket.emptyContents，经 SafeMaterialFluid.write 写源。扩散和转化检查边界、加载与事件，拒绝过期状态。双格变更先检查两次许可，监听器若自行改格则不盲删。
* 保留差异。旧前三者非源拥挤时按 1/5、1/7、1/5 抽取并在同类至少三邻且源数至少 3、2、2 时降低 metadata。普通液态泥潭非源 inMire 也有 PC 890 随机增浓及父更新后恢复。现代不从流动格凭空增殖可取桶源，只在 inMire 保留并尝试传播。旧维度联动、任意第三方材质、旧非源增浓和精确流面网格未复原。普通型四周封闭时可能自然转化，单次没变不表示稳定型。

## 对照结果

**PARTIAL**。同槽最远距离一致，首次扩散时刻和非源行为仍有差异。下表为原版 1.7.10 与现代公开、私有成品分别启动客户端，在集成服务器玩家 END 事件取样。每版各一组十槽。原版直接写源，现代调用桶 emptyContents。石底单宽，y=220，往东，x 相对起点 0…9，落差从第一邻格起降低一格。t=160 通知邻居撤源，比较 t=0…440。头两列分别给出平沟和落差沟的水平最远距离，不计源格。最后三列按原版 / 现代记录刻数。两种现代包数据相同。

|介质|平沟|落差|首扩散|平沟撤源至空|落差撤源至空|
|---|---:|---:|---:|---:|---:|
|干流沙|1|1|51 / 5|5 / 5|10 / 10|
|丛林流沙|1|1|64 / 45|45 / 45|90 / 90|
|Bog|1|1|63 / 42|42 / 42|83 / 84|
|普通液态泥潭|2|3|61 / 37|74 / 74|148 / 148|
|稳定液态泥潭|2|3|61 / 37|74 / 74|148 / 148|

[各格状态](logs/results.csv) 按 x,y:层级 记录 t=159 断面。平沟前三种旧 metadata 0→1，现代 level 0→4，后两种 0→1→2 对 0→3→6。落柱旧 1 对现代 8。旧首扩散记录包含启动调度，原因未单独隔离，不据此加固定延迟。两端各自首次出现与消退可查 logs/*-lanes.txt.gz。客户端停机额外帧不计入对照。

[直接调用矩阵](logs/matrix.csv) 每端 360 次，材料编号 0…4 同表顺序，flow 0/1 表示源/流。场景 0…5 依次为西、东、北、南、下、上，6 东南斜角，7 西水东岩浆，8 西岩浆东水，9…11 四邻 Mire 下为石、土、空气。每种三轮。0…8 的 270 对转化判断全部一致，189 命中、81 未命中，只比较是否成普通流沙或泥土。9…11 独立检查本格和下格。非源旧 metadata=1 对现代首级水平流。现代石底四边封闭，Mire 邻数 0…4 各直接更新 100 次，形成本格 Mire 分别为 21、26、34、46、100 次。非自然发生率。

**流向影响结果**。真实桶放置后第 50 刻在流动段另一侧加水或岩浆，第 100 刻检查。干流沙流动段保留 level=4，丛林流沙和 Bog 的流动段成土。两种液态泥潭若西侧为同类源格，优先命中水材质，东侧岩浆未使流动段成土。反过来西岩浆、东源格均成土。玩家测岩浆时建议先测单格源。

## 验证和失败记录

* Java 17 clean test build 成功，54 个单测。GameTest 最终 gt10g 77/77。含浅色本格、相邻和离开对照，13 家族冲毁保护、否决、桶回收、重复灌入，睡莲流动格不承托及撤底单掉，Bog 竖井沉底单源。公开包保存退出后重启，稳定液态泥潭 level=0 及邻石保留。私有导入 375 个文件逐字节匹配，两包 218 个 class 相同。与 R4 比较保留 40 类、102 个状态键的旋转。无新增私有资产、原始包或客户端夹具入成品。
* rejected-original 为早期未隔离水岩浆、撤源通知不足的废弃记录。原版分离直接调用和独立石槽运行。现代 client10r 的第 5 号投放失败，改为先清空测试空间，再测 client10v 与 client10p。gt10 初次合并后失败两项，原保护夹具复用已转化的源，改为每个目标独立放源。旧竖井预期顶部留源，改验第 300 刻底部唯一源且上方三格空。gt10f 的流入断言忽视水材质优先，补充反向对照后通过。保留失败日志。
* NOT_RUN 包括 Windows 原生 cmd、玩家手动听感与画面、远程联机、私有版重载、第三方联动、原版真人持桶流入及全部随机环境。客户端测试为隔离夹具驱动，离线账户服务警告不影响单人存档。未将现代测试计入原版动态覆盖。
* 重建从 forge-1.20.1 执行下列命令。GameTest 使用独立临时目录。客户端夹具另加 -I ../dev-010/client.gradle 构建 reobfR2aFixtureJar，只用于专用临时 TrialFour 存档，-Dtrial10=true 会清场，禁止加入日常实例。原版独立夹具第二轮使用 -DlanesOnly=true。根目录下运行 python dev-010/compare.py 和 python dev-010/lanes.py 可重算表格。数据库验证 3510 行，未映射 2321 项，零错误。

~~~sh
./gradlew -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009-r5/init.gradle clean test build
./gradlew -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009-r5/init.gradle -I ../dev-010/tests.gradle runGameTestServer -Pphase7GameTestDir=/tmp/mfqm010-test
~~~
