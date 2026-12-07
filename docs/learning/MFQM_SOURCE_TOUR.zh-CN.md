# 从放下一块泥浆开始读源码

以下行号对应 P1.1。可以先在 IDEA 中按两次 Shift 输入类名，再用 Ctrl+G 跳到行号。

|顺序|类和入口|要追踪的问题|
|---|---|---|
|1|[ModBlocks.java 第 20 行](../../forge-1.20.1/src/main/java/art/tiary/mfqm/registry/ModBlocks.java#L20)|注册名决定世界中保存的身份。quicksand 构造 CoreSinkingBlock，mud 构造 MudBlock。先读三个显式注册，再跟入 LEGACY 循环。|
|2|[SinkingBlock.java 第 34 行](../../forge-1.20.1/src/main/java/art/tiary/mfqm/physics/SinkingBlock.java#L34)|实体能进入材料，水却不能占据同一格。canPlaceLiquid 回答自然水流，canBeReplaced 回答水桶。第 47 行回答光照引擎，第 65 行回答实体碰撞，继续向下找选择形状和相机形状。旧版方块的材料类别与现代水流的判断入口不同。|
|3|[CoreSinkingBlock.java 第 29 行](../../forge-1.20.1/src/main/java/art/tiary/mfqm/physics/CoreSinkingBlock.java#L29)|randomTick 先看邻格，有水时可停止移动，有岩浆时可能转换。向上看 filled 如何由上方方块更新。把“材料自身更新”和“水写入目标格”分别设断点，可以看到两条调用栈。|
|4|[MudBlock.java 第 44 行](../../forge-1.20.1/src/main/java/art/tiary/mfqm/physics/MudBlock.java#L44)|depth 是世界方块状态，MudGeometry 结合邻居求碰撞高度。读 grid() 了解为什么只改碰撞可能连带影响下沉或支撑。光照修复继承自上一个类。|
|5|[LegacyBlocks.java 第 22 行](../../forge-1.20.1/src/main/java/art/tiary/mfqm/content/LegacyBlocks.java#L22)|工厂根据目录建立普通材料、可流动液体、植物或结构。跟进 LegacyVariants.create 看同一注册名怎样带 variant。MaterialBlock 对蜡、密网和临时洞分别选用旧版有证据的光衰减。|
|6|[SafeMaterialFluid.java 第 55 行](../../forge-1.20.1/src/main/java/art/tiary/mfqm/content/SafeMaterialFluid.java#L55)|这是 MFQM 自己的流体入口。canEnter 检查目标和方块实体，再由 spreadTo 处理事件与写格。普通水走 Minecraft 的 FlowingFluid，在目标材料处调用第 2 步的接口。|
|7|[PixelPackets.java 第 71 行](../../forge-1.20.1/src/main/java/art/tiary/mfqm/coating/PixelPackets.java#L71) 与 [PixelSkin.java 第 131 行](../../forge-1.20.1/src/main/java/art/tiary/mfqm/client/coating/PixelSkin.java#L131)|渲染端按姿态产生接触提案，服务端核对位置和实际材料，同步污染码。客户端用本地材质合成皮肤。旧版污染等级与现代逐 UV 数据不同，P1.1 沿用 P1 的编码。|

阅读练习：按住 Ctrl 点击 getLightBlock 的父方法，再在本模组覆写方法中观察单层泥浆和松软流沙各自的返回值。与实际室内测得的光值比较。返回值是材料衰减量，室内测量还会受到路径长度、相邻格与光源位置影响。
