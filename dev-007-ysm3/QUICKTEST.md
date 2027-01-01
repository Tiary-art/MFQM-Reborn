# YSM 3.0 snap2 独立试用

仅供备份后的临时单人世界。另建 Java 17、MC 1.20.1、Forge 47.2.0 实例，不要打开原存档。官方快照接口与数据格式未冻结。不要同时安装 YSM 2.x、OpenYSM、旧 MFQM 或夹具。

1. 放入 [官方发行页](https://github.com/YesSteveModel/YesSteveModel/releases/tag/3.0-snapshot1) 中的 ysm-3.0-snap2-forge+mc1.20.1.jar 和 mfqm-dev007-ysm3-public.jar。先不启用光影、额外渲染模组或女仆。
2. 把下列参数加入 JVM 参数并重启。原有物理参数可以保留。本包不需要旧 dev007.ysm 开关。

```
-Ddev004.coat=true -Ddev007.ysm3=true -Ddev007.ysmTrace=true -Ddev007.trace=false
```

3. 第三人称，关菜单，不开放局域网。先选内置 Default，再选第一款酒狐人形。各做一次单脚接触、双腿陷入普通流沙、离开后转身蹲下、入水清洗。观察左右串色、透明孔、裙摆和尾巴覆盖。小人预览、物品栏、手臂和联机不在范围内。
4. 如需反馈，截取 logs/latest.log 中含 [MFQM-S3] 的行与离开后截图即可。REGISTERED 表示监听已注册，captured 是得到完整顶点的次数，vertices 与 drawn 分别累计顶点与提交的污渍小面，dirty 表示当前留存格数，washed 为窗口内清洗数。提交不保证实际可见。DISABLED 时停止本次适配。
5. 关闭实验用 -Ddev007.ysm3=false 后重启。完整回退请切回备份实例。

可选本地私有构建需要完整工程、JDK 17、Python 3。在仓库根目录 CMD 执行。第一参数固定为本地官方快照，省略第二参数则构建公开包。

```bat
dev-007-ysm3\build-local.cmd "D:\Mods\ysm-3.0-snap2-forge+mc1.20.1.jar" "D:\Mods\MoreFunQuicksandMod-1.1.1-1.7.10.jar"
```

产物在 local-original-assets\dev007ysm3，私有包不得上传。不要将 YSM 安装包或模型加入仓库。
