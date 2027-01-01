# DEV-007-R2 玩家 · 定向诊断，WINDOWS_PENDING

## R1 Windows 回传复核

对用户提交的 TXT 运行 `python r1.py <TXT>`。只保存 [匿名统计](logs/r1-summary.log)。518 条摘要全部满足 fullVertexCalls = 288 × vanillaPost。只用非空 END/EXIT 作阶段统计。CLEAN、EDGE、DEEP、MOVE 的 10、18、32、14 次 YSM 专用渲染器返回对应 74 次缓冲请求和 74 次请求栈命中。R1 的完整提交、有限坐标及 draw 栈均为零。后三段混用了两类渲染器，无法按整段归因。第六张截图用户主动停用 YSM 时原版污渍可见。没有证据证明入水导致回退，也不能从计数反推出几何不存在。多余动作无需重做。

## 唯一待答问题

**2.6.5 玩家绘制请求返回的同一消费者，是否在随后绘制栈中实际收到 R1 未检测的 Java 分步或批量写入？**

已复核 YSM SHA256 25b5e902b96f4c298690208f8b433cbc31737c23f87590354dbd86f00207bc8f。完整类名和入口描述符见 [R1 第三人称链](../dev-007-r1/README.zh-CN.md) 和 [Meter](java/Meter.java)。专用渲染器进入父类，Pre 到 Post 包含候选绘制。REQUEST 的 RenderType 重载 PC9 调用 m_6299_，14 保存返回值，20 重新加载，54 交给 DRAW。DRAW PC92 转入原生方法。仅此无法确认提交方式、动画矩阵空间、透明度、镜像面、模型身份、贴图或可重复附加绘制时机。普通女仆层不适用于该证据链。

对 Forge 47.2.0 official 映射包 javap -c 检查 MultiBufferSource$BufferSource.getBuffer(RenderType):VertexConsumer，PC7 getBuilderRaw，102 ARETURN。R2 在返回前复制引用，不换消费者。只统计当前线程、同一窗口最后一个匹配返回对象的以下方法，YSM 必须先命中 REQUEST 栈。

|计数|候选入口|含义|
|---|---|---|
|returns / builders / otherConsumer|上述 ARETURN|原生 BufferBuilder 或其他实现，后者可能是包装器，未抓取内部委托|
|pos / uv|BufferVertexConsumer.vertex(DDD)、uv(FF)，均返回 VertexConsumer|分步调用次数|
|end / full|BufferBuilder.endVertex()V 即 m_5752_，vertex(FFFFFFFFFIIFFF)V|结束与整包提交可能嵌套，不相加|
|bulk|BufferBuilder.putBulkData(ByteBuffer)V|仅计调用，绝不访问字节内容|
|drawStack|每次作用域前八个匹配调用中存在 DRAW 帧的次数 / 检查数|候选关联，不能证明整批都是身体或有效面|

[范围与计时](java/PlayerProbe.java)：仅临时单人、第三人称、无菜单、当前相机玩家，世界实体阶段每至少 20 客户端刻只取一个匹配 Pre/Post，原版单列。异常缺 Post 在阶段尾、下一帧、下一客户端刻或退出时释放并计 UNKNOWN。不会把左上角 GUI 和其他实体主动作为目标。附属层、阴影扩展或复用同一消费者的调用仍可能混入，未独立识别，故不进行表面归因。phase 来自玩家 AABB 与 MudContact 有效体积重叠及 isInWater，只作场景提示，不代表皮肤接触。切渲染路径或可观察纹理时切段；同纹理换模型仍 UNKNOWN。退出写总计，周期值不可累加。

若 YSM 分步和 end 一同出现且 drawStack 有命中，才值得验证具体面身份。仅 bulk 说明存在批路径。若只观察到请求，或其他消费者且无可用方法，停止此路径，最小继续条件是 YSM 公开提供可识别主体的动画后表面/UV 与附加绘制回调。没有读取全局缓冲或修改 YSM。未获取表面前保持 faces/contacts=UNKNOWN、overlayDrawn=0。无 YSM 的实际对照见 [原版探针记录](logs/vanilla.log)。
