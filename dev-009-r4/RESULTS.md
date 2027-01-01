# 实验与复现

在仓库根目录开始，Java 17，Gradle 8.1.1。云端将 GameTest 的 buildDir 重定向至临时目录。两轮使用不同空世界。客户端与 GameTest 的夹具均不得放入交付包。

```bash
cd forge-1.20.1
args=(--offline --no-daemon --max-workers=2 -x downloadAssets -I ../dev-009-r4/init.gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle)
gradle "${args[@]}" clean test build
# 先保存 build/libs/*experiment007pair.jar
for option in -Ddev009.mireTrace=true -Ddev009.morassFloor=false; do
  dir=$(mktemp -d)
  printf 'level-type=minecraft:flat\nlevel-seed=1701\n' > "$dir/server.properties"
  JAVA_TOOL_OPTIONS="$option" gradle "${args[@]}" -I ../dev-009-r4/tests.gradle runGameTestServer -Pphase7GameTestDir="$dir"
done
gradle "${args[@]}" -I ../dev-009-r4/client.gradle reobfR2aFixtureJar
cd ..
python dev-009-r4/check.py
PYTHONPATH=reconstruction/tooling python dev-009-r4/update.py
python reconstruction/tooling/validate_database.py --repo-root . --out-dir reconstruction --verify
python reconstruction/tooling/report_coverage.py --out-dir reconstruction
```

1.7.10 原版调用使用独立 Java 8 Forge 10.13.4.1614 临时客户端，仅在空目录装原模组与 legacy 探针。现代测试用 1.20.1 Forge 47.2.0，单独装 R4 公共包及 r2a-fixture，临时 TrialFour 世界、-Dtrial94=true、-Ddev009.mireTrace=true 与 DEV-009 QUICKTEST 第 14 行参数。服务端各场只传送一次至预期支撑上 0.03 格，之后观察 80 刻。石底顶面 Y=220，四邻草方块，最后一场东侧为空。关闭环境随机刻，不禁止实体破裂。只验证支撑附近，未模拟从表面完整自然陷入。

构建与资源校验通过，54 项单测通过。Linux 本地私有构建核验 375 项资源，公开与私有包 217 个类相同。与 R3 对比，MoorBlocks 外类、Mire 和 WetPeat 仅调试信息等字节有变化，javap -p -c 指令相同。MoorSurface、MoorRuptures 未变。未打包独立测试模组或原版资源到公共包。行为台账增至 82 项，未上调等价覆盖率。Windows 脚本、第三方整合、联机、旧世界迁移和用户手感 NOT_RUN。

## 实际落点

[集成客户端原始记录](logs/client94r.log.gz) 经 python dev-009-r4/measure.py 生成 [脚底汇总](logs/feet.csv)。7 场各 80 服务端刻，客户端按本机 tick 采样，异步数量不同，不作同刻网络同步证明。末次双端相对高度一致。封闭 0/1/2 分别为 0.700000、0.500000、0.250046，3 和 Mire 均到石底。9 档发生破裂，结束时已变为 Mire，脚高 0.000313。0 档东侧留空停在 0.510000。1、2 档传送后曾短时高于初始值，不能从本夹具推断连续进入的速度。没有用模型外观反推脚高。

GameTest 的 floor94 使用独立猪实体执行 move 向下 1.8 格，逐档将东邻切换草、空气、水和石头。另有 standingAndStackedFloors 的 72 组堆叠、露边与底板组合。沿用 R3 破裂测试。离线环境有认证、更新检查及平坦生成器设置警告，保留在脱敏日志。

开启与关闭分档支撑各 72/72 GameTest 通过，分别见 logs/gt94.log.gz 与 logs/gt94off.log.gz。关闭时四周草方块的 0–2 档均落至石底。
