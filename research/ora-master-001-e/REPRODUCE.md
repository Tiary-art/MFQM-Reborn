# 实验恢复说明

工作目录 research/ora-master-001-e，依赖 ORA-001 的私有 prepared 运行库、Minecraft 1.7.10、Forge 10.13.4.1614、本地 MFQM 1.1.1、JRE 8u514、JDK 17、Python 3.12 与 Pillow。沿用 B 隔离启动器及原始 JAR SHA 校验。服务器仅在接受 EULA 后运行。客户端使用 Xvfb :89 1024x768x24，启动参数由 /tmp/orae.sh 与 /tmp/e89.sh 包装。等效命令如下，复测使用新目录。首轮 player 早于受控开关，matrix 早于 life 开关，最终代码保留各轮默认路径。

```bash
unset ORA_E_CONTROL ORA_E_LIFE
args=(--java /workspace/tools/jdk8u514-b01-jre/bin/java --javac /workspace/tools/jdk-17.0.21.1+2/bin/javac --server /tmp/ora-tools/minecraft_server.1.7.10.jar --runtime ../ora-001/private/prepared --jar '/workspace/private/[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar')
DISPLAY=:89 python lab/run.py "${args[@]}" --client --out private/player
DISPLAY=:89 ORA_E_CONTROL=1 python lab/run.py "${args[@]}" --client --out private/controlled
DISPLAY=:89 ORA_E_CONTROL=1 python lab/run.py "${args[@]}" --client --config "$PWD/off.cfg" --out private/off
python lab/run.py "${args[@]}" --accept-eula --out private/matrix
ORA_E_LIFE=1 python lab/run.py "${args[@]}" --accept-eula --out private/life
python index.py
python masks.py /workspace/private/*Quicksand*.jar
python verify.py
python audit.py
sha256sum --quiet -c SHA256SUMS
```

index 与 verify 默认回看提交的 logs。masks.py 只读取本地原始 JAR。独立重跑不会得到逐帧完全相同的时间轴，禁止将新一次客户端采样覆盖冻结结果。audit 在本提交检出或仅暂存本增量时运行，清单不含自身。

原始 observation.json 列序如下。

- 集成端为侧别、服务端计数、客户端帧、世界时间、posY、眼高、原生空气、自定义空气、生命、isWet、污渍整包或 null、免伤、nanoTime。
- 专服 matrix 为材料、对象、几何深度、眼高、更新后空气、第一次和第二次写入后整包、实际 meta。
- life 的 wash 为时刻、环境、请求湿、实际湿、等级、时间。drown 为时刻、免伤、判定、空气。death 为时刻、整包、等级、类型、时间。其他直接结果见 E_LEVEL 与 E_NBT。

恢复顺序为校验 SHA、阅读 ledger/delta.csv、按 methods 的身份回查 sites，再优先补跨玩家实例、重登及远程观察者。DEV-001 另见 PR #17，独立分支与验收。不要重复 C/D 已冻结实验。
