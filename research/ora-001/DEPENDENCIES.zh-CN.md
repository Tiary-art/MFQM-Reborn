# 依赖、事件及执行关系

运行样本使用 Minecraft 1.7.10、Forge 10.13.4.1614、Java 8u514；FML 运行包声明 MCP 9.05。类文件全部是 Java 8 的 52.0 格式。SRG 方法及字段保留原名；展示别名取自 1.7.10 MCP stable_12。未从原 JAR 确定作者当年准确的编译器补丁号、Forge 构建号或 MCP CSV 修订版。47 个经哈希核对的运行库见 [runtime-files.csv](lab/runtime-files.csv)。Minecraft/Forge、Java、Guava、Netty、LWJGL 等外部所有者的引用位置在 [external-owners.csv](ledger/external-owners.csv) 和数据库 reference 中。

**继承与调用。** class 的 super、interfaces 列保留内部名。`calls` 以调用端完整方法键和指令 PC 为主键；`callers` 按符号目标反向查询。虚分派、Forge 事件、反射和动态注册可能引入额外调用者。type_use 区分常量池类引用、签名类型和具体指令操作数。对世界/实体的方法调用按 SRG 别名标记读写候选，未判定副作用保留 CALL_EFFECT_UNKNOWN。单纯字段读写有精确 opcode。

**注册与 tick。** MFQM.preInit 建立 MFQM_REC 网络通道，然后注册接收侧为 SERVER 的 Rope、Hook、Rescue 消息，编号依次为 0、1、2。preInit 内部直接出现 49 处 registerBlock 和 13 处 registerFluid。初始化也将处理器挂入事件总线；MuddyEvent、HandEvent、渲染处理器等有配置或侧别条件。CustomWorldGen 的注册权重为 9999999。可按 PC 查注册位置，按实际注解查订阅者、优先级和 receiveCanceled 参数。[注册调用位置](ledger/registration-sites.csv) · [订阅注解](ledger/event-map.csv)

**游戏时序。** 实验夹具在 FML 的 WorldTickEvent.END 且 isRemote=false、维度 0 时采样。第 1 刻先放置并生成实体，再读初始状态；以后逐次 END 采样。游戏的实体更新、方块接触、定时更新与各订阅回调在同一刻可共同改变世界。END 样本给出净结果及顺序边界。所有订阅者的全序、随机更新与实体接触的先后并未被该实验测出。客户端输入与可视化查询的侧别见实机结果。

**存档与同步。** 实体和玩家扩展属性的 NBT 读写，可从系统 17 查回具体 NBTTag 调用；系统 18 连接消息编码、解码和 Handler。客户端专属注解、isRemote 字段和 server 包引用均单独保存。进入 server 包的调用仅说明 API 依赖，不能自动证明该方法只在物理专服执行。

|运行中缺少的原版可选模组 ID|preInit 读取的配置文件|受影响范围|
|---|---|---|
|BiomesOPlenty|biomesoplenty/ids.cfg|BoP、PBoP 相关配置和生成选择|
|TwilightForest|TwilightForest.cfg|TF 相关配置与维度检查|
|thebetweenlands|thebetweenlands/mainConfig.cfg|TBL 相关配置和生成|
|abyssalcraft|abyssalcraft.cfg|ABC 相关配置和生成|
|nolpfij_wildycraft|nolpfij_wildycraft.cfg|WLD 相关配置和生成|
|nevermine|AoA.cfg|AOA 相关配置和生成|
|ExtraUtilities|ExtraUtilities.cfg|EUD 相关条件|

以上七项均按 Loader.isModLoaded 的确切字符串核对。原代码未在这些检查中指定版本号，精确兼容版本记为 UNKNOWN。mcmod.info 还列出 Biomes O' Plenty；未安装它的专服和客户端均已启动。具体受影响的直接读取或写入方法及偏移见 [兼容标志引用](ledger/optional-mod-impact.csv) 和 [ID 检查现场](ledger/optional-mod-sites.csv)。第三方模组实际加载后的注册、算法与时序仍未测试。
