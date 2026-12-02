package art.tiary.r2afixture;

import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;

@Mod("r2afixture")
public final class Fixture {
    static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS,"r2afixture");
    static final DeferredRegister<BlockEntityType<?>> TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES,"r2afixture");
    static final RegistryObject<Block> WIRE = BLOCKS.register("wire",() -> new Block(fragile()) {
        @Override public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level,
                BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {
            return net.minecraft.world.phys.shapes.Shapes.empty();
        }
    });
    static final RegistryObject<Block> PART = BLOCKS.register("assembly_part",() -> new Block(fragile()));
    static final RegistryObject<Block> DEVICE = BLOCKS.register("device",() -> new Block(fragile()) {
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
            b.add(BlockStateProperties.HORIZONTAL_FACING);
        }
    });
    static final RegistryObject<Block> FRAME = BLOCKS.register("frame",()->new FenceBlock(BlockBehaviour.Properties.copy(Blocks.OAK_FENCE)));
    static final RegistryObject<Block> CHANNEL = BLOCKS.register("channel",Channel::new);

    static final class Channel extends Block implements LiquidBlockContainer {
        Channel() {
            super(fragile());
            registerDefaultState(defaultBlockState().setValue(BlockStateProperties.POWERED,false));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
            builder.add(BlockStateProperties.POWERED);
        }
        @Override public boolean canPlaceLiquid(net.minecraft.world.level.BlockGetter level, BlockPos pos, BlockState state,
                                                net.minecraft.world.level.material.Fluid fluid) {
            return !state.getValue(BlockStateProperties.POWERED);
        }
        @Override public boolean placeLiquid(net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockState state,
                                             net.minecraft.world.level.material.FluidState fluid) {
            return canPlaceLiquid(level,pos,state,fluid.getType()) && level.setBlock(pos,state.setValue(BlockStateProperties.POWERED,true),3);
        }
    }

    static final RegistryObject<Block> MACHINE = BLOCKS.register("machine",Machine::new);
    static final RegistryObject<BlockEntityType<Memory>> MEMORY = TYPES.register("memory",
            () -> BlockEntityType.Builder.of(Memory::new,MACHINE.get()).build(null));
    static BlockPos denied;
    static int denials;
    public Fixture() {
        var bus=FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        TYPES.register(bus);
        MinecraftForge.EVENT_BUS.addListener(Fixture::protect);
    }
    static void protect(BlockEvent.FluidPlaceBlockEvent event) {
        if (event.getPos().equals(denied)) {
            denials++;
            event.setCanceled(true);
        }
    }
    static BlockBehaviour.Properties fragile() { return BlockBehaviour.Properties.of().replaceable().noCollission(); }
    static final class Machine extends Block implements EntityBlock {
        Machine() { super(fragile()); }
        @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Memory(pos,state); }
    }
    static final class Memory extends BlockEntity {
        int marker;
        Memory(BlockPos pos, BlockState state) { super(MEMORY.get(),pos,state); }
        @Override protected void saveAdditional(CompoundTag tag) { super.saveAdditional(tag); tag.putInt("marker",marker); }
        @Override public void load(CompoundTag tag) { super.load(tag); marker=tag.getInt("marker"); }
    }
}
