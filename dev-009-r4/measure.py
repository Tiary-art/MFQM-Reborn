"""Read sanitized client output. Report actual endpoints even if terrain changes."""
import csv
import gzip
from pathlib import Path

folder = Path(__file__).parent / 'logs'
server = [[] for _ in range(7)]
client = [[] for _ in range(7)]
with gzip.open(folder/'client94r.log.gz','rt') as log:
    for line in log:
        if 'SERVER94|' in line:
            scene, tick, y, state = line.strip().split('SERVER94|')[1].split('|')
            server[int(scene)].append((int(tick),float(y)-220,state))
        if 'CLIENT94|' in line:
            tick, y, *_ = line.strip().split('CLIENT94|')[1].split('|')
            i = int(tick)-1
            if 0 <= i < 560:
                client[i//80].append((i%80,float(y)-220))
with (folder/'feet.csv').open('w',newline='') as f:
    out = csv.writer(f,lineterminator='\n')
    out.writerow(['scene','server_ticks','client_samples','server_final','client_last','server_min_last10','server_max_last10','last_state'])
    for name, a, b in zip(['0','1','2','3','9','Mire','edge0'],server,client):
        assert len(a)==80 and b and b[-1][0]>=70
        feet = [row[1] for row in a[-10:]]
        out.writerow([name,len(a),len(b),round(a[-1][1],6),round(b[-1][1],6),round(min(feet),6),round(max(feet),6),a[-1][-1]])
