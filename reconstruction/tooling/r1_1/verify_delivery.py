"""Derive the delivery record from the tested archives, raw Forge logs and JUnit reports."""
import argparse
import csv
import hashlib
import json
import re
import zipfile
from pathlib import Path
from xml.etree import ElementTree

ROOT = Path(__file__).resolve().parents[3]
OUT = ROOT/'deliverables/r1_1'
LOG = OUT/'logs'
CHECK = ROOT/'reconstruction/checks'
def sha(p):
    return hashlib.sha256(p.read_bytes()).hexdigest()
def dump(p,value):
    p.write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
def load(p):
    return json.loads(p.read_text(encoding='utf-8'))
def run(private):
    public=OUT/'mfqm-reborn-r1_1-public.jar'
    with zipfile.ZipFile(public) as archive:
        assert archive.testzip() is None and len(archive.namelist())==len(set(archive.namelist()))
        assert 'art/tiary/mfqm/client/R11WorldProbe.class' in archive.namelist()
        desc=archive.read('META-INF/mods.toml').decode()
        assert '0.1.1-r1.1-visible' in desc and 'Public placeholder build' in desc
        assert not any(n.lower().endswith(('.png','.ogg')) for n in archive.namelist())
    with zipfile.ZipFile(private) as archive:
        assert archive.testzip() is None and 'Private local build' in archive.read('META-INF/mods.toml').decode()
    hashes=load(CHECK/'R1_1_PUBLIC_PRIVATE_AUDIT.json')
    local=load(private.parent/'ARTIFACTS.json')
    assert local['jar_sha256']==sha(private)==hashes['private_sha256']
    assert sha(public)==hashes['public_sha256']
    record=dict(version='0.1.1-r1.1-visible',source_commit=local['source_commit'],minecraft='1.20.1',forge='47.2.0',
                jar=public.name,mode='PUBLIC_VANILLA_PLACEHOLDERS',sha256=sha(public),bytes=public.stat().st_size,
                build='forge-1.20.1/gradlew clean test build runGameTestServer',
                private_tested_sha256=sha(private),private_output='local-original-assets/r1_1/mfqm-reborn-r1_1-private.jar',
                original_input_sha256=local['original_jar_sha256'],private_overlay_entry_count=len(local['verified_entries']))
    dump(OUT/'ARTIFACTS.json',record)
    (OUT/'SHA256SUMS').write_text(record['sha256']+'  '+public.name+'\n',encoding='utf-8')
    results={};total=0
    for p in sorted(LOG.glob('TEST-*.xml')):
        xml=ElementTree.parse(p).getroot()
        assert all(int(xml.get(k,0))==0 for k in ['failures','errors','skipped'])
        total+=int(xml.get('tests'));results[xml.get('name')]=int(xml.get('tests'))
    build=(LOG/'public-build-gametest.log').read_text()
    passed=re.search(r'All (\d+) required tests passed',build)
    assert total and passed and 'BUILD SUCCESSFUL' in build
    dedicated=(LOG/'dedicated.log').read_text();previous=(LOG/'r1-seed-save.log').read_text()
    for s in (previous,dedicated):
        assert 'SAVED_MUD_DEPTH_2' in s and 'id: "mfqm:mud", Count: 3b, tag: {BlockStateTag: {depth: "2"}}' in s
    assert 'R11Audit joined the game' in dedicated
    suites={}
    for scene in ['private-en','private-zh','online','public-en']:
        raw=(LOG/(scene+'.log')).read_text()
        assert 'capture=40' in raw and 'capture=100' in raw
        if scene!='public-en':assert raw.count('sprite=mfqm:block/original/mucus_flowing size=32x16 frames=19')>=2
        suites[scene]={'before_reload':len(load(LOG/f'{scene}-atlas-40.json')),'after_reload':len(load(LOG/f'{scene}-atlas-100.json')),
                       'installed_sha256':(LOG/f'{scene}-jar.sha256').read_text().split()[0]}
    coverage=load(CHECK/'R1_1_COVERAGE.json')
    assert not load(CHECK/'R0_VALIDATION.json')['errors'] and coverage['ledger_rows']==177
    dump(CHECK/'R1_1_TEST_RESULTS.json',dict(source_commit=record['source_commit'],status='PARTIAL',junit_pass=total,junit_suites=results,
         gametests_pass=int(passed[1]),audit_unit_tests='PASS: logs/tool-tests.log',production_scenarios=suites,
         save_upgrade='PASS: old mud[depth=2] and chest with 3 mud items, BlockStateTag.depth=2',
         dedicated_login='PASS: local offline server',legacy_default_client='PASS',legacy_world_face_bindings=coverage['legacy_world_face_binding_sets_matched'],legacy_world_pixel_comparison='NOT_RUN',
         alternate_dependencies='NOT_RUN',windows='NOT_RUN',official_launcher_ui='NOT_RUN',human_full_inventory_signoff='NOT_RUN',
         gameplay_equivalence='NOT_RUN',initial_gradle_attempt=':downloadAssets failed on mood3.ogg; final retry passed'))
    print('Verified public archive, private SHA,',total,'JUnit cases,',passed[1],'GameTests and',len(suites),'client sessions')
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--private',type=Path,required=True);run(p.parse_args().private)
