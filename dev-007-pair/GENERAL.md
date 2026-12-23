# DEV-007 · 通用玩家污渍

基于 #43 合并提交 ed94ea1a66b6155cefa5d70616d01db5679f9e68。酒狐首款人形此前由用户实机验收。当前扩展为 PARTIAL / WINDOWS_PENDING。仍属 MODERN_BRIDGE，不改变任何原版对象、注册、网络、存档、物理或 ORA 覆盖。使用 [短测与私有构建](QUICKTEST.md)。

## 运行路径

- 继续使用 2.6.5 Forge 玩家事件，仅临时单人世界中的本地第三人称主体。要求 dev004.coat 和 dev007.ysm。按当前皮肤在 YSM 表中的索引选择 files.player.texture 对应项，支持路径字符串或带 uv 的对象。假定皮肤表顺序与清单相同，数量不同或匹配失败则退出该模型的覆盖。切换模型、皮肤、退出或重载时释放旧材质。未新增女仆路径。
- 无模型白名单。内置资源按模型键寻找。外置模型按相对键查找同名目录或 ZIP，允许 ZIP 多包一层目录。例如键 group/new 对应 custom/group/new/ysm.json 或 custom/group/new.zip。可识别 yes_steve_model: 和 builtin/、custom/ 等前缀。无前缀重名优先内置。外置真实事件键、大小写和皮肤顺序需 Windows 确认。未支持专有格式、受保护资源、远程包和运行时换皮插件。
- 读取 files.player.model.main 的首个 Bedrock 几何，按 PNG 实际宽高换算 UV。优先 AllBody 子树，无该节点时尝试从无父节点的骨骼开始。需要父骨骼先出现。只覆盖方盒表面，跳过全透明像素，共享 UV 要求各点一致。仍采用绑定姿势和玩家朝向，无法精确跟随变身、动画或动态大小。附加发光或 PBR 图层可能遮盖污渍。
- 优先 properties.height_scale 和 width_scale。缺少高度时以采样高度第 99.5 百分位拟合约 1.8 格，不放大小模型。唯一历史校准保留酒狐第一款 0.65 及 dev007.foxScale。后续模型不需要手写分支。拟合属于近似，非 YSM 动画倍率。
- PNG 每边最多 2048、20 MiB，JSON 单文件 4 MiB，ZIP 256 MiB 和 10000 项，4096 骨骼、65 万面采样点。每采样刻轮询最多 40000 个 UV，清洗预算 max(48, UV 数整除 250)。大模型短暂接触可能漏染，首次切换解析与整图上传可能卡顿。受限或无法解析时保留 YSM 原绘制，切换或重载后再试。不写出第三方素材。

## 验证边界

[离线数据](logs/general-models.log) 按模型列出皮肤序号、实际尺寸、纵向倍率、唯一 UV 数、0.5 格接触数和两格介质及等高水同时可达数。只验证几何和接触判定，未模拟所有清洗刻和真实水面。酒狐单独使用 Check 的两层水源对照。Custom 用临时合成目录及 ZIP 验证选肤、矩形 UV、路径限制。未运行 YSM 客户端，真实像素效果、第三方模型包和运行时开销仍待确认。

从 dev-007-pair 运行，CP 为 Gson 和 JOML 所在类路径，YSM 为本地 2.6.5 JAR。用公私成品分别执行，第三方 JAR 仅作数据输入。

```sh
J=mfqm-dev007-pair-public.jar
javac -proc:none -cp "$J:$CP" -d /tmp/testgen tests/{Models,Custom,Check}.java
for T in pair.Custom Check pair.Models; do
  java -Xmx768m -cp "$J:/tmp/testgen:$CP" "$T" "$YSM"
done
python tests/audit.py "$YSM"
python tests/restore265.py "$YSM" "$MAID" "$PRIVATE"
sha256sum -c SHA256SUMS
```

[本轮记录](logs/general-build.log) 公共 clean test build 53 项、私有 clean jar、62 项必需 GameTest 通过。公私成品均通过 27 个内置模型 44 张皮肤离线采样、Custom 与 #43 Check 一致性检查。对比 #43 公开包仅 pair 下五个类变化。实际公开包加普通女仆和独立视角夹具，不加载 YSM，进入临时世界、保存退出。未验收女仆污渍画面。保留下载、公钥、缺 Patchouli 指南书、首次缺 server.properties 和退出配置跟踪错误。旧启动脚本收尾找不到已停用的 R2.1 日志，当前诊断在 latest.log。构建机原始日志 /tmp/generalbuild.log、/tmp/gpriv265.log、/tmp/gtgen.log、/tmp/genmaid.log。
