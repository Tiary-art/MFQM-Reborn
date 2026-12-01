# 材质与渲染

| 对象 | R1 私有版 | R1.1 私有版 |
|---|---|---|
| 蜡 | Minecraft 蜂巢整面 | 上下 Wax0，四侧 Wax0S |
| 泥潭 | Minecraft 泥方块 | 底 Mire4、顶 Mire0、侧 Mire_side0 |
| 下陷黏土 | Minecraft 黏土 | 底 clay3、顶 clay0_0、侧 clay4 |
| 湿泥炭、毒气 | 泥泞红树根、浅灰玻璃 | Peat0、带透明层的 Gas0 |
| 稀泥浆、黏浆等流体 | 物品沿用方块立方体 | 使用原版实际物品图标，方块仍有静止及流动纹理 |
| 植物墙台阶 | 部分世界状态引用苔藓 | 底、顶、双层按状态绑定；双层是现代兼容状态 |
| 缠根苔藓、幼虫 | 原生占位表面 | 恢复原面及尺寸。苔藓的默认世界形状向下悬挂，幼虫高度为 0.75 格 |

模型检查从注册物品和 blockstate 出发，读成品与 Minecraft 1.20.1 客户端的模型父链、贴图变量、图片，拒绝无入口模型。流体世界渲染另读 Forge FluidType 的 still/flow。原版黏浆流动图片按 32×16 分成 19 帧，仅适配 sidecar。

同一灰底的两代真实 GUI 截图按栈裁剪为 32×32 RGB，记录平均绝对通道差、最大通道差、不同像素数量及两张裁剪的哈希。两个引擎的截图里可以看到亮度、边缘等差异。出现均匀背景的栈单独标记，完整模型和原贴图哈希不能证明像素一致。截图私存。

[300 个资源的用途、引用与哈希](../mapping/R1_1_RENDER_ASSET_PARITY.csv) · [逐栈像素结果](../../deliverables/r1_1/visual-catalog/GUI_PIXEL_COMPARISON.csv) · [世界观测](../../deliverables/r1_1/logs/private-en-world.json)
