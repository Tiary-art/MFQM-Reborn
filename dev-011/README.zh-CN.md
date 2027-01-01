# DEV-011｜毒气、头部防护与酸液伤害

稀泥浆遇岩浆原本就能产气。本轮让这些气体真正影响接触它的生物。即便强度 0 也可能让人饥饿、反胃或行动变慢。高浓度还能造成中毒、失明甚至凋零。戴上防毒面具或水下呼吸附魔头盔能挡住新效果，放在背包里无效，戴上也不会立刻解毒。面具现在可装备，外观暂借锁链头盔，没有普通护甲值、耐久或滤芯。

酸液从每 20 刻的通用魔法伤害改为按接触格、液位、时间和生命上限结算。浅层可能等几秒才扣半颗心，深层仍会伤到戴面具的玩家。旧版食物掉落物存在微量伤害请求，未新增建筑、装备或所有掉落物的腐蚀。

## 安装

仅限新建临时单人世界。Java 17、Minecraft 1.20.1、Forge 47.2.0。备份并移出旧 MFQM，只装本目录 mfqm-dev011-public.jar 或私有包之一。回退请恢复旧包和备份。私有包从本次提交源码根目录运行，需要 Python 3。

~~~powershell
.\dev-011\build-local.cmd "C:\Users\32133\Downloads\MFQM-Original\[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar"
~~~

输出 local-original-assets\dev011\mfqm-dev011-private-local.jar，仅限本地。无参数生成 public。毒气与酸液无需额外开关。沿用 #55 参数，重启生效。

~~~
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev005.entry=true -Ddev005.acceleration=B -Ddev005.end=5 -Ddev005.power=2 -Ddev005.walk=0.21585 -Ddev005.drag=soft -Ddev007.maid=true -Ddev007.skins=true -Ddev007.ysm=true -Ddev007.ysmTrace=true
~~~

## 三组短测

仅限一次性测试世界。开启指令，在出生点附近空旷上空布场，确认 x=0…16、y=217…224、z=0…4 为空。指令会改写该范围、游戏规则、玩家装备和效果。先创造飞行，远离岩浆，切生存再观察。可用 F3 看方块状态。时间按 20 TPS，效果有概率，没抽中不能认定失效。

**一、反应和暴露**　先执行到 slurry，约 42 刻后看左格变 mud，上方出现 gas，再单独执行后面命令移除岩浆并站到原气体格。不要提前换掉岩浆。气体扩散后强度会降低。观察物品栏新增效果，区分周围的气体与脚下的泥浆。

~~~
/gamemode creative
/gamerule naturalRegeneration false
/fill 0 218 0 16 219 4 minecraft:stone
/fill 0 220 0 4 220 4 minecraft:stone
/setblock 3 220 2 minecraft:lava
/setblock 2 220 2 mfqm:slurry
~~~

~~~
/setblock 3 220 2 minecraft:stone
/setblock 2 220 2 minecraft:stone
/item replace entity @s armor.head with minecraft:air
/effect clear @s
/tp @s 2.5 221 2.5
/gamemode survival
~~~

**二、头部防护**　独立格对照。先选以下一条头部命令，之后每轮都执行复位组。测背包时选择空头部，再用 /give @s mfqm:gas_mask。检查效果栏，不以饥饿值或镜头晃动为唯一依据。高强度会消散，可重复复位。精确的多分支抽取见日志，无需等待凋零。

~~~
/item replace entity @s armor.head with minecraft:air
/item replace entity @s armor.head with minecraft:iron_helmet
/item replace entity @s armor.head with mfqm:gas_mask
/item replace entity @s armor.head with minecraft:iron_helmet{Enchantments:[{id:"minecraft:respiration",lvl:1s}]}
~~~

~~~
/gamemode creative
/fill 5 220 0 9 223 4 minecraft:air
/tp @s 7.5 220 2.5
/effect clear @s
/effect give @s minecraft:instant_health 1 5 true
/gamemode survival
/setblock 7 221 2 mfqm:gas[strength=5]
~~~

**三、酸液**　先执行浅池，观察约 6 秒。脚底在 y=220，底层同高。随后单独执行深池，脚底在 y=219.5，上格底高于脚 1.5 格。及时切回创造。深池只观察最初两秒，确认氧气仍在，周围无岩浆和气体。

