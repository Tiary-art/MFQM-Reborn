# R2-ARCH P6 安装包

适用 Minecraft 1.20.1、Forge 47.2.0、Java 17。客户端与服务器各安装下列玩法 JAR 中的一份。先备份世界和配置。

|安装包|内容|SHA-256|
|---|---|---|
|[Minecraft 材质兼容版](mfqm-reborn-r2-arch-p6-public.jar)|使用游戏自带材质|9e16a457b0a629e61ac674ad7e3ab3898558ad086bcaf6eccb176d84ffa25295|
|[原版材质版](mfqm-reborn-r2-arch-p6-original-assets.jar)|含 9 张经核查的 Moor 旧纹理，其他位置使用游戏材质|d814b5ede852f871c80d0407cd80a38f29b04ab5e02932313e32cbeb3d7929a5|

本地完整原版材质版继续支持逐项导入和校验；其 Windows 构建命令、输出路径及备份方式见[安装与复测](../../docs/r2-arch-p6/PLAYTEST.zh-CN.md)。文件名含 test-only 的 JAR 专供隔离测试环境使用。

本次允许生存模式挖掘 MFQM 的流体源和流动格，调整前九个 Morass 的支撑，使用服务端保存的约 40 刻破裂序列，并将旧污渍渲染配置迁移至现有逐像素模式。完整变体表、设计与证据分类及回归结果见[完成报告](../../docs/r2-arch-p6/COMPLETION_REPORT.zh-CN.md)。剩余验证边界见[已知问题](../../docs/r2-arch-p6/KNOWN_ISSUES.zh-CN.md)。
