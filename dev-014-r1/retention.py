"""Run from repo root with Java 17. Compile the actual layout code against coordinate records."""
from pathlib import Path
from tempfile import TemporaryDirectory
import subprocess
source=Path("forge-1.20.1/src/main/java/art/tiary/mfqm/worldgen/GravelPit.java").read_text()
with TemporaryDirectory() as tmp:
    code="""import java.util.*;
class Sample {
    record ChunkPos(int getMinBlockX,int getMinBlockZ){}
    record BlockPos(int getX,int getY,int getZ){}
"""+source[source.index("    record Lobe"):source.index("    private boolean group")]+"""
    public static void main(String[] args){
        Random r=new Random(141);
        ChunkPos owner=new ChunkPos(-16,-16);
        int[][] results=new int[15][3],offset=new int[24][3],depth=new int[15][3];
        int all=0;
        for(int i=0;i<10000;i++){
            int n=5+r.nextInt(10),d=10+r.nextInt(15);
            var lobes=new ArrayList<Lobe>();
            while(lobes.size()<n){
                int x=r.nextInt(24)-12,z=r.nextInt(24)-12,rad=10+r.nextInt(15);
                if(lobes.isEmpty()&&(Math.min(x,z)-rad < -16||Math.max(x,z)+rad>31))continue;
                lobes.add(Lobe.draw(new BlockPos(x-16,78,z-16),rad,d,r));
            }
            var shift=shifts(owner,lobes).get(0);
            if(shift.count==n)all++;
            for(var l:lobes)for(var row:new int[][]{results[l.radius-10],offset[l.center.getX()+28],depth[d-10]}){
                row[0]++;
                if(l.fits(owner,0,0))row[1]++;
                if(l.fits(owner,shift.x,shift.z))row[2]++;
            }
        }
        System.err.println("whole "+all);
        System.out.println("metric,value,total,unshifted,translated");
        for(int[][] data:new int[][][]{results,offset,depth})for(int i=0;i<data.length;i++){
            var a=data[i];
            System.out.printf("%s,%d,%d,%d,%d%n",data==results?"R":data==offset?"dx":"D",i+(data==offset?-12:10),a[0],a[1],a[2]);
        }
    }
}
"""
    path=Path(tmp)/"Sample.java"
    path.write_text(code)
    subprocess.run(["java","-Xmx256m",str(path)],check=True)
