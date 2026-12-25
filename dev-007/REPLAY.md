# 复测步骤

Java 17 / Forge 47.2.0 / Minecraft 1.20.1。测试环境是 Linux Xvfb 软件渲染，854×480 截图。使用本地已缓存 Gradle 8.1.1 及游戏资产。实际命令另加临时 init 文件将 buildDir 定位至 /dev/shm/g6build。不同任务会覆盖同名文件，先另存每步成品。

```sh
cd forge-1.20.1
gradle --offline -I ../dev-007/probe.gradle reobfR2aFixtureJar -x downloadAssets
gradle --offline -I ../dev-006/init.gradle -I ../dev-007/init.gradle jar -x downloadAssets
gradle --offline -I ../dev-006/init.gradle -I ../dev-007/init.gradle test jar -PmfqmOriginalAssets="$RES" -x downloadAssets
cd ../dev-007
python inspect7.py /path/to/private.jar
python check.py
sha256sum -c SHA256SUMS
```

RES 为本地已导入的私有纹理目录。实验夹具需使用 probe.gradle 单独生成的 fixture，严禁安装到正常实例。使用同一临时平坦世界的不同副本，名称 TrialFour。安装最终公共包及独立 fixture，按组合添加第三方模组，快速进入单人世界。提供空截图目录和参数：

```
-Dtrial7=true -Dshots=/tmp/final7 -Dmfqm.pixel.trace=true -Ddev004.coat=true -Ddev007.trace=true
```

夹具会清空临时背包、固定正午、布置平台、生成两只真实实体并驱动位置和换肤。属于脚本化客户端试验，不能代替正常 AI 路径测试。T7 shot 是服务器场景刻，M7 是每只女仆实际被采样的客户端刻，不能直接相减。collect.py 从 /tmp/运行名.log 提取公开字段。M7 依次记录 UUID、实体刻、脚 Y、面数、污渍点数、本次清洗数、绘制点数、图层 CPU 纳秒、不透明皮肤像素数；最终版本另记 limb swing、amount、插值 X。HIT7 是首个接触样本。coverage.csv 对齐截图前的最近一次目标采样，不是帧缓冲的像素计数。CPU 用时不含 GPU、原版主体绘制和截图读回。截图仅在夹具取证时读回。
