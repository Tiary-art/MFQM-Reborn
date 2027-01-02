# DEV-014 验收记录

环境为 Linux，Temurin 17.0.21，Gradle 8.1.1，Forge 47.2.0，Minecraft 1.20.1。公共模组只在试验包启用时参与地形生成。测试夹具单独打包，未分发。原版参数系静态复核，本次 1.7.10 自然密度和玩家行为实测 NOT_RUN。

## 构建与检查

在 forge-1.20.1 下执行，云端使用已缓存依赖及独立临时构建目录。下列命令省略只改 buildDir 的云端初始化文件，GameTest 使用临时平坦世界，仅用于逻辑测试。

~~~bash
args=(--offline --no-daemon --max-workers=2 -x downloadAssets -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009-r5/init.gradle)
gradle "${args[@]}" clean test build
JAVA_TOOL_OPTIONS=-Ddev009.mireTrace=true gradle "${args[@]}" -I ../dev-014/tests.gradle runGameTestServer -Pphase7GameTestDir=/tmp/gt14
gradle "${args[@]}" -I ../dev-014/client.gradle reobfR2aFixtureJar
~~~

- 公共构建成功，JUnit XML 合计 54 项，失败、异常、跳过均 0。Forge 95/95 required 通过，包含新增 2 项。验证了八点承托与缺角、合法石砾、容器/流体/基岩排除、负坐标跨区块、上下越界、完整存档区块拒写、独立随机流重放和两种碰撞。没有强制放置，未跑任意结构模组、全矿物、极端自定义高度、所有生成并发顺序或持续重力连锁压力测试。
- 原包本地导入 --r2a --dev012 与 --verify，原包 SHA 前后一致。首次私有构建出现 Forge 仓库解析错误。移除临时网络超时配置后重跑 clean jar -PmfqmOriginalAssets=本地资源目录，387 个文件逐字节一致。Windows CMD 本机执行、私有客户端、玩家实采、存档迁移、YSM 与女仆联机均 NOT_RUN。最初字节码检查使用开发名 place，实际安装包为 m_142674_，更正检查后验证两个成品共 233 个 class 逐个相同，包含 Feature 的支撑和提交调用，无试验夹具。掉落表权重、旧材质旋转与数据包压缩内容检查通过。
- 根目录复验 `python dev-014/check.py`，可追加私有成品路径。台账来自本机旧版证据，`python dev-014/inventory.py`。数据库复核 `PYTHONPATH=reconstruction/tooling python dev-014/update.py`，`python reconstruction/tooling/validate_database.py --repo-root . --out-dir reconstruction --verify`，`python reconstruction/tooling/report_coverage.py --out-dir reconstruction`。原版矩阵 3510 行，2313 未映射。Feature 相关方法关联输出注册键 soft_gravel，路径指向 GravelPit，保留 PARTIAL。运行时注册表基线未扩充 Feature 类别。
- logs 为压缩日志，隐去路径、UUID 和测试角色名等。日志内有云端认证公钥与 Forge 版本检查网络失败，对本地生成的判断独立于这些联网检查。

## 普通世界

原生普通主世界，结构开启。实验脚本 experiment.sh 使用独立的已安装 Forge 专服、已接受许可的测试环境及单独的 reobfR2aFixtureJar，分别由 SERVER14、LAB14、FIXTURE14 指定安装目录、临时目录和夹具路径。启用时在首启前复制 pack 目录。首轮未显式声明空的保护标签，后补空列表，无新增受保护对象。命令在仓库根运行。

~~~bash
bash dev-014/experiment.sh c 42 on
bash dev-014/experiment.sh d 2027 on
bash dev-014/experiment.sh repeat 42 on -27619,78,16244,-1726,1015 true
bash dev-014/experiment.sh repeat 42 on -27619,78,16244,-1726,1015 false
bash dev-014/experiment.sh off 42 off -27619,78,16244,-1726,1015 false
~~~

Scout 仅预筛请求顺序。用世界种子复算独立抽签，按噪声群系、首个候选中心高度和八点预估筛选，向原生生成器请求完整区块。没有调用 place、改概率或手摆软砾。观察记录包括出生区的实际抽签。a/b 在区块 [-300,300)² 搜索，均未选出候选，仍保留。c/d 扩至 [-1800,1800)²，从负坐标顺序搜索，首个确认即停。预筛数不是实际生成区块数。独立随机样本密度 UNKNOWN，不能用定向命中数推任何版本的自然密度。

