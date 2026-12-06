基线 main 为 1f8d137（包含已合并 PR #6）。稳定包保存在 deliverables/r2b1，SHA-256 为 2069f165f14d54dac6d04b8cd7c982a16d314e7daf319e0041b1ab63fd119994。已归档 46 JUnit、50 GameTests、728 水流观察及单独的三视角、专服挖掘、存档迁移证据。新原型属于现代设计，原版污渍等级不能给出接触像素。项目内未找到第三条全身污渍绘制入口；外部模组可注册自己的渲染层。

第三人称从 EntityRenderersEvent.AddLayers 注册到 CoatingLayer.render。legacy 将父模型及盔甲分别放大 1.008 倍再按残留时间绘制，alpha 上限 0.65。第一人称通过 RenderArmEvent 拦截、绘制原版手臂后再绘一层。新模式在两个入口先检查互斥配置；第三人称入口只把已摆姿的模型交给采样器。第一人称眼内材质遮挡仍走 MaterialView，其输入和材质选择与污渍独立。旧画法保留给默认模式及显式回退，既有残留 NBT 和网络消息仍有消费者。该原型没有删除已部署世界的数据。

[基线报告](../reconstruction/r2b1/REPORT.zh-CN.md) · [逐入口决策](OLD_COATING_DECISIONS.csv)
