# DEV-004-R1 单人实验包

**只在临时、未开放局域网的单人世界里试用。** 本轮将旧物理设为默认，保留污渍等视觉开关。上次用户验收仍为 FAIL，R1 待用户复测。只增加本目录，未替换生产源码、注册、存档路径、摄像机、目标选择、氧气或流体扩散规则。禁止上专服、联网或用重要存档。实验包没有实施联网封锁。

## 安装与回退

1. 在独立实例安装 Minecraft 1.20.1、Forge 47.2.0、Java 17。备份原实例。mods 中只放一份 MFQM，取本目录 mfqm-dev004r1-public-experimental.jar，勿装测试夹具。SHA-256 为 `8fa79aa45fb817e37d8b4c2f7d6ca7859c564536bdcc4dad7fceb0b83dd90b4d`。校验用 `certutil -hashfile 文件路径 SHA256`。
2. 要本地私有材质，在此分支的完整源码根目录用 Windows CMD 执行 `dev-004-r1\build-local.cmd "D:\Mods\MFQM-1.1.1.jar"`，将路径换成本人的原件。需要 Python、JDK 17 和 Gradle Wrapper 的依赖。产物在 local-original-assets\dev004r1\mfqm-dev004r1-private-local.jar，替换公共包，勿再分发。无参数构建公共包。实际验证了 Linux 公私构建和私有资源，未在 Windows 执行此批处理。
3. 启动器 JVM 参数建议先用以下一行，勿填进游戏聊天栏。每次更换模式请完全重启，分别用相同布局及初始状态的临时世界。

```
-Ddev004.physics=reference -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.trace=true
```

|physics 值|实际作用|
|---|---|
|legacy（默认）|保留现有现代生产运动路径，独立开启视觉和调试键。无法证明等于用户上次喜欢的版本 B。|
|reference|五种材料有限的无输入垂直入射及部分静止分支，另有 Bog 跳流体保护。超出条件交还旧路径。|
|modernized|DEV-004 的平方阻力与 −0.18 候选，加 Bog 防上游。用于对照，非原版算法。|

旧参数 dev004.motion 不再切换物理。可用 `-Ddev004.materials=quicksand,soft_quicksand,mud,bog,morass` 缩小实验集合，逗号两侧不要空格。排除 bog 同时排除该跳跃保护。coat 控制实验污渍贴合和底面色处理。bubbles 只控制手动气泡。trace 写大量 MOVE 行，测试后关闭。视觉开关与物理独立。

4. 在按键设置找到 MFQM · Debug bubble，默认 B，有冲突请改键。对准五种材料之一的裸露顶面，留出上方空气，单按一次。准星未命中有效材料时尝试脚下格，向上最多查 16 格同类。看快捷栏提示和日志 R1 B。Disabled 检查 JVM 参数，Aim 检查目标，Surface blocked 检查顶盖，Missing top texture 检查资源，already active 请等待。Spawn、DRAW、Pop 分别表示创建、提交绘制及破裂。完全没有提示时先检查包、按键、菜单和控制台。自然气泡未纳入本轮。
5. 保存启动器控制台、logs/latest.log、所用包摘要、参数和输入视频，反馈介质层数与初始高度。回退时退出游戏，移除 R1 和这些参数，换回之前的单一模组包，使用原备份。不要覆盖原档。

## 结果与复现

详见 [实测与证据](RESULTS.zh-CN.md)、[复现流程](REPRODUCE.zh-CN.md) 和 SHA256SUMS。下载 curves.html 后在本地浏览器切换材料、层数及客户端或集成服务端。图内含数据，无远程依赖。
