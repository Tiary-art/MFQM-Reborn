# DEV-007-R2.1 · YSM 玩家诊断修复

[Windows 15 秒短测](QUICKTEST.md) · [公开包](mfqm-dev007-r21-public.jar) · [原版玩家自动日志](logs/vanilla.log) · [校验清单](SHA256SUMS)

基线 ora-001-original-audit 的 a6e093265afa942aaa010ac69f53a8fffc756b85，已核对 #37 合并及 R2 清单。仅增加本目录。复用 dev-006 和 R2 的女仆、玩家、物理及资源构建路径，替换隔离包内的诊断类和探针。开发工具无原版注册映射、存档或研究覆盖增量。YSM 污渍仍未绘制。没有修改第三方文件，也没有启动云端 YSM。

## 回传复核

- R1 有 74 个纯 YSM 窗口，详见 [前轮统计](../dev-007-r2/logs/r1-summary.log)。R2 两份 TXT 的 12 和 15 条周期汇总及退出行全部为零。新 latest.txt 有 R2 文件定位提示及集成服务器启动、暂停记录，不能重建每帧玩家的视角、相机身份、对局开放状态或事件是否到达。用户已确认女仆表现符合预期。未提交私人日志。
- 对照 R1/R2 JAR 的 javap -p -c dev007r1.PlayerProbe、dev007r2.PlayerProbe，以及 R2 的 dev004.Motion.local。两者均为客户端 Forge 自动订阅，需要 trace 开心跳、ysm 开观察；主阶段及 20 刻节流一致。R1 F8 可重置，R2 移除 F8，改为自动记录。R2 每 100 刻输出时不清零，LoggingOut 才重置；两份旧日志不能归因于最后一段为空。两版依赖 valid() 和 ready，写入错误会阻断观察，合并条件使零窗口无法定位。R1 监听完整提交，R2 观察返回对象身份与分步调用。
- Forge 47.2.0 官方映射包 LevelRenderer.renderLevel 的 javap 偏移 637 取 cutout，1153 调 renderEntity，1213 取 AFTER_ENTITIES。Forge LevelRenderer 补丁在各图层后分派相应阶段。renderEntity 的运行名 m_109517_ 经 createMcpToSrg 核对。其他模组可能改变路径。

## 如何定位

1. 客户端 END tick 记录心跳，约每 100 刻及退出世界写一批。单次启动独立文件，total 跨世界累计；delta 在报告时重置，空缺计数为零。头部含开关和版本。ABSENT 可做原玩家对照，UNSUPPORTED 不采样。写文件失败仅关闭输出，latest.log 及进入世界后的聊天各提示一次，HUD 和计数仍工作。关闭 trace 不建文件。hooksSeen 依次为缓冲返回、完整提交、结束、分步位置、批量调用曾到达探针，false 只表明尚未观察到，未据此断言挂载失败。
2. tick、stage 和 body 分开统计。MENU 为标题页，LOAD 为玩家或世界尚未就绪，WORLD 为二者就绪。checks 是检查总数，pass 是全部通过。PLAYER/LEVEL 指玩家或世界缺失，CLIENT/SERVER/PRIVATE 分别表示非客户端、无集成服务器、已开放局域网；LOCAL 是原 Motion.local() 失败。SCREEN 表示菜单或界面，THIRD 表示第一人称，CAMERA 表示相机不是本人，VERSION/SWITCH 表示版本不符或采样关闭。问号和 null 表示不可判定。duration 为当前条件组合持续刻数，previous/previousTicks 为最近一段失败，recovery 统计恢复。scene 为输出时快照，stop 为最近心跳或采样结果，退出瞬间服务器可能已经关闭。
3. 先检查 cutout、afterEntities、playerPre、playerCancel、livingPre、livingCancel 和 selfLiving。事件按过滤前分别计数，取消状态以 LOWEST 观察时为准。主窗在 AFTER_CUTOUT_BLOCKS 打开，备用窗在 RenderLivingEvent.Pre 检查，只有本地玩家、第三人称、无菜单、相机与玩家相同、未开放的集成世界且调用栈确有 LevelRenderer.renderEntity 时才接受主体。主窗也要求相同世界栈。GUI、其他实体和未确认的自定义渲染器不会贡献有效主体返回。unsafeStack 仅记录不安全来源。按渲染帧及 20 刻去重。interval 是等待检查次数，可能包含同一帧多个入口。primary/fallback 区分来源。
4. windows 是开窗数；NO_SCOPE 无确认主体，UNPAIRED 有进入无匹配返回。匹配同一渲染器 Post 后才分 YSM / VANILLA 累计。阶段尾、帧结束及退出释放。NO_BUFFER 没有满足条件的返回，NO_GEOMETRY 未见同一对象写入。CALLS 只确认调用；finiteXYZ 和 finiteUV 分开计数，full 和 end 可能嵌套。YSM 必须命中 R2 REQUEST 栈，drawStack 为前八次检查中有 DRAW 帧的次数。只匹配最后一个符合条件的消费者，不读取批量内容。附属层或复用消费者仍可能干扰，不能证明几何属于皮肤。自定义渲染链跳过标准世界方法时宁可不采样。phase 仅为玩家接触场景提示。表面与真实接触保持 UNKNOWN。

