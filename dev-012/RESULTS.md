# DEV-012 测试记录

**可交付单人实验，完整原版一致性 PARTIAL。** 基线、操作范围和保护边界见 PLANTS.md、EVIDENCE.md。所有数值均为测试场记录，不代表所有世界中的固定等待时间。

|检查|结果|
|---|---|
|#56 成品对照|六种植物命中上表面均 FAIL，未扣栈|
|现代客户端夹具|公私各 6/6，前五种生存 3→2，末项高草创造 3→3。公开版跨区块重进 6/6。两版各 24 次采集，普通满巢留下 level=0，精准满巢掉默认蜂巢。蜡木两组四向、蜡块两种采集符合表|
|热与水|两版巧克力 t=10 变液态、t=23 变泥土，固态蜂蜜 t=10 变蜜，蜂蜜邻水 t=23 变固态 0。单冰冷却公开样本未抽中、私有样本 t=23 观察到凝固。蜡邻岩浆 t=10 变 2，后续含随机刻，不能按固定时间预言软化|
|1.7.10|Java 8 Forge 10.13.4.1614 临时世界两轮。详见 EVIDENCE.md。legacy-first 满巢后未清空采集格，蜡木 0 的缺失掉落不作依据。legacy 每次先清空并核对状态，重测掉 4 蜡和 1 原木。旧日志只保留 DEV12 观测行|
|构建与测试|Java 17、Forge 47.2.0，clean test build 成功，54 项 JUnit 无失败或跳过。最终 GameTest 90/90，含保护取消、双格障碍和单次掉落、0–9 支撑、花上裂纹、离开取消、浅色 Mire、满巢侧流、火抽取分母、特殊蜂蜜目标、蜡 16 档碰撞、流体和毒气等既有回归|
|资源审计|公私 225 个 class 完全相同，保留 40 个方块旋转、117 个状态键检查。公开包无 PNG/OGG、内嵌 JAR 或试验夹具。私有导入 387 文件含 144 PNG，原包哈希前后一致，入包逐字节匹配。未上传任何私有包或原图|
|数据库|校验零错误，矩阵 3510 行，仍未映射 2320。新增 3 个行为用例，累计 97。按原有工具口径，不把客户端或 GameTest 算入完整语义和原版自动回放通过数|

## 失败和复核

- 首次修复验证漏发虞美人点击，保留 first-clicks、first-reload。修正客户端确认等待后六项通过。首轮草面测试 84 项通过。
- compile-first 保留缺少导入和私有温度方法报错。db-first 记录四个新资源未加入审计，已补齐。
- gt-roundtrip 中蜡 1 不能从污渍键反查，修复为保留 slot 8 及 0，使用原先预留的 1–15。全状态夹具对正值固态蜂蜜改为逐个从空气放置，并断言立即生成蜂蜜源。未放宽蜡断言。最终见 gametest。
- final-public 为修正污渍映射后的最终公开成品客户端复测。6 项手种、24 项采集、巧克力热转换和蜂蜜凝固复核通过。
- public、private、reload 为污渍映射补齐前的成品记录。逐个解包比较，两版与各自最终包仅 data/mfqm/coating_palette_v2.json 不同。客户端夹具以真实射线和 useItemOn 放置，采集由集成服玩家 destroyBlock 触发，未模拟持续挖掘时间。旧版也是集成服采集。离线启动有认证、版本查询和渲染缓存告警，没有用网络登录验证。
- NOT_RUN 包括 Windows 批处理直接运行、真实鼠标手测、私有最终包再次进世界、存档迁移、联机、其他保护模组、YSM 与女仆联装、蜡全部温档和活体接触传递的逐刻对照、火源自然概率统计。植被与空白草面真实玩家长时间踩踏对比未做，已做受控接触。原蜜蜂、BoP、特殊蜂蜜自然入口和蜡运动差异保留待办。

## 复跑

从 forge-1.20.1 运行，Linux 使用 gradle，Windows 用 gradlew.bat。客户端测试另加载独立夹具，见 PLANTS.md。正常游玩不要加载夹具。

~~~sh
gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009-r5/init.gradle clean test build
gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009-r5/init.gradle -I ../dev-012/tests.gradle runGameTestServer -Pphase7GameTestDir=/tmp/dev012test
gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009-r5/init.gradle -I ../dev-012/client.gradle reobfR2aFixtureJar
cd ..
python dev-012/verify_trials.py
python dev-012/check.py local-original-assets/dev012/mfqm-dev012-private-local.jar
python reconstruction/tooling/validate_database.py --repo-root . --out-dir reconstruction --verify
python reconstruction/tooling/report_coverage.py --out-dir reconstruction
~~~

云端 Gradle 使用离线缓存、独立临时构建目录、--offline --no-daemon --max-workers=2 -x downloadAssets。check.py 无参数只查公开包。logs 为脱敏记录，junit.tsv 列依次是测试类、总数、失败、错误、跳过。
