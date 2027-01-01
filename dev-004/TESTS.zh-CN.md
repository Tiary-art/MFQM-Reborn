# DEV-004 · 验证与恢复

基线 e7f18ff，PR #19–22 依次 726935b、026c6bf、170e9a6、e7f18ff。已复核 DEV-001 至 003 与 ORA-D 至 G 的 SHA 清单。D 的 49 份档案按注册键接入本轮独立 H 索引。1.7.10 统计不由此变动。未重跑猪单点。Java 17，Forge 47.2.0。

## 隔离方式

在 forge-1.20.1 执行 gradle --offline -I ../dev-004/init.gradle jar reobfR2aFixtureJar。Sync 只处理 build/dev004src，按 e7f18ff 的源码文本插入条件，升级基线必须复核生成的 MotionRuntime、SinkEngine、PixelSkin、PixelPackets、MaterialBrush。默认构建不加载此脚本。coremod 在 move 入口和正常出口记录两端 tick、线程序号、请求、处理后向量、位置与 fallDistance。序号不跨端等价。已选接触让出现有 prepare、jump 和结算速度写入，保留生理结算、原生碰撞及非实验路径。仅本机客户端缩放输入，服务端不再缩放客户端已提交的位移。服务端仍有独立原生重力移动，双端执行权未闭环。

五种材料仅开放本地所有者普通生存移动候选。MODERNIZED 依次为 quicksand .32、soft_quicksand .42、mud .29、bog .25、morass .50，各除以 (1+非负深度)²。自上方跨入时保留空气段，剩余下降最多 .18 格。已接触时缓降或未着地的实际入介质出口清掉累计下落距离。未取消全局跌落或声音事件。只跟随 ContactSampler 的主要接触和向下扫掠，不等于解决混合路径。非有限请求返回零，长度超过 10 的 move 不缩放，不能作为防穿越。飞行、骑乘、创造、旁观、远端和未选择的主介质不启用实验运动。禁止第三方牵引、高速跨格、多人、LAN。尚无服务端反重放保证。

## 分组原始记录

- logs/launch-failure.log 保留过早复制的初次启动及 X 显示冲突。后续等待重映射完成并分开显示器。Xvfb、软件 OpenGL、空音频驱动。声音记录来自 PlaySoundEvent，无主观听感验收。离线认证服务不可达。只公开过滤后的研究行，不公开授权参数、截图或存档。
- logs/free-first.log 与 free.log 为只有主包的真实客户端，两次从旧一次性创造测试世界副本 FreePlay 启动。旧世界遗留六个 r2afixture 映射警告，非正式存档迁移测试。第一次未开指令，切生存失败。第二次在副本允许指令，以外部 X 输入执行 /fill 15 152 15 25 152 25 stone 准备平地。物品栏第二页 MFQM，逐次选择、放置、F3 观察、挖掘。检查画面同一目标 (20,153,19) 为 mud depth=0、soft_quicksand filled=false、morass variant=0、quicksand filled=false、bog level=0。B 键触发尝试未统计成功率。切生存后放置普通流沙，前进、空格、潜行、退后。C 侧记录 242 次 air、77 次 quicksand、92 次 air，正常保存退出世界。键鼠由外部测试驱动，主包无操作脚本。全新随机世界、重登和多人未验。
- logs/first.log 与 second.log 保留前两轮失败对照。首轮旧效果造成石地只有声音、氧气未耗尽。次轮清除效果、吸收和装备，关闭自然回血、打开跌落伤害，仍在 t30 过早撤板。石地响声未扣血。第三轮仅将夹具时钟延后到玩家 tickCount ≥95 并追加水洗。未追踪无敌保护内部 PC，不能断言前两轮唯一原因。
- logs/control.log 为第三轮。仅研究人员在独立副本 TrialFour（入场 20.5,153,18.5）加装单独的 r2a-fixture.jar 和 -Ddev004.fixture=true，叠加说明中的主包开关。夹具会改方块、状态、镜头和退出，严禁放入正常实例。D4 S 依次为 t、Y、fallDistance、生命、空气、着地、脚部状态、水下呼吸、创造。C 为 t、Y、空气、视角、相机、命中点、遮罩像素数。C 使用服务端共享时标，可能重复或跳样。D4 MOVE 与 SOUND 可分别追溯真实 move 和音效。各次开始回满生命，无传送。t30、120、210、300、390、480 撤板连续落入石地、泥、Morass、流沙、松软流沙、Bog，单层下方有石地。石地扣 5，big_fall、stone.fall、hurt 均存在。五段无 fall/hurt 且生命始终 20，泥停于 136.25，Morass 停于 128.70，Bog 段末仍未着地。DEV-003 control.log 中 297 和 520 的 small_fall 与 mud/gravel.fall 未在本矩阵复现。不能外推到所有深度和初速。
- t570 四层普通流沙包头，60 tick 水下呼吸，保护期空气 300。t630 后逐 tick 减 1，930 归零，三次溺水扣至 14。980 移除，1050 已回满，1060 切创造再包头。1100 切生存浸水。实际画面见过原生气泡条与变暗遮挡。t651→652 服务端采样上升 0.37542 格，附近 S 1045 原生向下 0.51695 被裁至 104，S 1047 又处理约 −0.00123 的客户端位移。下一步区分玩家原生旅行和网络 move，按输入编号对齐。不可把服务端采样直接解读为客户端画面抖动。
- 实验涂层利用已存在的姿态 UV、服务器重新采样与动态纹理。覆盖按材质键，水洗每次提案最多 48 个变化，非原版速率。观察到 1568→1472→1376→1232→944→848→752→560→32→0。未验每像素零延迟及材质视觉等价、普通宽臂、重生、远端同步。自定义包底面缺失仍可能回退粒子图。第三人称前后均采样，尚未证明所有边界不穿入。F 的 RenderBubble 四相交盒尺寸用于手动原型，表面阈值、寿命和增长沿袭 DEV-003，未确认自然触发、完整光照与模型 UV。Breaking、MoorGrass 不新增猜测触发。船只、外力沿用既有路径，本轮未新增长期驾驶、装备和抓钩验证。

在仓库根运行 python dev-004/check.py 加实验包路径复核。生产回归在 forge-1.20.1 执行 gradle --offline clean test build -Pphase7GameTestDir=run/dev004 runGameTestServer。使用原有本地私有构建执行 build_private.py --offline --verify-only，再以 dev-001/isolation.py 对照保留的生产公共包。私有实验脚本未在 Windows 实跑。
