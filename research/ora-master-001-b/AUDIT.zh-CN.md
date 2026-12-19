# 分发边界

当前 GitHub 仓库公开。历史基线的 research/ora-001/ledger/source-and-disassembly.zip 仍可随研究分支获取，SHA-256 为 `4627ff33534e895169837fe0ffed037a65d0eb488e0b6a364c52ac0ef8116a15`。逐成员 CRC 检查通过。490 项解压合计 17,515,959 字节，其中 CFR Java 161 份、映射 161 份、javap 文本 161 份、Procyon Java 6 份、Vineflower Java 1 份。内部 private 目录名没有访问控制作用。

包内包含全类反编译和反汇编内容。公开再分发许可 UNKNOWN，存在完整实现公开传播风险。建议确认权利与授权后再决定是否迁往受控存储、改用本地再生成及单独处理历史版本。保留当前历史证据，未删除或重写。

阶段 B 仅审计相对 PR #13 合并提交的新增文件。tooling/audit.py 检查暂存路径和扩展名、UTF-8、符号链接、常见密钥模式、原始 JAR 及 463 个文件和历史压缩成员的同内容哈希。唯一 Java 文件为自写注册探针。日志保留通用环境路径和测试账号 OraLab。新增文件没有原始 JAR、材质、完整反编译源码、私有附件或实验世界。自动检查仅覆盖上述模式。SHA256SUMS 排除清单自身。

从本目录运行 `python tooling/audit.py` 可复核暂存区或干净的阶段 B 提交。检查范围固定在本阶段基线。
