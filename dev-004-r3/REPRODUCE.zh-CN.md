# 复现与记录格式

从仓库根运行。原版使用 ORA-001 预置私有目录和校验后的原件、Java 8、JDK 17 编译器、Xvfb 1024×768，独立临时生存世界。以下为三个独立输出目录，勿指向已有世界。

```sh
probe() {
 python dev-004-r3/tests/original.py --mode client --java "$JAVA8" --javac "$JAVAC17" --runtime "$PREPARED" --jar "$ORIGINAL" "$@"
}
probe --out "$OUT/natural"
probe --stick --out "$OUT/stick"
probe --stick --mud3 --out "$OUT/mud3"
cd forge-1.20.1
gradle --offline -I ../dev-004-r3/init.gradle jar test
gradle --offline -I ../dev-004-r3/init.gradle jar -PmfqmOriginalAssets="$RES"
gradle --offline -I ../dev-004-r3/init.gradle reobfR2aFixtureJar
```

每次 jar 后另存 build/libs/*experiment004r3.jar，下一次会覆盖。测试资源目录 RES 来自私有导入。现代 1.20.1 使用 R2 相同的离线 Forge 客户端和 JVM 开关（改用 R3 README 的完整行），集成世界测试加入单独的 r2a-fixture JAR，传 `-Dr3.matrix=true --quickPlaySingleplayer TrialFour`，其中 quickPlay 是游戏参数。夹具会覆盖坐标区域、改变游戏模式、传送玩家及生成实体，只准在名为 TrialFour 的全新临时副本使用。另一次增加 `-Dr3.walk=true`。前者每 68 刻切换两条池道，12 轮高落、1 轮近表面、1 轮深陷，前六轮每轮加三只猪，后者六轮从石地向前并尝试跳跃、潜行。真实游戏循环，输入由夹具驱动。

私有版不装夹具，临时 FreePlay 创造世界，按 N，池面 y=156，两层普通流沙，玩家 (20.5,156,20.5)，朝向 0/38。主手长木棍，X11 右键两组各十次，间隔约 220 ms。用聊天命令覆盖池面，移除覆盖后按四次 B。返回菜单保存完成后外部 TERM 结束私有客户端，启动器退出码 143。公共客户端自行停止。离线会报认证服务不可达，未验证联机。无声设备只记录音效事件，不作听感验收。

```sh
# 将各次客户端标准输出按 grep '^R3 ' 分别保留在 logs/final.log、walk.log、stick-final.log
python dev-004-r3/tests/report.py "$OUT/natural/observation.json" "$OUT/stick/observation.json" "$OUT/mud3/observation.json"
python dev-004-r3/tests/report.py
python dev-004-r3/tests/packages.py "$PUBLIC" "$PRIVATE" "$RES/.mfqm-import-manifest.json"
python dev-004-r3/audit.py
(cd dev-004-r3 && sha256sum -c SHA256SUMS)
```

原版 JSON 保留观察事件，未上传私有游戏目录。join 为服务器序号、帧、对象身份、调用栈，bubble 为序号、帧、身份、XYZ、尺寸、原寿命、计划时间、Sys 采样时间。server/client 依次为序号、帧、世界时间、Y、眼高、原生空气、自定义空气、生命、水中、污渍、无敌、纳秒。use 为序号、帧、材料、方法返回、metadata。不得把相同对象重复采样当作多次生成。

现代 T 为端、夹具刻、玩家刻、输入、XYZ、vy、深度、材料、疾跑、游泳、姿态、垂直碰撞、水中。GATE 记录部分外门和位移，AIR 为通过缺氧概率后的样本。ATTEMPT 含结果，CREATE 为编号、来源#实体、触发 ms、计划 ms、XYZ、角度、未缩放尺寸参数、可见寿命 ms、当前总数、方块状态。VISIBLE 是首次渲染提交，DRAW 为曲面高度、矩阵中心高、首帧宽度。POP 记实际破裂，CANCEL 可能发生于首次绘制前或后。各次运行独立编号。pilot 是首次构建，pre-latch 加入时间回拨保护及玩家窒息随机列修正，final 和 walk 再增加跨表面接触保持。脚本核对顺序与上限，不要求重新抽到相同随机数。
