# C 批 · 六种材料

tangle_root_moss、dense_webbing、larvae、corrupted_sand、swallowing_flesh、sinking_rug 接入共享控制。保留 R6 原有特殊工具与状态入口，不为无直接证据的材料增加气泡。藤蔓下挂轮廓与接触采样的差异、织网缺少完整原版约束、地毯颜色与肉块特殊行为仍为 PARTIAL 或 UNKNOWN。

Larvae 在原工程中为 DEPENDENT 实体占位。冻结 BlockLarvae 的 func_149668_a 返回空碰撞，func_149683_g 和 func_149719_a 的边界上缘为 0.75。仅在物理客户端启动且 swim=true、legacy、dev005.larvae=true 时，以同一注册名创建实验 MaterialBlock，覆盖轮廓和采样高度，复用空碰撞。平台端判断在注册阶段生效，早于进入世界。因此严禁用此包连接服务器或开放局域网。原版 TileEntityLarvae 与传播仍未移植。不写新存档字段。要回退此特殊项可在启动时设 -Ddev005.larvae=false。只在临时存档比较。

构建及单测见 logs/build-C.log。客户端走入见统一报告和 logs/C.log.gz。
