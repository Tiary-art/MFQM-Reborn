# 放置证据与边界

基线为 Tiary-art/MFQM-Reborn 的 ora-001-original-audit，e85564ea1214658396c650de812d4b8885541d95（#46）。原版为 1.7.10 MFQM 1.1.1，SHA-256 为 `2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b`。未改写。查阅 research/original-phase3/evidence/source 下同名 CFR，另用 JDK 17 javap -c -p 对原 JAR 核对。bytecode.csv 给出选定字段、调用与方法内 PC。按类短名、方法名回查 reconstruction/manifest/ORIGINAL_METHODS.csv 的完整 owner、descriptor 和 Code SHA。原版部分为静态证据，没有在本轮重跑旧版游戏。

## 支撑

* 旧 BlockBush.func_149742_c 先过父类再查底物。旧原生 ajr.c 的 PC 23 调用 func_149854_a。MFQM 文件中另有 canThisPlantGrowOnThisBlock，不能仅凭命名认定在每个 Forge 补丁下都能覆盖该调用。可尝试放置与 func_149718_j 存活分别处理。现代放置直接拒绝不存活的目标，避免先扣物再消失。旧版物品逐个点击路径仍为 UNKNOWN。
* MFQM.preInit PC 7686 与 6902 写入 BlockMeat 和 BlockSwallowingFlesh，二者使用 Material.field_151583_m。BlockTent.func_149718_j PC 13 检查固态，29、47、65 比对宿主。MFQM.postInit 354–392 从 BoP 名称查找 FleshBlock。不映射到临时肉洞，不按包含 flesh 的现代 ID 猜测。Forge 47.2.0 默认植被支撑可放宽普通土壤限制，故单独覆盖 canSurvive。
* BlockLeaves 和 BlockMoorGrass 查 Material.func_76220_a 或 func_76224_d。用 1.7.10 Forge 的 deobfuscation_data 与 vanilla.jar 对照 awt.a/d、aws 及 aww。草先在 PC 10、26 排除 WetPeat 与 Mire。现代使用实体固态、液体方块以及原有沉陷方块桥接，排除两个 field_151567_E 临时洞。此桥接对第三方特殊材料为 PARTIAL。普通 BlockItem 点击液体格可能尝试替换它，验证液面存活应从相邻硬方块侧面向液体上方放置。枯叶继承 BlockBush，没找到堆叠入口，不加层数。
* LiqFixer 在 MFQM 静态初始化 1290–1291 为 false。CustomWorldGen.generate 在生成期间置 true 并恢复，含异常路径。正常卷须与枯叶的 func_149726_b 计划一次更新，func_149695_a 在 PC 13/24 检查并直接清空。现代用邻居形状更新和空手无掉落，实现撤底移除；未照搬生成开关和父类定时复查。两者剪取返本体，旧额外 metadata 的独立栈仍未开放。
* 沼泽草新增 stage=0…5，旧无该属性默认 0。3–5 外框高 0.25，其余 0.8，横向 0.1–0.9。4 在 Morass 或 Bog 上随机刻有 1/10 机会成熟为 5。剪取 5 返 4，其他保留。普通 0–2 每次种子判定 1/8，5 返 2–5 蔓越莓。未新增创造栏，未实现右键采果、独立贴图和生成规则。
* BlockCustomLilyPad.func_149718_j 查范围、水材质、Bog 或 StableLiquidMire 与底格 meta 0。func_149650_a 返回空，func_149636_a 空实现。原注册 PC 8054 用普通 registerBlock。沿用现代 PlaceOnWaterBlockItem 源射线，按世界范围与真实液源、level=0、上方无液体判定。普通水只接纳原版水方块，不把含水结构或任意水标签流体当宿主。

## 变体、环境与桶

* BlockBlossomSlab 继承 Block，func_149719_a 与 func_149668_a 均为 0 上、其他下。保留 SlabBlock 状态兼容旧存档，阻止新拼合。BlockWaxWood.func_149689_a 为 floor(yaw×4/360+2.5) & 3，第二组另加 4。普通采集为丛林原木并有独立蜡路径，精准采集归组。mineral_clay 的旧 4 编码为现代 1，morass 的精准采集按 1–8 裁剪。BlockLarvae 的普通数量为 nextInt(2)+2，精准返回自身。幼虫、诱香花仍缺完整方块实体生命周期。
* 四种松散方块均保留随机刻并补上放置、邻居更新计划刻。原版 Block.func_149738_a 即 aji.a(ahb)，返回 10。普通流沙与沉陷地毯每次 1/5 尝试下移，松软流沙与松软砂砾 1/2。未抽中时砂砾等 50 刻，其余等 100 刻。每次至多一格。地毯不查邻液，另三种按西、东、北、南、下、上依次查，先遇水停止查找但仍走下移判定，先遇熔岩则分别变干流沙、沙和砂砾。未复刻烟雾和声效。现代保留安全边界，仅允许空格、已加载、界内、无数据的目标并检查 Forge 取消。16 色混凝土共用 CoreSinkingBlock，按注册对象排除松散更新，不改运动或填充属性。
* 13 种流体方块和 13 桶分别测试。保留 MaterialFluidItem、MaterialBucket、SolidMaterialBucket 和 SafeMaterialFluid。黏土桶两态和沙桶走固体分支。ItemChocolatePowderBucket 继承 Item，没有倾倒入口，MFQM.preInit 8595 起注册并用作配方材料。三项未在旧栈表匹配的桶保留 UNKNOWN。现代流体物品入口不等于原版玩家持有同类 BlockItem。
* 额外扫描原 JAR 中 Item 类的右键与 World 写入。ItemMyPotion.func_77648_a 在指定花和空间检查后 PC 48 调用 spawnMucusBlossom，PC 10 至 115 写入植物墙台阶与植物墙组合，列为独立技能待办。ItemLiqGun.func_77659_a PC 230 为清空，不是新增放置。继承、间接实体写入和第三方事件未做穷尽证明。
* 隐藏项 sandstone_trap 在 CustomGenerationEvent.populateChunk PC 440/445 写入。temp_vore 来自 BlockBlossom.checkVoreHole，temp_meat 来自 BlockMeat.checkMeatHole，检查周围可替换或液体目标，肉洞还排除酸。见相应 CFR 264–298、440–474。未新增创造栏、世界生成或特殊洞逻辑。
