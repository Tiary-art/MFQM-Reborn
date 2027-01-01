# DEV-007 · 官方 YSM 3.0 snap2 独立实验

[Windows 试用](QUICKTEST.md) · [公开实验包](mfqm-dev007-ysm3-public.jar) · [文件校验](SHA256SUMS)

仅用于临时本地第三人称实验。基线 34383bf34f5c08967f05bfdffd19682f173c0b14（#40）。独立目录，未改 2.6.5、生产源码、注册、物理或存档。MODERN_BRIDGE，无原版对象及 ORA 覆盖变化。

## 实际方法

- 固定官方 [Forge 1.20.1 快照](https://github.com/YesSteveModel/YesSteveModel/releases/tag/3.0-snapshot1) 的 snap2 文件，SHA-256 为 2e199bb92487acd217304613ce5841461c32dec52c9b8f71ed412adf22af277e。仅编译依赖，使用直接事件注册，未使用生成式 ABI 检查器。构建校验文件，运行时检查精确版本串。内部接口不稳定，其他快照未授权自动接入。
- [主体事件](https://github.com/YesSteveModel/YesSteveModel/blob/1de3ddf80c35ff7c11efa412ef186b7608b4dade/src/main/java/com/elfmcys/ysm/geckolib3/geo/GeoReplacedEntityRenderer.java#L173) 早于默认绘制。仅在本地玩家、世界实体阶段、第三人称、非 GUI、非阴影、有效模型条件下处理。事件内同步调用 [NativeRenderer](https://github.com/YesSteveModel/YesSteveModel/blob/1de3ddf80c35ff7c11efa412ef186b7608b4dade/src/main/java/com/elfmcys/ysm/natives/render/NativeRenderer.java) 的兼容输出，单独取得动画后坐标、UV、法线。无取消原绘制、全局兼容开关、原生库修改或嵌套渲染。额外输出有开销。原生输出失败可能令当次模型状态失效，异常停用本适配。
- 使用渲染骨骼索引、渲染分区、分区内四边形序号及 UV 顺序区分共用贴图的面。用当前世界视图逆矩阵和相机位置还原接触坐标，复用 MaidCoat.Faces、MudContact 和 MaterialBrush。启动或换肤时仅读当前皮肤生成内存透明遮罩，阈值 128，未导出图像、模型或顶点。每帧清空捕获数组。原版回退、换模换肤、重载或退出时重置。每个实际采样刻最多洗去 48 格，帧率低或视角不满足时清洗会慢。
- 限制为 32768 顶点、最高 1024² 皮肤、每帧 131072 格遍历预算。顺序变化、半透明材质、复杂形态、材质动画、光影兼容和性能仍待验证。绘制统计按提交面格累计，跨帧重复，不能代表唯一可见像素数或覆盖率。

## 复现

在 forge-1.20.1 下，Java 17 / Gradle 8.1.1 / Forge 47.2.0，Y 指向本地官方快照绝对路径。云端另设临时 buildDir、--offline --no-daemon --max-workers=3 -x downloadAssets。私有构建使用 -PmfqmOriginalAssets 指向本地已校验的资源目录。

```sh
gradle -I ../dev-006/init.gradle -I ../dev-007-ysm3/init.gradle -PysmJar="$Y" clean test build
gradle -I ../dev-006/init.gradle -I ../dev-007-ysm3/init.gradle -PysmJar="$Y" clean runGameTestServer -Pphase7GameTestDir=/dev/shm/gtsnap3
gradle -I ../dev-006/init.gradle -I ../dev-007-ysm3/init.gradle -PysmJar="$Y" -I ../dev-007-ysm3/probe.gradle reobfR2aFixtureJar
cd ../dev-007-ysm3
python audit.py
python summarize.py logs/default.log logs/fox.log
sha256sum -c SHA256SUMS
```

仅开发测试在独立实例增加 r2a-fixture JAR 和 -DtrialYsm3=true，使用 TrialSnapshot 临时世界副本，勿在存档中使用。夹具会重铺 x=18..22、z=16..20、y=151..152，传送玩家并于第 500 客户端刻退出。第 70、190、290、430 刻分别放入流沙、空气、水、空气。酒狐测试另在该临时世界 serverconfig/ysm-server.toml 设置 DefaultModelPath 为 builtin:wine_fox/01_taisho_maid，DefaultModelTexture 为 skin。以实际画面判定模型。未安装 YSM 的测试仅验证回退。GameTest 不加载 YSM。

## 云端实测 · PARTIAL

使用官方未修改的 snap2 JAR，Linux Xvfb、软件 OpenGL、临时集成世界、独立开发夹具，未装女仆或光影。两次均加载原生库并注册主体事件。不是自然操作或 Windows 手感验收。每 40 玩家刻汇总，窗口可能跨越夹具阶段，未含退出时的不足一窗数据。

|实测模型|遮罩|有效捕获|每次顶点|峰值留存|清洗格数|末窗留存|
|---|---|---:|---:|---:|---:|---:|
|[默认](logs/default.log)|128×128|58|1948|1789|1104|685|
|[酒狐 01](logs/fox.log)|256×256|65|3576|9016|1440|7576|

[汇总](logs/results.log)按实际采样累计。两次在干地时仍有着色，进水后 washed 为正并出现可见消退。默认模型腿部明显。酒狐背部腰下可见，尾巴遮住腿部，接触阶段首张截图仍在加载地形。控制台可见早期 NO_BODY，随后进入有效主体事件。截图仅本地检查，未随包分发。全浸洗净、单侧跨帧不串色、正面裙摆覆盖、抬腿及转身稳定性均待验证。酒狐峰值明显高于每帧提交量，可能包含不可见面或面顺序变化形成的旧键，不将留存量等同于唯一脏像素。没有在相同场景测量 2.6.5 漏染比例。未测试其他模型或声称通用兼容完成。

主目录只读时 YSM 自动回退到实例缓存。两轮全局模型目录选择分别提示缺 XDG_DATA_HOME 和 XDG_CACHE_HOME。另有离线身份公钥和未安装可选模组的兼容组件报错，未阻止这两款内置模型运行。保留本地原始日志 /tmp/s3live.log、/tmp/s3fox.log、/tmp/gtsnap3.log，公开只附必要摘录。测试时使用的旧 dev007.trace 会输出接触坐标，短测建议关掉，只回传 MFQM-S3 汇总。

## 回归与审计

公开构建通过，53 个现有单元测试、62 个必需 GameTest 通过。空测试目录首次读取 server.properties、公钥请求与关闭配置跟踪报错见 logs/gametest.log。移除 YSM 后进入世界完成四段夹具并保存退出，见 logs/absent.log。启动脚本结束时额外尝试收集已废弃的 R2.1 文件，未找到，本包使用 latest.log。私有版使用上轮已验证的本地 MFQM 资源，Linux Gradle 构建和 ZIP 校验通过，未实机启动私有版，Windows 脚本未运行。公开 JAR 与 #40 的 507 个资源及既有类字节一致，新增两类，未包含第三方 JAR、模型或测试夹具。
