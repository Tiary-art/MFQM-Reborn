# R2-B1 P0　第三人称镜头、第一人称遮挡与挖掘目标

目标环境为 Minecraft 1.20.1、Forge 47.2.0、Java 17。基线为已合并 R2-A 流体修复的 main 提交 `b27230e`。可安装公开包位于 [deliverables/r2b1](../../../deliverables/r2b1/)。私有材质版使用仓库原有的本地构建脚本，随版本输出到 `local-original-assets/r2b1/`。

## 问题定位与修正

1. **第三人称。** 1.20.1 的 Camera 在前视和后视设置方向后都调用 getMaxZoom，从眼部周围发出八条 VISUAL 射线。旧现代版从实体碰撞几何继承视觉形状，普通流沙的实体碰撞为空，泥浆的碰撞又随坑深变化，因而镜头会穿过材料。可选材料现为 VISUAL 提供边界面。眼睛在里面时射线可碰到出口面，接近 1.7.10 对块边界的求交。方块轮廓单独用于 OUTLINE 射线，原有实体碰撞和泥浆承托计算继续用于实体运动。[视觉边界](../../../forge-1.20.1/src/main/java/art/tiary/mfqm/physics/MaterialCameraShape.java) · [材料形状](../../../forge-1.20.1/src/main/java/art/tiary/mfqm/physics/SinkingBlock.java)
2. **选择与实际破坏。** R2-A 的 getShape 在实体眼睛进入本格时直接返回空。现在客户端 GameRenderer.pick 与服务端 Player.pick 均获取本格真实轮廓。原版距离检查、工具及游戏模式处理继续生效。服务端额外在开始/停止挖掘和最终 BreakEvent 检查眼所在的 MFQM 材料确实拦住射线时是否仍收到远格目标。允许取消旧挖掘动作；普通水、岩浆和其他模组没有全局射线钩子。[服务端验证](../../../forge-1.20.1/src/main/java/art/tiary/mfqm/physics/EnclosedMining.java)
3. **逐类处理。** 泥浆和湿泥炭未着地时无挖掘进度；普通、松软流沙未着地时按各自原版的微小进度处理。临时肉洞与吞噬洞原版边界为空且不可破坏。可选液态沼泽源可拦截选取，但生存下不能挖掉；两种液态泥潭也可选中流动态。酸液和 SinkyLiquid 对普通无流体选取射线保持穿透。桶沿用自己的流体命中入口。苔藓的向下延伸边界、网的顶层高度与剪刀分支独立处理。49 类材料的原版实测数据分别列出，包括有向的面图标、着地与未着地进度和 metadata 1 选取。[逐类表](ORIGINAL_MATERIALS.csv)
4. **第一人称。** 原遮挡根据独立相机位置和三个硬编码纹理画半透明图层。现依据玩家插值眼位、旧版 -0.2 格采样、原遮挡名单及苔藓/液体位置修正来判定。只在第一人称非睡眠时绘制，从当前方块状态的烘焙底面取图（若模型不提供底面则回落到该模型的粒子图标），流体使用当前静态图标和染色；背衬为黑，RGB 乘 0.1、alpha 为 1。按 F1 隐藏 HUD 仍保留遮挡；客户端实帧分别在 HUD 开启、隐藏时取样。没有更改用户视角设置。原版 RenderOverlay 的图标参数通常为 side 2，苔藓例外为 side 1；在泥浆和两种核心流沙中，原版实测这些图标与底面相同。对于蜡等上下侧面不同的材料，本次遵照任务明确要求选底面，不能把这一差异记作逐面原版一致。[实际渲染入口](../../../forge-1.20.1/src/main/java/art/tiary/mfqm/client/MaterialView.java) · [1.7.10 渲染证据](../../../research/task-001/evidence/CustomRenderOverlayEvent.analysis.txt)

## 游戏对照

原版测试在独立 1.7.10 Forge 实例中加载原始 JAR，关闭原模组的“强制第一人称”配置以便分别测量两个第三人称视角。使用真实世界射线、原版玩家对块硬度、EntityRenderer 的摄影变换及原版渲染事件。原版数组与侧面图标在本地取证，仅提交数值与图标标识。现代联机测试用打包后的模组连接独立 Forge 专服，在生存模式测试。

| 场景 | 原始 1.7.10 | 1.20.1 公开版 |
|---|---|---|
| 后视 / 前视遇到泥浆墙 | 从空场的 4.000 格缩至 1.505 格 | 两个方向均为 1.507 格 |
| 眼睛在泥浆中心附近，后视 / 前视 | 两个方向均在 0.517 格处截断 | 两个方向均在 0.520 格处截断 |
| 外部、浅陷、深陷 | 穿过材料可选轮廓会命中该格；松软流沙表面以上的水平射线可命中后格 | 外部命中前方泥浆；脚部在普通流沙而眼位在空气时可见草方块；深陷命中眼所在泥浆 |
| 第一人称泥浆遮挡 | 原版绘制后读取的像素 RGBA 为 6,5,3,255；前后第三人称均保持原对照底色 | 公开版实际帧取样区通道范围 5–6，保有纹理层次，公开包使用 Minecraft 自带泥浆纹理 |
| 在泥浆内挖掘 | 原版生存挖掘控制器完成破坏，泥浆消失、远处草方块保留 | 生存客户端发起并持续挖掘；专服确认眼所在格成为空气，三格外草方块保留；服务端记录远格 START、STOP 均被取消 |

