# DEV-004-R3 自然气泡单人实验

适用 Minecraft 1.20.1、Forge 47.2.0、Java 17。仅在临时本地单人世界测试，关闭局域网共享。保留旧实例，另建测试实例，mods 只放本目录的 `mfqm-dev004r3-public-experimental.jar`。不要叠装 R2、测试夹具或另一种材质版本。回退时退出游戏，移除 R3，恢复旧 JAR 和测试前存档。

Windows 本地私有材质版需要整个源码树（含 R1、R2）、Java 17 和 Python。在项目根目录执行：

```bat
dev-004-r3\build-local.cmd "D:\Mods\MFQM-1.1.1.jar"
```

用自己持有的文件路径替换示例。输出在 local-original-assets\dev004r3，私有版仅本地使用。无参数构建公共版。Linux 已实测两种 Gradle 打包和资源比对，Windows CMD 本轮未跑。

## 启动

在启动器 JVM 参数加入以下整行，完全退出后重启：

```
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true
```

按 **N** 查看版本和开关，确认 local、bubbles、natural/stick 均为 true。最后一个参数用于记录日志，可关闭。自然和长木棍共用 natural 开关，依赖 bubbles。去掉 natural 只开 B 调试。两项默认关闭。游泳和污渍开关独立，物理模式沿用 R2，未切换生产物理。自然效果仅观察玩家和 32 格内的原版 Mob，材料白名单独立于物理选择。

1. 在开阔的普通流沙池自然走入、下落、移动或让猪进入，等候数秒。不要按 B。气泡有概率，单次不出现属于可能结果。深陷耗氧测试仅用可丢弃角色。
2. 主手拿长木棍（可用 `/give @s mfqm:long_stick`），在 5 格内瞄准露天普通流沙或 Bog 右击。泥浆要求有效深度值大于 2。仅模拟气泡交互，未复原探杆实体、测深反馈或耐久。松软流沙和 Morass 不追加自然或木棍气泡。
3. **B** 是五材料手动对照。用两层池测试，在等待期间盖住池面或挖走来源。观察 logs/latest.log 或启动器控制台中的 R3 标记。反馈时附材料、操作、版本、N 状态和脱敏日志。
4. 共享系统采用 R2 世界尺寸的 70%，可见寿命取原寿命乘 0.7 向下取整，仅一次。手动 B 新增 0–900 ms 随机等待，属现代调试选择。长木棍随机项也在此范围，后续各个另加序号 × 200 ms；深层还会附加上升等待。并非所有气泡都在一秒内出现。

详见 [调用链](EVIDENCE.zh-CN.md)、[实测](RESULTS.zh-CN.md) 和 [复现](REPRODUCE.zh-CN.md)。视觉及手感需用户验收。
