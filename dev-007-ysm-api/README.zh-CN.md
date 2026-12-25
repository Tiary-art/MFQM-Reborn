# YSM 玩家污渍 · 公开接口核查

基线为 #38 合并后的 ora-001-original-audit，7a70e326ffe53384477d8f4fc134d5749d1d53ca。研究目录未接入任何 Gradle 源集，无运行时依赖、注册、玩法、女仆或覆盖率改动。没有新安装包。

## 结论

保留当前 2.6.5。针对任意现成模型的像素级污渍暂时受阻；针对作者主动提供定位点和表面描述的模型，官方 3.0 快照存在可编译的候选路径。没有在云端加载 YSM、访问受保护的模型数据或复用第三方资源。仅检查发行文件的公开类型、已有调用点、官方文档与官方公开源码。编译验证不代表运行或授权验证。

## 2.6.5 · 现有环境

1. 用户 Windows R2.1 日志按 tick 明细复核，370 至 870 每 20 刻一次，26 个主窗口，全部 DRY / YSM / NO_GEOMETRY，每窗一个请求和一个 BufferBuilder 返回。相同消费者的 pos、uv、end、full、bulk 均为零。drawStack 的分母 checked 也是零，无法评价绘制栈。后续 GATE_SCREEN 发生在采样之后。没有身体接触实验，也不能回推旧版零窗口的原因。原始文件未上传。
2. [2.6.5 官方更新记录](https://ysm.cfpa.team/wiki/log/265/) 和同版 JAR 的 META-INF/mods.toml 对照。模组 ID 为 yes_steve_model，标注 All rights reserved。用 javap -public 检查 955 个 class。未找到下表四个快照事件的同名类。对外可见的 getGeoModel、addGeoLayerRenderer 等引用指向车万女仆 IGeoEntityRenderer 相关类型，未据此推定玩家层可用。
3. 有一个值得区分的旧版候选。R1 记录的玩家渲染器 o0ooO0o0ooo000OOO0o0oo0o（包 com.elfmcys.yesstevemodel）在玩家重载 PC 35–47 构造 oo0o0oOo0O0o00o0oO0O0OO0，PC 66 向 Forge 总线投递，PC 80 读取 ResourceLocation。该事件公开签名含 Player、字符串及资源地址读写。仅凭此不能证明支持稳定的皮肤像素读取、附加层、动画后面或材质掩码。未使用反射绑定混淆名称，也未改写玩家纹理。旧版 1.1.5 源码和新版授权均不能代替 2.6.5 证据。
4. 停止重复 BufferBuilder 探测。若继续锁定 2.6.5，最小输入是官方支持该版的主体回调与动画后定位/表面接口，或由作者提供实现同等能力的受支持桥接。普通截图、反复换肤和更多同型日志无法补齐这些数据。

## 官方快照 · 独立评估

[发行标签 3.0-snapshot1](https://github.com/YesSteveModel/YesSteveModel/releases/tag/3.0-snapshot1) 当前下载文件名和 mods.toml 均为 3.0-snap2-forge+mc1.20.1，ID 改为 ysm。标签指向 1de3ddf80c35ff7c11efa412ef186b7608b4dade。下表名称用实际发行包 javap -public 复核；时序来自标签源码，未证明发行包与源码逐行相同。不可直接替换 2.6.5，旧探针的 ID 和渲染器判断也不适用于新包。

|事件|可用信息|仍缺什么|
|---|---|---|
|SpecialPlayerRenderEvent|Forge 总线，玩家、模型 ID、纹理覆盖地址|也用于第一人称，不能独自判定主体；覆盖地址不能读出原图|
|RegisterModelLocatorEvent|YSM 模组总线，需在启动早期按 HUMANOID_FULL 注册定位名称|登记名称不会为缺少对应骨骼的模型造出脚部定位点|
|RenderModelEvent|主绘制之前，目标、姿态、缓冲和渲染状态|不取消，不替换整个模型；事件本身未给出逐面 UV|
|RenderLayerEvent|附着层前可借用当次姿态、光照和缓冲，可按 target 与 ctx.isWorldBody() 筛选|内置附着层可能在主体之前或之后执行，不能假定是最终屏幕输出|

- [开发者契约](https://github.com/YesSteveModel/YesSteveModel/blob/1de3ddf80c35ff7c11efa412ef186b7608b4dade/docs/snapshot-release-notes/addon-developers.md) 说明快照 ABI 尚未冻结。正式附属模组需要匹配的注解处理器和兼容性检查。必须同步使用借来的姿态、缓冲与 renderData，不得跨帧持有。
- [渲染顺序](https://github.com/YesSteveModel/YesSteveModel/blob/1de3ddf80c35ff7c11efa412ef186b7608b4dade/src/main/java/com/elfmcys/ysm/geckolib3/geo/GeoReplacedEntityRenderer.java#L157-L225) 和 [上下文](https://github.com/YesSteveModel/YesSteveModel/blob/1de3ddf80c35ff7c11efa412ef186b7608b4dade/src/main/java/com/elfmcys/ysm/geckolib3/geo/RenderContext.java) 支持区分世界主体、GUI、纸娃娃、阴影和离屏。仍需检查本机视角、相机、单人世界和重复渲染。
- [定位访问](https://github.com/YesSteveModel/YesSteveModel/blob/1de3ddf80c35ff7c11efa412ef186b7608b4dade/src/main/java/com/elfmcys/ysm/geckolib3/geo/animated/GeoModelState.java#L144-L180) 把活动定位骨骼姿态合成到传入的 PoseStack 并应用枢轴偏移，回调后恢复。公开 PlayerLocator 字段有头、手、腰等，未见标准脚踝。GeoBone 的 pivot/rotation 和顶点数都不足以推导动画后表面。未找到提供稳定面 ID、动画后面坐标、UV、透明度及镜像实例对应关系的完整公开契约。

## 最小可行验证方案，未启用

仅在独立快照实例且取得用户或模型作者授权后，先用一个自有小腿模型。作者提供唯一定位点、表面片的局部坐标和独立 ID、纹理尺寸、UV 方向及透明掩码。示例名 mfqm_left_ankle 为本项目约定，未断言内置模型存在。仅在活动定位点恰好一个、模型与纹理匹配、世界主体条件通过时处理。先量测运动时定位点与世界坐标的变换，避免二次应用相机或实体位移。缓存键含玩家、模型版本、皮肤、面实例和局部像素，不能仅用 UV。用既有 MudContact 和 MaterialBrush 做单侧接触，离开后走动、弯腿，再入水逐刻清洗。共享 UV 必须按面独立着色；只替换整张贴图可能使对侧串色。缺任一项即跳过。换肤、切模、重载、退出清空。若官方没有提供所需数据且模型作者不提供表面描述，保持原渲染。

## 复核

[SnapshotContract.java](SnapshotContract.java) 是无注册、无绘制、无启动入口的调用签名检查。仅编译，禁用注解处理，不可部署。使用 JDK 17，第三参数为 Forge 47.2.0 的 official 映射开发 classpath（冒号分隔，不含任何 YSM）。[verify.sh](verify.sh) 固定两份 SHA-256，检查类存在性后编译并清理临时输出。没有附带安装包或模型。

```sh
cd dev-007-ysm-api
./verify.sh "$YSM_265" "$YSM_SNAP2" "$FORGE_CP"
```

[实际结果](checks.log) 仅表示快照签名可编译。2.6.5 通用表面采样 BLOCKED，快照编译 PASS，快照运行 NOT_RUN，玩家污渍未实现。未修改生产代码，不重跑玩法回归。
