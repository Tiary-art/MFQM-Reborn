# DEV-007-R1 · 仅诊断 · WINDOWS_PENDING

[Windows 一次测试](QUICKTEST.md) · [SHA-256](SHA256SUMS)

基线 ora-001-original-audit 合并 #35 后 bb15b4a85a70e1152e94ad6d49e7452b499ab77d。仅 dev-007-r1 隔离构建。新功能默认关闭。没有新增 YSM 污渍绘制，不是兼容成功版。

## 静态依据

本地作者发布件 ysm-2.6.5-forge+mc1.20.1-release.jar（Modrinth Zqooxsd2，SHA-256 25b5e902b96f4c298690208f8b433cbc31737c23f87590354dbd86f00207bc8f）。检查 mods.toml、语言键、类引用与 javap -p -c -s 签名。没有在云端运行 YSM 或读取受保护模型。内置 assets/yes_steve_model/builtin/default/models/main.json 存在，不能证明玩家已选择它。

以下 YSM 类前缀为 com.elfmcys.yesstevemodel，PC 为该版本 class 的静态偏移。下列同名方法为 Oo0Oo0o00O00Oo0OOoOOoooo。类名只用于字符串比对，无混淆字段访问。

1. O0oOOo00o0oooOo0OoO0OOo0 的 `(Lnet/minecraftforge/client/event/RenderPlayerEvent$Pre;)V` 检查 isAvailable、玩家身份及配置，PC87 构造回调。其 `(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraftforge/client/event/RenderPlayerEvent$Pre;Lcom/elfmcys/yesstevemodel/o0OOO0o0o0OOo000oO00o00O;)V` 在状态及例外判断后可于 PC50 取消，83 调用专用渲染器。取消可跳过原 PlayerRenderer 图层，不能把任意取消都归因于 YSM。
2. o0ooO0o0ooo000OOO0o0oo0o 的 `(Lnet/minecraft/world/entity/player/Player;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V` PC47 构造事件，55–58 更新候选纹理，66–74 可能提前退出，91 进入父类。公开 getTextureLocation 的桥接 m_5478_(Entity) 仅统计结果是否非空和变化，不能区分缺失纹理或确认皮肤尺寸。
3. OOoo0o0oO000ooO0Oo00OoOo 继承 LivingEntityRenderer。其 `(Lcom/elfmcys/yesstevemodel/o0O0oOooOo0OoOo0oOo00O00;Lnet/minecraft/resources/ResourceLocation;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V` PC3–34 投递 RenderLivingEvent.Pre 并可退出，250–340 有模型和渲染条件，356 准备参数，427 调用绘制候选，596–611 构造 Post。没有证明 MaidCoat 所依赖的 EntityModel.renderToBuffer 或原版附加层会收到 YSM 主体。动画求值、坐标空间和跨帧面身份 UNKNOWN。
4. oo0OOoOOOOO0Oo0O0oo0O0OO 的 RenderType 重载 PC9 可请求 MultiBufferSource.m_6299_，54 调用 ooOOo000OOO0ooO0oo0ooooO 的 `(Lcom/mojang/blaze3d/vertex/VertexConsumer;Lcom/mojang/blaze3d/vertex/PoseStack$Pose;Lcom/elfmcys/yesstevemodel/OOoOoooOOooO0o0000o0O0o0;[F[FIIIIFFFF)V`。后者 PC34–40 涉及 ModelView，92 进入 native。不能从该签名推出所有分支都走 Java 逐顶点写入。未将女仆桥接列为玩家证据。

## 计数口径与下一步

启动时客户端 tick 独立写 START，约每 100 客户端刻、F8 切段和离开世界汇总。每 20 客户端刻最多观察一个世界实体阶段，排除第一人称、菜单、其他玩家和非本地世界。无 YSM 时保留原版对照；非匹配版本禁止采样。只开 ysmTrace 可看启动状态；同时开 ysm 和 ysmTrace 才采样。关闭后挂点直接返回。

- playerPre/cancel/post 对照玩家事件，ysmPre/post 必须是本地玩家及指定 YSM 渲染器，vanillaPre/post 单列。unclosed 表示无配对，不能据此断言没有绘制。每窗口仅取首个匹配的 RenderLivingEvent 对。阶段内计数累积，不要将多行相加。textureRead/change 与上一有效纹理比较，不打印名称。
- hooksBuffer/vertex 是全局方法是否到达的自检。probe.js 在 Minecraft BufferSource 的 (RenderType)VertexConsumer 和 BufferBuilder 的 (FFFFFFFFFIIFFF)V 入口旁观，不更换缓冲、不改参数。限渲染线程及事件区间累计 bufferCalls、fullVertexCalls 和有限 XYZUV 次数。前 16 次各查最多 64 层调用栈，只保留上面两个候选类是否出现的次数。ysmRequestStack、ysmDrawStack 有命中才支持对应 Java 路径存在。区间可能包含手持物、附加层或渲染模组额外 pass，不能视为已分离主体；零命中也可能是其他消费者、优化写入或超出取样上限。
- 下一步需先对照 CLEAN 与 VANILLA 的入口及栈命中，再判断能否从公开接口稳定得到模型身份、像素映射和附加绘制时机。在此之前 surfaceSamples 和 contacts 均 UNKNOWN，overlayDrawn 固定为实际新增绘制数 0。未保存几何、贴图、玩家身份或路径。

## 云端结果

- 检查实际构建的 PixelSkin.firstPerson 独立丢弃缓冲、sample 每刻限制、MaterialBrush 底面与 3/4 变暗、PixelPackets 每批清洗上限 48。audit.py 对比 DEV-007 公开包，原有类逐字节一致。新增探针不写污渍、实体或网络状态。没有注册、原版数据库和生产功能变更。
- 实际 Forge 47.2.0 客户端，使用 DEV-007 TrialFour 测试夹具，不安装 YSM。双开关开启且无 YSM，3 个原版窗口、864 次有限坐标与 UV，0 次 YSM 归因。日志见 logs/windows-format.log（Linux 上测试的输出格式）。新开关均关闭，加车万女仆 1.5.3 默认灵梦，1176 点逐步清零，同皮肤对照 0。两组均记录原玩家 764 条触点。日志经筛选，仅保留测试统计并替换女仆 UUID。旧夹具仅用于回归，不装入交付包。
- 公共 test jar、私有 jar 构建通过，53 个单测通过。Windows 实体机、F8 实际分段操作、YSM 接管和回退、三者同装、私有版客户端、Windows 脚本均 WINDOWS_PENDING。没有重跑 GameTest。没有新污渍算法。SurfaceTrial 的坐标、保持、镜像隔离及按刻清洗仅为合成假设测试，另直接测试 Meter 计数。
- Forge 目录中用 Gradle 8.1.1 离线执行，参数同 build-local.cmd 的三个 -I，公共使用 test jar -x downloadAssets，私有使用 jar 和本地资源目录。另用临时 init 文件把 buildDir 指到内存盘。下列命令在本目录复核。

```sh
javac --release 17 -d /tmp/s7r java/Meter.java tests/SurfaceTrial.java
java -ea -Ddev007.ysm=true -Ddev007.ysmTrace=true -cp /tmp/s7r dev007r1.SurfaceTrial
python check.py
python audit.py
sha256sum -c SHA256SUMS
```
