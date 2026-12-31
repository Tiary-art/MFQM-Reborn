# 证据、差异和边界

对照 research/original-phase3/evidence/source 下相应 Block*.cfr.txt 和 research/task-001/evidence 中按类名结尾的 .bytecode.txt。PC 为方法内偏移。基线 ce8daa161473895e0ebf04c68a6c10f7cd59c6d4（#57）。

## A 用户指定替代

旧注册 Bee（ID 111）仅保留历史记录。扫描旧 Block 源与现代注册、生成路径，旧源 new EntityBee 位于 BlockHoneycomb.func_149636_a，现代没有另一个专属蜂生成入口。旧 PC 2 排除非零，10 抽 2，16 构造，46 定位，52 入世界，57 判断精准。dev-012/logs/legacy.log.gz 的生存普通与精准均观察到 EntityBee。旧类、AI、蛋、渲染器后续不移植，不加自然生成。

现代 LegacyVariants.Comb.playerDestroy 在成功移除且可采后执行，服务端非创造只调用一次 releaseBee，中心放置原生 Bee，不设目标，保持默认 AI。是生成尝试，实体加入仍可被拒绝。Forge ServerPlayerGameMode.destroyBlock 的 BreakEvent 取消和拒绝破坏先返回，创造走单独移除路径。客户端预测和爆炸掉落不经过这个成功采集回调。后两类和第三方保护只做静态入口核查。空 1、满 2、过渡 3 都不抽。未改原版蜂箱或 #57 满巢留蜜。

## B 用户指定替代

旧 BlockMoorGrass.func_149691_a 有多张图。#57 公共和私有各只有一套交叉草，没有独立果层或成熟几何。保留现代 stage 0–5 的草面支撑、形状、4→5 成熟和蔓越莓掉落。未重做旧果图。六态共用空选择键。世界交叉面沿用原版宽度和 45° rescale，底部 Y=0、顶部 11，上下 V=0、11。物品的正反面同一采样，GUI 平面，均使用原版 grass 图集、透明裁切和 tint 0。ClientLifecycle 注册世界群系及物品默认草色。appearance.py 在旧 cross 分支之前取同一文件。check.py 在最终包上按行号数组作 16、32、64 标行采样，不改动游戏资源。实际客户端使用未替换的原图。

## C 原版与现代适配

- #57 已有物品与 variant 映射、隐藏格基础材质及轮廓、卷须支撑。LegacyVariants.Sample 按物品编号放置。BlockBlossom.checkVoreHole 与 BlockMeat.checkMeatHole 写入 PC 171、187。旧版 8 个方向在 legacy.log.gz 中逐一实测，撤墙后未留下作用格。现代按两张表分别计算，放置、邻居变化、随机更新重查，液体或可替换位才尝试。肉壁排除酸液。保留受保护标签、事件否决、方块实体、边界、未加载区块防护。写入同步给客户端。旧 LiqFixer 为生成期更新抑制，这里仅处理正常世界，未移植该生成开关。
- BlockVoreHole.checkBlossomNear / BlockMeatHole.checkMeatNear 的旧循环 re=4 会沿用上一坐标比对 10，不能从 10 主动生成洞。现代仅保留确实指向此格的 6–9 宿主，撤掉一个仍可由另一面维持。失去最后宿主清空气，不存储或复原旧液体。直接放入孤格延迟一刻复核，邻变立即复核，随机刻补查，跨区块信息不足暂缓删除，无可确认宿主时不执行新增接触。没有全图迁移。旧 func_149645_b 返回 −1，现代隐藏作用格，宿主仍渲染。
- 两个 func_149670_a 的活体分支含 web、距离 [0.075,0.5) 向心分量、除数 max(5,25k)、纵速处理与清摔落。肉洞另有非活体半径 0.75 分支。现代沿用现有介质接触和伤害入口，新增局部约束、植物洞脚步声。现代以脚高代入玩家坐标，原版眼高基准、负压检测、反长按、全声音和全局物理叠加后的逐刻等价仍未验证。
- BlockMeat.func_149674_a 先抽 25，PC 73、85 验 validForSpread 和 CanExt，103 写源，113 掉落。现代先剔除非下界与缺结构，再检查非固体且不阻挡或可替换。上方 1–4 每层中心加四邻，第 5 层中心。抽中保留腺体，100 刻预约并接受随机刻。旧 DropRandomThing 顺序为骨、箭、金粒、铁锭、金锭、金剑、石剑、煤、凋灵骷髅头，分母依次 10/35/35/45/45/50/60/100/500，先中即停。旧客户端解析 Items 字段见日志。前两种数量 1–3，两剑损耗 4–15。使用现代掉落规则和近似音源。
- BlockSwallowingFlesh.func_149674_a 下移 PC 66，另一分支 PC 128 抽 1000，450 抽四态，454 写卷须，472 预约。旧循环 12 还看中心，已要求空气。现代按曼哈顿距离检查，双格授权后下移，卷须同步状态，沿用现有肉壁与吞噬血肉支撑。未接 AoA 深渊排除或未注册的旧 Flesh。卷须目前公用一套外观，未移植剪取编号、特殊移除声。
- 旧两个 func_149915_a 只给客户端 6–9 初始化随机 phase。TileEntityBlossom.func_145845_h PC 240 查定向范围、305 限制振幅。TileEntityMeat.canUpdate 和两个 Renderer 的 renderBlossom、renderMeat、renderFleshCube 属动态表现。这些字段不决定洞的服务端生存。当前只同步游戏所需方块状态，未增加方块实体或移植振幅动画。诱香花和幼虫不在本轮。
