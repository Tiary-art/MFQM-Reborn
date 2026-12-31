package art.tiary.mfqm.content;

import art.tiary.mfqm.physics.SinkingBlock;
import art.tiary.mfqm.registry.ModBlocks;
import java.util.ArrayDeque;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.*;

/** Shared categories; special legacy dependencies remain explicitly PARTIAL in the catalog. */
public final class LegacyBlocks {
    private LegacyBlocks() { }
    public static Block create(LegacyCatalog.Spec s) {
        var p = BlockBehaviour.Properties.copy(Blocks.DIRT).strength(s.hardness()).lightLevel(state -> s.emission());
        if (s.drop().equals("EMPTY")) p.noLootTable();
        var variant = LegacyVariants.create(s, p);
        if (variant != null) return variant;
        return switch (s.kind()) {
            case SINKING -> new MaterialBlock(s, p);
            case VISCOUS -> new LegacyFluids.MaterialLiquid(s,p);
            case TRAP -> new Trap(p);
            case SLAB -> new SlabBlock(p.noOcclusion());
            case PLANT -> s.id().equals("tendrils")
                    ? new LegacySupport.Attached(p.noCollission().noOcclusion().instabreak(), false, s.height())
                    : new LegacySupport.Grass(p.noCollission().noOcclusion().instabreak());
            case LEAVES -> new LegacySupport.Attached(p.noCollission().noOcclusion().instabreak(), true, s.height());
            case GAS -> new Gas(p.noCollission().noOcclusion().replaceable().instabreak());
            default -> new Solid(s, p);
        };
    }
    public static class MaterialBlock extends SinkingBlock {
        private final LegacyCatalog.Spec spec;
        MaterialBlock(LegacyCatalog.Spec spec, BlockBehaviour.Properties p) { super(art.tiary.mfqm.physics.MaterialDefinition.inherited(spec.id(), spec.profile()), p, lightAttenuation(spec.id())); this.spec = spec; }
        private static int lightAttenuation(String id) {
            // Original constructor opacity, capped at 15 for opaque bulk; see ROOT_CAUSE_LIGHT.md.
            return switch (id) {
                case "wax", "tangle_root_moss", "corrupted_sand", "temp_meat" -> 0;
                case "dense_webbing" -> 3;
                case "temp_vore" -> 4;
                default -> 15;
            };
        }
        @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
            // Modern states represent legacy metadata zero for these three families.
            return switch (spec.id()) {
                case "temp_meat", "temp_vore" -> Shapes.empty();
                case "tangle_root_moss" -> Block.box(0, -12.8, 0, 16, 0, 16);
                case "dense_webbing" -> level.getBlockState(pos.above()).is(this) ? Shapes.block() : Block.box(0, 0, 0, 16, 12.8, 16);
                default -> Shapes.block();
            };
        }
        @Override protected float airborneDestroyProgress() {
            return switch (spec.id()) {
                case "temp_meat", "temp_vore", "wet_peat" -> 0;
                case "wax" -> 1; // Legacy metadata zero gives an immediate airborne break.
                case "soft_snow", "brown_clay" -> .000075f;
                case "morass" -> .00005f;
                case "mire" -> .000035f;
                case "sinking_clay" -> .00003f;
                case "tangle_root_moss", "dense_webbing", "corrupted_sand" -> .000025f;
                default -> .00004f;
            };
        }
        @Override public float getDestroyProgress(BlockState state, net.minecraft.world.entity.player.Player player, BlockGetter level, BlockPos pos) {
            if (spec.id().equals("temp_meat") || spec.id().equals("temp_vore")) return 0;
            if (player.onGround() && player.getMainHandItem().is(net.minecraft.world.item.Items.SHEARS)) {
                if (spec.id().equals("tangle_root_moss")) return .025f;
                if (spec.id().equals("dense_webbing")) return .005f;
            }
            return super.getDestroyProgress(state, player, level, pos);
        }
        @Override public double motionScale() { return spec.motionScale(); }
        @Override public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
            if (!level.isClientSide && spec.damage() > 0 && entity instanceof LivingEntity living && living.tickCount % 20 == 0)
                living.hurt(level.damageSources().magic(), spec.damage());
        }
    }
    public static class Solid extends Block {
        private final LegacyCatalog.Spec spec;
        Solid(LegacyCatalog.Spec spec, BlockBehaviour.Properties p) { super(p); this.spec = spec; }
        @Override public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
            return spec.id().equals("solid_honey") ? Block.box(.4, .4, .4, 15.6, 15.6, 15.6) : super.getCollisionShape(s,l,p,c);
        }
        @Override public void entityInside(BlockState s, Level l, BlockPos p, Entity e) {
            if (spec.id().equals("solid_honey")) e.makeStuckInBlock(s, new Vec3(.4,.7,.4));
        }
    }
    /** Finite air-only gas. No damage or equipment logic. */
    public static final class Gas extends Block {
        // One exposure per touched block per server tick, including feet-only contacts.
        private static final java.util.Map<Entity,Contacts> contacts = new java.util.WeakHashMap<>();
        private static final class Contacts {
            long tick;
            final HashSet<Long> cells = new HashSet<>();
        }
        static boolean first(Entity e,Level level,BlockPos pos) {
            Contacts c=contacts.computeIfAbsent(e,key->new Contacts());
            if(c.tick!=level.getGameTime()) {
                c.tick=level.getGameTime();
                c.cells.clear();
            }
            return c.cells.add(pos.asLong());
        }

        static boolean protectedHead(LivingEntity target) {
            if(!(target instanceof net.minecraft.world.entity.player.Player player)) return false;
            var head=player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD);
            if(head.isEmpty()) return false;
            if(net.minecraft.world.item.enchantment.EnchantmentHelper.getRespiration(player)>0) return true;
            String key=head.getItem().getDescriptionId();
            String lower=key.toLowerCase(java.util.Locale.ROOT);
            return lower.contains("gas") || lower.contains("oxygen") || lower.contains("poison")
                    || key.contains("Hazmat") || key.contains("Nano") || key.contains("Quantum");
        }

        @Override public void entityInside(BlockState s,Level level,BlockPos pos,Entity e) {
            if(!level.isClientSide && e instanceof LivingEntity living && first(e,level,pos))
                expose(living,s.getValue(STRENGTH),level.getGameTime(),level.random);
        }

        private static void weaken(LivingEntity e,int amp) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,200,amp));
            e.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN,200,amp));
            e.addEffect(new MobEffectInstance(MobEffects.WEAKNESS,200,amp));
        }

        // BlockGas.func_149670_a, normal world. Separate rolls even at coincident phases.
        static void expose(LivingEntity e,int n,long time,net.minecraft.util.RandomSource random) {
            long phase=n*5L;
            boolean open=!protectedHead(e);
            if(time%80==phase && random.nextInt(5)==0 && open)
                e.addEffect(new MobEffectInstance(MobEffects.HUNGER,200,0));
            if(time%200==phase && random.nextInt(5)==0 && open)
                e.addEffect(new MobEffectInstance(MobEffects.CONFUSION,200,0));
            if(time%500==phase && random.nextInt(5)==0 && open) weaken(e,0);
            if(n>2) {
                if(time%80==phase && random.nextInt(5)==0 && open) {
                    e.addEffect(new MobEffectInstance(MobEffects.CONFUSION,200,0));
                    e.addEffect(new MobEffectInstance(MobEffects.HUNGER,600,1));
                }
                if(time%200==phase && random.nextInt(5)==0 && open)
                    e.addEffect(new MobEffectInstance(MobEffects.POISON,200,0));
            }
            if(n>3) {
                if(time%100==phase && random.nextInt(5)==0 && open) {
                    weaken(e,1);
                    e.addEffect(new MobEffectInstance(MobEffects.HUNGER,1200,2));
                    e.addEffect(new MobEffectInstance(MobEffects.CONFUSION,600,0));
                }
                if(time%150==phase && random.nextInt(5)==0 && open)
                    e.addEffect(new MobEffectInstance(MobEffects.POISON,200,0));
            }
            if(n>4) {
                if(time%150==phase && random.nextInt(5)==0 && open) {
                    e.addEffect(new MobEffectInstance(MobEffects.POISON,600,0));
                    weaken(e,2);
                    e.addEffect(new MobEffectInstance(MobEffects.HUNGER,2400,3));
                    e.addEffect(new MobEffectInstance(MobEffects.BLINDNESS,100,100));
                    e.addEffect(new MobEffectInstance(MobEffects.CONFUSION,1200,0));
                }
                if(time%500==phase && random.nextInt(5)==0 && open)
                    e.addEffect(new MobEffectInstance(MobEffects.WITHER,200,0));
            }
        }
        static final net.minecraft.world.level.block.state.properties.IntegerProperty STRENGTH =
                net.minecraft.world.level.block.state.properties.IntegerProperty.create("strength",0,15);
        Gas(BlockBehaviour.Properties p) {
            super(p);
            registerDefaultState(defaultBlockState().setValue(STRENGTH,0));
        }
        @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block,BlockState> b) {
            b.add(STRENGTH);
        }
        @Override public void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moving) {
            if(!l.isClientSide) l.scheduleTick(p,this,10);
        }
        @Override public void tick(BlockState s,net.minecraft.server.level.ServerLevel l,BlockPos p,net.minecraft.util.RandomSource r) {
            if(l.getBlockState(p)!=s) return;
            int n=s.getValue(STRENGTH);
            if(n==0) {
                if(r.nextInt(500)==0 && SafeMaterialFluid.authorized(l,p,p,Blocks.AIR.defaultBlockState())
                        && l.getBlockState(p)==s && l.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState())) return;
            } else if(r.nextInt(Math.max(48-5*n,1))==0) {
                // Limit to one shuffled ring per tick. Spend one unit for each new cell.
                for(var dir:net.minecraft.core.Direction.allShuffled(r)) {
                    var q=p.relative(dir);
                    if(SafeMaterialFluid.vacant(l,q) && SafeMaterialFluid.authorized(l,p,q,defaultBlockState())
                            && SafeMaterialFluid.vacant(l,q) && l.getBlockState(p)==s
                            && l.setBlock(q,defaultBlockState(),2) && --n==0) break;
                }
            } else if(r.nextInt(1000)==0) n--;
            if(l.getBlockState(p)==s) {
                if(n>0 && n==s.getValue(STRENGTH) && n>=10) n--;
                if(n!=s.getValue(STRENGTH)) l.setBlock(p,s.setValue(STRENGTH,n),2);
                l.scheduleTick(p,this,10);
            }
        }
    }
    public static final class Thin extends Block {
        private final VoxelShape shape;
        Thin(BlockBehaviour.Properties p, double height) { super(p); shape=Block.box(0,0,0,16,height*16,16); }
        @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape; }
    }
    public static final class Plant extends BushBlock {
        Plant(BlockBehaviour.Properties p) { super(p); }
        @Override protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
            return state.getBlock() instanceof art.tiary.mfqm.physics.SinkingMedium || super.mayPlaceOn(state,level,pos);
        }
    }
    /** Legacy horizontal powered conversion, bounded to64 cells instead of recursive world traversal. */
    public static final class Trap extends Block {
        Trap(BlockBehaviour.Properties p) { super(p); }
        @Override public void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
            if (old.getBlock()!=this) convert(l,p);
        }
        @Override public void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moving) { convert(l,p); }
        private void convert(Level level, BlockPos pos) {
            if (level.isClientSide || !level.hasNeighborSignal(pos)) return;
            var queue=new ArrayDeque<BlockPos>(); var seen=new HashSet<BlockPos>(); queue.add(pos.immutable());
            while (!queue.isEmpty() && seen.size()<64) {
                var p=queue.remove(); if (!seen.add(p) || !level.hasChunkAt(p) || !level.getBlockState(p).is(this)) continue;
                level.setBlock(p, ModBlocks.QUICKSAND.get().defaultBlockState(), 2);
                queue.add(p.north());queue.add(p.south());queue.add(p.east());queue.add(p.west());
            }
        }
    }
}
