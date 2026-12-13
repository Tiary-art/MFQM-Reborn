# 视角与表面证据

## ORIGINAL · 眼部

方法身份、Code SHA 与 CFR/Javap 行见 ledger/methods.csv，调用位置见 references、events。CustomRenderOverlayEvent.RenderOverlay 订阅 RenderWorldLastEvent，按 overlay.csv 的 30 个槽顺序在 PC21 检查，首次命中即返回。不是遍历所有注册方块。MFQM.isEntityInsideOfBlockS（CFR 2111–2139）以实体 X、Z 向下取整，H = posY + eyeHeight − .2 + c。液体且为 BlockFluidClassic、getMaxRenderHeightMeta 非 −1 时 c=.15，其他 0。取 Y=floor(H)，同柱 Y 处须为目标；上格材质 func_76220_a 为真且 Y+1>H，或 Y+下格 Block.func_149669_A()>H 才算进入。Moss 改读上移一格，匹配即真。不要拿实体整个碰撞盒或最近横向邻格替代。多材料只由当前采样和数组顺序决定。退出后没有匹配则此事件不再叠画，未发现自动恢复之前视角的代码。

PC39/52，序号 19 Moss 取面 1，其余取面 2。vanilla.csv 的 Block.func_149733_h PC2–3 传 meta **0** 给 getIcon。并非取现场 meta 的底面。开启 QSThirdPerson 时 PC69 写视角 0，配置键 Force camera to firstperson in deep。两矩阵重置在视角和睡眠判断之前；仅第一人称且视图实体未睡眠绘制。renderInsideOfBlockR 绑定方块图集，RGB 乘 .1，alpha 1，深度 LEQUAL、alpha 测试及 SRC_ALPHA/ONE_MINUS_SRC_ALPHA。图元颜色 alpha 1 不保证透明纹素不透；该函数未按场景亮度重新计算 .1。AIR HUD 另走 RenderGameOverlayEvent.Pre。手、水下、着火与 HUD 的最终覆盖顺序、实际绑定 sprite、相邻流体优先级仍需逐绘制追踪，单点采样不能证明。

## ORIGINAL · 摄像机

vanilla.py 从固定 1.7.10 客户端及 Forge SRG 提取选择性引用。EntityRenderer.func_78467_g PC282/403/678 读视角，PC499 循环界 8，543/550/557 偏移常量约 .1，624 射线 World.func_72933_a，648 测距。World 包装传三个 false；func_147447_a 的起格 156/170/187 与后续 864/878/895 依次涉及碰撞盒、canCollideCheck 和方块射线。忽略无盒方块选项关闭。Block.func_149731_a PC6 先按状态设边界。普通流沙 func_149668_a（341）返回 null，仍可受射线限制。液体有单独 canCollideCheck，不能推广到所有流体。

实机结果见 camera.csv 与 optional.csv。每 45 服务端 tick 一段，前 5 tick 排除在摘要外，原始记录保留。0/1/2 分别请求第一、后、前视角。矩阵 Z 平移绝对值中位数是观测量，不是射线长度。空气两种第三视角 4.0；135 石、180 普通、225 泥浆、270 松软，均约 1.5045。墙在 5×5 外圈，中心为空，玩家未被包围。315 普通、360 泥浆填满后，两种第三视角事件前约 .5169、事件后 0。默认后置监听所见 64/64 个第三视角样本被切换，关闭配置后 0/83。405 空气恢复到 4，探针仍持续请求视角。关闭开关仍发生矩阵重置，不能把后置 Z=0 当镜头贴脸。两次实验均未验证混合边界瞬穿、快速转向或真人主观感受。

## 表面与资源

surface-bubbles.csv 逐 49 个注册对象列出本类入口与直接调用，#L 表示 CFR 行，@ 表示 PC，须按 owner 和 methods 补齐重载。UNKNOWN 包含父类、外部事件或未解析状态。写方块候选含邻格写入，不能自动等同本格动画。