~~~
/gamemode creative
/effect clear @s
/effect give @s minecraft:instant_health 1 5 true
/fill 11 219 1 13 222 3 minecraft:glass
/fill 12 220 2 12 222 2 minecraft:air
/setblock 12 220 2 mfqm:acid
/tp @s 12.5 220 2.5
/gamemode survival
~~~

~~~
/gamemode creative
/setblock 12 219 2 minecraft:stone_slab[type=bottom]
/setblock 12 221 2 mfqm:acid
/item replace entity @s armor.head with mfqm:gas_mask
/tp @s 12.5 219.5 2.5
/gamemode survival
~~~

**清场**　先飞离平台再执行最后一行，临时世界默认自然回血为 true。

~~~
/gamemode creative
/effect clear @s
/gamerule naturalRegeneration true
/item replace entity @s armor.head with minecraft:air
/fill 0 217 0 16 224 4 minecraft:air
~~~

## 代码证据与判定

基线 6bf58b7360e185017d9fa1ad182d01d58da9da04（#55）。原版 1.1.1 SHA-256 2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b。对照 research/original-phase3/evidence/source/BlockGas.cfr.txt、BlockAcid.cfr.txt 和 research/task-001/evidence 中同类 bytecode.txt。PC 为十进制。只在服务端结算。接触使用原生方块 entityInside，按实际包围盒覆盖的格调用，气体触脚、触头均可生效。每实体每世界游戏刻每位置只处理首次，跨格仍逐格处理。此去重属现代适配，同格同刻换方块也要等下刻。未设置独立眼部液面阈值。

**气体**　旧 metadata 原值对应 strength。下表按 BlockGas.func_149670_a 顺序，每行独立要求 gameTime % 周期 == strength × 5，再抽 nextInt(5)==0，行内共用一次抽取。效果后括号为持续刻数、放大值（从 0 起算）。表中的状态是请求，实际合并由游戏决定。

|PC 取余|最低强度|周期|效果|
|---|---:|---:|---|
|284|0|80|17 饥饿(200,0)|
|370|0|200|9 反胃(200,0)|
|456|0|500|2 缓慢、4 挖掘疲劳、18 虚弱，均(200,0)|
|590|3|80|反胃(200,0)、饥饿(600,1)|
|698|3|200|19 中毒(200,0)|
|790|4|100|缓慢、挖掘疲劳、虚弱均(200,1)，饥饿(1200,2)、反胃(600,0)|
|962|4|150|中毒(200,0)|
|1054|5|150|中毒(600,0)，缓慢、挖掘疲劳、虚弱均(200,2)，饥饿(2400,3)、15 失明(100,100)、反胃(1200,0)|
|1270|5|500|20 凋零(200,0)|

特殊 ABCDim2 走 PC 111、197，强度 >3 每 200 刻失明、任意强度每 400 刻饥饿，均为相位抽取、200 刻 0 级，随后返回。焦油源的 1/50 产气仅 ABC 特定维度且 QSGas 开启。没有启用这些扩展。沿用稀泥浆熔岩反应和源格 1/75 分支，气体计划刻、扩散与消散仍为 #55 的部分移植。气体变弱会改变下个有效相位。

**防护**　旧 MFQM PC 9184–9213 注册 ItemGasMask，继承 ItemArmor，类型 0 头部，使用 armorMaterialUnprotective，构造 PC 15–16 设置最大损耗 0。现在同一 gas_mask ID 在 RestoredItems 注册为头盔。旧 CheckBreathProtect 取玩家盔甲 3 号位物品内部键，现代用 HEAD 和 Item.getDescriptionId，全键匹配 gas/oxygen/poison（忽略大小写）或 Hazmat/Nano/Quantum（区分大小写），不读显示名。第三方内部键改变可能误判，AOAFaceMaskItem 专项 ID 无依赖未启用。非玩家不检查上述防护。旧 PC 49 的 func_77501_a 用呼吸附魔 I 实测返回 1，普通头盔 0。现代用 EnchantmentHelper.getRespiration。药水水下呼吸不在这条防护路径。装备不移除已有效果。

