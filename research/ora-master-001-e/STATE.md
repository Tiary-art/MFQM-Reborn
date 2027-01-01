# ORIGINAL · 状态链与例外

下列 PC 对应原 Code。具体签名与符号可按方法名在 [methods](ledger/methods.csv)、[sites](ledger/sites.csv) 查询。行号指既有 CFR 0.152，仅作导航。

## 空气、头部和伤害

1. MFQM 配置 CFR 684–716。QSAir 玩家、QSMAir 其他活体、QSCAir 自定义 HUD、QSCover 污渍默认开，DmgMul 默认 1。QSAir 关会关闭 QSCAir。MuddyLevel、MuddyAir、MuddyMobsAir 的默认 DataWatcher 槽分别 25、29、29。各项按开关检查 20..31 范围，玩家等级和氧气相撞退至 25/29。AirEvent 构造事件为启用的活体注册初值 300。读取异常回退 0，写异常可被吞掉，配置关闭时回读 0 不能解释成已经耗尽。
2. AirEvent.onLivingUpdateEvent 服务端从 EntityRope.quicksandIDS 顺序查找，跳过 6、7、13、15、21，索引 22 在 PC 421 用 M，其他在 450 用普通眼点检查。首次命中若 gma>−1 则减一（437、466），随即返回。未命中且小于 300 加 min(5,300−gma)（496）。这是每次处理器调用的增量，不能按采样序号假定固定每秒消耗。普通材料、生物和特例见 slots.csv。
3. MFQM.isEntityInsideOfBlock CFR 2081 起以 posY+眼高为基准，液体材料且为 BlockFluidClassic 且 maxRenderHeightMeta 不为 −1 时加 0.15。取整后本格须相同。上格材料 func_76220_a 真且单位顶高于眼点，或本格 bounds 顶严格高于眼点即命中。Moss 特判向上移格。S 先减 0.2，M 只查 floor(眼点−0.2)+1 的方块身份。L 以 posY 检查本格和 bounds，失败再用 S。身体接触、眼点和清洗检测是三个不同条件。
4. MFQM.isDrowning CFR 2602 起。对应开关关时直接 true，早于能力检查。开启时玩家 field_75102_a（disableDamage，PC 37）返回 false。服务端 gma<0 且世界总时间整除 16（68）才写回 0（82）并 true。客户端 gma<1 即 true。免伤不意味着计数器不下降。isDrowning 返回值也不保证攻击被接受。Mud.checkEntityUnder PC 9、65 等路径还需眼点命中、服务端与实体存活，drown 攻击量 max(最大生命×0.1f,2f)×DmgMul，另有气泡。关闭自定义氧气不等同关闭伤害。
5. 客户端 AirEvent PC 322、342 仅在自定义值更小时写低原生 air。CustomRenderOverlayEvent 的 AIR 路径 PC 24、44、47 再做下限裁剪，QSCAir 开则取消默认绘制。air<300 时完整泡数 ceil((air−2)×10/300)，破裂泡数 ceil(air×10/300) 减完整泡数。客户端 tick 末端的原生值不代表 HUD 回调瞬间。服务端并未把两套值等同。原版 DataWatcher 负责状态传递，实测客户端读取到负自定义空气和污渍类型变化，尚未捕获各网络包。
6. 其他伤害不能统一套用氧气。BlockAcid CFR 217–252 的活体路径 K<1.45 且非 AOA 指定维度时，y>posY+1 直接尝试 max(最大生命×0.1f,2f)，浅处另有 8+meta 周期、位置及随机门控，特殊维度另行分流。LiquidMire 对部分非玩家调用独立伤害。Gas 按状态可加失明、饥饿、反胃、缓慢、挖掘疲劳、虚弱、中毒等，具体分支未全验证。WLD 开且伤害名为 Taint 时 AirEvent.onLivingHurt 查快捷栏 0..8 中可用的 DruidPouch，偶数世界时刻扣耐久 1 并取消攻击，奇数也取消。不伪造第三方联动。
7. 涉水靴会进入 Mud 等运动分支，不是已证实的呼吸豁免。普通扣氧循环未检查水下呼吸效果。已施加效果 ID 13 的运行中仍见自定义值下降，不能据此声称所有特殊装备或附魔都无效。