两代引擎的八射线取最近距离有毫米级差异。这些数值表示相机到眼位的距离。玩家已被多格材料完全包围时，镜头停在最近的本格边界，不会越过整片材料另找空位。[原始客户端日志](../../../deliverables/r2b1/logs/original-client.log) · [公开版联机客户端](../../../deliverables/r2b1/logs/online.log) · [专服](../../../deliverables/r2b1/logs/dedicated-network.log) · [公开版第一人称实帧](../../../deliverables/r2b1/mud-public.png)

为验证纹理方向，另用仅含 JSON 的资源包把泥浆底面改为原版红石块，顶面、侧面及粒子图标改为青金石块。遮挡实帧取样区平均 RGB 为 (13.93, 1.75, 0.00)，确认显示暗红色底面。隐藏 HUD 时亦得到相同的通道范围。此资源包单独提供，仅用于复测。[双色模型对照包](../../../deliverables/r2b1/bottom-face-test.zip) · [游戏实帧](../../../deliverables/r2b1/mud-face-test.png) · [像素校验](../../../deliverables/r2b1/logs/bottom-face-pixels.log)

## 构建与复测

在 `forge-1.20.1` 下执行 `./gradlew clean test build reobfR2aFixtureJar runGameTestServer`。50 项必需 Forge GameTest 和 46 项 JUnit 通过。独立测试模组用原版测出的目标作为预期，对现代全部 31 类 SINKING/VISCOUS 材料运行外部、内部、靠近顶面的三条射线；另外比较着地允许性、悬空进度及各液体流动状态的命中。酸液在原版普通射线下不可选，单独记录，未据其直接硬度调用结果放开生存挖掘。[原版探针](../../../reconstruction/tooling/r2b1/LegacyPickProbe.java) · [Forge 对照用例](../../../forge-1.20.1/src/r2aFixture/java/art/tiary/r2afixture/OriginalPickCases.java) · [最终构建日志](../../../deliverables/r2b1/logs/final-build-games.log)

运行联机用例须使用隔离测试存档与名为 R2Audit 的测试角色，在专服及客户端分别安装公开 JAR 和单独重混淆的 r2a-fixture.jar，并传入 `-Dr2afixture.pickScene=true`。该场景会清理主世界 (20,151,20) 附近的测试槽。初次测试错误地将孤立泥浆当作深池，旧站点无法满足眼部浸没前提。当前深池使用 depth=3 和周边连续泥浆；套件断言读取客户端实际眼位与命中格，落地、镜头、真实破坏和服务端状态均有日志。先前要求跳过本格的旧测试也保留失败记录，现改测“本格命中、移除后能选远墙”。

**覆盖边界。** 当前方块状态无法表示的全部旧 metadata、可选维度/材质集成、全部工具的掉落概率、第三方着色器及 Windows 尚未逐项验证。原版与现代测试采用可比的代表位置，未测连续任意角度和每一类材料的全部视角组合。现代整体验证限定在记录的交互、存档与回归用例。

## 交付与回归

独立专服实测了升级存档：0.2.1 保存 13 族流动态，0.2.2 重启后 13/13 格均能借原满桶重新放置；55 个已放下的变体与先前专服记录逐项相同。另在 GameTest 中重跑全部 728 条水流对照、三种核心材料的既有运动与接触用例。运行时注册表和 153 个创造栈均与上一版一致。[存档写入](../../../deliverables/r2b1/logs/old-save-write.log) · [重启读取](../../../deliverables/r2b1/logs/migrated-save-read.log)

私有材质版也已在隔离的客户端和专服完成深池测试。实帧采样区通道范围为 3–8，实际挖掘移除本格并保留远处草方块。一次私有客户端启动在 Forge 的启动窗口初始化阶段退出；保留该次失败日志，重新开服并启动客户端后按同一场景复测。私有截图只在本地保留。[私有版客户端记录](../../../deliverables/r2b1/logs/private-online.log) · [私有版服务端记录](../../../deliverables/r2b1/logs/private-dedicated.log)

公开包与本地私有版核对了 129 个相同的 class，有本地授权的用户可按复测说明重建私有版。公开 JAR 的 SHA-256 为 `2069f165f14d54dac6d04b8cd7c982a16d314e7daf319e0041b1ab63fd119994`。[产物核验](../../../deliverables/r2b1/ARTIFACTS.json) · [校验和](../../../deliverables/r2b1/SHA256SUMS) · [复测说明](TESTING.zh-CN.md)
