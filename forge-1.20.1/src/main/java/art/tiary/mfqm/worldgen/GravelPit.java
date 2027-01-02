package art.tiary.mfqm.worldgen;

import art.tiary.mfqm.MfqmReborn;
import art.tiary.mfqm.registry.ModBlocks;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.tags.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.*;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.registries.DeferredRegister;

/** No automatic placement. The trial pack supplies the biome tag and placed feature. */
public final class GravelPit extends Feature<NoneFeatureConfiguration> {
    public static final DeferredRegister<Feature<?>> FEATURES=DeferredRegister.create(Registries.FEATURE,"mfqm");
    static { FEATURES.register("gravel_pit",GravelPit::new); }
    public static final TagKey<Biome> HILLS=TagKey.create(Registries.BIOME,new ResourceLocation("mfqm","pit_hills"));
    private static final TagKey<Block> PROTECTED=TagKey.create(Registries.BLOCK,new ResourceLocation("mfqm","pit_protected"));
    public GravelPit(){super(NoneFeatureConfiguration.CODEC);}

    public static Random stream(long seed, int cx,int cz) {
        return new Random(seed ^ (cx*341873128712L + cz*132897987541L) ^ 0x4d46514d14L);
    }

    static boolean terrain(BlockState s) {
        return s.is(Blocks.STONE)||s.is(Blocks.GRANITE)||s.is(Blocks.DIORITE)||s.is(Blocks.ANDESITE)
            ||s.is(Blocks.GRASS_BLOCK)||s.is(Blocks.DIRT)||s.is(Blocks.COARSE_DIRT)||s.is(Blocks.PODZOL)
            ||s.is(Blocks.GRAVEL)||s.is(Blocks.SAND)||s.is(Blocks.RED_SAND)||s.is(Blocks.TUFF)
            ||s.is(Blocks.INFESTED_STONE)||s.is(Blocks.COAL_ORE)||s.is(Blocks.IRON_ORE)
            ||s.is(Blocks.EMERALD_ORE)||s.is(Blocks.COPPER_ORE);
    }

    private static void trace(String message,Object... values) {
        if(Boolean.getBoolean("dev014.trace")) MfqmReborn.LOGGER.info("PIT14 "+message,values);
    }

