# DEV-003 玩家和渲染实验报告

DEV-003_STATUS = PARTIAL。PLAYER_EXPERIMENT_READINESS、VISUAL_PROTOTYPE_READINESS 均为 CONDITIONAL_READY，仅限本地一次性世界。USER_TEST_JAR_READINESS 与 PRODUCTION_SWITCH_READINESS 均为 NOT_READY。

## 范围与继承

分支起点 3f097af8ca8cabe58a45a0e7a8fdf7ab6b02d553。核对时 #19 (6585d2e17fc6638becd598dc7fc4358e12177a6b) 与 #20 (2e1f1236a13759cdfc4860c3156e7766d51dbfd9) 都未合并。已分别核验 15、40 项清单及 #19 的存档差分、#20 的公开审核。引用其 difference.csv、boundary 第三移、VISUAL.md、触发和表面索引，不把这两个分支的代码混入本次 PR。沿用 DEV-001。未重复五组猪单点实验。现代数据未写入 ORA 台账。

所有变更位于 dev-003。init.gradle 只对显式实验构建复制现代源到 build/dev003src，注入实验所有权判断，增加独立资源与分类器。普通构建不含 dev003 或 move.js。仅在集成服单人所有者、世界目录 D3Scratch、明确开关和五材白名单下创建场景。实验会改变方块、传送玩家、驾驶并退出进程。严禁在重要存档运行。多次进入同 JVM、多人、远程包、区块卸载以及异常中断恢复未经验证。

## 已运行的现代客户端

Linux Xvfb，Java 17，Minecraft 1.20.1 Forge 47.2.0，实际加载重混淆实验构建，自动按键驱动 LocalPlayer 和集成 ServerPlayer。非真人，非远程。实验使用 P6 测试世界副本，Y186 石底，187…190 四层，9×9，X 偏移≥2 换为下一材料。每组 125 个服务端玩家 END 采样槽。1 时设置 Y194 后自由下落；29…47 前进，42…51 跳键，52…59 潜行，60…71 前视，73 传送深层，75…89 前进加跳，96 后回背视，101 传送出界。按键不等于每次都成功起跳。深陷和出界是夹具重置。模拟外力分别请求横向 3、向上 2、向下 5 格/tick。按真实采样时刻触发，非真实工具。

- first.log 保留第一版默认宽臂，夹具有遗留遮罩，缺 r2afixture 映射和音频设备，且当时直接跳过了 SinkEngine.settle，不能用作氧气验收。船只驶出池边后下落。首轮不是最终版本可比基线。
- player.log 是修正后的 slim，补齐旧夹具、使用 OpenAL 空输出，保留 settle 中的生理处理。control.log 使用相同设置，额外开启 resetControl，匹配服务端设定的传送目标才清本地 fallDistance。保留 D3 结构化原始行，非启动器全量输出。认证服务不可用，离线身份成功进入游戏。
- 日志前缀依次为侧、夹具计数、世界时间、UUID、事件。MOVE 含线程移动号、原始请求、送入原生的位移、AABB、候选材料与 BlockPos.asLong、位置、速度、fallDistance；END 同号。INPUT 为客户端 END 记录的按键和视角，作用于后续运动。ticks.csv 相邻结束样本之差包含 RESET，不应用作自然速度均值。moves.csv 的 residual 为请求减实际结果，可能含裁剪及其他原生处理。客户端与服务端通过场景、时间、身份关联，不存在一一对应的跨端移动号。
- 玩家轮 961 个客户端结束样本，954 个服务端样本，2926 对原生 move，未配对 0。含玩家、服务端和船，不能都计为玩家 tick。关停时重复 COMPLETE 不能重复算实验。对照轮 2903 对。主轮观察到 5 个多材客户端移动。检测用膨胀单位格与包围盒中心线，保守取一次最强约束，不重复乘每格阻力。未对非整格、转弯、碰撞后的分段剩余位移完成重扫。高速候选命中不代表实际穿过了每格。

## 运动决策和阻塞

MODERNIZED 原型沿用 #19 五个候选常量，以 f=材料系数/(1+非负深度)² 缩放运动，向下截到 −.18。仅在五种默认放置场景试验，不宣称 old meta、特殊装备或随机路径等价。实验所有者不再进入 MotionRuntime.prepare 和 jump 调速，服务端跳过额外 reconcile、setDeltaMovement 与速度修饰；客户端在原生 Entity.move 入口写入一次，保留原生重力、碰撞及服务端位置包。其他来源仍需追踪，不能作为服务端权威方案。未实现网络防重放。超大或非有限客户端请求拒绝，未加载区域不作穿越许可。外力与自主位移共享检测，未经过真实插件鉴权。没有引入第三方代码。

|场景|候选接触移动|最负实验 Y|请求与实际相差超过 1e−6|
|---|---:|---:|---:|
|Quicksand|115|−.16542|0|
|SoftQuicksand|109|−.18|0|
|Mud|108|−.18|25|
|Bog|109|−.16293|10|
|Morass|107|−.18|57|

统计按夹具时间窗，不按单一主材。15 次模拟请求，真实移动有裁剪；需要排查 Morass 支撑及残余路径。FOV getter 的 961 个样本均 1.0，未测最终相机投影。氧气最低 299，水洗与材料接触尚未分离，不能认定窒息、装备及重生通过。

