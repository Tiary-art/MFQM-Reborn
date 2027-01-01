# DEV-009 交付报告

综合 PARTIAL。基线 ora-001-original-audit 6c76bf1c338042faa34b0a15ff1e72ee7a666e08（#47）。[安装、参数及短测](QUICKTEST.zh-CN.md) · [睡莲](lilies.csv) · [泥浆接触](mud.csv) · [读档](mud-load.csv) · [草面](grass.csv) · [日志](logs/) · [校验](SHA256SUMS)

## 泥浆

依据 [BlockMud.cfr.txt](../research/original-phase3/evidence/source/BlockMud.cfr.txt) 与 [方法索引](../reconstruction/manifest/ORIGINAL_METHODS.csv)。原版静态分析，未重新运行 1.7.10。

- 76–148 getMudDepth 的第一圈必须包括四角共八格，其后只查东西南北距 2、距 3。逐级满足时池深档为 1、2、3，缺第一圈为 0。狭长大池不按总面积加深。顶液或上面一层泥再盖液体直接给 3。现代已实现，改用方块本身 liquid 属性，含水台阶不再当顶液。未加载邻区采用开放格保守回退。
- 149–175 getMudSafe 在上述两种液盖下返回 0。否则任一正交邻格非泥且材质不实心就返回 1。原 1.7.10 aws.a() 对应 MaterialLiquid.func_76220_a 返回 false，aws.d() 返回 true。修正原先遗漏的侧液，斜对角缺口只影响池形。特殊第三方材质的 isSolid 对照 UNKNOWN。
- 176–198 func_149668_a 先取存档档和池深较大者，已是 3 跳过池形。正档遇安全边降为有效 0。有效档为 0 或上方为存档档 0–2 的泥，碰撞顶为 0.7。上方非泥或为档 3 时按下表。上层修正只影响下层碰撞，不把下层有效档改写到存档。1.20 用局部 double 形状，未模拟旧版大坐标 float 舍入。

|有效档|可陷入格数|本格支撑高度|
|---|---|---|
|0|0.30|0.70|
|1|0.50|0.50|
|2|0.75|0.25|
|3|无本格支撑|空碰撞盒|

- 199–556 接触另取有效档，未见踩踏写入泥浆 metadata。ContactSampler 和 Natural 继续共用此值。无定时恢复。HUD、污渍和气泡不决定档位。574–636 旧拾取保留元数据，普通无联动掉本体，BoP 泥球匹配时掉 4。四档默认共用 mud 图标，特殊维度另有分支。现代普通掉本体、共享整块模型。精准、选取键的完整档位保留、特殊维度及 BoP 未闭环。
- mud.csv 场景 0–8 依次为硬岸、侧空、侧水、上泥 0–3、上水、上含水台阶。phase 0/1/2 为空置、猪接触回调、移开。mud-load.csv 场景 0–4 为硬岸、侧空、侧水、上泥 0、上泥 3。outline 为选择形状，非截图像素。实际顶面来自模型资源。池形另由 liveMudPoolGeometryAndShapes 测试。

## 睡莲

用户替代设计。自定义 block/item 不再注册，删除其四份公共 JSON、语言键与两级创造清单入口。当前目录 48，旧次序 152，含混凝土的实验三页 85/56/27。未发现另需替换的运行时配方或生成产出。原物品 PlaceOnWaterBlockItem 使用自己的射线，Forge BushBlock.canSurvive 调用底格 canSustainPlant。仅在 MaterialLiquid 上方空液、向上、源格 level=0、原版睡莲时补充允许，其他交还 super。未注入物品事件、修改水标签或改写全部液面。

DEV-008 实验包先放置，箱内 11、背包 7，关服后备份 TrialFour。初次迁移及第二次加载用中间包（旧 tabs006 清单残留，已在最终包修正），最终包再放置、重进。Forge MissingMappingsEvent 映射到已存在的原版对象，首次有重复名称和数字 ID 警告，实测数量及方块保留。未穷举离线玩家、跨维度、嵌套库存及第三方数据。只在备份副本测试。

lilies.csv 为真实注册的 13 种流体。结果斜线后为手持余数，初始 2。流动 level=3 和箱占位返回 FAIL 是预期拒绝，水与冰成功，熔岩与普通流沙拒绝。撤底掉落按世界物品实体计。只验证碰撞非空，未验证实际站立画面、悬浮间隙、全部射线角度及第三方权限插件。

## 沼泽

原版 BlockMorass 91–181、185–225、228–468。变体 0–8 逐一对应同号，9 为破裂，Mire:10 用 ruptured=true 表示。默认保留 P6 的四档支撑和用户指定的 30% 冷却、50% 经 9、20% 直达，20/40 刻结算，重复接触不重抽。不是旧版概率。Moor 现有十刻成熟、上覆转泥潭、南侧重复计权保留。

