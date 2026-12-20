# DEV-005 交付报告 · PARTIAL

本地单人实验，保留 R6 独立包。未修改 forge-1.20.1 生产源码、原始资源、历史研究及 main。使用 [启动说明](README.zh-CN.md) 的参数，旧的 dev004.materials 列表会缩小实验范围。Larvae 在客户端注册期采用实验轮廓，切勿联网、开启局域网或加载重要存档。

## 实施边界

- [原版与现代差分](EVIDENCE.md) 对照 1.7.10 字节码、已冻结实验和 R6 客户端。原版 Soft 的 ftrop 确有清零区间、互斥的居中路径和 web。新策略只借用连续段。逐材料参数和方法 SHA 在 [viscosity.csv](viscosity.csv)。没有重新测量 1.7.10 同场地通过时间。现代 motionScale 用作临时种子，没有获得原版等价或用户手感认证。
- [A](REPORT-A.md)、[B](REPORT-B.md)、[C](REPORT-C.md)、[D](REPORT-D.md) 分批接入。仅一次构建的临时源码副本启用改动。[注册表](materials.csv) 的 17 固态和 12 流体名称与 H 表逐项核对。[变体](variants.csv) 按 H 创造栏观测记录，同物品、不同状态与不同注册对象分开。未确认的变体独立行为为 UNKNOWN。
- [验收矩阵](acceptance.csv) 的 setBlockContact 仅指脚本布场后在玩家采样中收到对应定义，walk5 仅指同材有效前进记录出现入射并跨过 5%。place 指手动放置。surfaceY 为首次接触处的世界 Y。registered_H、tab_H、coatEvidence、bubblePC 属于历史或静态证据。created 是最终走入窗口的客户端创建数，未观测不代表不能生成。public、private 仅完成构建与全包资源核对。未逐材料实测的继承路径最多 PARTIAL。
- 只在临时世界本地生存玩家的受支持接触中使用。水平处理保留原始运动向量和独立吸附，正保留项替代普通直接归零，输入与属性各自在原路径按 w 过渡。离硬地后仍存在原生加速方式切换。不同运动来源叠加、原生速度微量归零、外力和网络修正尚未完全分离。无高速防穿透保证。

## 实测版本和失败记录

[复现流程](REPRODUCE.md) 与 [构建对应](logs/build-identities.log)。A 到 C 详见各批报告。此前失败的 A、fixed 双端重复及 A2 微速度停滞均保留。初版 D 的 all 和 point 使用 first005.jar。point 的 22 个局部条件与 R6 后段逐刻 Y 位移中位数没有超过 1e-8 的差异，见 [points.csv](points.csv)，不能推断连续通过时间。eye 进程也早于最终包复制。all 的 125 刻场景内 28/29 跨过 5%，普通流沙仅 3.40%。集成服 E5 缺失，另有低速材料在 5% 左右停滞。最终版本将服务端准备放到实际结算采样之后、写入之前，在有效的持续下陷分支补回原生小于 0.003 被截断的负向请求。使用 SELF 原生碰撞裁剪，不修改坐标。final 使用 130 刻，不能把两轮差值全部归因于代码。

公共构建 clean test build 通过，8 组 53 项测试无失败、错误或跳过。FlowTest 覆盖 11 种速度输入、两种高度、反比加速度和 8 个权重点，仅为离线验证。私有资源构建通过，[公私核对](logs/packages.log) 确认 377 个本地导入文件与清单一致，两包 184 个类逐字节一致。初次变更白名单断言失败见 initial-packages.log。复核 LegacyBlocks 五个原有内部类的 javap -c -p 输出无差异后更新允许清单，新增匿名类单列。注册表、污渍表和 coremod 资源未变。Windows CMD 未在 Windows 执行，私有包未进行交互验收。

## 公开审计

仅提交 dev-005。audit.py 对照 R6 合并点，核验新增文件与原版条目、历史源码包条目的哈希，检查实验 JAR 内容、文本和压缩日志。私有包、原始 JAR、图像、音频及测试夹具二进制不随本次新增文件分发。历史 source-and-disassembly.zip 哈希不变，仍有完整反编译资料分发风险，建议权利确认前避免转发完整历史包。清单不包含自身。
