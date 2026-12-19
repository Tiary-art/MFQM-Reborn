# 安装、构建与复测

使用 Java 17、Minecraft 1.20.1、Forge 47.2.0。退出游戏并停服，备份整个世界和配置。在客户端和专服的 mods 目录各放同版本的一份 MFQM。以下两个公开包位于 `deliverables/r2-arch-p6/`，任选其一。测试夹具 `mfqm-p6-test-only.jar` 仅供隔离测试实例使用。

|文件|安装后的外观|
|---|---|
|mfqm-reborn-r2-arch-p6-public.jar|原版 Minecraft 材质|
|mfqm-reborn-r2-arch-p6-original-assets.jar|含审核过的 9 张旧 Moor 纹理，其余位置继续使用 Minecraft 材质|

## Windows 构建

在仓库根目录打开 PowerShell。需要已安装并配置 JAVA_HOME 的 JDK 17、Python 3 和首次下载 Gradle/Forge 依赖所需的网络。在已缓存依赖的环境可以添加 `--offline`。

```powershell
java -version
py -3 --version
Push-Location forge-1.20.1
.\gradlew.bat clean test build --console=plain
if ($LASTEXITCODE -ne 0) { throw "Gradle build failed" }
Pop-Location
Get-FileHash .\forge-1.20.1\build\libs\mfqm-reborn-0.2.7-r2-arch-p6.jar -Algorithm SHA256
```

在另一次构建中导入自己持有的 1.1.1 原 JAR。把第一行路径替换为实际位置。脚本在本机生成资源、构建、逐条校验导入资源，并写入本次构建的哈希。原 JAR 只读。

```powershell
$legacyJar = (Resolve-Path 'C:\Mods\MoreFunQuicksandMod-1.1.1-1.7.10.jar').Path
py -3 deliverables/r2a/tools/build_private.py --jar "$legacyJar"
if ($LASTEXITCODE -ne 0) { throw "Original-Assets build failed" }
py -3 deliverables/r2a/tools/build_private.py --jar "$legacyJar" --verify-only
if ($LASTEXITCODE -ne 0) { throw "Original-Assets verification failed" }
Get-FileHash .\local-original-assets\r2-arch-p6\mfqm-reborn-r2-arch-p6-original-assets-local.jar -Algorithm SHA256
```

本地完整导入版输出在最后一条命令所列路径，`local-original-assets/r2-arch-p6` 下另有导入清单、构建日志和校验文件。此处“完整”指现有导入器映射的资源。原模组中的所有纹理、声音和实体没有全部移植。公开的部分材质版可从仓库内的兼容 JAR 和已生成的本地 resources 重建：

```powershell
py -3 reconstruction/tooling/r2_arch/build_p6_assets.py --base deliverables/r2-arch-p6/mfqm-reborn-r2-arch-p6-public.jar --resources local-original-assets/r2-arch-p6/resources --out .\mfqm-reborn-r2-arch-p6-original-assets.jar
Get-FileHash .\mfqm-reborn-r2-arch-p6-original-assets.jar -Algorithm SHA256
```

## 复测入口

1. 空手在生存模式挖孤立 Bog 源，再挖紧邻源的流动格。第一次消失和随后重新流入是两个事件。用铁锹、水下和创造模式复测。空桶与桶放置单独验证。
2. 用 F3 查看世界方块 ID 和 variant。Morass 0、1、2 在块内分别有 .70、.50、.25 格支撑，3–8 无材料硬底。测试开放深井、底下有石头、封边和叠层。实体方块自身仍提供支撑。
3. 分别在区块接缝两边铺 Morass 0–8。单独的 0 不主动抽签，能作为相邻传播目标；9 是过渡态。连续站在草面上时，每一轮合格尝试只有一个结果。40 游戏刻按 20 TPS 换算约 2 秒。
4. 在旧世界副本中让 `coatingMode="legacy"` 迁移后重开，复查手臂和第三人称污渍、水洗与其他玩家看到的状态。显式关闭使用 `off`。同时测试第三人称前后碰撞与第一人称进入材料后实际挖掘的格子。
5. 如需回退，停服并恢复升级前的整个世界、原配置和前版 JAR。P6 保存进行中破裂任务的数据位于各维度的 `data/mfqm_moor_ruptures.dat`。

## 开发用回归命令

在 forge-1.20.1 目录运行。GameTest 使用隔离的测试世界。

```powershell
.\gradlew.bat clean test build reobfR2aFixtureJar runGameTestServer -Pphase7GameTestDir=run/p6-closure-tests --console=plain
```

安装包实验使用单独世界和附带的测试夹具。在隔离客户端和实验专服同时添加 JVM 参数 `-Dmfqm.p6.mine=true`，以实验玩家 R2Audit 进入；夹具自动布置、实际瞄准和按住挖掘，并记录 P6_BREAK、P6_CLIENT_REMOVED 与 P6_VERIFIED。专服重启测试仅在隔离测试世界启用 `-Dmfqm.p6.disk=true`。控制台运行 `forceload add 80 80 105 98`，等区块载入，连续提交 `p6diskseed`、`save-all flush`、`stop`。实验会占用该区域 y=210 的 25 格。读取维度保存的 pending 列表，然后重启，待至少 43 个游戏刻后逐位置比较。COOLDOWN 保留 variant=7，BREAK 与 FINISH 最终应为 ruptured Mire。相机目标复测另行使用 `-Dr2afixture.pickScene=true`。
