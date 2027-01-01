# 绘制与既有逻辑

CoatingLayer.render 在 new-prototype 中用当前 PlayerModel 采样并返回；CoatingHands.arm 只在 legacyCoating() 为真时运行。两处旧半透明壳在 P1 仍互斥。SurfaceMap、玩家皮肤查询注入、原眼内遮挡、挖掘留在 P0 基线。本轮改变的是材料识别、编码和材质查询。原 SinkState 的残留类型、持续时间和网络键仍属于旧模式。程序不会把旧全身等级虚构为有来历的逐像素位置。

MudContact 以前只识别 MudBlock；现在核对模组 ID、实际可陷入类、选定的世界状态以及显式调色表。PixelSkin 以前固定解析泥浆默认状态；现在按每个脏 texel 保存的 stateKey 和面调用 MaterialBrush，当前一次上传内复用面画刷。干净皮肤仍直接复制，已染且可见的 texel 全部写 alpha 255。

相机、挖掘距离、实体碰撞、创意栏、掉落物、扩散、红石冲毁及伤害逻辑均沿用基线。采样器只读世界，只有独立测试夹具经启动参数和操作权限检查后能搭建场地。
