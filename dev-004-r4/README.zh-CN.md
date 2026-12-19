# DEV-004-R4 第一人称遮挡与呼吸覆盖

独立单人实验，Minecraft 1.20.1、Forge 47.2.0、Java 17。只在一次性单人世界使用，关闭局域网共享。退出游戏，备份实例，移除旧版 MFQM，只放入本目录的 mfqm-dev004r4-public-experimental.jar 或自己构建的 R4 私有版，不要装夹具或同时装两个版本。

公共实验包 SHA-256 为 `78a31f9b0c525ec5bf93ee1e8c7e6eb8a4dafa39185c7b91179415febc405314`。

在启动器 JVM 参数中保留以下 R3 组合，重启后按 N，确认版本为 R4。

```
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true
```

本包自动采用呼吸点遮挡，无需新开关。B 仍是手动气泡，气泡日志沿用 R3 前缀。私有构建需要完整分支源码、Python 和 JDK 17，在 Windows CMD 的项目根执行：

```bat
dev-004-r4\build-local.cmd "D:\Mods\MFQM-1.1.1.jar"
```

原件路径按实际情况填写。本机输出在 local-original-assets\dev004r4。不要分发原件或私有构建。回退时退出游戏，换回 R3 JAR 和之前的存档副本。

## 为什么旧版提前遮挡

R3 的 MaterialView.draw 在普通 HUD 与 F1 路径都使用 getEyePosition(partialTick)，covering 再把 Y 降低 0.2，某些液体又上调 0.15。固态一般检查轮廓高度，液体只验证在同一个方格，漏掉了实际液面判定。SinkEngine 与 NativeAir 则按 ContactSampler.sample 的 eyes 判定，不使用这些偏移。渲染插值和服务端同步还会让跨界瞬间的显示值与本地几何不同。

右上角或左上角位置不作为证据。工程内 SinkHud 使用服务端快照 immersion，来自 clamp((选中的体表高度 − 脚底 Y) / 当前姿态包围盒高度, 0, 1)，以百分数取整。取到的主材料也可能与眼部单元不同。站立时眼高约 1.62，身高约 1.8。完整方块旧边界为 (1.62−0.2)/1.8 ≈ 78.89%。Bog 源高度 8/9，旧边界为 (1.62−0.2−1/9)/1.8 ≈ 72.72%。这是两个旧现象的推导，代码没有写入百分比。站立无遮挡到覆盖的理论边界约为 90%，其他姿态、混合材料或同步时刻不可直接套用。

## R4 变更

- init.gradle 只在隔离构建副本中将 MaterialView.draw 的位置选择切换到 BreathingView，并更新实验版本文字。其余沿用 R3。通用材质底面、液体静态纹理与色调、黑色不透明底、变暗和第一人称视角限制不变。
- 使用当前姿态的非插值眼位。若眼格实现 SinkingMedium，直接调用与 NativeAir 相同的 ContactSampler.sample(...).eyes()，取眼格材质。比较严格小于有效表面，同类上覆格使内部格填满。流体采用原有 FluidState.getHeight，边缘斜面渲染插值和气泡中心算法不参与生理判定。几何覆盖与空气、药水、伤害、HUD、创造豁免相互独立。
- 非 SinkingMedium 保留原视觉探针，但阻止旧偏移把下方呼吸介质带回来。所有实现该接口的材料以呼吸覆盖优先，包括旧列表外对象，特殊物种和未测材料的表现仍待确认。没有增加迟滞、计时器或再次结算氧气。第三人称和内部挖掘不走这条渲染路径。
- 保留 R3 全部注册和物理。回归范围和局限见 RESULTS.zh-CN.md。用户最终验收待定，未批准生产切换。