    @Override public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        if(!(ctx.level() instanceof WorldGenRegion l) || l.getLevel().dimension()!=Level.OVERWORLD) return false;
        ChunkPos owner=l.getCenter();
        if(!new ChunkPos(ctx.origin()).equals(owner)) return false;
        Random r=stream(l.getSeed(),owner.x,owner.z);
        int x=owner.getMinBlockX()+r.nextInt(16), z=owner.getMinBlockZ()+r.nextInt(16);
        int top=l.getHeight(Heightmap.Types.WORLD_SURFACE_WG,x,z)-1;
        if(l.isOutsideBuildHeight(top)||!l.getBiome(new BlockPos(x,top,z)).is(HILLS)) return false;
        int limit=50+r.nextInt(50), quota=5+r.nextInt(10);
        boolean gate=r.nextInt(52)==0;
        trace("eligible {} {} gate={}",owner.x,owner.z,gate);
        if(!gate)return false;
        int y=0,depth=0,hits=0;
        boolean located=false;
        int shift=l.getSeaLevel()-63;
        for(int i=0;i<limit && hits<quota;i++){
            x=owner.getMinBlockX()+r.nextInt(24)-12;
            z=owner.getMinBlockZ()+r.nextInt(24)-12;
            int radius=10+r.nextInt(15);
            if(i==0)depth=radius;
            if(!located){
                int count=0;
                for(y=100+shift;y>68+shift;y--){
                    BlockPos p=new BlockPos(x,y,z);
                    var s=l.getBlockState(p);
                    if(s.is(block()))return false;
                    if(!terrain(s)) continue;
                    if(l.getFluidState(p.above()).is(FluidTags.WATER))return false;
                    boolean clear=true;
                    int space=2+r.nextInt(3);
                    for(int h=1;h<=space;h++) if(l.getBlockState(p.above(h)).isSolid()){clear=false;break;}
                    if(clear)break;
                    if(++count>2)break;
                }
                if(y<=68+shift || count>2 || !supported(l,new BlockPos(x,y,z),radius))continue;
                located=true;
            }
            // Never retry a rejected lobe as a bonus roll.
            quota--;
            var plan=new Plan(l,owner);
            try {
                plan.shape(new BlockPos(x,y,z),radius,depth,r);
                plan.commit();
                quota++;
                hits++;
                trace("placed {} {} {} r={} d={} cells={} owner={} {}",x,y,z,radius,depth,plan.changes.size(),owner.x,owner.z);
            } catch (Rejected denied) {
                trace("skip {} {} {} r={} {}",x,y,z,radius,denied.getMessage());
                if(hits==0)break;
            }
        }
        return hits>0;
    }

    static Block block(){return ModBlocks.LEGACY.get("soft_gravel").get();}
    static boolean inside(ChunkPos owner,BlockPos p) {
        return Math.abs((p.getX()>>4)-owner.x)<=1 && Math.abs((p.getZ()>>4)-owner.z)<=1;
    }
    static boolean supported(WorldGenLevel l,BlockPos p,int r) {
        for(int x=-1;x<=1;x++) for(int z=-1;z<=1;z++) if(x!=0||z!=0){
            BlockPos q=p.offset(x*r,-1,z*r);
            if(!inside(new ChunkPos(p),q) && !(l instanceof WorldGenRegion))return false;
            if(l instanceof WorldGenRegion w && !inside(w.getCenter(),q))return false;
            if(!l.getBlockState(q).isSolid())return false;
        }
        return true;
    }

    static final class Rejected extends RuntimeException {
        Rejected(String reason){super(reason,null,false,false);}
    }

    static final class Plan {
        final WorldGenLevel l;
        final ChunkPos owner;
        final Map<BlockPos,BlockState> changes=new LinkedHashMap<>();
        final Set<ChunkPos> checked=new HashSet<>();
        final BlockState gravel=Blocks.GRAVEL.defaultBlockState(), stone=Blocks.STONE.defaultBlockState();
        final BlockState air=Blocks.AIR.defaultBlockState(), soft=block().defaultBlockState();
        final BlockState silt=soft.setValue((IntegerProperty)block().getStateDefinition().getProperty("variant"),1);
        Plan(WorldGenLevel l,ChunkPos owner){this.l=l;this.owner=owner;}

        BlockState get(BlockPos q){
            if(!inside(owner,q)||l.isOutsideBuildHeight(q)||!l.getWorldBorder().isWithinBounds(q))
                throw new Rejected("bounds");
            return changes.getOrDefault(q,l.getBlockState(q));
        }
        void put(BlockPos q,BlockState next){
            var old=get(q);
            if(old==next)return;
            ChunkPos chunk=new ChunkPos(q);
            if(checked.add(chunk)){
                var data=l.getChunk(chunk.x,chunk.z);
                if(data.getStatus().isOrAfter(ChunkStatus.FULL)||!data.getAllReferences().isEmpty()
                    ||!data.getAllStarts().isEmpty())throw new Rejected("structure_or_saved");
            }
            if(old.hasBlockEntity()||old.is(PROTECTED)||!old.getFluidState().isEmpty()||
                !(terrain(old)||old.isAir()||old.is(block())||old.is(Blocks.GRASS)||old.is(Blocks.FERN)
                ||old.is(Blocks.SNOW)))throw new Rejected("material");
            changes.put(q,next);
        }
        void commit(){
            for(var entry:changes.entrySet()){
                BlockPos p=entry.getKey();
                if(!l.ensureCanWrite(p))throw new Rejected("write_range");
                if(entry.getValue()==air){
                    for(Direction d:Direction.values()) if(!get(p.relative(d)).getFluidState().isEmpty())
                        throw new Rejected("liquid_edge");
                    if(get(p.above()).getBlock() instanceof FallingBlock)throw new Rejected("falling");
                }
            }
            for(var entry:changes.entrySet())l.setBlock(entry.getKey(),entry.getValue(),2);
        }

        void base(BlockPos p,int count){
            for(int i=1;i<=count+3;i++)put(p.below(i),i<=count?gravel:stone);
        }
        void shape(BlockPos center,int radius,int depth,Random r){
            double ax=r.nextDouble()+.5, az=1-ax+.5+.5;
            double outer=radius/(1+Math.abs(ax-az)/3), inner=outer/2;
            int half=radius/2;
            for(int j=0;j<=half;j++)for(int x=-radius;x<=radius;x++)for(int z=-radius;z<=radius;z++){
                int dy=radius/4-j;
                double d=Math.sqrt(x*x*ax+dy*dy+z*z*az);
                if(d>=outer)continue;
                var p=center.offset(x,dy,z);
                var s=get(p);
                if(!terrain(s)&&s.getFluidState().isEmpty())continue;
                boolean core=d<outer/1.5;
                put(p,core?soft:gravel);
                base(p,core?2:0);
            }
            int jitter=Math.max(depth/8,2);
            for(int x=-half;x<=radius-half;x++)for(int z=-half;z<=radius-half;z++){
                double d=Math.sqrt(x*x*ax+z*z*az);
                if(d>=inner)continue;
                var p=center.offset(x,0,z);
                int nominal=(int)Math.floor((1-d/inner)*depth);
                int previous=(int)Math.floor((1-Math.max(d-1,0)/inner)*depth)+jitter;
                int lining=Math.max(previous-nominal,0)+5;
                int length=nominal+r.nextInt(jitter);
                for(int i=0;i<=length;i++)put(p.below(i),air);
                if(get(p.below(length+1)).isSolid()){
                    for(int i=0;i<=lining;i++)put(p.below(length+i),soft);
                    base(p.below(length+lining),2);
                }
                for(int i=1;i<=2*length+1;i++)put(p.above(i),air);
                var cap=p.above(2*length+2);
                if(get(cap).getBlock() instanceof FallingBlock)put(cap,stone);
            }
            int drop=(int)Math.floor(depth*.667);
            for(int j=0;j<=half;j++)for(int x=-half-4;x<=radius-half+4;x++)for(int z=-half-4;z<=radius-half+4;z++){
                if(Math.sqrt(x*x*ax+j*j+z*z*az)>=inner)continue;
                var p=center.offset(x,-drop-j,z);
                if(j==0&&!get(p.above(2)).isSolid())put(p.above(),air);
                put(p,silt);put(p.below(),silt);
                put(p.below(2),soft);put(p.below(3),soft);
                base(p.below(3),2);
            }
        }
    }
}
