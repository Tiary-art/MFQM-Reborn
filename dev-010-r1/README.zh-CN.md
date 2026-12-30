# DEV-010-R1 ｜其余八种流体

**只在新建临时世界使用。下陷液会改变地面和地下方块。** 液态蜂蜜碰水能变成本模组的固态蜂蜜。液态巧克力源格碰水会抽取凝固概率，碰岩浆则巧克力这一格变土。焦油、黏浆、下陷黏液让接触到的岩浆变黑曜石或石头，稀泥浆遇岩浆会变成 0 档泥浆。酸液沿石槽流得更远，没有新增腐蚀反应。

#54 已有桶、受保护方块检查、冲毁与睡莲规则。本次新增上述反应、有限的下陷液底材融合和稀泥浆气体生命周期，校准传播与调度。仍为部分复原。下陷液会尝试改变下方本列及四邻，别在建筑旁试。

## 安装与回退

只在临时单人世界测试。Java 17，Minecraft 1.20.1，Forge 47.2.0。备份并移出旧 MFQM，只装一个版本。公开包用本目录 mfqm-dev010r1-public.jar。私有版在解压后的本次源码根目录用 PowerShell 运行，需要 Python 3 和可用 Gradle 依赖。

~~~powershell
.\dev-010-r1\build-local.cmd "C:\Users\32133\Downloads\MFQM-Original\[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar"
~~~

取 local-original-assets\dev010r1\mfqm-dev010r1-private-local.jar，仅限本地。无参数构建 public。本轮流体无需新开关。沿用完整实验参数，改后重启。

~~~
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev005.entry=true -Ddev005.acceleration=B -Ddev005.end=5 -Ddev005.power=2 -Ddev005.walk=0.21585 -Ddev005.drag=soft -Ddev007.maid=true -Ddev007.skins=true -Ddev007.ysm=true -Ddev007.ysmTrace=true
~~~

回退时还原旧包和备份，已转化方块不会自行还原。未更改玩家运动、饥饿、污渍、模型、全局水标签或 Sinky Liquid 排除。

## 三组短测

创造飞行，开启指令，确认 x=0…9、y=215…223、z=0…12 为空。以下位置用绝对坐标，石槽测试先放接触物再放流体，分开测试水与岩浆。用 F3 看 ID 和 level。按 20 TPS 估算时间，卡顿和计划刻会改变等待时间。

**一、凝固**　约 2.25 秒后左格应为 mfqm:solid_honey。重跑时将最后一行换成 /setblock 1 220 1 mfqm:liquid_chocolate。只有一侧水时每次有效更新成功率为 1/14，等一分钟仍可能没变。想稳定检查凝固可把石槽第一行的 stone 换成 ice，仍在右侧放水。把水换成 lava、槽壁换回 stone 可测巧克力变泥土。

~~~
/fill 0 219 0 3 220 2 minecraft:stone
/setblock 2 220 1 minecraft:water
/setblock 1 220 1 mfqm:honey
~~~

**二、岩浆两档**　焦油约 2.5 秒，mucus 和 sinking_slime 约 3.75 秒，观察右侧。重建后换成 slurry 则看左侧约 2.1 秒变 mud[depth=0]，上面留空可观察气体。右侧命令中的 level=0 是岩浆源。流动岩浆会自行消退，建议在放源之后用 /setblock 2 220 5 minecraft:lava[level=3] 替换，紧接着执行最后一行。若到判定刻岩浆已经消失，该次无效。要稳定地区分源与流动请以受控记录为准。

~~~
/fill 0 219 4 3 220 6 minecraft:stone
/setblock 2 220 5 minecraft:lava[level=0]
/setblock 1 220 5 mfqm:tar
~~~

**三、下陷液**　两池仅右池的泥土西侧留空。约 12 刻后，两源均消失。左侧 y=219 和 218 形成 Mire，右侧中心仍是土和石。先观察两格中心，再挖开侧面。防护壳限制产物外流。用 /fill 0 215 8 9 223 12 minecraft:air 可清空本组区域。

~~~
/fill 0 215 8 9 220 12 minecraft:bedrock
/fill 1 217 9 3 219 11 minecraft:stone
/fill 6 217 9 8 219 11 minecraft:stone
/setblock 2 219 10 minecraft:dirt
/setblock 7 219 10 minecraft:dirt
/setblock 6 219 10 minecraft:air
/setblock 2 220 10 mfqm:sinky_liquid
/setblock 7 220 10 mfqm:sinky_liquid
~~~