|批次|种子|预筛坐标|定向请求|实际合格抽签区块|抽中|成功组/子坑|预检损失|探索耗时|
|---|---|---|---|---|---|---|---|---|
|c|42|269216|1|31|2|1/4|6 越界|13.666 s|
|d|2027|1339981|2|20|2|1/3|11 越界、1 结构或已保存|34.134 s|

种子 2027 的第二处传送示例 `/execute in minecraft:overworld run tp @s -22850.5 104 -16323 0 70`。两个样本均为真实区块生成。种子 42 的首坑 x=-27619 落在所属生成区块西边的邻区块内。记录中的 cells 是每次写集大小，各子坑重叠，不可直接求和作为净体积。

## 复建与重进

根目录运行 `python dev-014/verify_runs.py`，按 [逐次统计](runs.csv) 复核。repeat/reload/off 直接定位同一 owner 并读取剖面，没有执行预筛循环，故定向请求计数列为 0。三个世界检查时均无强制放置。

- repeat 与 c 的四个 placed 记录逐项一致，中心、R、D、单次写入数与 owner 全部相同。未比较整个世界的字节一致性。
- repeat 先读取剖面，再在 -27619 83 16244 放金块。重启后 marker 为 gold_block，0 次新增落地。最初检查未排除人工标记而报不一致。逐行比较确认仅该格从空气变为金块，检查器现明确要求这个差异，其他 2302 格分类必须相同。
- 同种子 off 无 PIT14 记录。同一 z=16244，x 从 −27643 到 −27595，左侧数字为相对 y=78 的高度。[开启剖面](on.txt) 与 [关闭剖面](off.txt) 中空格表示空气，点表示其它方块，# 表示石头，G 表示普通砾石，0、1 为软砾状态。开启时中心 y=71 有 1 态，关闭时为石头。
- 初轮客户端在新区域还未绘完时截到天空，判为无效。改为检查玩家所在区块已加载并额外等待渲染帧。只改独立拍摄夹具，公共 JAR 未变。云端多进程同时生成有掉刻，表中时间只说明本次运行，不能作为服务器性能承诺。

## 客户端复核方式

在一次性服务器世界关闭后把 world 原样移入客户端 saves/TrialFour，公共包与独立拍摄夹具同装，启动 quickPlaySingleplayer TrialFour。拍摄夹具只在指定临时单人世界、传入 `-Dshot14=-27619,78,16244` 时移动观察相机。首次固定 tick 拍摄与第二次再等 100 帧均出现俯视图尚未完成加载的问题，剖面可见。最终夹具改用区块、帧数和人工确认三项检查。Linux 测试时进入世界前确保 /tmp/mfqm14-ready-1 和 /tmp/mfqm14-ready-4 均不存在，检查画面后依次创建这两个空文件。第一张拍摄结束才挖开负 Z 一侧，用于展示剖面。上述拍摄夹具绝不能用于保留存档。用户正常测试不安装夹具，不需要这些文件。

[剖面截图](section.png) 来自最终人工确认拍摄。画面中部偏上是入口，向下收窄，中央水平暗缝下的砾石纹区域对应坑底填充。左右垂直石壁是移除前景的截面。公共贴图中普通与松软砾石不易目视区分，具体状态请按 on.txt 对照。没有手工填入砾石。

### 种子 42 的同机位对照

主世界，视点 `-27618.5 104 16234`，朝南，俯角 70°，F3 确认 windswept_hills。画面左侧树木与右侧裸土之间是坑口，长轴从左下至右上。沿 z=16244 查看中心列 x=-27619。y=71 为软砾 1 态，y=67 为 0 态。下列俯视图均取自剖切之前。

|启用数据包|关闭数据包|
|---|---|
|![坑口](entrance.png)|![同坐标原地表](control.png)|

![人工移除前景后的纵剖](section.png)

[关闭数据包的同位置剖面](control-section.png) 采用相同的前景移除范围。两次拍摄的服务器剖面分别与 repeat 和 off 一致。
