# 三个入口与两条触手链

研究对象为 MFQM 1.1.1。文中的槽名是 JVM 局部变量的语义别名。以 A01、A02、A03 查台账可获得完整 owner、descriptor、原始 Code SHA-256 和反汇编行号。三个方法有 41 个显式跳转位置，其中 2 个 goto 各只有一个结果，其余条件各有两个结果。80 项可按目标 PC 检索。[方法台账](ledger/methods-delta.csv) · [逐分支解释](ledger/control-flow.csv) · [槽与常量](ledger/variables.tsv) · [SRG 与 stable_12 名称](ledger/srg-sites.csv)

## A01　位置是否合格

1. 开启 QSMudTentacles 并位于逻辑服务端。未安装 AoA 时仅维度 0 合格。AoA 标志开启时也容许配置的 Gardencia。PC 42–43 和 54–55 是不同的失败出口。
2. PC 56–137 按上、下、西、东、北、南顺序读方块。上方必须异于传入块，下方和四个水平邻块必须与之为同一方块对象。此处不读中心、对角或任何一格的 metadata；槽 5 从未载入。内部调用者传入的块和游戏实际进入该碰撞回调的前提仍然重要。
3. PC 140–199 从块坐标取得区块。按引用身份选择 Jungle Quicksand 的 10、Mud 的 40、其余的 20。以盐 987654321L 取得区块 Random，取一次 nextInt(bound)，非零即失败。固定种子、区块和材料时初次抽值可重现。实际碰撞调用者仅发现三种材料。
4. PC 202–215 仅在抽值为零时调用 A04。该方法从 y+1 至 y+15 含两端，逐格读 Material.isOpaque，遇真即拒绝。它不读取整个天空列，也不要求这 15 格全部为空气。

1.7.10 原版 Chunk.getRandomWithSeed 在 PC 0–63 新建 java.util.Random。设 X、Z 为有符号区块坐标，从世界长整型种子依次加上 (long)(X×X×4987142)、(long)(X×5947611)、(long)(Z×Z)×4392871L、(long)(Z×389711)，最后与盐按位异或。括号内 int 乘法保留 JVM 溢出，之后才扩展为 long。A02/A03 的 world.rand 与此临时 Random 相互独立。[原版依赖方法及哈希](ledger/vanilla-methods.csv)

## A02　活体触发

依次要求配置开启、服务端、非空 EntityLivingBase、宽度严格小于 1.75、垂直碰撞标志为假。世界**总刻**模槽 7，余数零才消费共享世界 RNG 的 nextInt(槽 8)；该值为零才调用 A01。实际调用者传入正数，方法没有零除或非正上界保护。field_70124_G 是 isCollidedVertically，field_70122_E 才是 onGround。

PC 82–145 取得 weakness 和 digSlowdown，各取零起算 amplifier，缺失用 -1。仅当 weakness > -1 **且** digSlowdown > 2 时被这项组合判定挡住。构造 EntityMudTentacles 的 X、Z 取目标位置，Y 为 min(目标Y+0.5, 方块Y+1)，保存原目标，high 为方块Y+1，初始动画时刻为0。调用 spawnEntityInWorld 后丢弃布尔结果，方法返回 void。

|碰撞调用者|活体入口与前置约束|非活体入口|
|---|---|---|
|BlockMud|PC 2073 传 128/10。若格 metadata <3，先取它与 getMudDepth 的较大者；若该结果为正且 getMudSafe 为正，又将有效值置0。有效值0、MuddyBlob、免疫非玩家各有提前返回。末端 AoA 判断是“未启用或不在 Abyss 或不在 VoxPonds”的析取，维度 ID 相等时语义可能不同。|PC 3519 调 A03，setInWeb 是单独调用。|
|BlockSoftQuicksand|PC 1215 传 64/10，meta 局部从0开始。SandBlob 在此前取得再生并沿自己的运动分支返回。|PC 2879 调 A03。|
|BlockJungleQuicksand|PC 1430 传 64/10，读取格 metadata。受兼容免疫的非玩家会提前返回。|PC 2502 调 A03。|