## 证据与范围

基线为 #54 合并提交 bde240777d32706a65b3458db6fc782202ddc53c。证据见 research/original-phase3/evidence/source 下对应 cfr.txt、research/task-001/evidence 同名 bytecode.txt 和 Forge 1.7.10 1614 的 BlockFluidClassic。客户端对照由隔离夹具驱动。按旧 LiqFixer=false 默认路径执行，旧开关为 true 时相关方法提前退出。现代只移植默认路径。放桶经 MaterialBucket.emptyContents → SafeMaterialFluid.write。邻居变化安排流体计划刻，随机刻也排队，服务端在输运之前判定转化，反应成功停止父更新。旧 func_149749_a 销毁前检查未挂到每次邻变。未更改全局水标签。

|材料|旧入口与判定|移植边界|
|---|---|---|
|honey|BlockHoney 356–469，水先命中就写 SolidHoney:0，返回 2，否则 0|源和流动均适用，保留蠹虫脚步声|
|liquid_chocolate|BlockLiquidChocolate 307–399，岩浆优先，返回 2。水每次加 1，冰或雪层加 5，未凝固返回 1 或无分值时 0|旧 PC 199、215、234、240、390。只对源且分值为正抽一次 nextInt(max(15−freeze,1))。上方重复计数，压实冰、雪块、黏土不计。材料 ID 由原版运行时反射确认|
|slurry|BlockSlurry 474–601，岩浆命中先写 Mud:0，QSGas 且上方空气或已有气体写 Gas:15，返回 2。未反应另有源格每更新 1/75|旧 MFQM PC 1294–1305 默认开启。未移植肉块 10 降级。气体无伤害|
|tar、mucus、sinking_slime|BlockTar 443–561、BlockMucus 381–492、BlockSlime 360–472。取岩浆格 metadata，0 黑曜石、非零石头，写邻格后立即返回|保留原流体，声音及烟雾在岩浆侧。焦油另有 ABC 第二维度源格 1/50 产气门，未在主世界添加|
|acid|BlockAcid 72–86、263–274，源下移、拒绝液体置换、走父类|无腐蚀、中和新配方，沿用现代保护|
|sinky_liquid|BlockSinkyLiquid 72–571，岩浆先移除自身；同类下格 meta 较大则下移|下述有限底材，保留运动排除|

六方向依次西、东、北、南、下、上，第七轮沿用上方。除巧克力累计外，先遇水或岩浆即停止扫描。新增反应识别原版水、两种水材质液态泥潭和酸液。保留 #54 原有五种流体的接触表。两级流体旧非源密集增浓没有移植，避免产生额外可回收源。Minecraft 现代 level 为梯度映射，未追求液面网格逐像素一致。

### 下陷液的写入边界

旧更新先检查熔岩与同种下层，随后 PC 419、433、447、461、475 对本层中心与四邻调用 Fusion(true,true)（实际顺序西、东、北、南）。check 并不保证纯查询，disolve 可删除植物等。PC 489、554、619、684、749 对下层同五列调用 Fusion(false,false)。IsNear 检查该高度水平四邻，IsReplaceable 区分可替换空间，SetBlockThere 保护方块实体和基岩。再下一层若有空腔条件可写 Mud:3，否则可用 Fusion(true,false) 查询下层资格并写同种产物。末尾 metadata 加一，到 7 移除，否则调用父更新（PC 845）。

现代 product 仅查询，fuseBed 只处理下表白名单。以源为 y，y−1 要求水平四邻为完整碰撞、可陷入块或流体。检查 y−3 是否空气决定 y−2 的候选，受保护的 y−2 不覆盖。侧列上方必须空，写入前检查区块、实体、事件和旧状态。未模拟整片植物溶解。已知底材在一次判定后消耗本格，即使未封闭也消耗。未知底材保留现代输运，可能比旧版存留更久。现代 falling 的 level=8 不能作为稀薄度，非源下移还要求下格实际量较少。

|y−1 底材|候选产物|依据|
|---|---|---|
|泥土，四侧封闭，下面两层石头|y−1 与 y−2 均 Mire:0|两版对照样本 12|
|同上，泥土西侧挖空|土石不变|样本 13|
|沙子，四侧封闭|两层 Quicksand，现代底层可带 filled|样本 14|
|基岩|现代不融合，不穿透修改其下方石头|样本 15，旧版基岩下石头仍可能转焦油，主动收紧|
|砂土、草方块、红沙、砂岩、灵魂沙|soft_quicksand、moor、quicksand、dry_quicksand、corrupted_sand|旧分支映射，未逐种自然复测|
|石头、圆石、黑曜石|tar|限定岩石子集|
|雪块、陶瓦、固态蜂蜜、巧克力、泥浆|soft_snow、brown_clay、honey、liquid_chocolate、mud[depth=3]|旧分支映射，未逐种自然复测|

