# 回归证据索引

|领域|基线与新版对照入口|可判定的范围|
|---|---|---|
|遮光|每阶段 P11_LIGHT；P1.1 public.log 与本轮 room.log、room-reopen.log 的 P11_CLIENT|相同光室、相同位置切换材料、昼夜和层高。软流沙有衰减，Mud 封闭屋顶遮光。逐帧随机光值不能代表整世界。|
|流体与物品|P11_WATER、SPREAD_COMPARE、R2A_PLACE、R2A_FLUID、P11_REACTION 与 GameTest 总结|自然侧流、下流和桶；石材、草径、栅栏、台阶、楼梯、可冲毁小物及测试模组方块实体。真实第三方商业整合包 NOT_RUN。|
|下沉与几何|旧 original-geometry.log、liveMudPoolGeometryAndShapes、mudFloorDoesNotGrantAirJump、creativeSpectatorAndInvulnerableAreExempt、原有 MotionGameTests|四种硬底高度、浅泥跳跃后离开、堆叠形状、创造豁免和服务器速度约束。未取得原版完整逐 tick 同动作曲线。|
|Bog|original-materials.log、bogOneLevelOnFlatAndFallsDownShaft、P4-gravel-failure.log|平地、竖井、保留源、生存挖掘。首次井底误入砂砾的验证失败单列。|
|Moor|moorScheduledMaturity、ruptureAndNeighborLimits、disk-write.log、disk-read.log|初始定时转化、同层一圈、加载区块交界、同 tick 重入、终态及实体停机重开后四个状态。|
|污渍和模型|P1_VOLUME、hands.log、actor.log、watcher.log、surfaces-public.log、surfaces-private.log|旧码及每种世界状态 round trip、手部污渍、水洗和观察者同步；新草顶与 Mire 内部态读取烘焙模型的实际面纹理。|
|相机与挖掘|regress-pick.log 中的 P0_ZOOM、P0_PICK、P0_SERVER|前后第三人称，深陷视线优先命中材料，服务器近处消失且远处草保留。|
|存档、物品、加载|ARTIFACTS.json、专服日志、disk-read.log、实际 registries/creative 快照比较|旧 ID 与创造栏顺序、旧属性、含新增状态的存档重启；同版本专服和图形客户端。Windows 私有包 NOT_RUN。|

运行 GameTest 可从 forge-1.20.1 执行 `./gradlew clean test build runGameTestServer --console=plain`，可用 `-Pphase7GameTestDir=run/arch-check` 指定独立世界。正式服和客户端只需安装公开主包。复测客户端夹具仅供一次性、备份过的测试实例；它会主动摆放方块及改变游戏模式。原版探针使用独立的 1.7.10 Forge 客户端测试实例，另加 JVM 参数 `-Dmfqm.audit.geometry=true` 可单独采样几何。

原版 JAR、私有成品和含有原版像素的截图保留在本地。日志记录实际执行过程，包括无声卡和离线认证/更新检查产生的运行环境信息。

水洗另用最终公开安装包和 P1.1 测试夹具进入独立集成服。相同场景中手部普通流沙的像素从 92 降到 28，腿部泥浆保持 32。多人运行另行确认状态同步；其 washed_hand 帧读数保持原值。两次运行的原始证据分别在 wash-final.log 和 actor.log。
