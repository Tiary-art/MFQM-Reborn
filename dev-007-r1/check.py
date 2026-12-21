from pathlib import Path
from collections import defaultdict
import re,statistics
d=Path('logs')
s=(d/'windows-format.log').read_text()
assert 'START ysm=ABSENT enabled=true' in s
row=s.splitlines()[-1]
assert 'route=VANILLA_RENDERER' in row and 'hooksBuffer/vertex=true/true' in row
assert int(re.search('finiteXYZUV=(\\d+)',row)[1])>0
assert 'ysmDrawStack=0' in row and 'overlayDrawn=0' in row
ids=defaultdict(list)
for line in (d/'maid.log').read_text().splitlines():
 if line.startswith('M7 '):
  r=line.split()
  ids[r[1]].append([int(r[5]),int(r[6]),int(r[7])])
assert len(ids)==2
for a in ids.values():
 print('maid frames sampled',len(a),'peak',max(x[0] for x in a),'washed',sum(x[1] for x in a),'last',a[-1][0])
 assert a[-1][0]==0 and max(x[1] for x in a)<=48
assert sorted(max(x[0] for x in a)>0 for a in ids.values())==[False,True]
for k in ['solo','maid']:
 data=(d/(k+'.log')).read_text()
 assert int(re.search('PLAYER_TOUCHES (\\d+)',data)[1])>0
 assert 'T7 shot 297' in data
print('PASS no-YSM observation, vanilla contacts, default maid contact/isolation/wash')
