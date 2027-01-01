# 调用与职责

旧 Forge 流体构造 → BlockBog 设置 quanta → 自身 updateTick → BlockFluidClassic 传播。玩家选取和破坏强度另查 BlockBog 的 meta 判定。现代注册源/流动/FluidType/桶 → SafeMaterialFluid → 原版扩散目标资格、事件及容器回调。

旧 BlockMud 碰撞盒 → getMudDepth/getMudSafe；实体进入 → 独立读取有效深度、已移动距离和跳跃 → 运动与污渍。现代在 ContactSampler 选择实际世界格；客户端本地预测、服务端结算和世界变更须各守既有入口。PixelSkin → MudContact → PixelPackets 与方块更新分开。

旧 BlockMoor.updateTick → SetBlockThere → Morass 的初始表面。BlockMorass 实体回调 → Breaking(中心) → 可选 Breaking(各邻居) → Morass 9 / Mire 10。一个显式传播步骤不会递归调用邻域传播。旧 BlockMire 有自己的恢复周期。图标路线从对应 block/meta 求图，非创造栏枚举决定。
