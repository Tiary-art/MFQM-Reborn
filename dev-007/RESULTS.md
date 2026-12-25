# DEV-007 兼容性结果

本轮最低目标 **PASS**。仅确认普通 Bedrock 女仆内置默认博丽灵梦的受测场景。完整兼容范围 PARTIAL。只在临时单人世界测试，非生产切换。见 [构建和回退](README.zh-CN.md)、[复测](REPLAY.md)、[逐场记录](coverage.csv)。

|客户端组合|模型、皮肤与入口|结果|
|---|---|---|
|DEV-007 单独（仅加夹具）|原版 PlayerRenderer，64×64|PASS，764 条玩家触点，[截图](evidence/solo.png)|
|DEV-007 + 车万女仆 1.5.3|真实 EntityMaid，EntityMaidRenderer → BedrockModel，hakurei_reimu，128×128|PASS，流沙单侧、深陷、运动后保持、水洗、两实体隔离|
|同上，换肤|对照切换 hakurei_reimu_2 后恢复；不对白名单外渲染|PASS 仅换肤分流，带污渍换肤未测|
|同上，原玩家|PlayerRenderer，原皮肤路径 64×64|PASS 接触回归，972 条 PIXEL_HIT，见 297.png|
|同上，Gecko 或 YSM 女仆|非目标分支，尺寸未知|NOT_RUN|
|DEV-007 + YSM 2.6.5|玩家，内置 default/main.json 存在，动态模型及尺寸未确认|BLOCKED|
|三者同装|未尝试绕过 YSM 虚拟机限制|NOT_RUN|
|DEV-007 私有材质客户端|只完成本地构建与类字节比较|NOT_RUN|

YSM 附件超过单文件 32 MiB 限额，采用作者 Modrinth 版本 Zqooxsd2。已核对发布的 SHA-512。原生库报告 YSM client cannot run under a virtual machine，停止该分支。需要支持的非虚拟化客户端，实际选择 YSM 玩家并核实主体顶点、身份和材质入口。未修改第三方包。logs/inputs.log 为本地输入 SHA-256，ysm7 为该发布件。

## 同照明截图

实际完整截图，右侧为试验对象，左侧为同皮肤对照。括号中数字为临近采样的表面点数，见 logs/final7.log。脚本驱动游戏实体，位置变化不是自然 AI 走入。坐标以游戏内姿态矩阵计算，未绑定键盘。

|[干净](evidence/29.png)|[单侧浅陷](evidence/48.png)|[抬起后仅单脚 57](evidence/64.png)|
|---|---|---|
|![](evidence/29.png)|![](evidence/48.png)|![](evidence/64.png)|
|深陷 1176|离开后运动 1176|动作变化 1176|
|![](evidence/94.png)|![](evidence/108.png)|![](evidence/136.png)|
|清洗中 744|水中洗净 0|离水 0|
|![](evidence/160.png)|![](evidence/185.png)|![](evidence/248.png)|

单侧离开后只保留一只脚，另一脚及对照干净。深陷后裙摆、手袖下端与腿部可见染污。最高 limb amount 0.49434。236 个目标采样中绘制点数与记录一致，换姿态及眨眼无观测缺失。水中最多每采样刻 48 点，总清洗 1176 点。对照 198 个采样全为 0。无接触对照为石台。未逐项验证所有非污染介质、发梢、任意镜像模型、动作极值及离屏场景。

目标单次采样图层耗时中位 1.12 ms、P95 5.47 ms，对照 0.59 / 3.11 ms。仅软件渲染的图层 CPU 计时，非完整帧成本。存在分配开销，不建议据此外推群体性能。退出记录 CLEAR7 2 true（清理前两个实体状态和一份 alpha 缓存）。无自建 GPU 纹理，未做显存跟踪，未实测 F3+T。

## 失败记录及变更边界

上传的 DEV-006 私有包加女仆两次在第一帧玩家采样遇到 Duplicate delegates，包含尝试开局清背包。仅替换采样缓冲后公共构建 clean7 确认模型可见与 824 条玩家触点，没把该次计作女仆通过。test7、spot7 在附件层之后重放模型，与主体不贴合且旧平台出现额外触点。改采真实主体，tap7 首次确认隔离，最终高台定向测试见上。保留过滤日志，剔除身份参数。离线认证及缺少可选 Patchouli 手册告警不作为通过依据。

最终 Gradle jar 和 test jar 成功，53 单测，0 跳过及失败，公私类相同。成品对比 DEV-006 保留旧条目和原玩家运动实现。仅 dev-007 增量，无原始 JAR、第三方模型、私有材质或夹具类进入成品。仅交付截图作为实测证据。没有原版新对象或注册变化，不提升 ORA 覆盖。未跑整套 GameTest、专服、联机或 Windows 脚本。
