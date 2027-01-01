# DEV-005 本地单人介质实验

仅限 Minecraft 1.20.1、Forge 47.2.0、Java 17 的全新临时单人世界。保留实例副本，退出游戏并移出 R6，只放 mfqm-dev005-public-experimental.jar 或私有包其中一个。勿加入服务器、开启局域网或加载正式存档。不要安装夹具。

## Windows 私有资源

在完整分支 ZIP 解压后的项目根目录用 CMD 运行，需 JDK 17、Python 3、可用的 Gradle 依赖以及本地原件。无参数构建公共包。

```bat
dev-005\build-local.cmd "D:\Mods\MFQM-1.1.1.jar"
```

输出在 local-original-assets\dev005。原始文件只读，私有包及纹理请留在本机。退出游戏换回 R6、恢复存档副本并删除 dev005 参数即可回退。

## 推荐 JVM 启动参数

```
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev005.entry=true -Ddev005.acceleration=B -Ddev005.drag=soft
```

无需材料列表。全部选项修改后重启，无需重建。进世界按 N 校对 physics、XZ、Y、entry 和 here。原 R3 的 materials 行保留原五项手动调试范围，入射是否正在执行看 entry 行的 active，贴壁看 Y 行。B 键为调试。日志量较大，日常可关 trace。若要复现旧包行为请直接用原包。

|设置|含义|
|---|---|
|dev004.physics|legacy 且 swim=true 才启用新运动。reference、modernized 仍为既有独立对照，未扩充原版参考范围|
|dev005.entry|默认 true。关闭只取消平滑入射|
|dev005.acceleration|B 每刻按上一实际位移估计，A 固定入射比值。默认 B|
|dev005.end、dev005.power|交接深度按百分数填 5，范围 1–15。指数默认 2，范围 1–5|
|dev005.walk|正常步行格/刻，默认 0.21585，范围 0.01–1|
|dev005.drag|soft 为连续候选，r6 保留旧求解器的零保留分支。与 R5 的 horizontal 和 drag 两个输入开关独立|
|dev005.viscosity.quicksand|示例独立分母。默认 1，有效 0.75–4，提高则保留更少已有水平动量。按 viscosity.csv 所列键替换。Soft Ash 用 dev005.viscosity.soft_ash|
|dev005.larvae|默认 true。在上述实验启动条件下将原占位改为 0.75 高陷入几何，false 关闭。本项发生在注册期，不能作为联网客户端使用|
|dev004.materials|建议移除旧列表。显式填写时限制运动候选，不能代替关闭 Larvae 注册设置|

本轮 29 项接入实验路由，不含 Sinky Liquid、装饰及临时陷阱。没有任何一种材料取得完整原版等价认证。先测试普通流沙从硬地进入、完全下陷后贴墙与受限上浮，再对比浅表低于硬地的 Bog 和松软流沙。建议分别反馈出现异常的材料、变体、姿态、输入、Depth、N 状态和 latest.log。不会将现代客户端结果计入原版覆盖。

[实测与限制](RESULTS.md) · [公式与依据](EVIDENCE.md) · [复现](REPRODUCE.md) · [逐项验收](acceptance.csv) · [注册与资源](materials.csv) · [变体](variants.csv) · [黏度](viscosity.csv) · [校验](SHA256SUMS)
