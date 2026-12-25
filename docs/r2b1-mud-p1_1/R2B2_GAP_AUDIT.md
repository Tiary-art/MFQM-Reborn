# 表面、气泡与探棍的证据边界

**PREPARED**。逐状态矩阵覆盖 50 个现代注册方块的 341 个合法 BlockState，包括 13 族流体的全部 LiquidBlock.level。原始 metadata 不能从现代状态的同名整数推导。表中的世界写调用是候选，包含材料转换与邻居写入，需回到对应方法辨别。资源列仅为归档中的候选命名，尚未证明全部帧在每个状态出现。[证据矩阵](R2B2_EVIDENCE_MATRIX.csv) · [方法描述符与原版调用偏移](evidence/R2B2_CALL_SITES.csv)

- 实体进入、溺没、随机展示和探棍落点是不同入口。BlockMire 的实体回调可修改 metadata，空闲展示回调在上方为空气时才尝试气泡。右键空手直接产泡没有在该类取证。
- ItemLongStick.func_77648_a 第 95–105 行在未使用物品时开始使用，服务端创建 EntityLongStick，客户端挥手。方法返回 false。func_77659_a 的空中使用另走 FoodControl。此处没有直接扣掉一根棍子的语句；完整消耗、冷却及其他事件重入仍需实测。
- EntityLongStick 第 93–116 行分别查看命中格和下一格，按 EntityRope.quicksandIDS 的位置选择声音、粒子和气泡。表里列出的 case 仅在前置碰撞判断及索引成立时有意义。BrownClay 在表中两次出现，循环没有 break，采用最后一个匹配；不得把污染槽位作为棍子索引。卷须、表内没有 spawnStickBubble 的 case 也不能推广为所有入口都无气泡。
- 旧 EntityBubble、RenderBubble 及 MFQM.spawnQSBubble、spawnBodyBubbleRandom、spawnStickBubble 是分别取证的对象。客户端展示随机与服务端实体广播需要分开验证。1.7.10 实机光照/水测试没有触发并记录整套气泡行为，矩阵保留 ORIGINAL_RUNTIME_NOT_RUN。
- 现代的实体接触、下沉、皮肤同步已存在；R2-B2 还缺老 metadata 恢复、纹理面选择、各分支 RNG 次序、多人观察与晚加入回放。运行时代码本轮没有增加气泡、长棍或工具装备。

### Mire 的泡怎样取得纹理、声音和寿命

BlockMire 第 764–770 行注册 Mire 系列和两张侧面图。RenderBubble 第 42–43 行实际向材料请求第 1 面及对应 meta 的图标，并绑定方块图集。单独看到渲染器的 Larvae.png 字段不能据此替换气泡贴图。MFQM 第 2446–2462 行先检查客户端和 QSBubble；音量大于 0.4 时，关闭效果走三个 blockcrack 粒子，开启时按 size=2.5−随机浮点×1.75 取大小，再由 floor((1000+nextInt(500))×size) 取寿命。后续音效还有独立随机消耗。EntityBubble 第 82–100 行每 32 个世界 tick 检查脚下材质，并用 Sys.getTime 与 liveTime 比较，结束时使用液体弹响。不能直接把这个时钟单位硬译为游戏 tick。探棍实体的产生在服务端，和这些客户端展示规则是两件事。[原始方法索引](../../reconstruction/manifest/ORIGINAL_METHODS.csv)
