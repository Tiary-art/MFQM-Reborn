# DEV-009-R5 验证

基线 #52。测试使用 Java 17、Forge 47.2.0、Gradle 8.1.1，云端缓存。GameTest、私有包使用各自临时 buildDir。脚本顺序有意义，dev-006 必须先创建 stage004。初次加载顺序错误见 order95，第二次发现矿物黏土等为共用方块的物品名见 alias95 与 aliasgt95。两项修正后重新构建。

```bash
cd forge-1.20.1
args=(--offline --no-daemon --max-workers=2 -x downloadAssets -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009-r5/init.gradle)
gradle "${args[@]}" clean test build
# 保存公开包后再单独构建夹具。不要分发测试构建。
gradle "${args[@]}" -I ../dev-009-r5/client.gradle reobfR2aFixtureJar
dir=$(mktemp -d)
printf 'level-type=minecraft:flat\nlevel-seed=1701\n' > "$dir/server.properties"
JAVA_TOOL_OPTIONS=-Ddev009.mireTrace=true gradle "${args[@]}" -I ../dev-009-r5/tests.gradle clean runGameTestServer -Pphase7GameTestDir="$dir"
cd ..
python dev-009-r5/check.py
PYTHONPATH=reconstruction/tooling python dev-009-r5/update.py
python reconstruction/tooling/validate_database.py --repo-root . --out-dir reconstruction --verify
python reconstruction/tooling/report_coverage.py --out-dir reconstruction
```

公开包 54 项单测通过。check.py 对照 R4 实际包，确认 40 个方块的 102 个状态键，每个原候选产生四个等权方向，保留原始相对角度。两个排除项和其他页未改。行为台账新增两项 PARTIAL，未宣称原版行为完全一致。

测试设计：LeaveTests 通过可控随机数触发实际 Mire 接触，分离早退、出现裂纹后退出、重入和直接塌陷。timedRupture 以真实活体保持接触，验证原有三种结果与存取。客户端使用临时单人世界、独立 r2a-fixture 与 -Dtrial95=true，按位置检查实际烘焙模型顶面及 ForgeHooksClient 返回的精灵。该夹具只读模型数据，不做画面主观判断。

73/73 GameTest 通过。见 [退出记录](logs/exit.txt)。第 164 刻模拟 Mire 命中，184 刻草面变 9。活体移开后第 188 刻取消，原定 204 刻没有塌陷。209 刻重新接触并通过受控判定，229 刻才转 Mire 10。此案例验证延迟任务状态，不测自然概率。R4 支撑矩阵一同通过。

Linux 私有构建通过，375 个导入文件逐字节一致，公私版本 218 个类完全相同。脚本校验了实际成品内流体入口和资源，未将测试夹具或私有贴图放入公共包。Windows 本地构建及手感、远程联机、长时性能、旧存档实机迁移 NOT_RUN。原版此次仅对照代码，未新增原版实测覆盖。

公共和私有成品分别启动单人客户端。见 logs/client95r.log.gz、client95p.log.gz 的 ROT95 记录。每项 128 个位置。Morass、Mire 的默认态顶面各有 4 种顶点摘要，12 种自然页流体各有 4 个静止面精灵，未命中 missingno。蜂巢和液态巧克力各 1 种。幼虫公开版 1 种，私有版按 UP 方向查询无面，不能据此判断其外观，已通过成品状态文件比对确认排除。未逐种目视验收。离线认证与版本检查网络异常未阻止实验。
