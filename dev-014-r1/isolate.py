"""Compare column predicates independently of siting and quota. Run in dev-014-r1."""
import csv
from sections import shape, measure, cases
with open('isolate.csv','w') as f:
    w=csv.writer(f,lineterminator='\n')
    w.writerow(['case','include_soft_in_backfill','include_soft_in_floor_check','unsupported','area','levels'])
    for name,group in cases.items():
        for backfill,floor_test in [(False,False),(True,False),(False,True),(True,True)]:
            m={(i,y,j):'#' for i in range(-32,33) for j in range(-32,33)
                for y in range(-45,1+(i//5 if name=='slope' else 0))
                if not (name=='cave' and -13<=y<=-6 and i>=3 and abs(j)<4)}
            for params in group:shape(m,*params,backfill,floor_test)
            row=measure(name,'same',m,0,0)
            w.writerow([name,backfill,floor_test,row[-1],row[-2],row[-3]])