**负向回归**：player.log 第 293 槽，移动 302，泥浆支撑前客户端 fallDistance=16.923506，触发 big_fall、mud.fall、随后 hurt。safety.py 对此原样报 FAIL。control.log 17 次传送均确认目标，293 槽移动 297 的值变为 3.4990637，改为 small_fall、mud.fall，仍有 hurt。Morass 另有 small_fall、gravel.fall。重置残留可解释部分异常，不应取消所有落地音。仍需在无传送连续自然进出场景验证是否真的受伤、抽搐和回弹。

船只使用已有 BoatMotion 及原生驾驶，未强制写坐标或声称接入 #19 弹簧。水洗后重新布置普通/泥浆池并投放 Boat。268 次服务端采样，登船前 50 次高度均 190.6346828559684，44 次有乘客，转向约 −119.23°，末次无乘客。未覆盖所有介质或长期载人平衡。

## 视觉和声音

- Bubble.java 保留 .4f 严格阈值、尺寸、随机寿命、延迟及增长公式。Sys 时间按本次原版 Linux 时钟近似毫秒，用单调纳秒转毫秒，非游戏 tick。主轮确定性每池各尝试一次 .401，共 5 次生成、5 次破裂，分别有 35/70/57/99/36 帧绘制提交。检查源 BlockState，模型以顶面 sprite、地点色 ×.75、alpha .9 和原增长平移绘制。当前为面向相机的四边形，非完整立体模型。碎片数量及两种破裂声音按 F 顺序提交；实际音频输出为 null。身体、stick、溺水延迟只做离线测试，未还原全部前置随机调用和垂直寻面。自然概率、右键、挣扎未验证。
- Client.face 独立查询实际方块烘焙面和流体 still。EYE 日志分别得到 sand、red_sand、mud、water_still、mud。第一人称继续走既有 MaterialView 黑底和变暗路径，保留前后视角及原生 pick 观察，没有接管正式渲染。未做全屏逐像素不透明度、视角瞬穿与真实破坏包验证。
- 使用现有 SurfaceMap、PixelSkin 的实际模型 UV、姿态、第二层透明检查和动态纹理，隔离改动将 MaterialBrush 切到底面、颜色乘 .75，保持 alpha 255。slim 从 0 到峰值 1568 个遮罩像素，620 时 1568、650 时 0。940 采样累计 978432 个候选像素、432.56 ms 采样时间，非 GPU 帧耗时。日志中 opaque 仅代表对应纹理 alpha，不证明颜色正确。水中清除已观察，逐步清洗、接触即时性、宽臂干净起点、卷须过滤及远程观察仍需验证。
- 表面研究继承 F。Morass.Breaking 是实际 meta 9 或 Mire 10 替换，MoorGrass 右键 5→4 属服务端状态变化。SoftQuicksand 顶图随 meta，Bog 侧/顶分离；动画配置独立于状态。Mud 的随机声音与身体气泡不证明方块写入。未将所有表面变化模拟为粒子。

## 复现与审计

```sh
bash dev-003/verify.sh
python dev-003/safety.py   # 历史负例预期退出 1
(cd forge-1.20.1 && gradle --offline -I ../dev-003/init.gradle jar)
(cd forge-1.20.1 && gradle --offline clean test build -Pphase7GameTestDir=run/dev003 runGameTestServer)
(cd dev-001 && gradle --offline -PcachedJunit test --rerun --tests '*ReplayTest.ordered' --tests '*ReplayTest.tools' --tests '*ReplayTest.contracts')
python deliverables/r2a/tools/build_private.py --jar "$ORIGINAL_JAR" --offline --verify-only
(cd dev-003 && python audit.py && sha256sum -c SHA256SUMS)
```

研究复现实验需另建本地客户端实例，复制可丢弃且已正常加载的测试世界为 D3Scratch，加入实验分类器构建，移除同 ID 普通包。原 P6 世界需对应测试夹具。Forge 47.2.0，Java 17，使用 --quickPlaySingleplayer D3Scratch，JVM 参数如下。归档日志用标准输出筛选行首 D3。结束后关闭进程、移除实验包并删除临时实例，勿将存档带回正式环境。

```text
-Ddev003.disposable=true -Ddev003.motion=true -Ddev003.bottom=true -Ddev003.bubbles=true -Ddev003.pull=true -Ddev003.materials=quicksand,soft_quicksand,mud,bog,morass -Dmfqm.pixel.trace=true -Ddev003.quiet=true
```

对照加 -Ddev003.resetControl=true。没有用户测试包，未提供实验版安装器或 Windows 私有实验包脚本。既有生产私有流程仍在 deliverables/r2a/tools/build_private.py。默认 clean build、53 项单测、62 个必需 GameTest、DEV-001 三组回放/契约、既有私有版 377 项及 159 类字节一致性检查分别见 logs。GameTest 的公钥和配置跟踪错误保留。未运行现代远程专服或真人联机。下次从 control.log 的 297/520、Morass 裁剪和双端输入序号继续，不批准生产切换。

公开审计只允许独立目录文本和数值证据；历史 source-and-disassembly.zip 仍有分发风险，未复制。SHA256SUMS 逐文件列出变更。
