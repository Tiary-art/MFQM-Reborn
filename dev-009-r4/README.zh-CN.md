# DEV-009-R4 ｜ Morass 封闭区域支撑实验

从 #51 合并点 db274c5 构建。用户已认可 R3 泥潭活动触发的岸边破裂节奏。R4 只改 Morass 的碰撞形状选择。普通构建不带 R4 标记，沿用原逻辑。见 [试用步骤](QUICKTEST.zh-CN.txt) 和 [结果](RESULTS.md)。

## 为什么草地里会沉到底

原版 [BlockMorass](../research/original-phase3/evidence/source/BlockMorass.cfr.txt) 184–225 与 [字节码](../research/task-001/evidence/MoreFunQuicksandMod__main__blocks__BlockMorass.bytecode.txt) func_149668_a 检查 metadata < 9 及水平四邻材料标志 func_76220_a（PC 138，循环末次重复南邻）。任一为假，返回高 0.51 格的碰撞箱，否则返回 null。运动回调另有速度修正，碰撞箱为空不能证明其运动和 Mire 相同。

在隔离的 1.7.10 集成世界用 [探针](legacy/LegacyWorldProbe.java) 设置四邻为同一种方块，逐档直接查询原方法。[80 条记录](logs/original.txt) 依次为邻格、标志、metadata、碰撞顶面相对格底高度。草方块、石头、Morass、Mire、玻璃均无箱。空气、水、高草在 0–8 档有箱，9 无。这里没测旧版自然下陷或脚感。

## 实验取舍

早期 P6（2c310dd、bc77804）有分档支撑，见 [P6 报告](../docs/r2-arch-p6/COMPLETION_REPORT.zh-CN.md)。R1 恢复边缘规则后已没有该分档。R4 将二者按优先级组合，属于现代适配。

|环境|variant|硬底顶面高出格底|距格顶|
|---|---|---|---|
|露边|0–8|0.51|0.49|
|封闭|0 默认|0.70|0.30|
|封闭|1|0.50|0.50|
|封闭|2|0.25|0.75|
|封闭|3–8|无|由下层决定|
|任意|9 或 Mire|无新增支撑|由下层决定|

沿用 R3 的 isSolid 与 SinkingBlock 判据，未加载邻块不强加载，无法确认封闭时不补底。较早被托住会间接改变破裂资格。例如 1 档站稳时脚高 0.50，feet+0.5<0.9 不成立，不能靠静站直接触发该门，仍可被邻格带破。没有改动抽签、计时、湿度或运动写入。旧存档不改 ID、属性和队列。请使用新测试场，避免在已沉入新增碰撞箱时切换。联机未验证。
