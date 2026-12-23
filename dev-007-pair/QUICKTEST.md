# 两款 YSM 玩家模型 · Windows 短测

酒狐采样高度修正实验版，尚未完成 Windows 实机验收。仅临时单人世界，不开放局域网。备份实例并移走其他 MFQM。使用 Java 17、MC 1.20.1、Forge 47.2.0、YSM 2.6.5 Forge，安装本目录的 mfqm-dev007-pair-public.jar（或私有版，二选一）。先关闭光影和额外渲染插件。无需女仆模组。

保留已用的其他实验参数，下面各项只留一份，重启游戏。

```
-Ddev004.coat=true -Ddev007.ysm=true -Ddev007.ysmTrace=true
```

1. 在 YSM 模型选择界面选内置 Default 默认模型、第一张皮肤。不要选 Alex 或 Steve。关闭菜单，F5 第三人称，站立走入普通流沙，先一只脚再两只脚，停留 5 秒。
2. 到干地走动、转身，再进水保持双腿浸没。观察离开后是否保留，入水是否逐步消退。
3. 换酒狐分组第一款 Wine Fox（01_taisho_maid，大正女仆造型），同样选首张皮肤，保持人形，双腿一起陷入，重复离开和清洗。酒狐左右腿共享贴图，单腿不染属于已知限制。切换模型会清空适配器污渍。

本次只需测酒狐。保持默认大小，第三人称站立，脚落池底，先在宽至少 3 格、深两格的流沙池中心停留，再离开检查头脸和耳朵。用两层水源的宽池浸没，脚贴底，保持第三人称约 15 秒再检查。只有角色在世界中被渲染时才采样，切菜单或第一人称会暂停。原有参数可直接沿用。日志应出现 profile=wine_fox/01_taisho_maid scale=0.65。若调整过模型大小，可用 -Ddev007.foxScale=0.65 调整采样比例，重启生效，范围 0.5 至 1.0，1.0 为旧行为。比例越小，同一深度覆盖越多。不要同时装旧包。

失败时只需发 logs/latest.log 中含 [MFQM-PAIR] 的行及一张双腿离开后的截图。不必重复跑诊断器。registered 表示已监听，profile 表示模型匹配，SUBMITTED 表示已提交材质，不能证明屏幕已显示。dirty 是当前污渍像素，added 和 washed 是当前模型累计着色和洗去数。NO_EVENT 表示当前窗口无有效事件，UNKNOWN_MODEL、OTHER_SKIN、OTHER_OVERRIDE、INACTIVE 表示保留原绘制，disabled 表示异常停用。没有独立 R2.1 日志。

如需同时回归原有女仆路径，另装车万女仆 1.5.3，沿用 -Ddev007.maid=true -Ddev007.skins=true。此次不适配 YSM 女仆。回退时移走本包，换回原 MFQM 并恢复旧参数。仅停用新适配可改 -Ddev007.ysm=false 后重启。

完整工程根目录 CMD，安装 Java 17，私有构建另需 Python 3 和本地 MFQM 原始 JAR。脚本不需要也不提取 YSM 包。输出 local-original-assets\dev007pair 下的 mfqm-dev007-pair-public.jar 或 mfqm-dev007-pair-private-local.jar，私有包勿上传。

```bat
dev-007-pair\build-local.cmd
dev-007-pair\build-local.cmd "D:\Mods\MoreFunQuicksandMod-1.1.1-1.7.10.jar"
```
