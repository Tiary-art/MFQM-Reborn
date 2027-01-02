# DEV-014 松软砾石坑试验

基于 #58 合并提交 9ba78b4d2f0d7af8cbc4ed54fda97fae6bc02f49。仅改松软砾石的分态碰撞并注册一个 Feature。地形默认关闭，碰撞修正装模组即生效。开关不依赖 JVM 参数。

## 安装

Java 17、Minecraft 1.20.1、Forge 47.2.0。先移走其他 MFQM。只装 mfqm-dev014-public.jar 或以下本地私有包之一，无新增必装依赖。Windows 解压对应提交，在仓库根目录执行，需 Python 3 和 Java 17。

~~~powershell
.\dev-014\build-local.cmd "$env:USERPROFILE\Downloads\MFQM-Original\[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar"
~~~

输出 local-original-assets\dev014\mfqm-dev014-private-local.jar，仅限本地。无参数生成 public。本次交互无需额外开关。沿用 #58 参数，重启生效。

~~~
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev005.entry=true -Ddev005.acceleration=B -Ddev005.end=5 -Ddev005.power=2 -Ddev005.walk=0.21585 -Ddev005.drag=soft -Ddev007.maid=true -Ddev007.skins=true -Ddev007.ysm=true -Ddev007.ysmTrace=true
~~~

## 在普通世界验证

1. 仅用于一次性新存档。在建世界时进入“数据包”，把同目录的 **mfqm-dev014-worldgen.zip** 放到数据包文件夹并点箭头启用。不要解压出额外父目录，也不要把 ZIP 放进 mods。选默认世界类型、生成结构开启、允许命令，种子填 `42`。测试期间关闭其他地形包。可选 `-Ddev014.trace=true` 仅开启日志，不控制生成。
2. 用 `/datapack list enabled` 核实包名。先旁观，等待周边生成。下列命令每行单独复制。

~~~
/gamemode spectator
/execute in minecraft:overworld run tp @s -27618.5 104 16234 0 70
~~~

3. 查看中心附近的重叠椭圆、浅色砾石边和低处软砾。F3 核对 `minecraft:gravel`、`mfqm:soft_gravel[variant=0]` 和 `variant=1`。以方块状态为准，公共占位材质可能相近。旁观飞入侧壁查看分层。切回生存前先落到安全岸边，清空装备和药效。普通砾石为整格，0 态脚底约下沉 0.2 格，1 态无本格硬支撑，下面的格仍可托住。避免在深坑内直接切生存。
4. 站稳后用普通铲采 0 态应拿到普通砾石。采 1 态应得砾石、泥土或沙之一，另有黏土球。分别再用精准采集铲应保留对应态。可从侧面挖空样块下方，观察是否随更新下移，勿预设整片塌方。将测试样块另放在远离水的隔离坑旁接触岩浆，检查是否转普通砾石。勿在重要世界测试。
5. 留一块金块作为标记，存退重入。另建同种子普通世界，保留模组但不选包，传送对照。停用包请在世界关闭后备份并移除测试数据包，重新启动并核实列表。不会撤销已生成区块。完整回退用测试前备份。

## 台账用法

[证据和差异](EVIDENCE.md) · [实测](RESULTS.md) · [群系](BIOMES.csv) · [地表和条件](CONDITIONS.csv)

- WORLDGEN.csv 有 172 行，包括入口空实现、兼容分支和组合变体。W 编号保留合并后的缺号，不表示有 172 种独立地形。W165 为试点。写入列按写方法与传参提取，不把检测列表并入。@? 表示动态或未解。非试点的群系和配置列是相邻条件索引，有跨分支歧义，不能据此直接实现。部分辅助输出、间接变量和同一入口的嵌套变体仍 UNKNOWN。入口可达性须再按字节码分支核对。未发现独立调用的 generateGravel 不列成场景。
- BLOCK_COVERAGE.csv 共 145 行，旧 49 个注册键与现代 50 个键。按现代 blockstate JSON 键展开，并列旧创造 damage 候选。不是全部运行状态的笛卡尔积。标有场景号只表示该方块在候选调用链中出现，除软砾外暂不推断每态均生成。未匹配自然写入的 8 项中，dev_test_block 为现代测试，temp_meat、temp_vore 为交互格，gas 和 liquid_mire 复核反应与更新来源，chocolate、liquid_chocolate、sinky_liquid 单列人工或兼容来源待查。未匹配不证明绝无生成。
- 下一轮候选依次为 W160 松雪（单类雪盖和净空检测）、W158 幼虫伴网（已能定位生成中心与附属网，先复核网与实体依赖）、W151 蜡树（复用蜡和木材，另查树冠写入边界）。每轮只推进一个，回填两表。本轮未启动后续轮次。
