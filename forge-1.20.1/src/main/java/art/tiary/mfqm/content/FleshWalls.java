package art.tiary.mfqm.content;

import art.tiary.mfqm.registry.ModBlocks;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.Vec3;

final class FleshWalls {
    private static final Direction[] PLANT = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    private static final Direction[] MEAT = {Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};

    static Block block(String key) { return ModBlocks.LEGACY.get(key).get(); }

    static Block wall(LegacyCatalog.Spec spec, BlockBehaviour.Properties properties, IntegerProperty variant) {
        boolean meat = spec.id().equals("meat_wall");
        var directions = meat ? MEAT : PLANT;
        return new LegacyBlocks.Solid(spec, properties.randomTicks()) {
            @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
                super.createBlockStateDefinition(b);
                b.add(variant);
            }
            @Override public boolean isRandomlyTicking(BlockState s) {
                int n = s.getValue(variant);
                return n >= 6 && n <= (meat ? 10 : 9);
            }
            @Override public void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
                neighborChanged(s,l,p,this,p,moving);
            }
            @Override public void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moving) {
                if (!(l instanceof ServerLevel server)) return;
                if (meat && s.getValue(variant)==10) server.scheduleTick(p,this,100);
                else ensureHole(server,p,s.getValue(variant));
            }
            private void ensureHole(ServerLevel l, BlockPos p, int n) {
                if (n<6 || n>9) return;
                var q=p.relative(directions[n-6]);
                if (!l.hasChunkAt(q)) return;
                var target=l.getBlockState(q);
                if (target.getBlock() instanceof Hole || meat && target.is(block("acid"))) return;
                if (target.canBeReplaced() || target.getBlock() instanceof LiquidBlock)
                    SafeMaterialFluid.change(l,p,q,target,block(meat?"temp_meat":"temp_vore").defaultBlockState());
            }
            @Override public void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
                tick(s,l,p,r);
            }
            @Override public void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
                if (!meat || s.getValue(variant)!=10) {
                    ensureHole(l,p,s.getValue(variant));
                    return;
                }
                if (r.nextInt(25)==0 && canExtend(l,p)) secrete(l,p,r);
                l.scheduleTick(p,this,100);
            }
        };
    }

    static boolean canExtend(ServerLevel l, BlockPos p) {
        if (l.dimension()!=Level.NETHER || !l.hasChunksAt(p.offset(-1,0,-1),p.offset(1,5,1))) return false;
        var wall=block("meat_wall");
        for (int i=1;i<=5;i++) {
            var q=p.above(i);
            if (!l.getBlockState(q).is(wall)) return false;
            if (i<5) for (var d:MEAT) if (!l.getBlockState(q.relative(d)).is(wall)) return false;
        }
        return true;
    }

    private static final Item[] LOOT={Items.BONE,Items.ARROW,Items.GOLD_NUGGET,Items.IRON_INGOT,Items.GOLD_INGOT,
        Items.GOLDEN_SWORD,Items.STONE_SWORD,Items.COAL,Items.WITHER_SKELETON_SKULL};
    private static final int[] ODDS={10,35,35,45,45,50,60,100,500};

    static void secrete(ServerLevel l, BlockPos p, RandomSource r) {
        var q=p.below();
        var old=l.getBlockState(q);
        if (old.isSolid() || (old.blocksMotion() && !old.canBeReplaced())) return;
        var slurry=block("slurry").defaultBlockState();
        if (old!=slurry && !SafeMaterialFluid.change(l,p,q,old,slurry)) return;
        for (int i=0;i<ODDS.length;i++) if (r.nextInt(ODDS[i])==0) {
            var stack=new ItemStack(LOOT[i],i<2 ? 1+r.nextInt(3) : 1);
            if (i==5 || i==6) stack.setDamageValue(4+r.nextInt(12));
            Block.popResource(l,q,stack);
            break;
        }
        for(int i=0;i<5;i++)
            l.playSound(null,p.getX()+r.nextFloat(),p.getY()-.5,p.getZ()+r.nextFloat(),
                i==0?SoundEvents.PLAYER_SWIM:i<=2?SoundEvents.SILVERFISH_STEP:SoundEvents.SLIME_ATTACK,
                SoundSource.BLOCKS,i==0?.25f:.5f,r.nextFloat()*.2f+.2f);
    }

    static final class Hole extends LegacyBlocks.MaterialBlock {
        private final boolean meat;
        Hole(LegacyCatalog.Spec spec, Properties p) {
            super(spec,p.randomTicks());
            meat=spec.id().equals("temp_meat");
        }
        @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.INVISIBLE; }

        private boolean hosted(Level l, BlockPos p) {
            var dirs=meat?MEAT:PLANT;
            for(int i=0;i<4;i++) {
                var q=p.relative(dirs[i].getOpposite());
                if(!l.hasChunkAt(q)) continue;
                var s=l.getBlockState(q);
                if(s.is(block(meat?"meat_wall":"blossom")) &&
                        s.getValue((IntegerProperty)s.getBlock().getStateDefinition().getProperty("variant"))==6+i) return true;
            }
            return false;
        }
        @Override public void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
            if(!l.isClientSide) l.scheduleTick(p,this,1);
        }
        @Override public void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moving) {
            if(l instanceof ServerLevel server) tick(s,server,p,l.random);
        }
        @Override public void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) { tick(s,l,p,r); }
        @Override public void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
            if(l.getBlockState(p)!=s || hosted(l,p)) return;
            if(!l.hasChunksAt(p.offset(-1,0,-1),p.offset(1,0,1))) l.scheduleTick(p,this,100);
            else SafeMaterialFluid.change(l,p,p,s,Blocks.AIR.defaultBlockState());
        }
        @Override public void entityInside(BlockState s, Level l, BlockPos p, Entity e) {
            if(!hosted(l,p)) return;
            boolean living=e instanceof LivingEntity;
            if(!living && !meat) return;
            super.entityInside(s,l,p,e);
            if (!meat && !l.isClientSide && l.random.nextInt(2)==0)
                l.playSound(null,p.getX()+l.random.nextFloat(),p.getY()+l.random.nextFloat(),p.getZ()+l.random.nextFloat(),
                        SoundEvents.SILVERFISH_STEP,SoundSource.BLOCKS,.125f+l.random.nextFloat()*.125f,.75f+l.random.nextFloat()*.5f);
            double k=e.getY()-p.getY()+(e instanceof Player ? -1 : .5);
            boolean stacked=l.getBlockState(p.above()).is(this);
            boolean web=true;
            var v=e.getDeltaMovement();
            if(!stacked && k>=1.25) {
                web=false;
                if(!living) v=v.multiply(1,0,1);
                else if(v.y>=-.1 && !e.isInWater()) v=v.multiply(1,.25,1);
            } else if(living && !stacked) {
                if(!e.isInWater()) v=v.multiply(1,0,1);
                if(l.random.nextInt(10)==0) {
                    e.setOnGround(true);
                    web=l.random.nextInt(10)==0;
                }
            }
            if(web) e.makeStuckInBlock(s,new Vec3(.25,.05,.25));
            if((living || !stacked) && (stacked || k<1.25)) {
                double x=p.getX()+.5-e.getX(), z=p.getZ()+.5-e.getZ(), distance=Math.hypot(x,z);
                double divisor=Math.max(5,k*25);
                if(distance>=.075 && distance<(living?.5:.75)) v=v.add(x/divisor,0,z/divisor);
            }
            if(living) {
                e.fallDistance=0;
                if(!stacked && l.random.nextInt(20)==0) v=v.add(0,-.1,0);
            }
            e.setDeltaMovement(v);
        }
    }

    static final class Tent extends LegacySupport.Attached {
        static final IntegerProperty TYPE=IntegerProperty.create("variant",0,3);
        Tent(Properties p,double height) { super(p,false,height); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
            super.createBlockStateDefinition(b);
            b.add(TYPE);
        }
    }

    static final class Flesh extends LegacyBlocks.MaterialBlock {
        Flesh(LegacyCatalog.Spec spec, Properties p) { super(spec,p.randomTicks()); }
        @Override public void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moving) {
            if(!l.isClientSide) l.scheduleTick(p,this,10);
        }
        @Override public void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moving) {
            if(!l.isClientSide) l.scheduleTick(p,this,10);
        }
        @Override public void randomTick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) { tick(s,l,p,r); }
        @Override public void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
            if(r.nextInt(5)==0) {
                var below=l.getBlockState(p.below());
                if(!below.isSolid() && below.canBeReplaced() && !below.is(SafeMaterialFluid.RESISTS_SPREAD))
                    SafeMaterialFluid.descend(l,p,s,below,s);
                return;
            }
            if(l.getGameTime()%4==0 && r.nextInt(1000)==0) grow(l,p,r);
            l.scheduleTick(p,this,100);
        }
        static void grow(ServerLevel l,BlockPos p,RandomSource r) {
            var q=p.above();
            if(!SafeMaterialFluid.vacant(l,q) || !l.hasChunksAt(q.offset(-2,0,-2),q.offset(2,0,2))) return;
            var tent=block("tendrils");
            for(int x=-2;x<=2;x++) for(int z=-2;z<=2;z++)
                if(Math.abs(x)+Math.abs(z)<=2 && l.getBlockState(q.offset(x,0,z)).is(tent)) return;
            SafeMaterialFluid.change(l,p,q,l.getBlockState(q),tent.defaultBlockState().setValue(Tent.TYPE,r.nextInt(4)));
        }
    }
}
