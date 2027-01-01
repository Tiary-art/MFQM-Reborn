# 在一次性测试世界重放

1. 安装 Minecraft Java 1.20.1、Forge 47.2.0 与本次主模组，创建开启命令的新创造世界。普通游玩只需主 JAR。
2. 在石槽中放泥浆，令水源从侧面流向它；再用落水和水桶点击材料。F3 看目标是否还是同一 ID 和状态。复测四种泥浆深度、松软流沙上下叠放和有颜色的 sinking_rug。把目标换成红石粉、火把、花，水应冲走它们。用台阶/楼梯检查含水，用 F3+G 在区块分界重复。
3. 同一地点搭闭合石室，分别换石头、沙、泥浆、松软流沙、蜡作屋顶。封掉其他侧向光路。在中午、午夜分别读取 F3 的 sky 和 block，侧墙紧贴海晶灯，再加第二层材料。拍摄室内和相邻面，开关资源包，按 F3+T，退回标题再进。
4. 先测公开包，再按交付说明构建私有包，每次只保留一个主 JAR。保存地点、材质及状态、资源包名、昼夜、原始 F3 值与截图。
5. 自动小室需要独立 test-only JAR 和 JVM 参数 -Dmfqm.pixel.scene=true -Dmfqm.boundary.room=true -Dmfqm.pixel.output=可写目录。只在一次性单人世界启用，夹具会在 (31,190,50) 建台、改变时间、移动角色并退出。附加 -Dmfqm.boundary.pack=true 可用上一阶段的 coating-face-test.zip 检查资源重载，-Dmfqm.boundary.reopen=true 可重开只读屋顶。在 forge-1.20.1 下用 gradlew.bat runGameTestServer 重放服务端用例。