旧 BlockGas 152–184。现代每 10 刻调度，强度 n 大于零时按 1/max(48−5n,1) 尝试在打乱的相邻空气格扩散，每产生一格零强度气体消耗一点。封闭高强度格额外衰减以防卡住，零强度每次 1/500 移除。保留衰减抽取，方向及阻塞处理为现代适配。未跑自然消散尾部统计，不承诺固定消失时间。

### 验证口径与复现

旧版 Java 8 + Forge 1614，使用 dev-010 的原版夹具启动步骤并换用本目录 legacy/LegacyWorldProbe.java。分别用默认、-DlanesOnly=true、再追加 -Dsamples=true 跑三次临时存档。旧版矩阵逐格直接调用真实更新，非玩家操作。首次复用同一坐标有残留风险，已废弃并改独立格。现代使用 Forge 47.2.0，夹具仅测试时加入。以下在 forge-1.20.1 执行，依赖已缓存时可加 --offline -x downloadAssets。各编译任务顺序执行，避免 clean 删除生成中间文件。

~~~bash
gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009-r5/init.gradle clean test build
JAVA_TOOL_OPTIONS=-Ddev009.mireTrace=true gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009-r5/init.gradle -I ../dev-010-r1/tests.gradle runGameTestServer -Pphase7GameTestDir=/tmp/mfqm010r1-test
gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009-r5/init.gradle -I ../dev-010-r1/client.gradle reobfR2aFixtureJar
~~~

现代复用 #54 的 TrialFour 临时客户端，隔离安装测试夹具和一个成品，-Dtrial10=true，重载再加 -Dreload10=true。仓库根执行 python dev-010-r1/check.py，可追加私有包路径。compare.py、previous.py、lanes.py 分别从 logs 重建新增反应表、上一批反应表、流距表。

矩阵行号 i 按 honey、liquid_chocolate、slurry、tar、mucus、sinking_slime、acid、sinky_liquid 排列。m=0 源，1 非源。q=0…5 西东北南下上（以夹具 dirs 为准），6 斜角，7/8 水岩浆混合换向，9 流动岩浆，10 冰包围，11 水，12–14 土、开口土、沙，15 下方同类弱流，16 岩浆及上方空气。每项记录单次更新前后，非概率频率。原版与现代的 level 不直接等同。槽长 10 格，起点 x=0，落差从 x=1 降一格，t=400 撤源，记录至 880。首次扩散含启动调度。原版真实玩家持桶 NOT_RUN，现代桶使用 emptyContents，未测试手动瞄准。

### 对照数据

[16 槽各格断面及时间](logs/results.csv) 中 firstEmpty 是首次为空的绝对刻数，emptyAfterRemoval 是撤源后的等待刻数。以下为原版 / 现代公开包，单位游戏刻，距离不含源格。

|材料|平槽及落差最远格数|平槽首次扩散|平槽撤源至空|落差撤源至空|
|---|---|---|---|---|
|液态蜂蜜、液态巧克力|1、1|119 / 45|43 / 45|89 / 90|
|稀泥浆|1、1|119 / 42|40 / 42|82 / 84|
|焦油|1、1|120 / 50|47 / 50|99 / 100|
|黏浆、下陷黏液|1、1|128 / 75|74 / 75|149 / 150|
|酸液|3、4|118 / 12|34 / 36|58 / 60|
|下陷液|0、0|未水平扩散，石底消耗于 118 / 12|撤源前已空|撤源前已空|

原版反射取得的 tickRate 为 45、45、42、50、75、75、12、12，不能由首次扩散反推。旧 Forge BlockFluidClassic 向下与横向由 PC 294–336 分开处理。现代前六种水平消耗 4，酸液 2，下陷液 1。前六种平槽流动格旧 1 对现代 4，酸液旧 1、2、3 对 2、4、6，落差柱旧 1 对现代 8。原版 quanta 2、4、7 不等于横向距离。石底下陷液的零距离不代表所有底材。未验证惰性长槽的终距。

