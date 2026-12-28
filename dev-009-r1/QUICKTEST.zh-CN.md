# DEV-009-R1 短测

草面无需启动参数。旧的 `-Ddev009.originalSurface=true` 和 `false` 均可删除。新踩踏不再进入 P6 延迟队列。先前开 true 的实例主要看挖掘残液、泥潭湿度和植物变化。

备份实例与存档，只用有命令权限的临时单人平坦世界。Java 17、Minecraft 1.20.1、Forge 47.2.0。移走旧 MFQM，mods 只放一份 `mfqm-dev009r1-public.jar` 或下述私有包。不要安装测试夹具。选用当前 PR 的完整源码，Windows 在工程根目录运行，替换最后一个路径。

```bat
.\dev-009-r1\build-local.cmd "D:\MFQM\MoreFunQuicksandMod-1.1.1-1.7.10.jar"
```

取 `local-original-assets\dev009r1\mfqm-dev009r1-private-local.jar`。核对 375 份资源、136 PNG、VERIFIED_ORIGINAL_BYTES_AND_REFERENCES、BUILD SUCCESSFUL。私有包只限本地。无参数构建公开包。以下保留之前的体验参数，重启后生效。第三方模型可不装。

```
-Ddev004.physics=legacy -Ddev004.swim=true -Ddev004.horizontal=temporary -Ddev004.drag=0.20 -Ddev004.up=0.25 -Ddev004.down=0.50 -Ddev004.climb=true -Ddev004.coat=true -Ddev004.bubbles=true -Ddev004.natural=true -Ddev004.trace=true -Ddev005.entry=true -Ddev005.acceleration=B -Ddev005.end=5 -Ddev005.power=2 -Ddev005.walk=0.21585 -Ddev005.drag=soft -Ddev007.maid=true -Ddev007.skins=true -Ddev007.ysm=true -Ddev007.ysmTrace=true
```

## 对照池

创造模式站在平地，确保前方正 X 方向 25 格范围空闲。所有命令在同一地点依次输入，先不移动。会改写测试区。

```
/fill ~2 ~-1 ~2 ~17 ~ ~8 minecraft:stone
/fill ~3 ~ ~3 ~7 ~ ~7 mfqm:morass[variant=0]
/fill ~12 ~ ~3 ~16 ~ ~7 mfqm:morass[variant=7]
/fill ~19 ~-1 ~2 ~25 ~ ~8 minecraft:stone
/fill ~20 ~ ~3 ~24 ~ ~7 mfqm:mud[depth=0]
/setblock ~22 ~ ~5 mfqm:mud[depth=2]
/setblock ~3 ~ ~11 mfqm:wet_peat
/setblock ~5 ~-1 ~11 minecraft:stone
/setblock ~5 ~ ~11 mfqm:mire[moisture=0,ruptured=false]
/setblock ~6 ~-1 ~11 minecraft:stone
/setblock ~6 ~ ~11 mfqm:morass[variant=9]
```

1. 从同高落到两座草面池中央。0 不自行踩破，7 在入射时可立即变 9 或泥潭并波及周围。普通生存采集掉一份泥炭并留流动泥潭，精准得到 1–8 档。尽快看 F3，液体会更新。
2. 泥浆改用生存、体力充足、第三人称、不按空格。进入中心后等稳定，向外沿直走。目标是跨过实际泥底高度差，非瞬移。若深度达到 75% 或体力耗尽，R6 不会攀爬。另测仅放一格 depth=0 站入、离开、清水渐洗。F3 depth 是存档档位，不等于池形修正后的有效深度。
3. F3 看湿泥炭 stage=1–4。雨林或平原露天用 /weather rain，观察泥潭 moisture，转晴 /weather clear 后观察回落。只在随机刻更新。破裂草面下需稳定底，观察恢复时可单独另放在石头上。顶部加石头阻挡光照作对照。
4. 回滚时移走 R1，恢复旧 JAR 与备份世界，避免新增状态丢失。不要混用旧版保存测试池。
