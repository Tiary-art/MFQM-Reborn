# 复现与恢复

在本目录用 Python 3.11（断言开启），JDK 17 编译探针，JRE 8u514 运行。依赖按[冻结环境准备](../ora-001/REPRODUCE.zh-CN.md)配置，Jawa 读取 Mojang 字节码。传入绝对路径。B 运行器沿用 SHA 校验、隔离世界和 ORA_B_COMPLETE 协议标志，执行的是 C 的探针。种子 42，Forge 10.13.4.1614，MFQM 1.1.1，原始 SHA-256 为 2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b。各轮 effective.cfg 为实际生成配置。

```bash
export PYTHONPATH=/workspace/tools/pydeps
args=(--java /workspace/tools/jdk8u514-b01-jre/bin/java --javac /workspace/tools/jdk-17.0.21.1+2/bin/javac --server /tmp/ora-tools/minecraft_server.1.7.10.jar --runtime ../ora-001/private/prepared --jar '/workspace/private/[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar')
python lab/run.py "${args[@]}" --accept-eula --out private/supported
python lab/run.py "${args[@]}" --accept-eula --details --out private/mounted
python lab/trace_run.py "${args[@]}" --accept-eula --out private/trace2
python lab/run.py "${args[@]}" --client --out private/player3
python vanilla.py ../ora-001/private/prepared
python verify.py
sha256sum -c --quiet SHA256SUMS
```

专服参数仅在接受 Minecraft EULA 后使用。客户端需活动 DISPLAY，本轮使用 Xvfb。JDI 驱动使用 POSIX 本地启动器与回环端口，调用阶段 A 的 Observe 和 trace.py，原始运行时代码仅存临时目录。复测写新目录，工具默认复核提交的 logs。复现早期版本在单独副本内用 patch -p1 < logs/pilot/replay.patch 或 logs/tools/replay.patch，后者运行 --details。源代码最终排版可能改变日志行号。

## 数据字典

- 专服 observation.json 每行依次为 case、采样序号、世界总时间、world/before/after、中心实际键、meta、中心 x/z、实体 x/y/z、vx/vy/vz、onGround、fallDistance、dead、minY、ticksExisted。world ID 为介质/类型/层数，初始 Y=151.4，vy=−0.12，平台顶层 y=150。记录在主世界 END。第 61 次记录后三层组清场，底板保留。mounted 的三层船有猪，BOAT_C 行末依次为 web、骑乘关系、乘客 Y。
- before/after 为直接调用，ID 为介质/类型/请求 meta/格顶减 posY/输入 vy/vx。用当前坐标减输入速度构造上一位置，非真实自由落体。每轮 6 种材料与 meta 组合 × 7 类实体或能力 × 4 深度 × 5 个 vy × 2 个 vx。深度 1.3 仍直接指定顶层回调，可能超出自然接触范围。玩家使用复用的 Forge FakePlayer；实体物品为木棍。TOOL_C 为介质、工具、深度、介质码、系数、输入及输出 Y 速度。
- player3 每行依次为端、共享服务器计数、客户端计数、世界时间、xyz、三轴速度、落地、下落距离、潜行、minY、中心材料类名。采样为异步快照，不能按行号配对。客户端在 END 写按键状态，按服务器计数 [45,75) 跳跃，[75,95) 潜行，[95,120) 前进，其他计数释放。无原始键盘硬件输入。未操作鼠标。
- 默认随机源保持原样。世界时间、AI 和网络调度可变。校验基于确定性子集和允许值集合，整份重跑日志不要求逐字节一致。

## 失败记录

pilot 无底板，单层普通流沙中心后变空气，猪初始 yaw 未控制。supported 增加底板、直接调用时统一 yaw 并延长观测。trace 首次目标包含 antiHoldJumpScript，规范化失败，未归因。trace2 以 setStuckEffect 替代该目标，沿用同一字节码核验标准。player 缺少可用 X11，player2 进入暂停后 180 秒超时，player3 关闭失焦暂停后完成。日志保留 FML 签名、离线认证、音频和版本服务连接警告。公式初稿错误见 logs/first-model.log。

如需继续，先核对 SHA 清单并运行 verify.py，使用 scope.csv 区分 B 的两种口径。优先追加同一 tick 的多格回调序列和客户端玩家原始输入证据，勿从现有 tick 末快照反推完整执行次数。