**酸液**　BlockAcid 100–255，PC 34 为整数除法。m=旧 metadata，h=m/5 取整，Y 为实体当前坐标，y 为接触格底。玩家及非活体 k=−(y−Y+1−h)，其他活体 k=−(y−Y−0.5+h)。服务端旧玩家实测 Y 与包围盒底相同，未额外叠加眼高。沿用 #55 四级酸液，现代源 0、水平 2/4/6、下落 8 分别映射 0、1/2/3、1，非标准层级 1…7 取 max(1,level/2)，所有有效 m 的 h 为 0。反应与位移仍分离。

* 活体 k<1.45（PC 1115）且 y>Y+1 时请求 max(最大生命×0.1f,2f)，PC 1153。否则同一外门内，世界刻可被 max(8+m,1) 整除、y>Y−0.25、nextInt(2+m)==0 才请求 1，PC 1226。
* 非活体 k<1.25（PC 1384），PC 1445 起只针对 EntityItem 的 ItemFood，同一浅层条件请求 0.1，PC 1585。用现代可食用栈对应，实际扣除取决于 ItemEntity 的伤害处理。未移植额外嘶声抽取，随机序列不保证对齐。
* 原版反射 field_76377_j 为 generic，绕过护甲。现代走 damageSources().generic() 和原生 hurt，保留无敌帧。LegacyFluids.MaterialLiquid 对 acid 在此返回，不再落入旧的每 20 刻 1 点 magic。AOA Iromine 例外及移除水生动物不在普通维度实施。未改变氧气、酸液运动或原有气泡。

## 验证及复现

原版 Forge 1614，临时 R93World。按 dev-010-r1 原版复现步骤替换 legacy/LegacyWorldProbe.java，使用本目录版本。默认无 FLAGS 跑真实服务端玩家自然接触和末尾直接回调，另起全新临时目录使用 -Dcontrolled=true，再追加 -DrepeatShallow=true。仅在独立观察世界使用，受控组修改该世界随机种子。保留 DEV11 原始行，个别世界时间可能因集成服校时重复。回调直接调用验分支，不代表玩家一定能触及该格。

* 原版无头盔、铁头盔、面具、呼吸 I 铁头盔的内部名防护 / 附魔读数分别为 false/0、false/0、true/0、false/1。实际服务器玩家 Y=4.0，包围盒底=4.0。普通世界足部强度 0，经过 58 刻在世界时间 240 获得饥饿 200，320 刷新。第 410 刻改强度 5，第 411 刻已回到 0。世界时间 800 出现反胃 200。末尾世界时间 886，Y=220，直接调用 y=220、221 未扣血，y=222 两次相同请求，生命 20→18→18。field_76377_j 反射 generic、bypass=true。
* 旧受控组世界时间 240，seed 0 下强度 0 得到饥饿，其余 15 档在该时刻均未触发。对浅酸源重置种子不等于直接控制伤害骰子，前面的运动、声音和气泡会消耗随机数。保留命中和未命中的观测。
* 现代 HazardTests.gas 按 0–15 档测试同相位全中、逐分支命中、全不中及错相位，152 组。results.py 核对单支的具体效果集合、等级与时长。测试包含重命名铁盔、呼吸 I 铁盔、面具、已有凋零不被清除、猪戴面具无防护、同格去重和不同格继续处理。acid 检查源、流动和下落层级，浅层 0.25 严格边界、周期外、未中、食物与木棍、不同生命上限。自然接触不强制命中。
* 现代客户端仅用独立夹具与临时 TrialFour，生存模式、关闭自然回血。与 #55 相同的 quickPlaySingleplayer 启动，指定 -Dtrial11=true（仅测试夹具），会布场及传送，勿用于真实存档。每刻记录脚下格、上一格、脚底 Y、生命、氧气、装备、效果。t=45 移除岩浆、替换泥浆支撑，保留实际产气。t=245、445、645、845 依次复位为普通铁盔、面具、呼吸 I 铁盔及面具入包，头部放强度 5。t=1045 浅池，1165 面具深池。手动复测只需文首三组。
* Java 17 Gradle 8.1.1。在 forge-1.20.1 依次执行，可按缓存加 --offline -x downloadAssets。夹具与正式成品分开，不把测试包拷入用户实例。

