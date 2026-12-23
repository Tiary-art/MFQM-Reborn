# 回到 YSM 2.6.5 与车万女仆 1.5.3

历史回退记录，最新高度校准和数据见 [README](README.zh-CN.md)。

从合并 #41 的 02ea215c4ed53db38567b60fb778011ae37e432e 切换试用方案。沿用 #40 的 Pair 代码和公开 JAR。3.0 snap2 隔离保留，用户视频约 4.8 至 5.2 秒可见移动中衣袖、下摆覆盖变化。未定位闪烁根因。此次没有替换生产代码或修改注册、存档、物理和覆盖率。

## Windows 切换

1. 复制实例，Java 17、Forge 47.2.0、MC 1.20.1。移出 YSM 3.0、OpenYSM 和其他 MFQM 包。用新临时单人世界，不在快照存档上降级。
2. 装回 Forge 版 YSM 2.6.5 和车万女仆 1.5.3。MFQM 二选一，用本目录公开包，或在完整仓库根目录用 CMD 运行下行。只传原始 MFQM 路径，不传 YSM。取 local-original-assets\dev007pair\mfqm-dev007-pair-private-local.jar，勿公开。

```bat
dev-007-pair\build-local.cmd "D:\Mods\MoreFunQuicksandMod-1.1.1-1.7.10.jar"
```

3. 可选，用 Python 3 只读检查目标 mods 目录。按 Forge mods.toml 声明计数，核对两份第三方发行包的 SHA-256 和 MFQM 的 Pair、女仆适配类与脚本。范围限这三包，无法保证其他模组兼容。校验不匹配不等于文件有害。

```bat
python dev-007-pair\check265.py "D:\Minecraft\mods"
```

4. 保留原物理参数，移除 -Ddev007.ysm3=true，替换旧污渍和 dev007 参数，重启。

```
-Ddev004.coat=true -Ddev007.ysm=true -Ddev007.maid=true -Ddev007.skins=true -Ddev007.ysmTrace=true -Ddev007.trace=false
```

5. 关光影，F5 看世界主体。先让默认玩家模型和普通灵梦接触流沙、离开和入水，再换酒狐第一款人形首皮肤，双腿一起测试。最后独立检查女仆能否打开 YSM 选模并切换。异常只需记录哪一步、截图及 latest.log 中的 [MFQM-PAIR] 行。回退用备份实例。

## 结果与边界

- 玩家走 2.6.5 材质替换，避开快照叠绘。绑定姿势近似和共享 UV 限制保留。0.4 格静态模拟双腿默认 492、酒狐 500，单侧 246、0。不能证明动作覆盖或消除所有闪烁。
- 普通女仆走 MaidCoat。女仆端 YsmCompat 版本范围 [2.3.3,)；2.6.5 包引用女仆选模和 tick 事件。仅证明有联动代码。YSM 替换后的女仆污渍仍未适配。[快照开发文档](https://github.com/YesSteveModel/YesSteveModel/blob/3.0-snapshot1/docs/snapshot-release-notes/addon-developers.md)将类似旧版女仆替换的实体安装列在近期计划。
- 本轮公开包校验与静态接口检查通过。私有 Gradle clean jar、ZIP 校验通过。公开包加女仆和独立视角夹具，无 YSM，真实客户端进入临时世界并保存退出。出现认证、下载和缺少 Patchouli 指南书的战利品表错误。旧启动脚本退出后找不到 R2.1 日志，Pair 使用标准输出。未复验女仆染色画面。未运行 Windows CMD、三模组同装、YSM 2.6.5 客户端或本轮 GameTest。
- 在本目录执行 python tests/restore265.py YSM路径 女仆路径 私有Pair路径，三项均为本地 JAR。见 [结果](logs/return265.log)。
