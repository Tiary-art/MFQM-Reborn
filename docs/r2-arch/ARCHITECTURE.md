# 材料定义与兼容性

```text
世界 BlockState → SinkingMedium.definition(state) → ContactSampler
                    ├─ MudBlock / CoreSinkingBlock / LegacyBlocks.MaterialBlock
                    │       共用 SinkingBlock，分别提供硬底、堆叠或材料几何
                    └─ MaterialLiquid（Forge source / flowing → SafeMaterialFluid）
ContactSampler → MotionRuntime（移动前）/ SinkEngine（服务端结算）
               → MaterialDefinition → SinkMath / MotionMath
               → 兼容 profile → 既有 SinkState / HUD / 网络
```

|原有数据|运行时映射|读取旧存档|
|---|---|---|
|mud 的 depth 0–3|MudGeometry 按邻格计算硬底|原名原值|
|soft_quicksand 的 filled|同种方块的上邻更新决定外形|原名原值|
|soft_snow 的 variant 0/1|Soft Snow / Soft Ash，同一方块两种材料|原名原值|
|bog / flowing_bog|Forge 流体注册表与 LiquidBlock 的 level|原 ID|
|实体的 material、污渍信息|旧 profile 用于既有同步、能力与兼容接口|原协议|

具体材料决定水平速度保留、移动惩罚、落速除数、地面阻力、深陷居中和可配置基速。缺乏独立证据的材料继承先前的参数。形状、相机面、遮光、污渍采样和流体写入权限仍在各自的既有入口处理。

Moor 保持独立 ID。MoorSurface 在服务端根据邻居和定时回调产生草顶。Morass 的 variant 扩展至 9，Mire 新增 ruptured，默认 false。旧 variant=0–8 以及缺少 ruptured 的旧 Mire 均保留其意义。两个额外内部状态使用原材料污渍槽内之前空闲的编码，已有槽和编码保持不变。联机测试使用同版本两端，旧客户端无法显示新增污渍编码。公开世界模型采用原版材质占位，本地私有构建按旧 getIcon 绑定各面。特殊状态不新增物品。
