# DEV-004-R6 贴壁攀爬与垂直速度实验

基线为已合并的 #30，bbb071fdba14f86a821293738726175e6cfe27a0。R5 清单已核验。本轮为 MODERNIZED 用户设计，不改变原版研究结论。仅用于 Java 17、Minecraft 1.20.1、Forge 47.2.0 的离线单人临时世界。请备份实例，退出游戏后换掉 R5，只装一个实验包，勿安装测试夹具、勿对局域网开放。

## 建议启动参数

```
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true
```

按 N 查看 R6、XZ 水平策略、Y 倍率、climb 开关、active 当前攀爬、depth 未取整计算的比例与 cap 当前曲线上限。cap 未检查是否有墙，实际活动看 active。上述配置是 R5 推荐值加 R6 选项，无法读取用户本地启动器。如之前自定义过 drag、v、p 等，请保留原值。所有 JVM 选项改后重启，无需重打包。

|参数|作用|
|---|---|
|dev004.swim=true|本轮控制器需要该开关和 legacy 模式。默认不传时关闭。原有 reference、modernized 独立|
|dev004.up|默认 0.25，作用于 R5 正向上浮结果，攀爬上限也继承该倍率|
|dev004.down|默认 0.50，仅用于入射后持续下沉。两个倍率有效范围为 (0,1]，非法值回落默认|
|dev004.climb|默认 true，false 关闭新攀爬并保留原生步高|
|dev004.v、dev004.p|原有上浮基值与幂次。默认 0.025 和 2。新上限为 0.00625 格/刻|
|dev004.horizontal、dev004.drag|保留已验收的 R5 行为，temporary 和 0.20 仅对普通流沙自主输入生效|
|dev004.trace|输出 R6 MOVE、R5 INPUT、R3 气泡等诊断。不需要日志时可关闭|

先在一格深普通流沙旁放同高石块。站在流沙里紧靠石块，持续朝石块前进，不按空格。Depth 在 25% 以下保持最大攀速，越接近 75% 越慢，达到 75% 后停止攀爬。贴壁横移、背离和停下不能触发。Depth 是当前姿态下的归一化深度，界面可能因取整或网络快照稍有出入。完全离开介质后恢复原生运动。0% 是曲线端点，在空气中不会获得推进。

## Windows 本地私有材质版

在完整项目根目录 CMD 运行，需要 JDK 17、Python 3 和本地原件。

```bat
dev-004-r6\build-local.cmd "D:\Mods\MFQM-1.1.1.jar"
```

路径按实际情况填写。私有输出在 local-original-assets\dev004r6，不要分发。回退请退出后换回 R5 JAR，恢复原存档副本并移除 up、down、climb。对照只关闭攀爬时保留 up 和 down。反馈请附日志、材料、墙体、Depth、动作及参数。

[测试报告](RESULTS.zh-CN.md) · [复现与字段](REPRODUCE.zh-CN.md) · [曲线](curve.csv) · [校验清单](SHA256SUMS)

公共实验包 SHA-256 为 `601c4ef7c563aaa3be2daa8bcd3847c4ed72292511ac03cdc857957301d63112`。

已知限制见[实测报告](RESULTS.zh-CN.md)。半格深石墙脱困成功，台阶等部分场景在夹具停止定位后仍有跨刻高度跳变，尚未排除同步回弹。高深度微位移只验证了客户端局部移动。请优先反馈自然走入时的台阶与登顶表现。
