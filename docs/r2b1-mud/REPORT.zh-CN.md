# R2-B1-MUD-P0 实机报告

**总评 PARTIAL。** 宽臂角色的右前臂单独触泥通过逐像素核对。服务器确认 53 个脏像素，全部位于右前臂或右袖，左臂、躯干及双腿误染数为 0。移开材料、挥手和转身后，53 个 UV 和各自的首次材料样本逐项相同。公开纹理的 RGB 用独立脚本对照 1.20.1 客户端原版泥浆精灵，干净像素逐通道与底图比较，脏像素逐个检查 alpha=255。九个采样阶段的上述差异数均为 0。

|宽臂实测时点|脏像素|
|---|---:|
|干净 / 右前臂接触 / 抬手|0 / 53 / 53|
|脚踝 / 膝盖 / 腰部|149 / 341 / 696|
|局部清洗 / 离水 / 材质重载 / 退出重进|650 / 650 / 650 / 650|

洗掉的 46 个像素全部位于右臂 UV。新模式全程旧渲染绘制计数为 0。第一次未隔离清洗水源时，水扩散到腿部；正式试验用结构空位挡住侧面与底面。早期配置在旧文件缺少 coatingMode 时触发异常，改用可安全检查空值的枚举列表后，原有 50 项必需 Forge GameTest 全数通过。默认模式是 legacy，只在测试世界显式启用 new-prototype。

[实际视频](evidence/mud-prototype.mp4) · [右臂世界命中](evidence/uv-mapping/hand/right-world.csv) · [逐像素独立检查](evidence/uv-mapping/hand/verification.json) · [实机日志](../../deliverables/r2b1-mud/logs/confirmed.log) · [重新进入](../../deliverables/r2b1-mud/logs/confirmed-reopen.log)

视频是单独一次完整的宽臂复测（hand.log），保留了当时捕捉到的所有帧，按游戏 tick 间隔编码。定量表来自晚一轮的 confirmed.log。晚一轮提前移开材料并等待服务器确认，排除了抬手与水洗基准帧之间仍在接触的歧义。右手碰泥瞬间的截屏来自视频那一轮，其余宽臂截图和掩码来自定量一轮。两轮摆臂相位、帧数和命中数量有差异。

## 细臂、旁观者和兼容性

细臂单人场景从 0 到 39 个右前臂像素，离开后仍为同一组 39 个。脚踝、膝、腰分别为 135、327、672；清洗后为 635。另一次持盾、主手挥动、躯干转入材料的场景新增 82 个像素。记录里有右臂 53、躯干 26、左臂 3 条命中。旧式皮肤、高速游动和自定义玩家骨骼缺少实机对照，MUD-05 保留 PARTIAL。

在独立专服用两个真实 Forge 客户端连接，观察者在远端玩家上看到与本人一致的 62、680、642 个脏像素及相同哈希；观察者自己始终为 0。试验包含离开跟踪距离再返回，最终 642 个像素在换维度和死亡复活后仍然保留。双客户端运行时服务器出现一次 82 tick 的落后，脚踝和膝盖两次采样均为 62。这次联机运行只证明了记录同步，不能用来证明每一档深度都及时采到。单人宽臂和细臂的逐档结果见上表和测试矩阵。

[细臂像素检查](evidence/uv-mapping/alex/verification.json) · [转身命中坐标](evidence/uv-mapping/alex/rotated-world.csv) · [观察者画面](evidence/remote-observer/0476-boot.png) · [专服](../../deliverables/r2b1-mud/logs/final-dedicated.log) · [本人](../../deliverables/r2b1-mud/logs/user.log) · [观察者](../../deliverables/r2b1-mud/logs/viewer.log)

## 构建与回归

- 50 项 JUnit 通过，包括两种模型的十二个部件、所有六面 UV 无重叠、旋转轴心及泥水边界；50 项必需 Forge GameTest 通过，日志含 728 条扩散对照。核心注册 ID、已有存档字段和方块行为代码沿用基线。
- 正式客户端和专服重新验证了前后第三人称摄像机、眼内泥浆图像、近处挖掘和服务端拒绝远处目标。旧版本写盘再由新 JAR 读回，记录 55 次材料状态读取、13 次流体重新放置检查。另行实测地面掉落物三轴缩放均为 0.25。
- 首次放置回归中客户端返回 FAIL，服务器当时已有目标样本。将隔离服的目标位置清空并给测试账号操作权限后重新运行，普通样本放置和桶重新放置均返回 SUCCESS，服务器记录样本 variant=7、流体由流动态变成源。两份日志均保留，首次失败的具体原因未单独归因。
- 公开 JAR 与本地私有 JAR 的 144 个类逐字节相同。本地导入核对 364 个资源条目；公开 JAR 无 PNG、OGG 或测试夹具类。此轮 Windows 实机为 NOT_RUN，提供既有 Windows 本地入口与参数。装包时只选 public 或 private，一个实例只装一份 MFQM。

[测试矩阵](TEST_MATRIX.csv) · [未验证项](KNOWN_GAPS.md) · [使用与回滚](USER_TEST_GUIDE.zh-CN.md) · [源码构建记录](../../deliverables/r2b1-mud/logs/final-build.log) · [Forge GameTest](../../deliverables/r2b1-mud/logs/final-gametest.log) · [放置复测](../../deliverables/r2b1-mud/logs/repeat-place.log) · [交付与 Windows 构建](../../deliverables/r2b1-mud/README.zh-CN.md)
