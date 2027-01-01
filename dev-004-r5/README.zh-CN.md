# DEV-004-R5 普通流沙水平输入实验

仅在 Forge 47.2.0、Minecraft 1.20.1、Java 17 的临时本地单人世界试用。备份实例，退出游戏后移除 R4，放入本目录的公共实验包或本地私有包，二选一。不要在真实存档加载测试夹具。关闭局域网共享。

推荐第一次测试用以下 JVM 参数，重启后按 N 检查 R5、XZ、here 和 applied。站在普通流沙里应显示 quicksand 和 0.2。空气中显示 1 属正常现象。

```
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20
```

只改 horizontal 即可对照，修改参数后重启，无需重新打包。

|horizontal|执行范围|
|---|---|
|r4 或省略|维持 R4|
|temporary|TEMPORARY_APPROXIMATION，仅普通流沙。drag 在 (0,1]，非法值退回 1。默认 0.20 为输入候选，实际速度需测量|
|reference|仅旁路计算 R1 的 metadata 0 首次速度门，trace 日志 R5 SHADOW。全程仍由 R4 驱动，不冒充完整原版运动|

以上新增策略仅用于 legacy。原有 dev004.physics=reference 或 modernized 保持原先行为。若自定义 dev004.materials，需包含 quicksand。日志可以搜索 R5 INPUT，记录玩家刻、材料、修改前后横向与前进输入。关掉 trace 可减少日志。

Windows 私有构建需要完整分支、JDK 17、Python 和本地原件。在项目根目录 CMD 执行

```bat
dev-004-r5\build-local.cmd "D:\Mods\MFQM-1.1.1.jar"
```

输出在 local-original-assets\dev004r5。仅供自己使用。回退先退出游戏，换回 R4 JAR 并移除新增 JVM 参数。遇到异常请保留 logs/latest.log、启动参数、通道尺寸、起止点、液面、脚底高度、输入、装备及每轮时间。

[结果与限制](RESULTS.zh-CN.md) · [原版证据](EVIDENCE.zh-CN.md) · [49 个对象的处理清单](materials.csv) · [复现](REPRODUCE.zh-CN.md)

公共包 mfqm-dev004r5-public-experimental.jar 的 SHA-256 为 `a41dff1fe518d19734968b92025aa09ac089d4fee647cc628a36f05acd6b82c1`。与 R4 同为一个模组，只可装一个版本。正式构建不使用这份 init.gradle。
