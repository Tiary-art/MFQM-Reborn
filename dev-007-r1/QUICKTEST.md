# Windows 实体机一次测试 · DEV-007-R1 仅诊断

**本包不绘制新的 YSM 污渍。** 即使 YSM 主体上没有污渍，也请完成各阶段。要查的是玩家模型接管后还有哪些数据可以安全读取。

1. 备份实例，移走旧 MFQM。使用 Java 17、Minecraft 1.20.1、Forge 47.2.0，只放 `mfqm-dev007-r1-public.jar` 和 `ysm-2.6.5-forge+mc1.20.1-release.jar`。先不装女仆、光影和其他渲染模组。新建临时单人世界，不开放局域网。
2. 在启动器的 **JVM 参数** 追加整行，重启生效。

```
-Ddev004.coat=true -Ddev007.maid=true -Ddev007.ysm=true -Ddev007.ysmTrace=true
```

3. 在选项 → 控制 → 按键绑定里搜索「打开玩家模型界面」，按该键，在 YSM 界面选择可辨认的内置玩家模型并应用。用 F5 切第三人称，看走动和转身时是否真的换了主体。内置 default 是候选，若界面没有可选模型或看不出区别，记录 UNKNOWN，不用另找模型包。关闭菜单，空手，保持第三人称。
4. **每行开始按一次 F8**（部分键盘用 Fn+F8），看提示是否与下表一致。每行至少保持 6 秒，避免暂停。切换模型时先关菜单再按 F8。可先用创造模式准备流沙、干地和水池。重复按会循环。

|提示|操作|
|---|---|
|CLEAN|干净站立，确认当前模型外观|
|EDGE|单侧脚接触普通流沙，截图|
|DEEP|逐渐深陷，截图|
|MOVE|离开后走、转身、蹲下，截图|
|WATER|入水停留并截图|
|VANILLA|在 YSM 界面恢复原版玩家，回到第三人称，再接触流沙检查旧污渍|
|RETURN|重新选择同一 YSM 模型，观察是否有残留或重复人形|

退出世界后，**重启前**复制实例目录下 `logs/mfqm-ysm-r1.log`，下次启动会覆盖。只需回传这份摘要及接触、离开、清洗截图。若要追加女仆，请先保存首轮摘要，确认单装运行正常后再加车万女仆 1.5.3，按 F8 至 MAID，另存第二份摘要。只测普通默认灵梦，不选 YSM 女仆。

- START 只证明探针启动。YSM_RENDERER 表示目标玩家的 YSM 专用渲染器已进入并返回，结合截图确认接管。VANILLA_RENDERER 表示观察到原版入口。MIXED 是阶段内两种都出现。UNKNOWN 或 windows=0 时检查第三人称、单人模式、开关和菜单。overlayDrawn=0 是本版预期。
- 启动失败时在 logs/latest.log 搜索 DEV-007-R1、probe.js、yes_steve_model、首个相关 ERROR 及其 Caused by。仅提供该异常段，先遮盖用户名、路径和令牌。
- 回退时退出，移除 R1、删除两个 dev007.ysm 参数、恢复 DEV-007 和备份世界。不要同时安装两个 MFQM。

### 可选本地私有版

完整工程根目录 CMD 运行以下之一。私有版需要 Python 3 及本地原始 MFQM 1.1.1。无需提供 YSM 模型文件。

```bat
dev-007-r1\build-local.cmd
dev-007-r1\build-local.cmd "D:\Mods\MFQM-1.1.1.jar"
```

输出在 local-original-assets\dev007r1，私有版文件名为 mfqm-dev007-r1-private-local.jar。私有版不公开上传。Windows 脚本尚待实体机测试。
