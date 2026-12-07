# 小练习：右键开发方块显示一条消息

在独立练习分支中打开 ModBlocks.java，找到 DEV_TEST_BLOCK 的普通 Block 构造表达式。保留注册名和材料属性，在构造调用后加匿名子类的花括号。下面的代码替换其 lambda 表达式，import 可通过 IDEA 的 Alt+Enter 补全。

```java
() -> new Block(BlockBehaviour.Properties.copy(Blocks.SAND).strength(0.5F)) {
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos,
                                 Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && hand == InteractionHand.MAIN_HAND) {
            player.displayClientMessage(Component.literal("你点到了练习方块"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
```

这个子类继承 Block 的普通放置和碰撞行为，只覆写右键回调 use。if 把消息限制到服务端收到的主手交互，从而避免两个逻辑端重复显示。返回的 InteractionResult 告诉游戏本次交互已处理。

在测试世界执行 `/give @s mfqm:dev_test_block`，放下方块，用空主手点一次，观察快捷栏上方。给 use 设断点，比较 level.isClientSide 的两次取值。练习完成后切回开发分支。示例用于个人练习，未打入发布 JAR。
