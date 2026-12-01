# 按物品栈查结果

主表包含 174 个原版候选，再追加独立的现代栈。旧栈用原对象和 damage 识别，新栈用注册 ID 和实际 NBT 识别。例如多个泥浆深度共享 `mfqm:mud`，通过 `BlockStateTag.depth` 区分。原版隐藏对象仍有独立记录。世界状态的检查结果单独按预期状态、观测状态与位置记录。

可先按显示名搜索，再按 `tracking_key` 联查名称来源、GUI 数值和旧版缺口。资产的 SHA 相同只证明文件字节。相同 sprite、成功绘制、世界外观与完整玩法各有独立字段。

[物品主表](../mapping/VISIBLE_CONTENT_PARITY_R1_1.csv) · [现代创造栏顺序](../../deliverables/r1_1/visual-catalog/INDEX.csv) · [旧候选未映射项](../mapping/R1_1_LEGACY_UNRESOLVED.csv) · [矩阵字段变化](../mapping/R1_1_MATRIX_DIFF.csv)
