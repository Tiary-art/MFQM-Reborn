"""Export measured targets, original member evidence and fixture vectors from the original client log."""
import csv
import json
import re
from pathlib import Path

root = Path(__file__).resolve().parents[3]
catalog = json.loads((root/'forge-1.20.1/src/main/resources/data/mfqm/legacy_block_catalog.json').read_text())
log = (root/'deliverables/r2b1/logs/original-client.log').read_text()
observed = dict(re.findall(r'P0_ORACLE (\S+) (.*)', log))
assert 'P0_ORACLE_COMPLETE' in log and len(observed) == len(catalog)
matrix = root/'docs/reconstruction/r2b1/ORIGINAL_MATERIALS.csv'
vectors = root/'forge-1.20.1/src/r2aFixture/resources/r2b1-pick.tsv'
with matrix.open('w', newline='') as out, vectors.open('w') as tests:
    writer = csv.writer(out, lineterminator='\n')
    writer.writerow('id original category outside inside high airProgress groundProgress metaOne bottom overlayFace evidence'.split())
    for spec in catalog:
        data = dict(field.split('=',1) for field in observed[spec['legacy_id']].split())
        writer.writerow([spec['id'],spec['legacy_id'],spec['kind'],*data.values(),'research/task-001/evidence/'+spec['evidence_file']])
        if spec['kind'] in ('SINKING','VISCOUS'):
            tests.write('\t'.join([spec['id'],*(data[k] for k in ('outside','inside','high','airProgress','groundProgress','metaOne'))])+'\n')