## 污渍、清洗与保存

- CustomVarPlayer 注册 PlayerMuddyControl，DataWatcher 打包 int。类型 data & 255，等级 (data 整除 256)&255，时间 data 整除 65536。按 Java 有符号整数运算。保存到 PlayerMuddyControl/MuddyLevel，saveNBTData PC 24 写整包。未见该属性同时保存自定义氧气。MuddyEvent 死亡 PC 36、41、46 依次写等级 0、类型 −1、时间 0，按位或 −1 会将整数全置位，最后保留低 16 位，实测为 65535。不能假设类型 getter 返回 −1。
- MFQM.getMuddyLevel CFR 2165，Δ=posY+眼高−回调方块 y。按严格小于 0.7、1.04、1.1、1.21、1.32、1.53、1.67、1.98、2.14、2.4 首个命中返回 10、9、8、7、6、5、4、3、2、1，否则 0。不同于阶段 C 的运动 K。临界点须保留浮点减法。
- 普通流沙 CFR 541–554 等在 QSCover 和服务端条件下比较 新等级×(本材质上限/1000f) > 旧等级×(已有时间/1000f)。严格胜出才换等级与类型，沿用已有时间，未到上限则加 inc 后钳位。普通流沙 5000/100，松软 2000/100。按实际回调次数推进，非每 tick 固定。Mud CFR 669–684 有独立规则，左侧直接用新等级，类型查 MireBlock 得 9，加 50、封顶 1000。BrownClay 通过 meta 可选 23、24 两个槽。不能按注册键直接套表。污渍属性挂在玩家，猪只做空气对照。
- MuddyEvent.onLivingUpdateEvent 仅服务端玩家、类型非负且时间正。PC 65 是 isWet，不等同眼睛没入水。湿且两种 LiquidMire 的 L 均否（78、91），时间减 5+旧时间整除 100，最小 0。世界时间整除 16 且等级>5 再降一级。干燥时每 1024 tick 若等级>5 且时间<1000 降一级，每偶数 tick 若时间高于对应 dryFloor 再减 1。时间为 0 不保证清空类型或等级。雨淋未实测。getLastMuddyType 的上界使用 >length，不能把等于 length 的异常槽当安全值。
- MudModelRenderer PC 25–36、267、286。时间>50 且等级>0，按类型取 RGB、透明度 min(1,time/1000f)，按族选 slime 或 mud 的等级减一纹理。代码类型检查含等于数组长度的边界，合法槽 0..32。原始 64×32 遮罩统计见 masks.csv，按传统头、帽、腿、躯干、臂 UV 矩形内非零 alpha 计数，含可能的未使用像素。1–2 级仅腿区，3 级扩展至躯干和臂，泥类 6 级、黏液 7 级起涉及头部。未测各姿势可见像素。原版有半透明像素及混合，不是现代不透明贴肤方案。

## 受困与恢复

CustomPotionEvent.onLivingUpdateEvent CFR 122–157 先移除同 UUID 的旧减速。Level>0 时令 P=Level−5，field_70124_G 是 isCollidedVertically（PC 72），真取 c=0，否则 c=1。P<250 时跳跃移动因子除以 max((1+P(1+2.5c)/1000)^8,1)，速度比例 max(1/(1+P(1+c/2)/50)^2,0.02)。否则因子清零、比例 0.02。因子低于 0.005 归零。以操作 2 施加 speed−1 的非保存修饰并设 Level=0，下一次若仍为 0 转 −1。PotionStuck 的 NBT 读写为空，初始化 Level=−1、TarTreads=0。客户端 FOV 事件还会缓存视野并考虑使用物品。此段为静态证据，未做药水全分支实测。
