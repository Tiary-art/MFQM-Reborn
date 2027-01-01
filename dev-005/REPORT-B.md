# B 批 · 九种材料

纳入 dry_quicksand、jungle_quicksand、mire、wet_peat、brown_clay、sinking_clay、wax、soft_snow、soft_gravel。只向这批材料开放共享入射、限定游泳和适用的贴墙规则。R5 额外输入仍只给 quicksand。Soft Ash 的运行时定义 soft_ash 按 soft_snow 注册族路由，保留定义。Mineral Clay 旧值 4 放置为 brown_clay variant 1，Silt Sludge 对应物品 soft_gravel_1 与 soft_gravel variant 1。见 LegacyVariants.Sample 和 variants.csv。变体独立物理未闭环。

复核 ORA-F 调用点与冻结 CFR。BrownClay 的活体门位于 208 行起，入射 PC 752/764/776、移动 857、跳跃 930/942/954、身体 1171。JungleQuicksand 对应 920/932/944、1025、1098/1110/1122、1272。入射及跳跃只给玩家，分别 1/2 尝试三次。移动为非 splash 时 1/5 尝试一次。沿用 R3 外门和位移阈值。kof2>1.5 在这两个对象保护的是声音分支。身体门分别每 32 刻 1/10 和每 16 刻 1/5。仅接入上述入口，不给全部材料套泥浆。使用 R3 上浮、延迟与搜索，现代受控采样和原版方块回调顺序不等价。装备、联动生物、深层气泡与木棍仍待核。其余材料原版能力与待办见 materials.csv。
本次构建与单测通过。客户端记录随统一验收提交，恢复点为 logs/B.log.gz。

B 版九种默认状态在脚本通道中均有 5% 交接记录。日志记录 jungle_quicksand 的 move、idle 和 brown_clay 的 idle 创建。此为客户端对象创建，不证明画面逐帧通过。最终参数复核另见 all 组。
