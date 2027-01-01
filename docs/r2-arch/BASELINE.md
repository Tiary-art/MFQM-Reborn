# 冻结基线

用户在任务书中确认 P1.1 遮光和水冲刷修复生效。本轮取 PR #9 合并分支 r2b1-mud-prototype 上的 28b1f1bd02f77b3acc2ae43417b03b3604cf22dd。其树与已交付的 65dea9c 一致，main 当时为 e80fee7。已核对仓库内公开 JAR 的 SHA-256 为 ad91ee76ee6e61a67d6706c7eabfe907e9cf279f9d15850e5e55ae19dbfbc2cc。没有取得用户 Windows 私有包的逐字节哈希。原有两个未跟踪的 Forge 本地日志保留。

冻结现有水桶/自然流体目标契约、保护事件、边界、含水与掉落，保留独立的光照、物理碰撞、选取和相机接口。保留网络 V2、旧污渍迁移、资源包选择、原有方块 ID 和物品栏编号。基线已有 53 项单测、54 项服务端 GameTest、196 项原版水和 728 条扩散对照，以及真实客户端光室、选取、污渍和双端证据。本轮回归结果另列。[P1.1 对照](../r2b1-mud-p1_1/COMPLETION_REPORT.zh-CN.md) · [交付和工作区记录](../../deliverables/r2-arch/logs)