~~~bash
gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009-r5/init.gradle clean test build
JAVA_TOOL_OPTIONS=-Ddev009.mireTrace=true gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009-r5/init.gradle -I ../dev-011/tests.gradle runGameTestServer -Pphase7GameTestDir=/tmp/mfqm11-test
gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009-r5/init.gradle -I ../dev-011/client.gradle reobfR2aFixtureJar
cd ..
python dev-011/results.py
python dev-011/check.py
PYTHONPATH=reconstruction/tooling python dev-011/update.py
python reconstruction/tooling/validate_database.py --repo-root . --out-dir reconstruction --verify
python reconstruction/tooling/report_coverage.py --out-dir reconstruction
~~~

### 构建与保护检查

基线分支 ora-001-original-audit。Java 17 clean test build 通过，54 个单测见 logs/unit.csv。GameTest 82/82（#55 全部 80 项和本轮两项）。受控同刻两次回调，猪上限 10 请求 2、实测 10→8，牛上限 60 请求 6、实测 60→54。通过直接气体效果调用与位置去重单独测试，未把强制命中计入自然概率。首轮成品审计脚本查开发名 nextInt 时失败，javap 确认发行名为 RandomSource.m_188503_:(I)I，修正审计脚本后两包均通过（audit11、audit11b）。两包 221 个 class 完全一致，测试夹具、第三方 JAR 均未打入。公开包无 PNG、OGG，私有包 375 份导入文件逐字节一致，40 个方块 102 个旋转状态键保留。离线身份认证告警与本地游戏分开记录。

映射新增四条方法行为边，防毒面具构造器从未映射转入部分实现。数据库 3510 行，2320 行仍未映射，无校验错误。行为案例 91→94，未提升完整语义对等计数。仅三个现有运行时文件改动。原版跨维度、第三方装备、女仆和 YSM 实机、远程联机、Windows 原生 cmd、玩家真人视听均 NOT_RUN。面具旧盔甲外观、特殊维度及其他模组命名兼容保留为后续事项。

### 玩家观察记录

- 旧版独立复测见 logs/legacy-repeat.txt.gz。世界刻 400，脚底与酸液格底同为 220，首次受控浅层调用未扣血，再用种子 0 请求后 20→19。其余同刻样本均 19，包含无敌帧影响，不能计为独立概率试验。
- 现代成品见 logs/client11v.log.gz（公开）、client11p.log.gz（私有）及 [状态变化表](logs/player.csv)。两个实例均在 t=42 观察到稀泥浆上方强度 15，t=45 移除岩浆并让玩家接触，t=52 脚部 10、头部 0，t=62 脚部 9。t=245 人工换场，不能从该次试验推算完全消散时间。
- 裸头接触后，公开包在第 36 刻（世界时间 20765）出现饥饿 II 600 刻和反胃 200 刻，私有包在第 112 刻（20845）出现挖掘疲劳 II、饥饿 III 等。普通铁头盔组分别过 96、67 刻出现效果。两组均在 200 刻观察窗内命中，手动短测可先观察约 10 秒，不保证每次命中。脚与头的格状态会因扩散而改变，不能把整段都算成仅头部接触。
- 面具、呼吸 I 铁盔各 200 刻，两包均无新效果；面具入包裸头分别过 86、82 刻中招。与受控结果合并判断防护。已中效果不会因为穿戴即清除。
- 浅酸池 t=1045…1164，公开首扣等待 7 刻，20→15，私有首扣等待 11 刻，20→16，每次 1 点。面具深池 t=1165…1205，首个后续刻两版均扣血，40 刻后公开 11、私有 12，氧气均为 260，未出现毒气效果。初始脚高 219.5，下一刻约 219.990，之后随原运动变化。上格满足深分支时请求 2 点，公开上次浅伤发生在 t=1164，复位生命没有重置伤害冷却，t=1166 实扣 1，与原生无敌帧差额结算相符。私有此前最近一次为 t=1144，首扣 2。后续多次实扣 2，不能以每次回调请求相加推算总伤害。退出过程晚于观察截止的额外采样保留但不计入。若复测希望隔离冷却，请在空气中等待至少 1 秒再进深池。
