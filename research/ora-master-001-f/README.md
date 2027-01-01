# ORA-MASTER-001 F · 视觉、气泡与声音

ORA-F_STATUS = PARTIAL。基线 3f097af8ca8cabe58a45a0e7a8fdf7ab6b02d553，#17、#18 已合并。仅研究增量，不改现代工程。摄像机、眼部与污渍详见 [VISUAL.md](VISUAL.md)。

## 证据级别与进度

- E 的 5049 个引用逐行保留在 references.csv。按优先级单标签分为图形 867、图标 654、辅助非直接渲染 628、声音相关 537、气泡 268、污渍上下文 229、粒子 72、遮挡上下文 24、未知 1770。正则初筛仍有误报，尤其是声音 getter、构造与渲染器内的通用逻辑。
- methods.csv 的 519 个方法为检索集。events.csv 为选定引用。surface-bubbles.csv 提供 49 项方块入口。trigger-context.csv 的 708 个调用附前 160 字节范围内的配置与随机数线索，邻近不代表支配。phase-g.csv 的 201 条生成、群系及结构候选只作入口储备，未启动 G。
- 统计保留 161 类、1955 方法、25971 普通跳转结果、12282 精确内部符号边。coverage.json 仍为静态理解及以上 395、VERIFIED 2、动态归因 87、完整动态 PASS 2、已观察 41。本轮有直接调用和客户端事件证据，未做 PC 分支插桩、方法状态晋级或修改旧台账。
- 原始 JAR SHA-256 2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b。原版运行以客户端 Forge 10.13.4.1614、Minecraft 1.7.10、Java 8u514、Linux Xvfb 1024×768 为准。程序自动启动种子 42 的集成生存世界，测试身份 OraLab。非真人、非远程。没有公开截图、音频、模型或贴图。

## 实机目录与数据解读

每轮独立世界，服务器 END 采样 448 次。客户端帧与服务端计数异步，不用数组下标对齐。每 45 tick 切换场景，把玩家放到 Y148.1，底 Y147，材料层 Y148…150。请求视角 floor(n/15)%3。实际显示与请求可能有延迟。各目录含 game.log、effective.cfg 与 observation.json。保留认证、版本检查、OpenAL 等错误。

|目录|输入与结果|
|---|---|
|logs/player|45 起依次空气、普通、空气、松软、泥浆、Bog、Morass、水、空气。152 个单像素样本、151 次矩阵、17 个声音事件。n318/319 的成对声音与破裂一致，未追到调用者。未量化清洗率|
|logs/timeout|墙体实验首次 180 秒超时，最后看到准备出生区及视距变化，未得到采样，根因未知。保留日志，未计为通过|
|logs/camera、optional|同夹具重试成功及单配置对照。事件前后分别 763、837 对矩阵。视角切换和墙体对照见 VISUAL；启动阶段偶有缺帧|
|logs/bubble|独立直接调用。客户端 n181 确认墙上层为普通流沙，在 (1081.5,151,742.5) 调用 spawnQSBubble。0.4f 未新增实体，有 lavapop；0.401f 实体数 0→1，size 1.789386，liveTime 2220。44 条实体采样中位置相同。最后观察相对时钟 2201，n226 实体数回零，同计数出现 lavapop 和 slime.attack。n225 已切换泥浆，不能单凭消失推断唯一原因。不是自然生成概率验证|

数组首项为类型。server/client 随后为 n、客户端计数、世界总时、Y、眼高、原生与自定义空气、生命、湿润、扩展数据、无敌标志、纳秒时间。pixel 为 n、客户端计数、请求视角和 GL(300,180) 的 RGB；非整帧截图，不推断图标绑定。matrix 为相同前缀加模型视图矩阵平移 XYZ；before/after 在 XYZ 前多实际视角与强制配置。sound 为 n、客户端计数和 PlaySoundEvent17 名。pre/post 为 n、音量、实体数、纳秒；live 为 n、计数、实体数、纳秒；bubble 为 n、计数、XYZ、size、liveTime、起点与当前 Sys 时间。帧计数取 ClientTick，多个渲染帧可能同号。Silent Mode 仅证实分派，不证明用户听到声音。

## ORIGINAL · 气泡路径

MFQM 2442–2560，EntityBubble、RenderBubble，ClientProxy 95。这里 U 表示每次独立调用 nextFloat，R(n) 为 nextInt(n)，保留调用顺序。时间按 Sys.getTime 计，不把数值直接当世界 tick。

