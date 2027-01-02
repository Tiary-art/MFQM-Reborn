"""Fixed input column oracle. No Minecraft classes, gravity or chunk IO."""
from math import sqrt,floor
from random import Random
import csv

def shape(m,x,z,r,d,a,seed,backfill=True,floor_test=True):
    def solid(k,include):
        return k in m and (include or m[k] in ('G','#'))
    rng=Random(seed)
    b=2-a
    e=r/(1+abs(a-b)/3)
    h=r//2
    def base(y,n):
        for k in range(1,n+4):m[i,y-k,j]='G' if k<=n else '#'
    for k in range(h+1):
        y=r//4-k
        for i in range(x-r,x+r+1):
            for j in range(z-r,z+r+1):
                q=sqrt(a*(i-x)**2+y*y+b*(j-z)**2)
                if q>=e or m.get((i,y,j)) not in ('#','G'):continue
                m[i,y,j]='0' if q<e/1.5 else 'G'
                base(y,2 if q<e/1.5 else 0)
    for i in range(x-h,x+r-h+1):
        for j in range(z-h,z+r-h+1):
            q=sqrt(a*(i-x)**2+b*(j-z)**2)
            if q>=e/2:continue
            jitter=max(2,d//8)
            n=floor((1-2*q/e)*d)
            w=max(0,floor((1-2*max(q-1,0)/e)*d)+jitter-n)+5
            n+=rng.randrange(jitter)
            for y in range(-n,2*n+2):m.pop((i,y,j),None)
            if solid((i,-n-1,j),backfill):
                for y in range(-n-w,-n+1):m[i,y,j]='0'
                base(-n-w,2)
            if m.get((i,2*n+2,j))=='G':m[i,2*n+2,j]='#'
    for k in range(h+1):
        y=-floor(.667*d)-k
        for i in range(x-h-4,x+r-h+5):
            for j in range(z-h-4,z+r-h+5):
                if sqrt(a*(i-x)**2+b*(j-z)**2+k*k)>=e/2:continue
                if not k and not solid((i,y+2,j),floor_test):m.pop((i,y+1,j),None)
                for u,c in enumerate('1100'):m[i,y-u,j]=c
                base(y-3,2)

def measure(name,mode,m,cx,cz):
    surf={}
    for i,y,j in m:
        if y>surf.get((i,j),-50):surf[i,j]=y
    rim=[]; thick=[];steps=set();bottom=0;mouth=[]
    for (i,j),y in surf.items():
        if m[i,y,j]=='1':bottom+=1
        if m[i,y,j] in '01' and y<0:
            mouth.append((i,j))
            if m[i,y,j]=='0':steps.add(y)
    for dx,dz in [(1,0),(-1,0),(0,1),(0,-1)]:
        band=0
        for k in range(40):
            i,j=cx+k*dx,cz+k*dz
            y=surf.get((i,j))
            if y is None:continue
            if m[i,y,j]=='G':
                band+=1
                n=0
                while m.get((i,y-n,j))=='G':n+=1
                thick.append(n)
            elif band:break
        rim.append(band)
    size=[max(a)-min(a)+1 for a in zip(*mouth)]
    loose=sum(c!='#' and (i,y-1,j) not in m for (i,y,j),c in m.items())
    return [name,mode,'/'.join(map(str,rim)),max(thick,default=0),*size,-min(surf.values()),len(steps),bottom,loose]

cases={
    'small':[(0,0,10,10,1,0)],
    'medium':[(0,0,17,17,1,1)],
    'large':[(0,0,23,23,1,2)],
    'deep':[(0,0,10,24,.8,3)],
    'overlap':[(0,0,11,11,.9,4),(-6,4,18,11,1.1,5),(9,6,16,11,.7,6)],
    'slope':[(0,0,12,19,1.3,7),(-6,4,18,19,1.1,8)],
    'cave':[(0,0,17,17,1,9)]}
if __name__=='__main__':
    with open('sections.csv','w') as out,open('profiles.txt','w') as views:
        writer=csv.writer(out,lineterminator='\n')
        writer.writerow('case,mode,band_EWSN,max_vertical_G,mouthX,mouthZ,depth,wall_levels,silt_area,unsupported'.split(','))
        for name,group in cases.items():
            for mode in ('old-static','59-window','R1-plan','R1-stable'):
                m={(i,y,j):'#' for i in range(-40,41) for j in range(-40,41)
                    for y in range(-45,1+(i//5 if name=='slope' else 0))
                    if not (name=='cave' and -13<=y<=-6 and i>=3 and abs(j)<4)}
                # Owner relative anchor (0,0), except centered single large lobes.
                offset=7 if len(group)==1 else 0
                shift=0 if len(group)==1 or mode in ('old-static','59-window') else 7
                for x,z,r,d,a,seed in group:
                    if mode=='59-window' and min(x,z)+offset-r < -16:continue
                    shape(m,x+shift,z+shift,r,d,a,seed)
                if mode=='R1-stable':
                    for i,y,j in sorted(m,key=lambda q:q[1]):
                        if m[i,y,j]!='#' and (i,y-1,j) not in m:del m[i,y,j]
                row=measure(name,mode,m,shift,shift)
                writer.writerow(row)
                if mode=='R1-stable':assert row[-1]==0
                print(name,mode,file=views)
                for y in range(6,-35,-1):
                    print('%3d'%y,''.join(m.get((x+shift,y,shift),' ') for x in range(-32,33))+"|",file=views)