独立开关只改草面。原版对照按开放边 0.51、内部无支撑。活体满足每 128 刻、实际移动间隔、跳升每 8 刻或入射之一，才检查非零档及脚底相对格底小于 0.4、档大于 6 或 5/6 档的 1/(20−档) 抽签。0 不主动破，邻接可破。先破到 9，再破到泥潭。原代码九次邻域抽签包含中心，正交和中心 1/4、角 1/6。现代把中心二次命中合并到一次授权写入，防同刻多次结算，旧任务优先完成。随机刻含邻岩浆转土、上覆转泥潭、1/5 空格下移，否则 9 在透光及亮度条件下 1/10 抽 0–8。不会无条件复原。

grass.csv 为服务端受控调用，浅层抽中/未中及深层首次状态。测试另含中心二次命中、邻域边界和同刻重复。未证明自然触发率、原 RNG 音效穿插顺序、多人同时接触、可选模式整局运行及随机刻分布。原版 BlockMire 受雨水、邻格、亮度和中间 metadata 控制，不能从 ruptured 布尔值完整推回。湿泥炭另有随机改档，沼泽草排除湿泥炭和 mire，4 在 Morass 或 Bog 上可成熟 5。保留 DEV-008 支撑联动。未补全 Mire 湿度链、WetPeat 自身改档、Moor 下方改写和长草种花、特殊维度和音画。

## 复现及限制

Java 17、Forge 47.2.0。forge-1.20.1 下执行以下命令，云端用离线缓存、独立 buildDir、-x downloadAssets。辅助模组仅限独立测试环境，不在公开包内。

```sh
gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009/reload.gradle clean test build
gradle -I ../dev-006/init.gradle -I ../dev-007-pair/init.gradle -I ../dev-009/tests.gradle clean runGameTestServer -Pphase7GameTestDir=/dev/shm/gt009
cd ..
python reconstruction/tooling/validate_database.py --repo-root . --out-dir reconstruction --verify
python reconstruction/tooling/report_coverage.py --out-dir reconstruction
python dev-009/check.py
sha256sum -c dev-009/SHA256SUMS
```

客户端用隔离 Xvfb、TrialFour、reobfR2aFixtureJar 和 -Dtrial7=true，-Dtrial009 依次 write（仅旧包）、read1、read2、place、verify。自动测试用 FakePlayer 和集成服玩家库存，无手动验收。首次夹具漏 reobf 和临时盘不足的构建失败日志已保留。离线认证及平坦生成器警告见原始脱敏记录。私有导入去掉旧睡莲两个模型，375 文件逐字节匹配，136 PNG，原始 JAR 未变。公开包无私有材质。Windows CMD、私有客户端、YSM/女仆、专服多人 NOT_RUN。历史注册快照保留，当前状态看目录与迁移记录。行为案例 70→73，3510 行原始矩阵保留，2321 未映射，不上调原版动态覆盖。

### 字节码定位与测试计数

[BlockMud 字节码](../research/task-001/evidence/MoreFunQuicksandMod__main__blocks__BlockMud.bytecode.txt) 中 func_149668_a 的 PC 26、51 调用池深与安全检查，76、90 读上层类型和原档，103、116 为 0.5、0.75，124 返回 null，142 以 float 减去深度。func_149670_a 的 PC 109、118、134 是池深、取较大值和安全检查。该分支没有上层碰撞回退。侧水不能与顶水合并处理。

[BlockMorass 字节码](../research/task-001/evidence/MoreFunQuicksandMod__main__blocks__BlockMorass.bytecode.txt) 的实体回调 PC 1522 先调 Breaking，1653 起扫九格，其中 1773 再次命中中心。对照模式保留独立抽签，不复制原版全局随机流。旧版生物与玩家的移动字段在现代为适配，未将键盘输入当作条件。默认 P6 的种子 1701 十万次结果为 29930/50204/19866，属于程序抽签回归。timedRupture 用 0–8 各三种受控结果核对排队、19、24、43 刻，并验证旧任务序列化。

本轮沿用 62 个基础测试，另加 pads、mudContact、grassContact。未重新挂载 DEV-008 的三个专项测试，避免旧睡莲断言和 137 栈重复运行。首次全套 65 项的 registeredEntityLeaseReleaseTiming 在第 5 刻无法按 UUID 取回测试猪，原因未确认，见 leasefail。三项新增测试都跑完。原样复测另见 gametest。单元测试 54 项通过。最终公开 JAR 共 639 项，见 logs/verification.txt。单机迁移两次读档日志为 read1、read2，最终包为 place、verify。初始载入有离线密钥请求失败提示，不涉及联网验收。

复测未修改测试或实现，65/65 通过。未将首次失败归因于并发负载，仍需留意旧测试稳定性。
