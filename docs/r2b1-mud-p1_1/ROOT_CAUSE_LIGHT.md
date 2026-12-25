# 封闭室实测与材料衰减

石墙封住其他进光路径，屋顶接收直射天光，侧墙外有海晶灯，中心玻璃支撑沙子。分别读 SKY 和 BLOCK，记录屋顶/墙的实际 BlockState。基线单层泥浆的衰减只有 1，室内两项均为 13；两层仍为 12。相同几何的石头测得 0/0。这证明存在光照传播缺陷。[逐状态对照](LIGHT_AND_RENDER_MATRIX.csv)

SinkingBlock 继承的 BlockBehaviour.getLightBlock 通过遮蔽与几何得到默认衰减。noOcclusion 与实际形状组合使致密块透光。修复让方块自己回答 getLightBlock、propagatesSkylightDown。保留 noOcclusion、动态选择/碰撞形状、视线判定和模型绑定。本轮没有独立复现模型缺面。

原始 JAR 以 QSOpacity=false、true 分别运行。旧默认 false，泥浆及普通流沙的衰减为 3；本次按用户要求采用旧 true 分支的致密外观（旧 255，对应现代上限 15）。松软流沙固定为 3，filled 改变几何。密网 3，蜡、垂挂苔、腐化沙 0。TempVore 构造函数给出 4；它在旧实机取样前消失，不能拿空气读数验证其瞬时遮光。[原版默认](../../deliverables/r2b1-mud-p1_1/logs/original-false.log) · [旧版开启不透明](../../deliverables/r2b1-mud-p1_1/logs/original-true.log)

现代单、双层泥浆与普通流沙均为 0/0。松软流沙的标准小室分别为 11/11 和 8/8。0 衰减材料仍让直射天光穿过。公开、私有正式客户端另在较大的房间中取样，因光路长度不同，绝对值不同。存档重开时泥浆屋顶保留 depth=3，室内仍为 0/0。

公开客户端还在相同厚度下交叉测试了中午与午夜，记录客户端实际世界时间。重载测试包后，蜡的六个面分别解析为砖、金块、圆石、蓝冰、沙、红沙，屋顶天光仍为 15。切回 depth=3 泥浆，天光与方块光均为 0。可在下表对照公开版、Linux 私有版和重载后的游戏记录。[68 条客户端读数和各面材质](evidence/CLIENT_RENDER.csv) · [公开版游戏截图](evidence/public)