## 验收与复测

- [客户端自动检查](check.py) 校验公开包实际日志。独立测试夹具只在临时 TrialFour 单人世界且 trial7=true 时工作。视角顺序为第一人称、第三人称、物品栏、第三人称、第一人称、第三人称。14 个主窗口全部返回原版，YSM 为 0。每窗 288 次 full、288 次 end，累计 4032 次有限 XYZ 和 4032 次有限 UV。物品栏 75 刻、第一人称 60 刻的两段未观察到提交，之后均恢复。另一次 [关闭 trace](logs/trace-off.log) 正常退出且没有创建本次日志。游戏内中文 HUD 的显示效果未人工验收。
- [合成测试](logs/synthetic.log) 使用实际 Watch 和 Meter，模拟相机、开关、版本、未知对象、缺主阶段、安全备用开窗、重复帧、未配对、无主体、无缓冲、无写入、末增量为空、不同接收者、非有限值与批量入口。未实测特定渲染模组抑制主事件、磁盘写入失败或异常抛出后的回收。
- [Java 17 构建](logs/build.log) 与 [53 项单测](logs/unit.log) 通过。[私有资源构建](logs/private-build.log) 复用本地 r2a/resources，未上传私有资源。审计公开包无第三方包、测试夹具、PNG/OGG，除诊断代码及打包元数据外逐项比对 R2，女仆和玩家原有类未变。公开与私有 class 字节一致。未重跑女仆全量测试。Windows CMD、私有包客户端、YSM 2.6.5 实机与三者同装均 WINDOWS_PENDING。
- [首次 GameTest 异常](logs/gametest-first.log) 在准备世界时找不到 SinkCapability$Provider，未形成通过记录。恢复时原测试目录的 classes/java/main 已缺失，公开 JAR 中类存在。首次运行期间另一次私有构建使用了不同 buildDir，无法确定目录消失的原因。重跑使用独立临时目录，未更改被测源码或断言。离线环境的用户验证服务连接失败与首次创建服务器配置告警均不作为游戏测试结果。

### 命令

在 forge-1.20.1 运行。Java 17，Gradle 8.1.1，Forge 47.2.0，MC 1.20.1。云端另加 --offline --no-daemon --max-workers=3 -x downloadAssets，并使用临时 init 脚本为各构建指定独立 buildDir。建议串行运行，私有构建前先另存公开 JAR。

```sh
gradle -I ../dev-006/init.gradle -I ../dev-007-r21/init.gradle clean test build
gradle -I ../dev-007-r21/probe.gradle reobfR2aFixtureJar
gradle -I ../dev-006/init.gradle -I ../dev-007-r21/init.gradle jar -PmfqmOriginalAssets="$RES"
gradle -I ../dev-006/init.gradle -I ../dev-007-r21/init.gradle clean runGameTestServer -Pphase7GameTestDir=/dev/shm/gt21retry
cd ../dev-007-r21
javac -d /tmp/r21-verify java/Watch.java java/Meter.java tests/WatchTest.java
java -ea -cp /tmp/r21-verify dev007r21.WatchTest
python check.py
python audit.py
sha256sum -c SHA256SUMS
```

打包客户端沿用 DEV-007 的 Xvfb 和本地资源，使用 quickPlaySingleplayer TrialFour，另装仅供开发的 fixture JAR，附加 -Dtrial7=true，分别启用和关闭 dev007.ysmTrace。用户短测勿装夹具。日志目录以 [快测](QUICKTEST.md) 为准，回传一份后再决定是否存在可用入口。

**[独立目录重跑](logs/gametest-retry.log) 62/62 必需项通过**。本轮诊断包可供 Windows 短测。原 R2 零窗口具体原因仍为 UNKNOWN。
