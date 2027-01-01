# DEV-004 本地单人实验包 · PARTIAL

仅供回归和手感反馈，USER_TEST_JAR_READINESS = CONDITIONAL_READY，PRODUCTION_SWITCH_READINESS = NOT_READY。未合入生产。详细范围、失败实验、复现与恢复位置见 [TESTS](TESTS.zh-CN.md)。

## 安装与回退

1. 创建独立 Minecraft 1.20.1 实例，Java 17，Forge 47.2.0。只把本目录 mfqm-dev004-public-experimental.jar 放进 mods。不要与另一份 MFQM 或测试 fixture 同装。Windows 可用 certutil -hashfile 文件名 SHA256 比对 SHA256SUMS。
2. 启动器 JVM 参数按需加下列开关，均为可选。只在未开放 LAN 的新临时单人世界中测试。禁止连接远程服务器、装到专服或打开重要存档。实验判定依赖本地集成服务端，未实施整个游戏的联网封锁。
3. 创造模式第二页 MFQM 栏取材料，先建石质浅池再放置。创造仅布置，打开作弊后用 /gamemode survival 切生存。依次尝试五种材料，记录走入、自然跳入、静止、前进、潜行、退回石地。先浅层再多层，避免无法脱身。可切创造脱困。测试前后分别记录生命与气泡、F5 前后视角、眼内挖掘、出界和水洗。B 键只用于手动气泡。建议开启字幕。
4. 退出并保留 logs/latest.log 与启动器标准输出中的 D4 MOVE，另记开关、方块与层数、动作及前后生命。分享前删除账号、路径、令牌、私有资源。退出游戏，移除开关与实验包，回到原独立生产实例。不要用实验存档覆盖正式存档。
5. Windows 在此分支完整仓库根目录调用 dev-004\build-local.cmd 构建公共版本。私有版需 Python 和本人合法持有的 1.1.1 原件，执行 dev-004\build-local.cmd "D:\local\MFQM.jar"。生成物在 local-original-assets\dev004，私有包仅本机使用，切勿上传。使用后从 forge-1.20.1 执行 gradlew.bat clean build 恢复默认输出。未实测 Windows CMD。

```
-Ddev004.motion=true
-Ddev004.materials=quicksand,soft_quicksand,mud,bog,morass
-Ddev004.coat=true
-Ddev004.bubbles=true
-Ddev004.trace=true
```

motion 为实验运动，materials 只筛运动。coat 在现有 new-prototype 涂层上增加底面取色、变暗、跨材质覆盖和分步水洗。bubbles 对准上方为空气的目标按 B，四盒增长与破裂为手动原型。trace 用于短时跟踪，日志较大。删除相应参数重启关闭实验增量，完全回退请换回生产包。原有氧气、视角、流体及挖掘规则仍用现有工程。

## 验收边界

生产 53 单元、62 必需 GameTest 通过。159 生产类与原有公私包一致，既有本地资源 377 项验证通过。实验包实际启动、自由放置、连续无传送下落和氧气测试见 logs。无多人、高速、复杂边界或第三方兼容保证。深层有服务端 Y 采样偏差，不能以此包替换正式物理。船只、牵引、自然气泡与动态表面不作为新增可测功能。日志只有研究筛选行，无原始客户端截图再分发。

## 公开审计

audit.py 固定基线与实验包哈希，扫描暂存增量、历史归档及原 JAR 成员摘要、禁用后缀及密钥模式。check.py 验证包内无夹具和研究素材、控制组与关键时序。未改动历史归档，历史完整源码再分发风险仍在，仅下载本实验包，不要转发整个研究仓库。
