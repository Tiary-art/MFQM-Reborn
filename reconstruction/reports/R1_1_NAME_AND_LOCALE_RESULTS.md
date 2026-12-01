# 显示名与语言

以原版默认配置客户端的实际堆栈显示名裁定英语。来源表保留语言文件行、注册时的名字候选及原版输出。两种文本来源冲突时，按实际堆栈逐项裁定。简体中文由本项目翻译，旧 JAR 只提供英文、俄文语言文件。

| 现代 ID | R1 英文 | R1.1 英文 |
|---|---|---|
| `mfqm:soft_gravel` | SoftGravel | Soft Gravel |
| `mfqm:soft_gravel_1` | SoftGravel | Silt Sludge |
| `mfqm:moor` | Moor | Temp Morass Converter |
| `mfqm:morass` 及其 1–8 号变体 | Morass | Moor |
| `mfqm:gas` | Gas | Poison Gas |
| `mfqm:chocolate` | Solid Chocolate | Chocolate |

`Wax（暂用原版材质）` 改为「蜡」，`Slurry（暂用原版材质）` 改为「稀泥浆」，`SoftSnow（暂用原版材质）` 改为「松软积雪」。收藏物品的功能提示继续显示在 tooltip。两种语言实测取自安装包加载后的 `ItemStack.getHoverName()`。

[逐项来源及实测名称](../mapping/R1_1_NAME_PROVENANCE.csv) · [语言全差异](../checks/R1_1_DIFF_FROM_R1.json)
