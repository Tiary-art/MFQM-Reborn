"""Freeze the evidence inputs from a checkout of merged R1, independent of the R1.1 worktree."""
import argparse
import hashlib
import json
import subprocess
from pathlib import Path
ROOT=Path(__file__).resolve().parents[3]
FILES=['deliverables/r1/mfqm-reborn-r1-public.jar','deliverables/r1/logs/r1-runtime.json',
       'reconstruction/mapping/RESTORATION_MATRIX.csv','reconstruction/mapping/CONTENT_PARITY_MATRIX.csv',
       'reconstruction/mapping/USER_OBSERVED_GAPS.csv','reconstruction/checks/R1_VALIDATION.json',
       'reconstruction/checks/R1_JAR_ASSET_AUDIT.json','deliverables/r1/tools/build_private.py']
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--base',default='b6465ce872aafac30a5bdc84ed6b5f969bd2a723');p.add_argument('--r1-private',type=Path,required=True)
    args=p.parse_args()
    def blob(path):
        return subprocess.check_output(['git','-C',str(ROOT),'show',args.base+':'+path])
    def digest(b):return hashlib.sha256(b).hexdigest()
    historical=json.loads(blob('reconstruction/checks/R1_JAR_ASSET_AUDIT.json'))
    rebuilt=digest(args.r1_private.read_bytes())
    if historical['private']['sha256']!=rebuilt:raise ValueError('Prior private build differs')
    record=dict(commit=args.base,files={f:digest(blob(f)) for f in FILES},private_rebuild_sha256=rebuilt,
        input_sha256='2a0809e13f2267b0eb981606164e863bc52bcdc326120b0ca27fd845a2f0db6b',user_screenshot='Referenced in request; actual screenshot and pack order unavailable',
        creative=153,candidates=174,unmapped=21,restoration_matrix=3510)
    (ROOT/'reconstruction/checks/R1_1_BASELINE.json').write_text(json.dumps(record,indent=2)+'\n',encoding='utf-8')
