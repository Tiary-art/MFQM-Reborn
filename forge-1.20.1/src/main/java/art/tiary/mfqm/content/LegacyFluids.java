package art.tiary.mfqm.content;

import art.tiary.mfqm.MfqmReborn;
import art.tiary.mfqm.physics.*;
import art.tiary.mfqm.registry.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.*;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.*;
import net.minecraftforge.registries.*;

/** Thirteen original fluid families. Transport is modern Forge behavior, not recovered legacy viscosity parity. */
public final class LegacyFluids {
    public static final DeferredRegister<FluidType> TYPES=DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES,MfqmReborn.MOD_ID);
    public static final DeferredRegister<Fluid> FLUIDS=DeferredRegister.create(ForgeRegistries.FLUIDS,MfqmReborn.MOD_ID);
    public record Family(LegacyCatalog.Spec spec,RegistryObject<FluidType> type,RegistryObject<FlowingFluid> source,
                         RegistryObject<FlowingFluid> flowing,RegistryObject<Item> bucket) {}
    public static final Map<String,Family> ALL=new LinkedHashMap<>();
    static {
        for(var s:LegacyCatalog.ALL) if(!s.fluid().isEmpty()) {
            RegistryObject<FluidType> type=TYPES.register(s.id(),()->new MaterialType(s));
            RegistryObject<FlowingFluid> source=FLUIDS.register(s.id(),()->new SafeMaterialFluid.Still(properties(s.id())));
            RegistryObject<FlowingFluid> flowing=FLUIDS.register("flowing_"+s.id(),()->new SafeMaterialFluid.Moving(properties(s.id())));
            RegistryObject<Item> bucket=ModItems.ITEMS.register(s.id()+"_bucket",()->new MaterialBucket(source,new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
            ALL.put(s.id(),new Family(s,type,source,flowing,bucket));
        }
    }
    private static ForgeFlowingFluid.Properties properties(String id) {
        var f=ALL.get(id);
        // BlockBog uses two quanta. Forge 1.20.1 starts a source at eight.
        int loss = switch(id) {
            case "dry_quicksand","jungle_quicksand","bog","honey","liquid_chocolate","slurry","tar","mucus","sinking_slime" -> 4;
            case "sinky_liquid" -> 1;
            case "liquid_mire","stable_liquid_mire" -> 3;
            default -> 2;
        };
        // Measured BlockFluidBase.tickRate, not the transient quanta used by updateTick.
        int delay = switch(id) {
            case "dry_quicksand" -> 5;
            case "jungle_quicksand","honey","liquid_chocolate" -> 45;
            case "tar" -> 50;
            case "mucus","sinking_slime" -> 75;
            case "acid","sinky_liquid" -> 12;
            case "bog","slurry" -> 42;
            case "liquid_mire","stable_liquid_mire" -> 37;
            default -> 20;
        };
        return new ForgeFlowingFluid.Properties(f.type(),f.source(),f.flowing()).bucket(f.bucket())
            .block(()->(LiquidBlock)ModBlocks.LEGACY.get(id).get()).tickRate(delay).slopeFindDistance(2).levelDecreasePerBlock(loss).explosionResistance(100);
    }
    public static final class MaterialType extends FluidType {
        private final LegacyCatalog.Spec spec;
        MaterialType(LegacyCatalog.Spec s) {
            super(Properties.create().descriptionId("block.mfqm."+s.id()).canSwim(false).canDrown(false)
                .canPushEntity(false).canConvertToSource(false).canExtinguish(false).canHydrate(false)
                .supportsBoating(false).density(1500).viscosity(6000).motionScale(0).lightLevel(s.emission())); spec=s;
        }
        @Override public void initializeClient(java.util.function.Consumer<IClientFluidTypeExtensions> consumer) {
            consumer.accept(new IClientFluidTypeExtensions() {
                @Override public ResourceLocation getStillTexture() { return art.tiary.mfqm.client.OriginalTextureBindings.fluid(spec.id(), false); }
                @Override public ResourceLocation getFlowingTexture() { return art.tiary.mfqm.client.OriginalTextureBindings.fluid(spec.id(), true); }
                @Override public int getTintColor() {
                    if (art.tiary.mfqm.client.OriginalTextureBindings.hasFluid(spec.id())) return 0xffffffff;
                    return switch(spec.id()) { case "acid"->0xffa0bd37;case "honey"->0xffc18c27;case "liquid_chocolate"->0xff613923;
                        case "tar"->0xff272627;case "sinking_slime","mucus"->0xff71964b;case "dry_quicksand"->0xffd4c58f;
                        default->0xff6e6443; };
                }
            });
        }
    }
    public static final class MaterialLiquid extends LiquidBlock implements SinkingMedium {
        // Forge BushBlock.canSurvive delegates to the supporting block on placement and updates.
        @Override public boolean canSustainPlant(BlockState state, BlockGetter level, BlockPos pos,
                net.minecraft.core.Direction face, net.minecraftforge.common.IPlantable plant) {
            if (plant == Blocks.LILY_PAD && face == net.minecraft.core.Direction.UP
                    && state.is(this) && state.getValue(LEVEL) == 0 && state.getFluidState().isSource()
                    && level.getFluidState(pos.above()).isEmpty()) return true;
            return super.canSustainPlant(state, level, pos, face, plant);
        }
        private final LegacyCatalog.Spec spec;
        private final MaterialDefinition definition;
        String familyId() { return spec.id(); }
        @Override public boolean isRandomlyTicking(BlockState s) {
            return spec!=null && SafeMaterialFluid.hasLegacyUpdate(spec.id()) || super.isRandomlyTicking(s);
        }
        @Override public void randomTick(BlockState s,net.minecraft.server.level.ServerLevel l,BlockPos p,net.minecraft.util.RandomSource r) {
            if (SafeMaterialFluid.hasLegacyUpdate(spec.id())) l.scheduleTick(p,s.getFluidState().getType(),1);
            else super.randomTick(s,l,p,r);
        }
        @Override public void neighborChanged(BlockState s,Level l,BlockPos p,Block b,BlockPos from,boolean moving) {
            super.neighborChanged(s,l,p,b,from,moving);
            if (!l.isClientSide && SafeMaterialFluid.hasLegacyUpdate(spec.id()) && l.getBlockState(p)==s) {
                var fluid=s.getFluidState().getType();
                l.scheduleTick(p,fluid,fluid.getTickDelay(l));
            }
        }
        public MaterialLiquid(LegacyCatalog.Spec s,BlockBehaviour.Properties p) {
            super(ALL.get(s.id()).source(),p.destroyTime(.5f).noCollission().noOcclusion().replaceable().liquid()
                .isSuffocating((a,b,c)->false).isViewBlocking((a,b,c)->false)); spec=s;
            definition = MaterialDefinition.inherited(s.id(), s.profile());
        }
        @Override public net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
                net.minecraft.world.phys.shapes.CollisionContext context) {
            return Block.box(0, 0, 0, 16, 16 * surfaceHeight(state, level, pos), 16);
        }
        @Override public net.minecraft.world.phys.shapes.VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos,
                net.minecraft.world.phys.shapes.CollisionContext context) {
            boolean selectable = switch (spec.id()) {
                case "acid", "sinky_liquid" -> false;
                case "liquid_mire", "stable_liquid_mire" -> true;
                default -> state.getValue(LEVEL) == 0;
            };
            return selectable ? MaterialCameraShape.faces(net.minecraft.world.phys.shapes.Shapes.block())
                    : net.minecraft.world.phys.shapes.Shapes.empty();
        }

        @Override public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos,
                net.minecraft.world.entity.player.Player player, boolean willHarvest, FluidState fluid) {
            // The normal Forge implementation restores residual fluid for waterlogged blocks.
            // This block IS the mined fluid. Any subsequent refill belongs to a separate fluid tick.
            return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, Fluids.EMPTY.defaultFluidState());
        }
        @Override public void playerDestroy(Level level, net.minecraft.world.entity.player.Player player, BlockPos pos,
                BlockState state, net.minecraft.world.level.block.entity.BlockEntity blockEntity, ItemStack tool) {
            // Existing loot tables remain available to other causes. Mining removes the liquid without an item.
            player.awardStat(net.minecraft.stats.Stats.BLOCK_MINED.get(this));
            player.causeFoodExhaustion(.005f);
        }
        @Override public MaterialDefinition definition(BlockState state) { return definition; }
        @Override public MaterialProfile profile() { return spec.profile(); }
        @Override public double motionScale() { return spec.motionScale(); }
        @Override public double surfaceHeight(BlockState s,BlockGetter l,BlockPos p) { return s.getFluidState().getHeight(l,p); }
        // Forge Classic quanta=4. A falling column was written with metadata 1.
        static int acidMeta(int level) {
            return level==0?0:level>=8?1:Math.max(1,level/2);
        }

        static float acidRequest(Entity e,int y,int mtd,long time,net.minecraft.util.RandomSource random) {
            double feet=e.getY();
            int height=mtd/5; // intentional legacy integer division
            double k=-(y-feet+1.0-height);
            boolean living=e instanceof LivingEntity;
            if(living && !(e instanceof net.minecraft.world.entity.player.Player)) k=-(y-feet-.5+height);
            if(living) {
                if(k>=1.45) return 0;
                if(y>feet+1.0) return Math.max(((LivingEntity)e).getMaxHealth()*.1f,2f);
            } else if(k>=1.25 || !(e instanceof net.minecraft.world.entity.item.ItemEntity drop)
                    || !drop.getItem().isEdible()) return 0;
            if(time%Math.max(8+mtd,1)==0 && y>feet-.25 && random.nextInt(2+mtd)==0)
                return living?1f:.1f;
            return 0;
        }
        @Override public void entityInside(BlockState s,Level l,BlockPos p,Entity e) {
            if(spec.id().equals("acid")) {
                if(!l.isClientSide && LegacyBlocks.Gas.first(e,l,p)) {
                    float damage=acidRequest(e,p.getY(),acidMeta(s.getValue(LEVEL)),l.getGameTime(),l.random);
                    if(damage>0) e.hurt(l.damageSources().generic(),damage);
                }
                return;
            }
            if(!l.isClientSide && spec.damage()>0 && e instanceof LivingEntity living && living.tickCount%20==0)
                living.hurt(l.damageSources().magic(),spec.damage());
        }
    }
}