Mud 的 Affect 依赖 MuddyBlob、TBL 实体类表、ABC 的 Dim1/3、WLD/EUD 维度中的 EntityMob，以及 AoA 的 Abyss 中 EntityMob 和指定的 Gardencia、Greckon、VoxPonds 非玩家。Jungle 的 TBL 类表、ABC_MIC 的 Dim2/3/4、AoA 的 Abyss/Gardencia 也可关闭影响。外部模组当前未安装。碰撞方法在入口之前还可能消费声音、运动或药效相关随机数，不能将 10 的上界直接换算为每次任意接触的生成概率。

## A03　掉落的食物

PC 0–63 检查配置、服务端、非空 EntityItem、ItemStack 所含物品是 ItemFood、没有垂直碰撞、isWolfsFavoriteMeat 为真。PC 66–102 先判总刻模64，再消费 world.rand.nextInt(5)，再判 A01。PC 105–146 施加 generic 来源、1000.0f 伤害。随后在物品的 X/Z、方块 Y+1 创建 EntityLongStick，持有者为 null，并传入格坐标。两次布尔返回值均未用于后续判断。

LongStick 的更新在服务端执行 setDead 并返回。客户端另读方块、metadata 和 EntityRope.quicksandIDS，再按材料索引处理颗粒、声音或气泡。A03 自身没有创建活体抓取触手，也没有直接指定一段统一的音效。本轮观察了落物死亡和 LongStick 在服务端的增加数。各材料的实际声音仍待采集。

## 三种同名线索

- **BlockTent** 是可剪的 BlockBush。碰撞回调 PC 0–5 只有向传入实体调用 setInWeb。它有独立方块图标与支撑规则。
- **EntityTentacles** 的血肉生成路径受 QSTentacles 控制。还判断实体宽度、垂直碰撞、下方同块、总刻模64、world.rand.nextInt(2)、药效组合、侧别及部分 AoA 维度。父类更新负责目标、生命、动画、声音及拖拽。其存在性检查识别 Swallowing Flesh，父类 ManipulateWithTerrain 为空。watcher 25/26/27 分别关联目标 ID、动画计数及触手生命。
- **EntityMudTentacles** 继承该父类，独立配置 QSMudTentacles，模组实体注册编号 98；血肉实体为109，LongStick 为106。两个触手配置项分别从 Options 读取，生成配置的缺省值为 true，getBoolean 调用的回退实参为 false。泥质子类检查实体同一 XZ、floor(Y±0.5) 两格内是否仍有 Mud、Jungle 或 Soft。地形方法每32总刻可扫描3×3，把符合材料、坐标和高度条件的 Mud 写至 meta 3，更新标志3。高度局部在内层循环被改写并复用。生命周期、网络时序及兼容组合保留 PARTIAL。

客户端注册 RenderTentacles(0) 和 (1)，分别对应血肉和泥质实体。纹理选择器对 AnimLifeTime >10000 使用 max(10100−计数,0)；有效计数 >80 取阶段2，>60 取阶段1，否则取阶段0。几何绘制另有 >30 和 >70 等条件。16 次客户端注册渲染器查询覆盖两种类型的边界和回缩状态；未逐帧验收最终像素。[客户端日志](logs/client/game.log)

## Sandy Blob 的粉色粒子

EntitySandBlob 与 EntityMuddyBlob 的直接父类均为 EntityLiving。SandBlob 自身更新在 PC 176 和 378 可发出沙块碎粒，PC 224 进入 EntityLiving 更新链。普通流沙和松软流沙分别在 PC 1124、1070 对 SandBlob 调用 addPotionEffect，参数为再生 ID 10、5 刻、放大器1、非环境效果。BlockSinkyLiquid 对 MuddyBlob 的放大器是4。

原版 EntityLivingBase.updatePotionEffects 将同步的药效颜色拆成三通道，再调用 World.spawnParticle。客户端 RenderGlobal 的 mobSpell 分支在 PC 593–636 建立法术粒子并将三通道传给着色方法。真实客户端在 Sandy Blob 更新栈中收到 69 次 mobSpell，RGB 均为 (205,92,171)，与专服从原版再生药效读出的 13458603 相符。这解释了松软流沙场景中的粉色事件。多药效混色、受伤分裂和其他材料需要分别取证。
