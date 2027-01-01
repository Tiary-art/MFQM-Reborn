# 原版技术百科增量 A · 玩家在什么情况下会遇到触手？

**适用版本：MFQM 1.1.1，Minecraft 1.7.10。** 下列说明将社区文献的修订号与原版入口并列。它补充 ORA-001 的百科证据目录，原有研究稿仍可查阅。

### 泥浆里有触手，需要铺满九格吗？

在合格区块实验中，横向四邻和下方都是同一种材料、对角全为空气，位置仍能通过检查。移除任一横向邻居后，检查失败。Wiki 修订 372 记载了至少 3×3、深两层的坑。原代码对**可否生成**和**已经生成之后如何改地形**使用不同的范围。前者只查十字邻接和正下方，后者的泥质触手确实有 3×3 水平扫描。即使位置合格，也还要有通过时间、实体、随机和药效检查的一次接触。[Wiki 修订 372](https://more-fun-quicksand-mod.fandom.com/wiki/Special:PermanentLink/372) · [原版规则与坐标](METHODS.zh-CN.md) · [真实布局对照](EXPERIMENTS.zh-CN.md)

### 为什么同一片材料会有不同结果？

Jungle Quicksand、Soft Quicksand 和 Mud 对区块首次随机选择使用的上界依次是 10、20 和 40。盐、世界种子和区块坐标决定这一层选择；活体接触还会消费共享世界随机数。地形、上方材质、有效泥深和状态也会阻断入口。Wiki Mud 修订 545 描述了旧版本 Bottomless Mud 的经验；在 1.1.1 中，只读物品显示名或放置时的 metadata 无法预测每一次生成。[Wiki 修订 545](https://more-fun-quicksand-mod.fandom.com/wiki/Special:PermanentLink/545) · [方法与状态](ledger/reviews.tsv)

### 扔食物会直接生成抓人的触手吗？

本轮两次合格专服试验中，在第64总刻各试64个生猪排，各有15个掉落实体死亡并新出现15个 LongStick。同刻的苹果和木棍均无反应。“狼喜欢的肉食”是游戏物品谓词；掉落实体的垂直碰撞状态也影响触发。该反馈与生成用于抓取活体的 EntityMudTentacles 属于两条入口。当前没有给出所有原版或第三方食物的等价清单。[Wiki 食物段落定位](ledger/claims.tsv) · [服务端结果](ledger/runtime.json)

### 地上的触须、吞噬血肉的触手与泥质触手

可放置的 Tendrils 方块碰撞时调用 setInWeb。吞噬血肉通过自己的配置与生成条件创建 EntityTentacles；泥质触手是它的子类，另有材料检查与地形更新。Wiki 中吞噬血肉的“100%”不能解释为 1.1.1 每次接触必定生成。客户端渲染器区分两类实体，并依据动画计数取纹理。具体拖拽、解脱方式及可选维度搭配仍应按版本与条件引用。[Wiki 修订 372](https://more-fun-quicksand-mod.fandom.com/wiki/Special:PermanentLink/372) · [方法 A05–A13](ledger/reviews.tsv)

### Sandy Blob 身边的粉色是什么？

在松软流沙样本中，接触给 Sandy Blob 短暂再生，原版药效更新产生粉色 mobSpell。客户端实测 RGB 为 #CD5CAB。它在自己的更新里还会发出沙块碎屑。Wiki 修订 472 把它放在 Vore Slime 的文章里；类的直接父类则是 EntityLiving。这个样本说明了一种可复现的粉色来源；背景不同、药效混合或未知版本的旧录像仍须独立判断。[Wiki 修订 472](https://more-fun-quicksand-mod.fandom.com/wiki/Special:PermanentLink/472) · [客户端观测](logs/client/game.log)

### 引用边界

正式中文百科原稿、图鉴原图、作者录像和被提及的私人截图未随本轮资料取得，逐页或逐帧核查为 BLOCKED。Wiki 画廊文件名只能定位引用。用户记述的原版船下沉与现代船浮力设计已分开归档，未纳入本轮实测。第三方胶水没有计入原版内容。本轮未验收自然游戏中每种材料的触手出生率、玩家全程受困轨迹、多人同步或连续治疗量。[证据分类](ledger/evidence.tsv)
