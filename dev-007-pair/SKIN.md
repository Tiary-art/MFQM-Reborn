# Pair46 · 玩家皮肤来源修正

基线为 #45 合并后的 ora-001-original-audit。用户首轮独立日志显示开关、版本匹配和注册均成功。第一人称窗口没有目标事件，七个第三人称窗口共有 2106 次合格事件，末状态均为 OTHER_OVERRIDE，采样与提交均为零。日志未记录模型名或材质地址。判断 Alex 路径结合了用户测试场景和以下静态证据。未提交用户日志。

## 证据与边界

- YSM Forge 2.6.5 的 com.elfmcys.yesstevemodel.ooO00OO0OooOOo00O0O0O0O0 中，事件处理方法 Oo0Oo0o00O00Oo0OOoOOoooo 接收 oo0o0oOo0O0o00o0oO0O0OO0。PC 13–26 检查模型键和客户端玩家类型，字符串谓词只匹配 misc/1_alex 和 misc/2_steve。PC 87 获取账户皮肤，PC 98 为默认皮肤路径，PC 104 调用材质 setter。原 Pair 在采样前拒绝所有非空材质，恰好挡住这个入口。
- 保留通用模型加载。只对上述两款内置玩家皮肤入口接受对应的默认皮肤或匹配当前玩家的 minecraft:skins/ 资源。未知覆盖仍跳过，未放开自定义包的纹理访问。读取当前 64×64 皮肤一次作为底图，保持原透明区域，皮肤身份改变时重建。只把染色结果提交给本次事件，不写回玩家皮肤。没有可用的 64×64 纹理时显示 SKIN_PENDING，约 20 刻后重试。尚未支持高清、非标准地址或同地址热替换。
- **真实 YSM 2.6.5 Windows 画面待验收**。沿用现有参数，见 [短测](QUICKTEST.md)。正常应从 profile=player_skin 到 hits、dirty 和 submitted 非零。提交仅说明事件接收材质。若未见效果，发本轮 logs/mfqm-pair.log 即可。

## 复核

沿用 [通用测试命令](GENERAL.md)。另将 tests/Sources.java 用 javac -cp mfqm-dev007-pair-public.jar -d /tmp/testgen 编译，以成品加 /tmp/testgen 为类路径运行 Sources。tests/SkinProbe.java 只编入独立 r2afixture，在 Forge 47.2.0 客户端世界渲染后检查两张默认纹理读取和像素存储对齐恢复。不加载 YSM，不记录皮肤图像。参见 [回归摘录](logs/skin46.log)。
