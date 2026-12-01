"""Publish reproducibility metadata without publishing images or the private output."""
import argparse
import hashlib
import json
from pathlib import Path

ROOT=Path(__file__).resolve().parents[3]
OUT=ROOT/'deliverables/r1_1'
def digest(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def run(old_image,private_dir):
    record=json.loads((OUT/'ARTIFACTS.json').read_text(encoding='utf-8'))
    commands={
        'baseline':'python reconstruction/tooling/r1_1/baseline.py --r1-private <rebuilt R1 private jar>',
        'audit':'python reconstruction/tooling/r1_1/audit.py --original <1.1.1.jar> --private <R1.1 private jar> --baseline-private <R1 private jar> --vanilla <Minecraft 1.20.1 client.jar> --old-screen <legacy-inventory.png> --modern-screens <private-en/screenshots>',
        'matrix':'python reconstruction/tooling/r1_1/matrix.py',
        'delivery':'python reconstruction/tooling/r1_1/verify_delivery.py --private <R1.1 private jar>',
        'private_build':'python deliverables/r1_1/tools/build_private.py --jar <1.1.1.jar>',
        'public_build':'cd forge-1.20.1 && ./gradlew clean test build runGameTestServer --console=plain',
        'probe':'Production Forge client with -Dmfqm.r1Atlas=<private directory>; disposable singleplayer gallery adds -Dmfqm.r11Gallery=true',
        'legacy':'Forge 1.7.10-10.13.4.1614 with LegacyVisibleProbe and candidate-stacks.tsv; default config and English locale',
        'legacy_world':'Separate 1.7.10 client with LegacyWorldProbe and world-blocks.txt in its game directory, pauseOnLostFocus:false',
        'editorial':'Manually authored from the R1.1 audit, original CFR source locators and the signed-off test logs',
    }
    files={}
    groups={
        'audit':[*ROOT.glob('reconstruction/mapping/*R1_1*.csv'),*OUT.glob('visual-catalog/*.csv'),*ROOT.glob('reconstruction/checks/R1_1_*.json')],
        'delivery':[OUT/'ARTIFACTS.json',OUT/'SHA256SUMS',ROOT/'reconstruction/checks/R1_1_TEST_RESULTS.json'],
        'matrix':[ROOT/'reconstruction/mapping'/n for n in ('R1_1_MATRIX_DIFF.csv','R1_1_USER_ISSUE_STATUS.csv','USER_OBSERVED_GAPS.csv','RESTORATION_MATRIX.csv')],
        'baseline':[ROOT/'reconstruction/checks/R1_1_BASELINE.json'],
        'editorial':[*ROOT.glob('reconstruction/reports/R1_1*.md'),*OUT.glob('*.md')],
        'probe':[*OUT.glob('logs/*-atlas*.json'),*OUT.glob('logs/*-world.json'),*OUT.glob('logs/*-jar.sha256')],
        'legacy':[*OUT.glob('logs/legacy-*'),OUT/'visual-catalog/candidate-stacks.tsv'],
        'legacy_world':[*OUT.glob('logs/legacy-world*'),OUT/'visual-catalog/world-blocks.txt'],
        'public_build':[OUT/record['jar'],*OUT.glob('logs/TEST-*.xml'),OUT/'logs/r1-runtime.json',OUT/'logs/public-build-gametest.log'],
        'private_build':[OUT/'logs/private-build.log',OUT/'logs/private-import.log',OUT/'logs/private-verify.log']
    }
    for group,paths in groups.items():
        for p in paths:
            if p.name!='PROVENANCE.json':files[str(p.relative_to(ROOT))]={'sha256':digest(p),'procedure':group}
    capture_hashes={'legacy-inventory.png':digest(old_image)}
    for p in sorted(private_dir.rglob('*.png')):
        capture_hashes[str(p.relative_to(private_dir))]=digest(p)
    output=dict(version=record['version'],runtime_source_commit=record['source_commit'],original_input_sha256=record['original_input_sha256'],
                commands=commands,files=files,private_capture_sha256=capture_hashes)
    (OUT/'PROVENANCE.json').write_text(json.dumps(output,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--old-image',type=Path,required=True);p.add_argument('--captures',type=Path,required=True)
    a=p.parse_args();run(a.old_image,a.captures)
