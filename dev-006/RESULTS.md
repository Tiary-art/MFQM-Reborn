# DEV-006 单人实验验收

从 ora-001-original-audit 的 #33 合并点 d4d4b1a0bee34406eea12a64ccfbc04f18db2e40 创建 dev-006。仅本目录有变更。沿用 R1 编译输入、生产源码和私有导入流程。未自动合并。用户验收待定。

## 创造栏

**分配及客户端栈验证 PASS，完整人工操作 PARTIAL。** tabs.csv 明确指定每一栈与旧索引，mapping.csv 关联 ORA-H ledger/tab.csv，保留 EXTRA 身份，不改变原版研究统计。普通流沙、红色沉陷混凝土、钩索枪作图标。ModTabs 以 withTabsBefore 引用前一页，保留 materials 并追加 artificial 和 countermeasures。测试环境排序 10、11、12，其他模组可改变全局位置。仅替换本实验的 MFQM 页，保留 RestoredItems、旧目录和原版入口。17 桶含 Sinky Liquid，热巧克力在应对措施。无新工具行为或自然生成。

英文初包和中文修复前包各两次核对，均为 86/56/27，共 153 旧栈及 16 新栈。核对顺序、非空、ItemStack.matches、BlockStateTag.depth 和搜索页 contains。中文实际界面通过夹具选择标签并滚动，前两页首槽 mud→morass 和 liquid_chocolate→sinking_rug_gray，第三页 long_stick 保持不变。搜索页 oak_log→oak_door。未执行键盘输入查询、手动拖取或同进程热切语言。分开启动两种语言。机械动力、车万女仆联测 NOT_RUN，未添加依赖。

## 混凝土

**整体 PARTIAL。** MODERNIZED。init.gradle 仅在隔离构建追加 16 个方块、BlockItem、双语名、原版六面同色模型引用、掉落和创造入口。ModBlocks 用普通流沙同一 CoreSinkingBlock、QUICKSAND profile 与沙属性，接触后物理身份 quicksand。dev004 运动类与 R1 字节一致。Client 和 Natural 按 profile 扩展别名，保留原位置选材及变暗规则。额外的 OriginalContactBridge 和旧 reference 显式 ID 分支未保证等价，仅验 README 的实验模式。没有配方、复制贴图或修改旧状态定义。

- 首包 logs/first-hash.log 对应 tabs-first、walk。发现手动气泡入口别名未生效后修正过滤顺序，logs/stage.log 和 scan.log 核对实际编译结果。colors.csv 的 ticks 和 distance 是首次接触到 5% 的区间，maxDepth 是更长窗口的最大值。普通流沙和 16 色均 42 刻、5.473093428 格，Sinky Liquid 的 active 为 0。固定输入区间要求整刻一致，位移只比较到 1e-6 格以忽略打印舍入。不能据此声称全程逐刻等价。
- logs/before/hash.log 对应 tabs、motion、d6true、d6false、initial。16 色 setBlock、拾取物品身份、掉落、默认状态污渍键和模型 sprite 通过。32 场 F1 的 H1 服务端记录没有同刻重复，食物≤6 时新增消耗为零。按普通流沙、白、红、黑顺序，空格窗口 ΔY 为 0.127049、0.104356、0.131462、0.135449 格，贴壁为 0.073228、0.081672、0.085847、0.070789 格。收费次数与位移有差异，短窗口夹具按服务端时钟驱动客户端输入，无法排除漏采、位置修正和随机差异。只确认通路与方向，不判为精确等价。R1 的跨刻去重、漏采、上游输入和单帧遮挡偏差仍保留，未将其归为本轮新增。
- 首次 GameTest everyregisteredstate 发现 filled=true 解码成 false。最终版默认色键 496–511，填充色用原本无效的 465–472 和 481–488。初始化检查保留位，未重排已有有效键或改变 NBT。早期 Pig 禁用 AI 后始终 Y151.2，不能证明生物运动。首轮跨色疾跑未获得采样，保留空压缩流及重试结果。日志中的旧哈希只用于溯源，不提供旧包。
- 公开与本地私有包见 logs/packages.log，191 个类逐字节一致，私有清单 377 文件。公开包不含私有资产、原 JAR 或测试夹具。保留历史研究归档不重新发布。Windows 脚本、私有客户端、水中原版混凝土、逐像素清洗、真实救援装备及完整 R1 长周期回归 NOT_RUN。未更改正式物理或注册旧身份。验收限新建临时单人世界。

[复测命令](REPLAY.md) · [蝙蝠对照](BATS.md) · [逐场统计](logs/check.log)

## 映射及公开范围

本目录提供隔离覆盖表，不覆盖生产数据库。mapping.csv 从 ORA-H definition 和旧栈位置关联，再按现代 ID、旧名及 damage 唯一连接 CONTENT_PARITY_MATRIX。139 栈关联原对象，14 个 EXTRA 与 16 个新增不杜撰原版身份。每项 tab/ 路径表示目录验收，不计为原版功能验证。validate_database.py 与 report_coverage.py 在历史 manifest、mapping、checks 的临时副本上执行，均退出 0，3510 行、2321 未映射，不据此提高 ORA 覆盖率。audit.py 检查增量文件类型、压缩日志、原资源哈希和公开 JAR 内容，历史 source-and-disassembly.zip 未改变，仍不应另行分发。

## 最终构建复测

- 公开 clean test build 通过，53 个单测无失败或跳过。首次 62 个必测项中 1 个失败，修正后 runGameTestServer **62/62 通过**。保留 logs/before/game.log.gz 和 logs/game.log.gz，包括离线认证告警与退出日志。Gradle 的开发类路径与成品分开测。
- 最终版 SAVE6 的猪保持 AI，移动速度属性设零。初始 Y151.2，至观察刻 124，普通流沙、白和黑均为 150.377802，红为 150.346510，原版白混凝土 151.0。红色相差约 0.0313 格，场内还有玩家与猪接触，未做独立归因。疲劳入口仅玩家。红色池玩家第 70 刻施加 push，69→90 刻 X 从 20.5 到 20.542779，exhaustion 均为 3.7993946。只说明有被动位移且窗口净消耗没有增长。
- 实际调用 BlockItem.place，16 个结果均 CONSUME，保存退出并在另一客户端进程重开同一世界，16/16 方块对应物品身份保持。见 write、read。不是人工从创造栏拖放。GameTest 报告成功后 Forge 卸载配置时出现 watchedDir 空指针，Gradle 退出成功，未据此声称退出阶段无异常。
- 最终版疾跑输入白、红、黑、普通流沙、白复测均为 44 客户端刻，Z19.810666→26.244204，到达深度 0.051333。每场检测到 4 个疾跑样本，不能解释成全程维持疾跑。白→红→黑连续步行在 Z22、24 跨界，Z19.910012→25.383105 用 42 刻，深度 0.051283，42 个活动样本入射年龄未回退，未见 H1 同服务端刻重复。只对这条受测路线成立，不排除跨刻输入去重问题。mixed 的目标列沿用通道名 quicksand，实际布置见 extra.gradle。
- 最终版 R4 姿态夹具在白、红、黑与流沙共采样 1174 帧。第一人称 1011 帧中 562 帧未覆盖且亮度不变，445 帧覆盖且亮度改变，4 帧覆盖但亮度未变，详见 logs/eye-review.log 的场景刻和玩家刻。第三人称前视 86、后视 77 帧均未观察到该遮挡亮度变化。亮度只是代理指标，不能据此确认每一帧颜色、摄像机路径或判定与 R1 同因。视觉回归 PARTIAL。
