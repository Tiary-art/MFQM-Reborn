# 安装和复测

本页记录 P5 的历史版本。当前 P6 的下载、流体挖掘规则和 Windows 原版材质版构建见 [P6 安装与复测](../r2-arch-p6/PLAYTEST.zh-CN.md)。

安装 Minecraft 1.20.1、Forge 47.2.0、Java 17。退出游戏，在世界副本上测试。客户端和服务器各自的 mods 目录仅放一份 MFQM。本目录对应的公开成品位于 deliverables/r2-arch/mfqm-reborn-r2-arch-public.jar。stages 目录是历史阶段的独立替换包。无需安装测试夹具。

|场景|复测动作与预期|
|---|---|
|Mud|铺泥池，分别用 depth=0–3 填中心，四周实心、邻边开放、水顶和多层各测一次。有效深度决定 .7/.5/.25/无硬底。生存状态在仍接触硬底时跳起受阻，回到普通地面后恢复。|
|Soft Quicksand|同材叠两层，顶面 .85、下层 filled=true，移除上层后恢复；下方留空、周围无液体，观察随机下落。Soft Ash 物品放下后世界格应显示 soft_snow[variant=1]。|
|Bog|用桶在至少七格宽平石地中央放源，等 130 tick。东西南北距源一格有流体，距源两格无 Bog。另在竖井上方倒入，检查底部和上部源。生存徒手选择源不产生正常破坏进度，空桶仍可回收。|
|Moor|开放场地放 moor，观察其定时成熟为 morass。用 morass[variant=7] 建相邻草层，站立或踏入并等待。已破状态为 morass[variant=9]；后续合格接触变成 mire[ruptured=true]。变体 0 自身站立不会触发原版正 metadata 的破裂分支。只有同层相邻 Morass 可能跟进。|
|持久化与保护|在区块接缝两侧保存 variant=9、ruptured=true 与原有 depth/filled，退出并重开。在相邻区块放箱子、栅栏、红石粉，分别用水和 Bog 验证材质保留与掉落。|
|客户端|用第三人称前后视角经过池边，第一人称进入材料，用手挖正前方。再用两端同版本连接，沾染、水洗并让观察者重新进入追踪范围。|

本地私有材质包由仓库根目录执行下列命令生成。Windows 使用 py 或 python 启动脚本。只在依赖已缓存时添加 --offline。最后一条检查本次本地产物的条目和哈希。

```sh
python deliverables/r2a/tools/build_private.py --jar "/path/to/original.jar"
python deliverables/r2a/tools/build_private.py --jar "/path/to/original.jar" --verify-only
```

回到基线时，先关闭游戏，从升级前的存档备份恢复，再安装基线 P1.1 JAR（哈希见 BASELINE.md）。旧版无法表示 Morass 9 和 Mire 的 ruptured，故回退源码或替换 JAR 本身不足以保留新状态。

下载 PR 工程 ZIP 后也可运行 `python reconstruction/tooling/r2_arch/verify_delivery.py`，逐个核对大小、SHA-256、主包的关键类和两个新增内部状态。

复测图形夹具时在两个相同存档副本中分别使用基线和最终主包。给测试客户端额外安装 mfqm-r2-arch-test-only.jar；JVM 参数 `-Dmfqm.pixel.scene=true -Dmfqm.boundary.room=true -Dmfqm.boundary.cross=true -Dmfqm.pixel.output=/path/to/output` 会在单人世界按相同坐标检查昼夜及单层、双层光室。增加 `-Dmfqm.boundary.pack=true` 可测试已安装的 coating-face-test.zip。把 cross 选项改为 `-Dmfqm.arch.surfaces=true` 可读取全部 Morass、Mire 表面。水洗场景使用 `-Dmfqm.pixel.scene=true -Dmfqm.pixel.p1=true -Dmfqm.pixel.short=true`。本轮同存档光室与水洗复测实际使用 P1.1 已交付的原夹具，新增表面检查使用 R2-ARCH 夹具。
