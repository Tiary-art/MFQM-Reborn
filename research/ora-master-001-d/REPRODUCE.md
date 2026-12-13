# 运行与恢复

工作目录为 research/ora-master-001-d，Python 3.12.14 开启断言。[环境准备](../ora-001/REPRODUCE.zh-CN.md) 与 B 的隔离启动器。原始 JAR SHA-256 为 2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b。原版 1.7.10、Forge 10.13.4.1614、JRE 8u514、JDK 17 编译。种子 42。未锁定全部随机源。实验阶段按需追加探针，最终保留早期模式开关，行号会随排版变化。未经 EULA 同意不得传 --accept-eula。

## 已执行的命令（路径参数化）

实际使用 /tmp/orad.sh、/tmp/djdi.sh 和 /tmp/d89.sh 做参数包装。以下为等效命令，输出改为 private 下的新目录，避免覆盖原始记录。客户端使用 Xvfb :89，1024x768x24。JDI 只监听回环，需 POSIX shell。先取消继承的 ORA_D_CASE。B 完成标识为继承的启动协议。

```bash
unset ORA_D_CASE
export PYTHONPATH=/workspace/tools/pydeps
args=(--java /workspace/tools/jdk8u514-b01-jre/bin/java --javac /workspace/tools/jdk-17.0.21.1+2/bin/javac --server /tmp/ora-tools/minecraft_server.1.7.10.jar --runtime ../ora-001/private/prepared --jar '/workspace/private/[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar' --accept-eula)
python lab/run.py "${args[@]}" --out private/matrix
python lab/trace.py "${args[@]}" --out private/jdi
ORA_D_CASE=shift python lab/trace.py "${args[@]}" --out private/shift
for run in depth meta cast rescue hand; do
  ORA_D_CASE=$run python lab/run.py "${args[@]}" --out "private/$run"
done
ORA_D_CASE=idle python lab/run.py "${args[@]}" --details --out private/long
python lab/run.py "${args[@]}" --details --out private/awake
DISPLAY=:89 python lab/run.py "${args[@]}" --client --out private/player
```

## 冻结数据复核

```bash
(cd ../ora-master-001-c && sha256sum --quiet -c SHA256SUMS && python verify.py)
python index.py
python guards.py
python progress.py
python verify.py
python audit.py
sha256sum --quiet -c SHA256SUMS
```

audit.py 对比 PR 基点与暂存树，在该研究提交检出时运行。新证据须先审阅，暂存 D 后 python audit.py --write 再暂存清单。离线脚本针对已提交 logs，包含该批样本数、首次触底与关键数值断言，不对随机复测强求逐字节一致。外部复测应另存一份工作副本，保留两轮日志并分析差异。不要重写既有预期去换通过。

专服 observation.json 每行数组为案例、夹具 tick、世界时间、阶段、固定中心键、中心 meta、中心 XZ、实体 XYZ、速度 XYZ、落地、跌落距离、死亡、AABB.minY、实体年龄。中心采样不是整个接触集合。game.log 另含 SHAPE、DEPTH_D、META_D、BOAT_D、CAST_D 等。BOAT_D 为 tick、案例、web、骑乘关系、乘客 Y。CAST_D 为案例、phase、类型、目标匹配、长度、死亡、物品损伤。玩家数组为侧、共享服务端计数、客户端帧、世界时间、XYZ、速度 XYZ、落地、跌落距离、潜行、minY、中心类名、nanoTime、输入标签、yaw、骑乘、死亡。JDI callbacks 只记两个目标类的入口，不带分支 PC。

## 恢复点

按 ledger/materials.csv 的 registry → contact → codeSHA 定位，使用 guards 和 sites 的 PC 回查 ORA-001，先核对 SHA。优先补采 Rescue 断链原因与消息、真实远程玩家输入及乘客失联位置，再做不同 meta、邻接、特殊实体和随机辅助分支。不要重跑 C 注册实验。所有新批次独立保存，不自动触发现代制作。