|入口|证据与差异|
|---|---|
|BlockQuicksand 346、BlockSoftQuicksand 350|前者单图，后者 meta 限 0…2，遮挡的 meta 0 会丢掉变化|
|BlockMud 618、BlockBog 335|泥浆有 TBL、ABC、AOA 维度联动替换，否则默认 texture；Bog 顶底索引 0，侧 1。遮挡与气泡可能不同|
|BlockMorass 91、104、593|Breaking 确认自身后 meta<9 改 9，否则变 Mire 10；更新还有下层迁移、随机 meta 路径。顶面限制 0…9、底 Side1、侧 Side0。不能由顶图推导碰撞高度|
|BlockMoorGrass 118、Honey 475、LiquidMire 404|右键草服务端 5→4 掉 2…5 颗果实；蜂蜜空手转 eatMe；液泥按物品分流。右键并非全局气泡开关|

resources.csv 列 247 PNG、48 动画配置、2 OGG 与 sounds.json 的身份；不据此证明播放。bindings.csv 按 ClientProxy 注册行列实体及方块实体，触手共用渲染器的构造分型 0/1 要保留，多个 Blob 使用 ModelVoreSlime。另有 L71 LongStick 自定义第一及第三人称手持渲染（RenderLongStick 35/71/83/106）。现代建议静态面和 meta 分层映射 blockstate/model，流体拆 still/flow，桶从物品图标独立映射，特殊实体和触手使用独立实体渲染层，方块实体单独实现，动画按资源时序。公共资源继续占位，私有导入仅本地。恢复、几何、挣扎更新与碰撞一致性尚未逐材料实测。

## MODERNIZED · 污渍和遮挡

原版 CustomRenderPlayerEvent 43–70 从 Pre 处理远端或本地第三视角，手部另订阅 RenderHandEvent；第一视角辅助方法针对 field_78112_f。147–167 递归模型，反射 UV 起点，以 ModelBox 尺寸和膨胀 .2f 添加子模型。200 按当前玩家身份控制显示。MudModelRenderer 65–100 受可见性、eventShow、时间>50、类型非负且 ≤颜色表长度、等级>0 约束。等于长度有越界风险，未触发验证。RGB 取类型颜色分量/255，alpha=min(1,时间/1000)，等级减一选图；类型 0/1/3/6/7/8/15/19/20/21/25/28/31 用 slime 系列，其余 mud。LEQUAL 与常规 alpha 混合，绘制后重绑自身或远端皮肤。继承 E 的 33 状态槽、20 遮罩 UV 统计、清洗/NBT 及同步缺口。子模型跟随姿态，不等于世界逐像素接触；装备遮挡和远端可见性仍待实测。

现代接口可先在 Java 17 定义以下数据与回放测试，正式渲染接管尚未准入。

1. 以玩家 UUID、模型版本、部位、面、外层标记与局部 UV 为键。分别缓存标准 4 与 slim 3 像素臂网格；保留镜像、接缝、外层透明孔及独立膨胀。每像素中心与角点经部件动画、父变换、实体姿态和世界矩阵投影。潜行、游泳、骑乘和第一人称手臂需独立适配，碰撞盒仅用于粗筛。
2. 先按部件包围盒排除无交集，再把有效像素片与介质表面体积相交。高速时关联移动段。保留最后接触材料与序号，同时接触按实际接触时序，无法确定则留冲突。进入即覆盖，离开保留，水洗按状态步进删除像素而非降低透明度。保持 E 的原版渐进等级为另一条对照路径。
3. Forge 客户端可用 CPU 位集、动态纹理和玩家渲染层，只上传变化矩形。底面 sprite 去装饰后采样、变暗、命中像素 alpha=1。优先在同一皮肤 UV 合成，避免增厚和深度闪烁；遮挡同用底面选择器，保持现有摄像机及挖掘修正，不强制第一人称。先验证皮肤缓存刷新、双层、装备和着色器替换，再决定是否需授权的渲染库。
4. 服务端同步接触事件、材料、版本、清洗进度和纠偏快照，客户端按姿态重建；姿态不一致时评估压缩遮罩差量与重连全量同步。按距离、可见性和脏区计时，量测多玩家 CPU、显存和带宽。未实现逐像素生产代码。
