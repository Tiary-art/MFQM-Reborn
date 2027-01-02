package art.tiary.mfqm.content;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;

/** Metadata belonging to one registered world block. Old modern IDs remain separate inventory stacks. */
public final class LegacyVariants {
    static final IntegerProperty CLAY = property(1);
    private static final Map<String, IntegerProperty> PROPERTIES = Map.of(
        "brown_clay", CLAY, "soft_snow", property(1), "soft_gravel", property(1),
        "honeycomb", property(3), "blossom", property(11), "blossom_slab", property(5),
        "meat_wall", property(10), "wax_wood", property(7), "sinking_rug", property(15), "morass", MoorBlocks.GRASS);

    private static IntegerProperty property(int maximum) { return IntegerProperty.create("variant",0,maximum); }

    public static Block create(LegacyCatalog.Spec spec, BlockBehaviour.Properties properties) {
        switch (spec.id()) {
            case "morass": return new MoorBlocks.Morass(spec, properties);
            case "mire": return new MoorBlocks.Mire(spec, properties);
            case "wet_peat": return new MoorBlocks.WetPeat(spec, properties);
            case "moor": return new MoorBlocks.Moor(spec, properties);
            case "blossom","meat_wall": return FleshWalls.wall(spec,properties,PROPERTIES.get(spec.id()));
            case "temp_meat","temp_vore": return new FleshWalls.Hole(spec,properties);
            case "swallowing_flesh": return new FleshWalls.Flesh(spec,properties);
            case "wax": return new LegacyBlocks.Wax(spec, properties);
            case "honeycomb": return new Comb(spec, properties);
            case "chocolate": return new Meltable(spec, properties);
            case "solid_honey": return new Honey(spec, properties);
        }
        var variant = PROPERTIES.get(spec.id());
        if (variant == null) return null;
        if (spec.id().equals("soft_snow")) return new SoftSnowBlock(spec, properties, variant);
        if (spec.id().equals("soft_gravel") || spec.id().equals("sinking_rug")) {
            var rule = spec.id().equals("soft_gravel") ? LoosePlacement.GRAVEL : LoosePlacement.RUG;
            return new LegacyBlocks.MaterialBlock(spec, properties.randomTicks()) {
                @Override public net.minecraft.world.phys.shapes.VoxelShape getCollisionShape(BlockState s, net.minecraft.world.level.BlockGetter l, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext ctx) {
                    if (rule == LoosePlacement.GRAVEL && s.getValue(variant)==0) return Block.box(0,0,0,16,12.8,16);
                    return super.getCollisionShape(s,l,pos,ctx);
                }
                @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
                    super.createBlockStateDefinition(b);
                    b.add(variant);
                }
                @Override public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
                    if (!old.is(this)) LoosePlacement.schedule(level,pos,this);
                }
                @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moving) {
                    LoosePlacement.schedule(level,pos,this);
                }
                @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
                    randomTick(state,level,pos,random);
                }
                @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
                    rule.update(state,level,pos,random);
                }
            };
        }
        if (spec.kind() == LegacyCatalog.Kind.SINKING) return new LegacyBlocks.MaterialBlock(spec, properties) {
            @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
                super.createBlockStateDefinition(b);
                b.add(variant);
            }
        };
        if (spec.kind() == LegacyCatalog.Kind.SLAB) return new SlabBlock(properties.noOcclusion()) {
            @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
                super.createBlockStateDefinition(b);
                b.add(variant);
            }
            @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
                var state = super.getStateForPlacement(context);
                return state == null || state.getValue(TYPE) == SlabType.DOUBLE ? state : state.setValue(TYPE, SlabType.TOP);
            }
            @Override public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
                return false; // BlockBlossomSlab was a Block. Keep old DOUBLE saves readable.
            }
        };
        return new LegacyBlocks.Solid(spec, properties) {
            @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
                super.createBlockStateDefinition(b);
                b.add(variant);
            }
            @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
                var state = super.getStateForPlacement(context);
                return spec.id().equals("wax_wood") ? state.setValue(variant,orientation(context)) : state;
            }
        };
    }

    private static final class SoftSnowBlock extends LegacyBlocks.MaterialBlock {
        private final art.tiary.mfqm.physics.MaterialDefinition snow;
        private final art.tiary.mfqm.physics.MaterialDefinition ash;

        SoftSnowBlock(LegacyCatalog.Spec spec, BlockBehaviour.Properties properties, IntegerProperty variant) {
            super(spec, properties);
            var base = super.definition(defaultBlockState());
            snow = base.withSurfaceResponse("soft_snow", 0, false, 0);
            ash = base.withSurfaceResponse("soft_ash", 0, false, 0);
            registerDefaultState(defaultBlockState().setValue(variant, 0));
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(PROPERTIES.get("soft_snow"));
        }

        @Override public art.tiary.mfqm.physics.MaterialDefinition definition(BlockState state) {
            return state.getValue(PROPERTIES.get("soft_snow")) == 0 ? snow : ash;
        }
    }

    private static int orientation(BlockPlaceContext context) {
        return Mth.floor(context.getRotation()*4/360 + 2.5) & 3;
    }

    public static final class Sample extends BlockItem {
        private final String family;
        private final int damage;

        public Sample(String family, int damage, Block block, Properties properties) {
            super(block,properties);
            this.family = family;
            this.damage = damage;
        }
        @Override public void registerBlocks(Map<Block,Item> map, Item item) { }
        @Override public void removeFromBlockToItemMap(Map<Block,Item> map, Item item) { }
        @Override public String getDescriptionId() { return getOrCreateDescriptionId(); }
        @Override protected BlockState getPlacementState(BlockPlaceContext context) {
            var state = getBlock().getStateForPlacement(context);
            if (state == null) return null;
            int value = family.equals("brown_clay") ? 1 : damage;
            if (family.equals("wax_wood")) value += orientation(context);
            state = state.setValue(PROPERTIES.get(family),value);
            if (family.equals("blossom_slab")) state = state.setValue(SlabBlock.TYPE,SlabType.BOTTOM);
            return canPlace(context,state) ? state : null;
        }
    }

    static final IntegerProperty COMB = PROPERTIES.get("honeycomb");
    static final IntegerProperty POWER = property(15);
    static final net.minecraft.core.Direction[] SCAN = {
        net.minecraft.core.Direction.WEST, net.minecraft.core.Direction.EAST, net.minecraft.core.Direction.NORTH,
        net.minecraft.core.Direction.SOUTH, net.minecraft.core.Direction.DOWN, net.minecraft.core.Direction.UP,
        net.minecraft.core.Direction.UP // old switch 6 retained the previous cell
    };

    static boolean releaseBee(ServerLevel l, BlockPos p, BlockState s, RandomSource random) {
        if (s.getValue(COMB)!=0 || random.nextInt(2)!=0) return false;
        var bee=net.minecraft.world.entity.EntityType.BEE.create(l);
        if (bee==null) return false;
        bee.moveTo(p.getX()+.5,p.getY()+.5,p.getZ()+.5,0,0);
        return l.addFreshEntity(bee);
    }

    private static final class Comb extends LegacyBlocks.Solid {
        Comb(LegacyCatalog.Spec spec, BlockBehaviour.Properties p) { super(spec,p.randomTicks()); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(COMB); }
        @Override public void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
            if (s.getValue(COMB)==3) l.scheduleTick(p,this,10);
        }
        @Override public void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
            if (s.getValue(COMB)==3) SafeMaterialFluid.change(l,p,p,s,Blocks.AIR.defaultBlockState());
        }
        @Override public void playerDestroy(Level l, net.minecraft.world.entity.player.Player player, BlockPos p,
                BlockState s, net.minecraft.world.level.block.entity.BlockEntity be, net.minecraft.world.item.ItemStack tool) {
            // Forge playerDestroy runs only after removal and a successful harvest.
            if (l instanceof ServerLevel server && !player.isCreative()) releaseBee(server,p,s,l.random);
            if (l instanceof ServerLevel server && !player.isCreative() && s.getValue(COMB)==2
                    && tool.getEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH)==0) {
                l.playSound(null,p,net.minecraft.sounds.SoundEvents.SILVERFISH_STEP,
                        net.minecraft.sounds.SoundSource.BLOCKS,.15f,l.random.nextFloat()*.2f+.6f);
                MoorSurface.fill(server,p,"honey",0);
            }
            super.playerDestroy(l,player,p,s,be,tool);
        }
    }

    static int heat(Level l, BlockPos p) {
        int hot=0;
        for(var direction:SCAN) {
            var q=p.relative(direction);
            if(!l.hasChunkAt(q)) continue;
            var b=l.getBlockState(q);
            if(b.is(Blocks.LAVA)) return -1;
            if(b.is(Blocks.FIRE)) hot++;
        }
        return hot;
    }

    static boolean melts(int hot,int meta,RandomSource r) {
        return hot<0 || hot>0 && meta==0 && r.nextInt(Math.max(15-hot,1))==0;
    }

    private static class Meltable extends LegacyBlocks.Solid {
        Meltable(LegacyCatalog.Spec spec, BlockBehaviour.Properties p) { super(spec,p); }
        @Override public void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
            if(!old.is(this)) l.scheduleTick(p,this,10);
        }
        @Override public void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moving) {
            l.scheduleTick(p,this,10);
        }
        @Override public void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
            int hot=heat(l,p);
            if(!melts(hot,s.getValue(POWER),r)) return;
            var liquid=art.tiary.mfqm.registry.ModBlocks.LEGACY.get(this instanceof Honey?"honey":"liquid_chocolate").get();
            if(SafeMaterialFluid.change(l,p,p,s,liquid.defaultBlockState()) && hot<0)
                l.playSound(null,p,net.minecraft.sounds.SoundEvents.SILVERFISH_STEP,
                        net.minecraft.sounds.SoundSource.BLOCKS,.25f,l.random.nextFloat()*.15f+.1f);
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) { b.add(POWER); }
    }

    private static final class Honey extends Meltable {
        Honey(LegacyCatalog.Spec spec, BlockBehaviour.Properties p) { super(spec,p); }
        @Override public void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
            int strength=s.getValue(POWER);
            if(strength==0) { super.onPlace(s,l,p,old,moving); return; }
            if(l.isClientSide || old.is(this)) return;
            // Legacy hyperHoney only follows hidden comb markers, never intact hives.
            if(strength>1) for(int i:new int[]{1,0,3,2,4}) for(int n=1;n<=(i==4?2:3);n++) {
                var q=p.relative(SCAN[i],n);
                if(!l.hasChunkAt(q)) continue;
                var target=l.getBlockState(q);
                if(target.getBlock() instanceof Comb && target.getValue(COMB)==3)
                    SafeMaterialFluid.change(l,p,q,target,s.setValue(POWER,strength-1));
            }
            SafeMaterialFluid.change(l,p,p,s,art.tiary.mfqm.registry.ModBlocks.LEGACY.get("honey").get().defaultBlockState());
        }
        @Override public void entityInside(BlockState s, Level l, BlockPos p, net.minecraft.world.entity.Entity e) {
            e.fallDistance=0;
            double k=e.getY()-p.getY()+.5;
            double vy=0;
            if(e instanceof net.minecraft.world.entity.LivingEntity && !(e instanceof net.minecraft.world.entity.player.Player)
                    && k<1.485) {
                vy=.08+Math.min((.9-k)/100,.005);
                e.setOnGround(true);
            }
            e.setDeltaMovement(0,vy,0);
            if(!e.onGround() && vy<=0) e.makeStuckInBlock(s,new net.minecraft.world.phys.Vec3(.25,.05,.25));
        }
    }
}
