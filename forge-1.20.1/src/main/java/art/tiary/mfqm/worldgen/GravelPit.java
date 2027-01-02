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
        int y=0,depth=0,space=0;
        int shift=l.getSeaLevel()-63;
        for(int i=0;i<limit;i++){
            x=owner.getMinBlockX()+r.nextInt(24)-12;
            z=owner.getMinBlockZ()+r.nextInt(24)-12;
            int radius=10+r.nextInt(15);
            if(i==0)depth=radius;
            {
                int count=0;
                for(y=100+shift;y>68+shift;y--){
                    BlockPos p=new BlockPos(x,y,z);
                    var s=l.getBlockState(p);
                    if(s.is(block()))return false;
                    if(!terrain(s)) continue;
                    if(l.getFluidState(p.above()).is(FluidTags.WATER))return false;
                    boolean clear=true;
                    space=2+r.nextInt(3);
                    for(int h=1;h<=space;h++) if(l.getBlockState(p.above(h)).isSolid()){clear=false;break;}
                    if(clear)break;
                    if(++count>2)break;
                }
                if(y<=68+shift || count>2 || !supported(l,new BlockPos(x,y,z),radius))continue;
            }
            return group(l,owner,new BlockPos(x,y,z),radius,depth,Math.min(quota,limit-i),space,r);
        }
        return false;
    }

    // Consume every column draw before applying modern write restrictions.
    record Lobe(BlockPos center,int radius,double ax,int rx,int rz,int[] draws) {
        static Lobe draw(BlockPos p,int radius,int depth,Random random){
            double ax=random.nextDouble()+.5, az=1-ax+.5+.5;
            double outer=radius/(1+Math.abs(ax-az)/3);
            int rx=0,rz=0,k=0;
            while(rx<radius && Math.sqrt((rx+1)*(rx+1)*ax)<outer)rx++;
            while(rz<radius && Math.sqrt((rz+1)*(rz+1)*az)<outer)rz++;
            int[] draws=new int[(radius+1)*(radius+1)];
            for(int x=-radius/2;x<=radius-radius/2;x++)for(int z=-radius/2;z<=radius-radius/2;z++)
                if(Math.sqrt(x*x*ax+z*z*az)<outer/2)draws[k++]=random.nextInt(Math.max(depth/8,2));
            return new Lobe(p,radius,ax,rx,rz,Arrays.copyOf(draws,k));
        }
        boolean fits(ChunkPos owner,int dx,int dz){
            int x=center.getX()+dx-owner.getMinBlockX(),z=center.getZ()+dz-owner.getMinBlockZ();
            return x-rx>=-16 && x+rx<=31 && z-rz>=-16 && z+rz<=31;
        }
    }

    record Shift(int x,int z,int count,int area){
        int distance(){return x*x+z*z;}
    }
    static List<Shift> shifts(ChunkPos owner,List<Lobe> lobes){
        var options=new ArrayList<Shift>();
        var first=lobes.get(0);
        int r=first.radius;
        int x=owner.getMinBlockX()-first.center.getX(),z=owner.getMinBlockZ()-first.center.getZ();
        for(int dx=x-16+r;dx<=x+31-r;dx++)for(int dz=z-16+r;dz<=z+31-r;dz++){
            int n=0,area=0;
            for(var b:lobes)if(b.fits(owner,dx,dz)){n++;area+=b.radius*b.radius;}
            options.add(new Shift(dx,dz,n,area));
        }
        options.sort(Comparator.comparingInt(Shift::count).thenComparingInt(Shift::area).reversed()
            .thenComparingInt(Shift::distance));
        return options;
    }

    private boolean group(WorldGenRegion level,ChunkPos owner,BlockPos first,int radius,int depth,int count,int space,Random r){
        var lobes=new ArrayList<Lobe>();
        lobes.add(Lobe.draw(first,radius,depth,r));
        while(lobes.size()<count){
            var p=new BlockPos(owner.getMinBlockX()+r.nextInt(24)-12,first.getY(),owner.getMinBlockZ()+r.nextInt(24)-12);
            lobes.add(Lobe.draw(p,10+r.nextInt(15),depth,r));
        }
        // Same height, biome, clearance draw and eight supports. No extra lottery.
        Shift shift=new Shift(0,0,0,0);
        if(!Boolean.getBoolean("dev014.strict")){
            for(var candidate:shifts(owner,lobes)){
                if(candidate.distance()==0)break;
                var q=first.offset(candidate.x,0,candidate.z);
                if(!terrain(level.getBlockState(q))||!level.getBiome(q).is(HILLS)
                    ||!level.getFluidState(q.above()).isEmpty()||!supported(level,q,radius))continue;
                boolean clear=true;
                for(int h=1;h<=space;h++)if(level.getBlockState(q.above(h)).isSolid())clear=false;
                if(clear){shift=candidate;break;}
            }
        }
        trace("group owner={} {} D={} shift={} {}",owner.x,owner.z,depth,shift.x,shift.z);
        var plan=new Plan(level,owner);
        int kept=0;
        for(var b:lobes){
            var p=b.center.offset(shift.x,0,shift.z);
            trace("draw {} {} r={} ax={} fit0={} fit={}",b.center.getX(),b.center.getZ(),b.radius,b.ax,
                b.fits(owner,0,0),b.fits(owner,shift.x,shift.z));
            if(!b.fits(owner,shift.x,shift.z))continue;
            var next=new Plan(level,owner);
            next.changes.putAll(plan.changes);
            try{
                next.shape(p,b,depth);
                next.validate();
                next.audit(p,"lobe");
                plan=next;
                kept++;
                trace("planned {} {} {} r={} d={} cells={}",p.getX(),p.getY(),p.getZ(),b.radius,depth,plan.changes.size());
            }catch(Rejected denied){
                trace("skip {} r={} {}",p,b.radius,denied.getMessage());
                if(kept==0)return false;
            }
        }
        try{
            var center=first.offset(shift.x,0,shift.z);
            plan.audit(center,"raw");
            plan.stabilize();
            plan.audit(center,"stable");
            plan.commit();
            trace("placed {} {} {} kept={}/{} cells={} owner={} {}",first.getX()+shift.x,first.getY(),
                first.getZ()+shift.z,kept,count,plan.changes.size(),owner.x,owner.z);
            return true;
        }catch(Rejected denied){
            trace("reject group {}",denied.getMessage());
            return false;
        }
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
            var value=changes.get(q);
            return value==null?l.getBlockState(q):value;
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
        // Only strip unsupported loose runs created by this group. Recheck after
        // overlapping bowls, including the final silt air cut.
        void stabilize(){
            var loose=new ArrayList<BlockPos>();
            var seeds=new HashSet<BlockPos>();
            for(var e:changes.entrySet()){
                if(e.getValue()==gravel||e.getValue().is(block()))loose.add(e.getKey());
                if(e.getValue()==air)for(Direction d:Direction.values())seeds.add(e.getKey().relative(d));
            }
            loose.sort(Comparator.comparingInt(BlockPos::getY));
            int removed=0;
            for(var p:loose)if(FallingBlock.isFree(get(p.below()))){
                if(removed++<5)trace("unsupported {} {} below={} above={}",p,get(p),get(p.below()),get(p.above()));
                put(p,air);
                for(Direction d:Direction.values())seeds.add(p.relative(d));
            }
            seeds.addAll(changes.keySet());
            // Flood from cuts and writes. An unchanged solid outside the edit
            // envelope is an anchor. Never delete uncertain native components.
            int bottom=changes.keySet().stream().mapToInt(BlockPos::getY).min().orElseThrow();
            Set<BlockPos> anchored=new HashSet<>();
            for(var start:seeds){
                if(anchored.contains(start)||!mass(get(start)))continue;
                var pending=new ArrayDeque<BlockPos>();
                var seen=new HashSet<BlockPos>();
                pending.add(start);
                boolean stable=false;
                while(!pending.isEmpty()){
                    var q=pending.removeLast();
                    if(!seen.add(q)||!inside(owner,q))continue;
                    var s=get(q);
                    if(!mass(s))continue;
                    if(anchored.contains(q)||(!changes.containsKey(q)&&!(s.getBlock() instanceof FallingBlock)
                        && !s.is(block()) && (q.getY()<bottom || !inside(owner,q.east())||!inside(owner,q.west())
                        ||!inside(owner,q.north())||!inside(owner,q.south())))){
                        stable=true;break;
                    }
                    for(Direction dir:Direction.values())pending.add(q.relative(dir));
                }
                if(!stable)throw new Rejected("detached "+start+" "+get(start));
                for(var q:seen)if(inside(owner,q)&&mass(get(q)))anchored.add(q);
            }
            trace("connected seeds={} stripped={}",seeds.size(),removed);
        }
        // The old material test includes both soft gravel states, even with empty collision.
        boolean mass(BlockState s){return s.isSolid()||s.is(block());}

        void audit(BlockPos center,String stage){
            if(!Boolean.getBoolean("dev014.trace"))return;
            int free=0,softCount=0;
            for(var e:changes.entrySet())if(e.getValue().is(block())){
                softCount++;
                if(get(e.getKey().below()).isAir())free++;
            }
            trace("{} {} soft={} unsupported={} solid0={} solid1={}",stage,center,softCount,free,soft.isSolid(),silt.isSolid());
            if(stage.equals("lobe"))return;
            for(int axis=0;axis<2;axis++)for(int y=6;y>=-36;y--){
                var row=new StringBuilder();
                for(int x=-24;x<=24;x++){
                    var q=center.offset(axis==0?x:0,y,axis==0?0:x);
                    var s=changes.get(q);
                    row.append(s==null?'.':s==air?' ':s==soft?'0':s==silt?'1':s==gravel?'G':'#');
                }
                trace("{} axis={} y={} |{}|",stage,axis,y,row);
            }
        }
        void validate(){
            for(var entry:changes.entrySet()){
                BlockPos p=entry.getKey();
                if(!l.ensureCanWrite(p))throw new Rejected("write_range");
                if(entry.getValue()==air){
                    for(Direction d:Direction.values()) if(!get(p.relative(d)).getFluidState().isEmpty())
                        throw new Rejected("liquid_edge");
                }
            }
        }
        void commit(){
            validate();
            for(var e:changes.entrySet())if(e.getValue()==air && (get(e.getKey().above()).getBlock() instanceof FallingBlock
                    || get(e.getKey().above()).is(block())))throw new Rejected("falling");
            for(var entry:changes.entrySet())l.setBlock(entry.getKey(),entry.getValue(),2);
        }

        void base(BlockPos p,int count){
            for(int i=1;i<=count+3;i++)put(p.below(i),i<=count?gravel:stone);
        }
        void shape(BlockPos center,Lobe b,int depth){
            int radius=b.radius,k=0;
            double ax=b.ax, az=1-ax+.5+.5;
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
                int length=nominal+b.draws[k++];
                for(int i=0;i<=length;i++)put(p.below(i),air);
                if(mass(get(p.below(length+1)))){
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
                if(j==0&&!mass(get(p.above(2))))put(p.above(),air);
                put(p,silt);put(p.below(),silt);
                put(p.below(2),soft);put(p.below(3),soft);
                base(p.below(3),2);
            }
        }
    }
}
