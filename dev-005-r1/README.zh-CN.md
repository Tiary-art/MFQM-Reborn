# DEV-005-R1 · 单人入射与饥饿实验

MC 1.20.1、Forge 47.2.0、Java 17。仅在全新临时单人世界使用，不开 LAN，不联网，不加载重要存档。退出游戏，移出 DEV-005，只安装本目录公共包或本地私有包之一。不要安装测试夹具。回退时退出并移出 R1，恢复旧包及备份，使用原 DEV-005 参数。无新增存档键，已发生的原生饥饿消耗会随世界保存。

## Windows 本地构建

在包含本目录的完整分支根目录用 CMD 执行。第二条还需 Python 3 及本地原版 JAR。私有资源仅留本机。

```bat
dev-005-r1\build-local.cmd
dev-005-r1\build-local.cmd "D:\Mods\MFQM-1.1.1.jar"
```

输出 local-original-assets\dev005r1 下的 mfqm-dev005r1-public.jar 或 mfqm-dev005r1-private-local.jar。预构建包 SHA 见 SHA256SUMS。Windows 脚本未在 Windows 上实测。

## 推荐 JVM 参数

```
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev005.entry=true -Ddev005.acceleration=B -Ddev005.end=5 -Ddev005.power=2 -Ddev005.walk=0.21585 -Ddev005.drag=soft
```

移除旧材料列表。其余沿用 [DEV-005](../dev-005/README.zh-CN.md)。A 固定首次速度，B 用上刻位移，改参数需重启。entry=false 仅关闭平滑入射。swim=false 或非 legacy 模式关闭本轮动作计费和限制。关闭 trace 可减小日志量。

按 N 查看聊天信息。entry 行列出 A/B、材料、active 和权重，Y 行含归一深度。food 行的 outside 为不适用，blocked 为食物≤6，allowed 为可行动。H、V 为本地动作倍率，server 后依次为最近结算刻、总倍率、目标疲劳、已记录原生移动疲劳和实际补收。vEff 与 a 在入射时显示，非入射显示 0。两端异步，读数不一定同刻。

1. 关闭自然回血，生存模式从平地直走或疾跑进入两层普通流沙，记录 Depth 首次过 5% 的位置。
2. 测试静止、直行、斜行、空格、顶墙、沿墙移动。食物达到三个鸡腿时持续按住，尝试进食恢复并观察上浮与前进。检查能否转头、使用工具及被拉出。
3. 对照普通水、空气、Sinky Liquid 和创造模式。提交反馈时附材料及变体、动作、食物、N 面板和过滤后的 H1、E5 日志，避免分享账号或启动令牌。

[验收报告](RESULTS.md) · [距离](entry.csv) · [全材料身份与验收](cases.csv) · [复测](REPLAY.md)