**失败记录**　gt101-first 初跑发现三项旧断言不适用和一项实际落差问题。将岩浆特定转化、正下方石头转焦油和泥浆转深档设为显式期望，其余目标仍验证保护。沙子两层均查流沙 ID，允许下层 filled 不同。双源台阶的第 10 与 100 次检查维持不变，修正非源流向满量落差柱的判断。gt101-race 为并发 clean 导致 Still.java 在编译中消失，重新生成后执行。客户端在线认证服务告警不影响临时本地世界。

旧版夹具复现补充。仅在单独、全新的游戏目录运行，会自动创建 R93World 并改写测试区。用已安装的原版客户端与 Forge 1614 的实际类路径 CP，另备匹配的 natives 和 assets，mods 仅放自己持有的原版 1.1.1（SHA-256 为 2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b）和观察夹具。用 JDK 17 编译，最后一条用 Java 8，按上述组合设置 FLAGS。仅归档 DEV10 输出。original-materials 中不存在的旧 grass_path 查询回落空气，不作为映射依据。

~~~bash
mkdir -p classes mods
javac --release 8 -cp "$CP" -d classes "$REPO/dev-010-r1/legacy/LegacyWorldProbe.java"
jar cf mods/observe.jar -C classes .
"$JAVA8/bin/java" $FLAGS -Djava.library.path="$PWD/natives" -cp "$CP" net.minecraft.launchwrapper.Launch --tweakClass cpw.mods.fml.common.launcher.FMLTweaker --username Lab93 --version 1.7.10 --gameDir "$PWD" --assetsDir "$PWD/assets" --assetIndex 1.7.10 --uuid 00000000000000000000000000000001 --accessToken offline
~~~

### 本次验收 PARTIAL

* 最终 clean test build 通过 54 项单元测试，GameTest 80/80。首轮 78 项包括四项失败，修正后新增 inflow 和 guards 两项。gt101 的 IN101 行记录了桶放置后第 82 刻确认六个流入格均为 level=4，再在前方加水或岩浆。第 169 刻蜂蜜、巧克力、稀泥浆分别成固态蜂蜜、泥土、0 档泥浆，另三格仍为原液且前方均为黑曜石。这是观察截止刻，未逐帧定位最早转化。流动岩浆变石头另见直接调用 q9。guards 实测下层否决阻止整列融合、箱子保留、零强度气体受控抽中消失。首批五种 360 行复测见 [previous.csv](logs/previous.csv)，其中 270 行比较反应命中与否。保留浅色 Mire、离开取消、支撑、冲毁、睡莲、桶和区块防护测试。
* [matrix.csv](logs/matrix.csv) 两版各 272 次调用。compare.py 分类一致 271 项。例外 i7 m0 q10 冰包围时旧下陷液消失，现代惰性底材保留源。分类不包含每个邻格状态、液面或增浓，不能当成完整复原率。夹具用全冰验证必凝边界，分值 1、2、10、15 的分母测试在 SecondTests。未穷举随机序列。
* 公共和私有成品均在客户端集成世界完成各 16 条流槽，结果表中两组测量一致。公开包保存并重载验证酸液源、旁边石头仍在。另见 [自然变化](logs/transitions.csv)。12 个单侧水的巧克力源，观察到 t=880，旧 1 个固化（152），公开 4 个（45、45、45、212），私有 2 个（45、45）。有效更新次数受调度影响，不能除以游戏刻数推概率。下陷液 12–14 号两层产物或拒绝均如表，原版 t=128，现代两包 t=12。15 号保护例外如上。
* 公私各 219 个 class 完全一致，私有 375 份资源逐字节匹配。公开包无 PNG、OGG、第三方 JAR 和夹具。与 R4 的旋转基准比较仍为 40 方块、102 个状态键。数据库校验 3510 行、2321 未映射，行为案例 88 → 91，不提升完整对等计数。Windows cmd、真人视听、私有重载、远程联机、女仆及 YSM 实机 NOT_RUN。保留既有注入链，未验证所有第三方设备。仅限临时单人实验。

**#54 回归**　用 #54 的 client 夹具单独加载本轮公开成品，t=160 撤源，t=440 结束。[十槽结果](logs/control.csv) 除版本名外逐行等同 dev-010/logs/results.csv 的 public 行。Bog 落差清空仍为 84 刻，旧版 83。旧版首次扩散 51、64、63、61、61，现代 5、45、42、37、37。流动层级、增浓及液面差异仍保留，未引入全局更改。control.py 与 samples.py 重建复测表与自然变化表。