- spawnQSBubble 客户端分支，配置 QSBubble 开且 vol>.4 才生成实体并返回，尺寸 2.5−1.75U，寿命 floor((1000+R(500))×size)。关且超过阈值时改发 3 个 blockcrack。未走实体返回的客户端路径还播 liquid.lavapop，音量 vol+.25U、音调 .25+.5U。
- 身体气泡在实体附近选点并复查材料，meta −1 时读取现场值，按 surfaceY 放置。尺寸 1.25−.5U，随机延迟版 R(20)×100。溺水入口排除非活体状态与玩家无敌，世界时间整除 48 且 R(2)=0，再循环测试 i<4+R(6)，每次条件可重抽；尺寸 1.25−U，延迟 i×100+R(40)×100。stick 深层取 4+R(6)，浅层覆盖为 2+R(3)，延迟 i×200+R(10)×100。尝试次数不保证成功数。
- 客户端实体构造向上检查 0…5，找到非阻挡且非液体空间则将坐标提高 i、起点延后 400i，异材及非零流体层可取消。每 32 世界 tick 校验下方材料。模型在延迟前不画，用面 1 与实体 meta、地点颜色 ×.75、alpha .9。令 t 为经过时间/寿命限到 [0,1]，g=1−2^(-4t)，横纵缩放分别 .03125×size×g 和 .025×size×g，另有纵向平移。视觉上浮与实体速度分开。
- 超过寿命时循环 i<3×size 发带方块 ID、meta 的碎片，随后 liquid.lavapop（.5+.25U，(.5+.5U)/size）与 mob.slime.attack（.15，(1.25+.5U)/size）并结束。实体、模型、粒子和声音共同组成该效果。

## ORIGINAL · 声音与条件

sounds.csv 从全库提取 483 个播放候选，469 个有字面量候选。按同方法、同符号、同数量的 CFR 行序关联 PC，标为 CFR_ORDER，仍可能受反编译重排影响。列中 U 是对应随机调用，末尾布尔量是可选播放参数。14 个动态名或未对齐位置保留 UNKNOWN。自定义 sounds.json 两事件 morefunquicksandmod:mob.bee.say、mob.bee.hurt（EntityBee 叫声、受伤及死亡返回路径），与原生复用音分开。工具、陷阱及生物依调用者查表；未完成所有间接封装、冷却及条件复核。

BlockMud.func_149670_a 377–412 的局部事件门为时间整除 128，或移动且整除 max(floor(movCof),1)，或跳跃且整除 8，或 splash。进入后 splash 且 kof2>1.5 发游泳音，玩家 1/3 尝试两次延迟身体气泡；非 splash 移动时 1/2 发 silverfish.step，另 1/7 尝试一次；跳跃发 slime.attack，玩家 1/5 尝试三次。静止经 1/5 再以 1/5 选 water，否则 silverfish.step。mtd>2 且整除 32 再过 1/20 才调用普通身体气泡。这些是局部条件概率，前置实体分流及生成失败均会影响总体结果。

原生 Entity.move PC1458 更新下落状态，1867 涉及步行音，1887 触发方块接触。MFQM 某些路径会清 fallDistance，例如 Mud 373。不能由清零推出早先的落地声音已被取消。应在现代端关联首次接触、落地前后 fallDistance、支撑面、声音来源和连续 move 序号，只消除确定的重复触发。具体异常来源 UNKNOWN。

## 复现和恢复

本目录运行。使用已有 ORA-001 私有运行目录和授权原件，依赖 B 的哈希校验启动器，设置 DISPLAY、JAVA8、JAVAC17、ORIGINAL_JAR、RUNTIME。传入的目录必须不存在。

```bash
run_probe() {
  name=$1
  shift
  python lab/run.py --client --java "$JAVA8" --javac "$JAVAC17" --runtime "$RUNTIME" --jar "$ORIGINAL_JAR" --out "/tmp/$name" "$@"
}
run_probe player --first
run_probe camera
sed '/Force camera/s/=true/=false/' /tmp/camera/effective.cfg >/tmp/optional.cfg
run_probe optional --config /tmp/optional.cfg
run_probe bubble --bubble
python vanilla.py "$RUNTIME"
python index.py
sha256sum -c SHA256SUMS
```

vanilla.py 使用 jawa 2.2.0。index.py 默认验证归档样本，重测请在独立副本用新结果替换相应 logs 子目录再生成分析，勿覆盖归档。时间、帧数、随机尺寸和世界完成时刻可变。公开审计在本分支仓库索引与交付一致时执行 python audit.py。对基线差异逐文件查路径、UTF-8、签名、原始资源摘要及历史压缩包成员，无新增二进制或完整反编译源码。历史 source-and-disassembly.zip 仍含反编译资料，建议限制分发，本次未删除或重发。

下一次从 trigger-context.csv 的条件支配关系、混合边界和实际纹理绑定追踪开始。右键、主动挣扎、特殊生物、皮肤及装备远端渲染、自然气泡概率、原生落地音归因尚未闭环。可先制作资源选择器与摄像机回归夹具，不批准替换生产渲染。G 仅入口索引。
