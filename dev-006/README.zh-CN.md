# DEV-006 · 创造栏和沉陷混凝土单人实验

Forge 47.2.0，Minecraft 1.20.1，Java 17。先备份实例和存档，移出 DEV-005-R1，只放一个公共或本地私有实验 JAR。只用全新临时单人世界，不联网，不开局域网，不要装任何夹具。回退时退出游戏、移出 DEV-006、放回 R1 并恢复添加新方块之前的存档副本。不要用旧版本打开有新方块的存档。

## Windows 构建

在本分支完整工程根目录用 CMD 选择一种方式。第二条要求 Python 3 和本地原版 JAR，原件只读。私有成品不得公开上传。

```bat
dev-006\build-local.cmd
dev-006\build-local.cmd "D:\Mods\MFQM-1.1.1.jar"
```

输出 local-original-assets\dev006\mfqm-dev006-public.jar 或 mfqm-dev006-private-local.jar。预构建包见本目录。私有导入不替换新增的原版混凝土纹理引用。Windows CMD 未实机执行。

## 推荐 JVM 参数

```
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev005.entry=true -Ddev005.acceleration=B -Ddev005.end=5 -Ddev005.power=2 -Ddev005.walk=0.21585 -Ddev005.drag=soft
```

移除旧 dev004.materials 限制。N 查看状态，参数修改后重启。创造模式仅用于取物和搭场，生存模式测试物理。混凝土按 quicksand 进入控制器，保持原来的 dev005.viscosity.quicksand 参数。不要按混凝土注册名另设阻力。

1. 核对 MFQM 自然、人造沉陷、应对措施。检查自然页四种泥浆，人造页的 Sinky Liquid 桶及末尾 16 色，第三页的热巧克力和钩索枪。分别滚动、重开、切换语言、搜索沉陷混凝土。
2. 放置不同颜色并尝试取物、采掘、保存重进。在两层深的白、红、黑和普通流沙通道对照同一段步行与疾跑。测试跨色、静止、上游、贴壁及食物从 7 到 6 再恢复。检查对应颜色的遮挡、污渍与清洗。普通混凝土不应陷入。
3. 调查蝙蝠时另加 -Ddev006.bats=true。将出现前后 BAT6 行、场地坐标、时间和种子一起保存。关闭时移除该参数。诊断只观察，不修改生成或亮度。

[验收](RESULTS.md) · [蝙蝠](BATS.md) · [栈](tabs.csv) · [颜色](colors.csv) · [复现](REPLAY.md) · [校验](SHA256SUMS)
