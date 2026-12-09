# ORA-001　MFQM 1.1.1 原版审计

**本版可以从方法名一路查到 JVM descriptor、指令偏移、调用者、反编译器输出和实机样本。** 主依据是用户提供的 Minecraft 1.7.10 原始 JAR，SHA-256 为 `2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b`。路径、工具版本和输入哈希见 [provenance.json](ledger/provenance.json)。

## 核对结果

|计数对象|本次实数|核对口径|
|---|---:|---|
|实际文件|463|ZIP 非目录项，逐项读取、计算 SHA-256，并与 R0 清单比对|
|Java 类|161|每一份 classfile 独立入账，含 3 个命名内部 Handler 类。全部 classfile 版本为 52.0|
|方法|1,955|包含构造器、类初始化器和编译器产生的方法。类名、方法名和完整 descriptor 共同标识|
|方法调用位置|29,276|每条 invoke 指令算一个位置，字段读取和写入另表统计|
|条件、跳转与 switch 位置|14,169|同一方法同一偏移只计一次，含无条件跳转|
|PNG / 动画描述 / 语言 / OGG|247 / 48 / 2 / 2|扩展名分类，哈希以原字节为准|
|其他|3|META-INF/MANIFEST.MF、mcmod.info、assets/morefunquicksandmod/sounds.json|

全部历史总数相符。另以完整方法键、偏移和 opcode 与 Phase 1 的 calls.csv、branches.csv 做集合差，比对双方各自独有的位置均为零。[全量文件台账](ledger/files.csv) · [历史差异](ledger/historical-comparison.json)

## 如何查证

1. 打开[类台账](ledger/classes.csv)或[方法台账](ledger/methods.csv)。相同的显示名或混淆名称可以对应多个方法，引用时保留 descriptor。
2. [完整关系数据库](ledger/audit.sqlite.gz)解压后可用 SQLite 打开。`method_research` 含方法签名、独立状态、分支分母和源码位置。用相同方法键查 `calls`、`callers`、`field_reads`、`field_writes`、`random_calls`、`world_operations`、`entity_operations`、`side_network`、`branch`、`handler`、`source_check` 和 `article_link`。数据库保留 R0 对象 ID，可与仓库既有 manifest 和 mapping 连接。
3. [反汇编和反编译文本包](ledger/source-and-disassembly.zip)包含全类 javap、CFR 文本、CFR 方法行号映射，以及目标类的第二、第三种反编译输出。按台账列出的 `private/javap/…` 或 `private/cfr/…` 路径在 ZIP 内查找。原始磁盘 JAR 和纹理均未打包。五个世界生成方法另有[完整指令摘录](ledger/worldgen-five.javap.txt.gz)。
4. 查看[覆盖率](ledger/coverage.json)、[功能归类](ledger/systems.csv)、[依赖与执行关系](DEPENDENCIES.zh-CN.md)、[实机结果](LAB_RESULTS.zh-CN.md)、[百科衔接与已知缺口](GAPS_AND_ENCYCLOPEDIA.zh-CN.md)及[Windows 复现说明](REPRODUCE.zh-CN.md)。

例如，在 SQLite 中定位 Morass 碰撞方法已观察到的转移：

```sql
SELECT b.pc,b.opcode,b.outcome,b.target,b.proof
FROM branch b JOIN method m ON b.method_id=m.id
WHERE m.owner='MoreFunQuicksandMod/main/blocks/BlockMorass'
  AND m.name='func_149668_a' AND b.observed=1 ORDER BY b.pc;
```

## 原版语义进度

|维度|已取得的证据|边界|
|---|---|---|
|反编译|1,955 个方法全部纳入；1,546 个 READABLE、374 个 BYTECODE_CROSSCHECKED、35 个 PARTIAL|逐方法保留失败、折叠声明、异常及结构化风险。完整方法体经简短返回表达式与指令核对的条目才进入这里的 BYTECODE_CROSSCHECKED|
|字节码|全部方法的 opcode 和偏移由 jawa 与 javap 逐项核对；另核对直接引用的常量池索引、条件跳转目标、switch 标签及异常表|不证明复杂反编译源码的语义等价。后向跳转只说明可能存在循环|
|静态语义|374 个 STATIC_UNDERSTOOD、2 个 VERIFIED、7 个 PARTIAL、1,572 个 UNKNOWN|已理解条目主要是常量返回、空实现及少量单独复核的方法|
|动态证据|2 个 PASS、2 个 PARTIAL，其余 1,951 个 NOT_RUN|只给直接有归属的原方法记账。框架继承方法、整场启动和每一帧间接调用均不冒记|
|可执行分支|观察到 7 / 25,971 个普通控制流结果；只算条件和 switch 为 5 / 23,182|未判断可达的结果仍在分母。异常表的 98 项保护区单列，本轮没有异常分支实测|
|百科、移植|正式百科已核验段落及方法级差分移植验收的分子均为 0，方法分母均为 1,955|历史现代代码映射和拟编章节分别可查；这两个数字描述本次证据，不是现有玩法数量|

三种反编译器交叉审计中，CFR 0.152 扫描全包。Vineflower 1.11.2 检查 CustomWorldGen；Procyon 0.6.0 检查该类以及 Mud、Soft Quicksand、Bog、Moor、Morass 五个材料类。世界生成的 Gardencia、WLD、ABC2、Nether、Surface 五个方法仍有“无法完整结构化”告警。另发现顶层 `generate` 的异常处理被 CFR 标记为可能改变行为。以 WLD 为例，CFR 与 Procyon 分别输出 140 与 141 个 if、17 与 20 个数值转换。计数差异指明人工核对入口，不能凭多数表决选择正确源码。所有 switch、数值转换、除法、返回指令、异常区及按 PC 排列的随机 API 调用均可在库中逐项取证。[告警和定位](logs/decompiler-warnings.txt) · [全部待核方法](ledger/decompilation-issues.csv) · [多工具对照](ledger/method-source-differences.csv) · [风险索引](ledger/risk-sites.csv)

## 现代工程基线

PR #11 已合并，研究分支起于 `1218f827a032cfa426f9e44408a744b1d8963b00`。P6 交付提交为 `e647f1c842c3c3d36c12f9dcb55af652ba275747`。开始前核对 Git 状态，工作区原有的两份未跟踪 Forge 日志未纳入改动。本轮重新运行了 P6 交付验证器，核对了两种公开安装包、159 个一致的玩法类、153 个创造栏条目和既存的 53 项单测、62 项 GameTest 记录。上述测试数量来自 P6 的真实测试日志；ORA-001 未另行运行现代游戏或重建 Forge 1.20.1。变更限定在研究目录，注册 ID、世界数据、旧研究、本地材质构建脚本及交付 JAR 均沿用基线。[本轮复核输出](logs/p6-baseline.log)

交付校验可在解压的仓库中直接运行，详见 [Windows 复现说明](REPRODUCE.zh-CN.md)。[逐文件 SHA-256](SHA256SUMS) · [从交付数据重算的校验结果](logs/delivery-validation.log) · [既有 R0 数据库复核结果](logs/r0-validation.log)
