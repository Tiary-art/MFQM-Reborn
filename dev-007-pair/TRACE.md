# Pair45 · Windows 污渍不显示定位

用户本次日志来自 MC 1.20.1 Forge 47.4.28。可见 MFQM 初始化和服务端 Pixel coating V2，未见 MFQM-PAIR。此前 #44 的 System.out.println 依赖启动器转发，无法据此断言未安装、未启动、未接触或提交失败。认证、下载及缺 Patchouli 指南书错误均未直接指向 Pair。用户原始日志未入库。

本次不改覆盖规则、UV、清洗和物理。使用 Forge 日志和独立文件。默认只在 latest.log 提示一次开关。dev007.ysmTrace=true 时独立记录启动、注册、换肤与每 60 个非暂停客户端刻的汇总，最多 1500 行。未导出个人路径、原图、顶点或模型文件。独立文件在下一次开启诊断启动时重置。

- installed 与 supported 分别指目标模组 ID 存在、版本号符合预期。registered 表示事件监听安装完成。
- callbacks 包括非目标事件。events 仅计世界阶段中合格的本地玩家第三人称事件。vanillaPost 只代表原玩家 Post 事件次数。local、view、gui 为汇总时状态。事件数不能直接换算为帧数。
- UNSUPPORTED_PACK 记录异常类型、失败阶段、ModelPack 行号。SKIN_INDEX 后缀是皮肤表长度。profile 表示动态贴图已建立。status 是窗口末次状态。
- nearbyTicks 表示采样附近有染色介质的刻数。samples 为有介质或水时检查的非透明 UV 次数，hits 为满足介质条件的次数，water 为满足清洗条件的次数。dirty 是当前染色 UV 数。added、washed 为当前模型累计数。submitted 只计成功调用材质覆盖，不证明最终可见。
- 若当前模型在普通流沙池中心持续出现 hits=0，应检查接触与共享 UV。若 dirty 和 submitted 均非零而主体仍无颜色，再追踪材质覆盖后的绘制链。具体问题仍为 WINDOWS_PENDING。

[构建和回归摘录](logs/trace45.log)。云端仅验证无 YSM 时的真实文件输出、普通女仆同装回退和离线资源。Forge 47.2.0，未云端启动 YSM 2.6.5。
