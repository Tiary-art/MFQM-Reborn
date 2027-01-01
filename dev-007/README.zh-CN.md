# DEV-007 · 普通女仆表面污渍实验

基于 #34 合并后的 ora-001-original-audit，4344ceb1f28f82b52987302a35ea0c86c55bc0d0。Minecraft 1.20.1、Forge 47.2.0、Java 17。仅全新临时单人世界，不开局域网。不要覆盖旧存档。实验包包含 DEV-006，先移出其他 MFQM 版本，mods 中仅留一个 MFQM。

仅对白名单中的车万女仆 1.5.3 普通 Bedrock 默认博丽灵梦（hakurei_reimu，原装 128×128）启用。安装女仆请使用自己的原版模组文件。无需另装模型包。没有女仆时可保留原玩家功能。不要把原玩家皮肤回退、YSM 女仆、Gecko 或其他皮肤当作支持。

## 启动与回退

最小 JVM 参数为 `-Ddev004.coat=true -Ddev007.maid=true`。新开关默认 true，须启用既有污渍开关。调试另加 `-Ddev007.trace=true`。沿用 DEV-006 其他功能时可复制以下整行，改参数后重启。

```
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev005.entry=true -Ddev005.acceleration=B -Ddev005.end=5 -Ddev005.power=2 -Ddev005.walk=0.21585 -Ddev005.drag=soft -Ddev007.maid=true
```

使用默认 new-prototype 污渍设置。以两只相同皮肤女仆做对照，只让其中一只接触普通流沙。观察脚、裙摆和袖口，离开后再入水。视野外不采样，错过的接触不会补算。关闭适配用 `-Ddev007.maid=false`。完全回退请退出、移除本包、恢复 DEV-006 及测试前存档副本。DEV-006 在本环境与女仆同装时遇到玩家手持物品采样异常，回退建议同时移出女仆，使用安装前的独立实例。

## Windows 构建

下载本分支完整源码并在根目录 CMD 运行其中一条。私有版需要 Python 3 和本地原版 MFQM 1.1.1，不能将 DEV-006 私有版用作导入源。

```bat
dev-007\build-local.cmd
dev-007\build-local.cmd "D:\Mods\MFQM-1.1.1.jar"
```

输出 local-original-assets\dev007\mfqm-dev007-public.jar 或 mfqm-dev007-private-local.jar。Windows CMD 实机未执行。私有包及导入资源勿上传。

## 实现边界

- 仅在 DEV-006 隔离构建叠加 init.gradle。玩家 PixelSkin.firstPerson 的丢弃缓冲按绘制请求独立分配，避免手持物品两个 pass 复用同一 consumer 抛出 Duplicate delegates。原玩家网络、物理和着色逻辑不变。
- pose7.js 只在原版 LivingEntityRenderer 的主体调用点转发 renderToBuffer。原绘制执行一次。MaidCoat 仅在单人世界实体阶段对真实 EntityMaid、指定渲染器、模型与贴图启用额外顶点消费者。没有第三方类的编译引用。状态基于 UUID、当前模型实例和限定皮肤，按有序 UV 四角、同签名面出现序号和面内像素分离。没有骨骼语义映射，动态增删完全相同 UV 的面可能影响序号，不推广到任意模型。
- 反变换取自 RenderLivingEvent.Pre，使用插值实体位置。只采样实际四边形，按 128×128 原图不透明像素筛选，保持透明洞。只读一次 alpha 位图并关闭 NativeImage。资源管理器无同名资源时读取女仆包自带的默认皮肤。未覆盖动态皮肤替换。MudContact 判断点、MaterialBrush 选底面，颜色乘 3/4，alpha 255。沿法线偏移 0.001 避免共面闪烁。每个实体每个可见客户端刻仅更新一次，水接触最多清 48 点，低帧率会漏采。未新建 GPU 纹理。模型更换、离开实体、资源重载、退出世界有清理路径；不保存、不联网，不修改 AI 或运动。
- 原玩家和女仆逻辑分离。实验夹具有清空测试背包、铺场和移动实体操作，仅研究用，未打入成品。不要在自己的游戏安装夹具。

[实测与限制](RESULTS.md) · [校验](SHA256SUMS)
