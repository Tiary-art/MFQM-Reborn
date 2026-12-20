# 复测

从 8d0d8c4794e36a874c58d8ec9007508bb32e110b 合并基线校验旧清单。Forge 47.2.0 Java 17，Gradle 8.1.1。本次使用离线缓存，并传入额外 init 文件将 buildDir 定位到 /dev/shm/g6build。普通机器使用默认 build 目录即可。先保存公共包，私有 jar 任务会覆盖同名输出。

```sh
cd forge-1.20.1
gradle --offline -I ../dev-005-r1/init.gradle clean test build -x downloadAssets
cp build/libs/*experiment005r1.jar /tmp/public.jar
gradle --offline -I ../dev-005-r1/init.gradle jar -PmfqmOriginalAssets="$RES"
python ../dev-005-r1/packages.py /tmp/public.jar build/libs/*experiment005r1.jar "$RES/.mfqm-import-manifest.json"
gradle --offline -I ../dev-005-r1/init.gradle runGameTestServer -x downloadAssets -Pphase7GameTestDir=/tmp/test005r1
cd ../dev-005-r1
javac -d /tmp/r1classes java/Flow.java java/Cost.java FlowTest.java CostTest.java
java -ea -cp /tmp/r1classes dev004.FlowTest
java -ea -cp /tmp/r1classes dev004.CostTest
python verify.py
python audit.py
sha256sum -c SHA256SUMS
```

审计使用 Git 索引，需在本分支运行。离线 CostTest 的 0、1、2、3 是无动作、仅水平、仅垂直、双路的位掩码，不能当实测。

## 客户端

按 [旧版复现](../dev-005/REPRODUCE.md) 在独立目录准备临时 TrialFour 世界。安装对应公共包和单独重混淆的 fixture。会覆盖地形和背包。各轮均重新复制世界。使用 README 推荐参数，A 模式覆盖 B。生产客户端通过 Xvfb 1024×768 启动，使用 --quickPlaySingleplayer TrialFour。输出筛选行首 W5、E5、R5、R6 MOVE、R3 CREATE、H1、F1、E4、P6，gzip 保留。

- old/new + A/B + true/false 分别为旧/新包、固定/实时、疾跑/正常步行。使用相同 DEV-005 Walk 夹具，追加 -Dwalk=true -Dwalk.length=155 -Dwalk.ids=quicksand,quicksand,quicksand -Dwalk.run=true 或 false。按场景时钟分组，32 起前进，用实际玩家刻计算首次接触至首次达到 5% 的位移。edgeDistance 另从 Z=20 计算。服务器与客户端异步，不插补缺刻。
- route 采用旧版 final 参数，含全部默认状态与排除项。
- trial 使用本轮 FoodTrial 及 -DfoodTrial=true。每场 190 服务端刻。场景 0 平地疾跑，1 静止，2 前进，3 上浮，4 朝墙前进，5 前进加上浮，6 持续前进加空格并由夹具切换饥饿值及饱和度，7 创造。F1 列为场景、场景刻、服务器玩家刻、食物、疲劳、Z、Y、疾跑。H1 C 记录客户端刻、材料、食物、水平与垂直有效位、moveRelative 新增 X/Z 及 SELF 位移。H1 N 记录原生移动疲劳，H1 S 记录服务器玩家刻、材料、食物、采纳的客户端刻、倍率、原生扣费、补收实测差。只统计场景 26 刻后对应事件，不用饥饿条变化倒推。

R6 定点试验在 R1 客户端附加 -Dr6.point=true。复用 DEV-005 的 22 组比较窗。眼部试验单独换为 R4 EyeTrial 夹具，附加 -Dr4.eye=true -Dr4.out=已创建的截图目录。两项均只在全新 TrialFour 临时世界运行。汇总见 logs/check.log，原始文件按测试名压缩。
