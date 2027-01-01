# Morass 手种排查

基线为 #56 合并提交 7e6fc4f22a6209c60fa518c8947a7b474c1b1937。把 client.gradle 作为额外 init 脚本构建 reobfR2aFixtureJar。仅在可丢弃的 TrialFour 单人存档中与成品分开加载夹具，使用 -Dtrial12=true，第二次加 -Dread12=true 只读检查。会覆盖高处测试区及物品栏，勿用于正常存档。

logs/baseline.log.gz 中搜索 DEV12。原成品从石岸朝 +Z 俯视 58°，对 x=14…19、y=219、z=32 的草面用真实客户端 pick 和 useItemOn。跨 x=15/16，六次朝上命中都 FAIL，服务端上方空气，原栈仍 3 件。属于夹具驱动右键，非鼠标手测。

旧 BlockMorass.canSustainPlant PC 0–1 恒真，无 metadata 判断。现代 BushBlock.canSurvive 在检查目标植物自身时查询下方状态的 canSustainPlant，双格下半沿用该路径，上半依赖下半。#56 草面没有提供这种支撑。仅在 Morass 朝上支持 FlowerBlock、TallFlowerBlock 和四种草蕨，其他仍交父类。没有动命中、替换、消耗、泥土标签、沼泽草、自发生成、光照、承托或破裂调度。原有自然生成若调用同一存活查询也可能获益。0→9→0 仍是有效支撑，变为 Mire 由邻居更新清理。保护取消沿用 Forge 放置事务。

PlantTests 用同一受控随机源和猪接触比较提前离开与继续施压，花上方无遮挡。与 LeaveTests 的石块遮光对照，区分定时破裂与随机环境变化。
