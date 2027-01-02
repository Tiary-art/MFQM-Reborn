# DEV-014-R1 松软砾石坑

本次只修改新地形生成。重点是让较大的子坑也能完整落地，保留灰色沙砾外带、松软砾石阶梯与沉陷坑底。窗口仍只有 48×48，不能保证每个坑有六格外圈，也不能容下所有组合。没有改光照、AO、材质、碰撞、沉陷或其他地形。

## 临时世界简测

Java 17、Minecraft 1.20.1、Forge 47.2.0。先移走其他 MFQM。只装 mfqm-dev014r1-public.jar 或以下本地私有包之一，无新增必装依赖。Windows 解压对应提交，在仓库根目录执行，需 Python 3 和 Java 17。

~~~powershell
.\dev-014-r1\build-local.cmd "$env:USERPROFILE\Downloads\MFQM-Original\[更多流沙] MoreFunQuicksandMod-1.1.1-1.7.10.jar"
~~~

输出 local-original-assets\dev014r1\mfqm-dev014r1-private-local.jar，仅限本地。无参数生成 public。本次交互无需额外开关。沿用 #58 参数，重启生效。

~~~
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev005.entry=true -Ddev005.acceleration=B -Ddev005.end=5 -Ddev005.power=2 -Ddev005.walk=0.21585 -Ddev005.drag=soft -Ddev007.maid=true -Ddev007.skins=true -Ddev007.ysm=true -Ddev007.ysmTrace=true
~~~

## 在普通世界验证

1. 仅用于一次性新存档。在建世界时进入“数据包”，把同目录的 **mfqm-dev014r1-worldgen.zip** 放到数据包文件夹并点箭头启用。不要解压出额外父目录，也不要把 ZIP 放进 mods。选默认世界类型、生成结构开启、允许命令，首选种子 `2027`。测试期间关闭其他地形包。可选 `-Ddev014.trace=true` 仅开启日志，不控制生成。
2. 用 `/datapack list enabled` 确认。建议先看大坑，种子 **2027** 和 **42** 分别建档。下面命令逐行复制。

种子 2027，先俯视，再看内壁。

~~~
/gamemode spectator
/tp @s -22840.5 116 -16321 0 82
/tp @s -22840.5 75 -16315.5 0 18
~~~

种子 42，检查坡顶和两坑衔接。

~~~
/gamemode spectator
/tp @s -27616 110 16232 0 74
/tp @s -27617 84 16236 180 30
~~~

3. 等周围渲染完成，确认外圈、内壁和坑底有层次。观察坡顶及坑内有无孤立块，等待十秒，退出再进入。如果异常，请保留种子、F3 坐标、近景截图及 PIT14 日志。两个坐标均来自定向请求对应 owner 的普通世界，其他地形包或不同加载顺序可能影响结果。
4. 不加参数即使用 R1 平移策略。对照用 `-Ddev014.strict=true`，重启并另建世界，仅关闭平移，仍保留完整随机流和防浮空。未启用数据包时不自然生成。不补写旧区块，移除包不会还原地形，回退请还原实例和备份。

[旧版逐项核对](EVIDENCE.md) · [实测](RESULTS.md) · [两种子明细](runs.csv) · [42 剖面](42.svg) · [2027 剖面](2027.svg) · [校验](SHA256SUMS)

## 公开包客户端实拍，种子 2027

公开占位使用灰色系，请结合剖面看普通沙砾、软砾 0 和 1 的边界。Windows 私有材质需本地构建。

![俯视](overview.png)

![坑内](inside.png)

![两向实测剖面](2027.svg)
